package com.atlantz.debugassist.net.tftp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Minimal RFC 1350 TFTP server (RRQ + WRQ, octet mode, 512-byte blocks,
 * ACK per block, timeout retransmit). Runs on a dedicated thread over one
 * listening socket; each transfer gets its own ephemeral socket.
 *
 * NOTE: commons-net 3.13 ships TFTPServer only in its examples artifact,
 * so this is a self-contained implementation.
 */
class SimpleTftpServer(
    private val rootDir: File,
    private val port: Int,
) {
    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs

    @Volatile var isRunning = false
        private set

    /** 绑定后的实际端口（构造传 0 时由系统分配）。 */
    @Volatile var localPort: Int = 0
        private set

    private var socket: DatagramSocket? = null
    private var thread: Thread? = null
    private val running = AtomicBoolean(false)

    private val maxLogs = 500

    private fun log(msg: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val updated = _logs.value + "[$ts] $msg"
        _logs.value = if (updated.size > maxLogs) updated.takeLast(maxLogs) else updated
    }

    fun start(): Boolean {
        if (isRunning) return true
        if (!rootDir.isDirectory && !rootDir.mkdirs()) {
            log("无法创建根目录: $rootDir")
            return false
        }
        return try {
            val s = DatagramSocket(port)
            localPort = s.localPort
            s.soTimeout = 1000
            socket = s
            running.set(true)
            isRunning = true
            thread = Thread {
                serveLoop(s)
            }.apply { name = "tftp-listener"; isDaemon = true; start() }
            log("TFTP 服务已启动 :$port 根目录 $rootDir")
            true
        } catch (e: Exception) {
            log("TFTP 启动失败: ${e.message ?: e.javaClass.simpleName}（端口被占用？）")
            false
        }
    }

    fun stop() {
        if (running.getAndSet(false)) {
            log("TFTP 服务已停止")
        }
        isRunning = false
        runCatching { socket?.close() }
        socket = null
    }

    // ---------------- opcode constants ----------------
    private companion object {
        const val OP_RRQ = 1
        const val OP_WRQ = 2
        const val OP_DATA = 3
        const val OP_ACK = 4
        const val OP_ERR = 5
        const val OP_OACK = 6
        const val BLOCK = 512
        const val TIMEOUT_MS = 2000
        const val MAX_RETRIES = 6
    }

    private fun serveLoop(s: DatagramSocket) {
        val buf = ByteArray(516)
        while (running.get()) {
            val pkt = DatagramPacket(buf, buf.size)
            try {
                s.receive(pkt)
            } catch (_: SocketTimeoutException) {
                continue
            } catch (_: Exception) {
                break // socket closed
            }
            val data = pkt.data
            val op = ((data[0].toInt() and 0xFF) shl 8) or (data[1].toInt() and 0xFF)
            when (op) {
                OP_RRQ, OP_WRQ -> handleRequest(pkt, op)
                else -> sendError(pkt.address, pkt.port, 4, "Illegal TFTP operation")
            }
        }
    }

    /** Request format: opcode(2) filename(0) mode(0) [option(0) value(0)]... (RFC 2347/2348). */
    private fun handleRequest(pkt: DatagramPacket, op: Int) {
        val data = pkt.data
        var i = 2
        val sb = StringBuilder()
        while (i < pkt.length && data[i] != 0.toByte()) sb.append(data[i++].toInt().toChar())
        i++ // skip NUL
        val filename = sb.toString()
        val modeSb = StringBuilder()
        while (i < pkt.length && data[i] != 0.toByte()) modeSb.append(data[i++].toInt().toChar())
        val mode = modeSb.toString().lowercase(Locale.US)
        i++ // skip NUL after mode

        // RFC 2348 blksize option (busybox tftp -b N). Only blksize is needed here.
        var blksize = BLOCK
        while (i + 1 < pkt.length) {
            val optSb = StringBuilder()
            while (i < pkt.length && data[i] != 0.toByte()) optSb.append(data[i++].toInt().toChar())
            i++
            val valSb = StringBuilder()
            while (i < pkt.length && data[i] != 0.toByte()) valSb.append(data[i++].toInt().toChar())
            i++
            if (optSb.toString().equals("blksize", ignoreCase = true)) {
                valSb.toString().toIntOrNull()?.let { requested ->
                    if (requested in 8..65464) blksize = requested
                }
            }
        }

        val safeName = filename.replace("\\", "/").substringAfterLast('/')
        if (safeName.contains("..") || safeName.startsWith('.')) {
            log("拒绝非法路径: $filename")
            sendError(pkt.address, pkt.port, 2, "Access violation")
            return
        }
        if (mode != "octet" && mode != "netascii") {
            sendError(pkt.address, pkt.port, 4, "Only octet mode supported")
            return
        }
        val file = File(rootDir, safeName)
        when (op) {
            OP_RRQ -> {
                if (!file.isFile) {
                    log("GET $safeName: 文件不存在")
                    sendError(pkt.address, pkt.port, 1, "File not found")
                    return
                }
                log("GET $safeName <- ${pkt.address.hostAddress}")
                transferOut(pkt.address, pkt.port, file, safeName)
            }
            OP_WRQ -> {
                log("PUT $safeName -> ${pkt.address.hostAddress}" +
                    (if (blksize != BLOCK) " (blksize=$blksize)" else ""))
                transferIn(pkt.address, pkt.port, file, safeName, blksize)
            }
        }
    }

    /** Serve a file: send DATA blocks, wait for matching ACK, retransmit on timeout. */
    private fun transferOut(addr: InetAddress, clientPort: Int, file: File, name: String) {
        try {
            DatagramSocket().use { sock ->
                FileInputStream(file).use { input ->
                    var block = 1
                    var sentTotal = 0L
                    val chunk = ByteArray(BLOCK)
                    while (true) {
                        val n = input.read(chunk)
                        val len = if (n < 0) 0 else n // EOF on empty file -> send one 0-length DATA block
                        val pkt = buildData(block, chunk, len)
                        var acked = false
                        var retries = 0
                        while (!acked) {
                            sock.send(DatagramPacket(pkt, pkt.size, addr, clientPort))
                            val ack = ByteArray(4)
                            val resp = DatagramPacket(ack, ack.size)
                            try {
                                sock.soTimeout = TIMEOUT_MS
                                sock.receive(resp)
                            } catch (_: SocketTimeoutException) {
                                if (++retries > MAX_RETRIES) {
                                    log("GET $name: 重传超限，中止")
                                    return
                                }
                                continue
                            }
                            val respOp = ((ack[0].toInt() and 0xFF) shl 8) or (ack[1].toInt() and 0xFF)
                            val ackBlock = ((ack[2].toInt() and 0xFF) shl 8) or (ack[3].toInt() and 0xFF)
                            if (respOp == OP_ACK && ackBlock == block) acked = true
                        }
                        sentTotal += len
                        if (len < BLOCK) {
                            log("GET $name 完成 ($sentTotal B)")
                            return
                        }
                        block = (block + 1) and 0xFFFF
                    }
                }
            }
        } catch (e: Exception) {
            log("GET $name 异常: ${e.message}")
        }
    }

    /** Receive a file: ACK each DATA block; first block number is 1 for RRQ/WRQ handshake (ACK/OACK of block 0 for WRQ). */
    private fun transferIn(
        addr: InetAddress,
        clientPort: Int,
        file: File,
        name: String,
        blksize: Int = BLOCK,
    ) {
        try {
            DatagramSocket().use { sock ->
                FileOutputStream(file).use { output ->
                    if (blksize != BLOCK) {
                        // RFC 2348: OACK the negotiated blksize; client sends DATA block 1 next.
                        val opt = "blksize".toByteArray(Charsets.US_ASCII)
                        val num = blksize.toString().toByteArray(Charsets.US_ASCII)
                        val oack = ByteArray(2 + opt.size + 1 + num.size + 1)
                        oack[0] = 0; oack[1] = OP_OACK.toByte()
                        System.arraycopy(opt, 0, oack, 2, opt.size)
                        System.arraycopy(num, 0, oack, 3 + opt.size, num.size)
                        sock.send(DatagramPacket(oack, oack.size, addr, clientPort))
                    } else {
                        val ack0 = byteArrayOf(0, OP_ACK.toByte(), 0, 0)
                        sock.send(DatagramPacket(ack0, ack0.size, addr, clientPort)) // ACK block 0
                    }
                    var expect = 1
                    var receivedTotal = 0L
                    val buf = ByteArray(4 + blksize)
                    while (true) {
                        val resp = DatagramPacket(buf, buf.size)
                        try {
                            sock.soTimeout = TIMEOUT_MS * 3
                            sock.receive(resp)
                        } catch (_: SocketTimeoutException) {
                            log("PUT $name: 接收超时，中止")
                            file.delete()
                            return
                        }
                        val d = resp.data
                        val op = ((d[0].toInt() and 0xFF) shl 8) or (d[1].toInt() and 0xFF)
                        if (op != OP_DATA) continue
                        val block = ((d[2].toInt() and 0xFF) shl 8) or (d[3].toInt() and 0xFF)
                        if (block.toShort() == (expect and 0xFFFF).toShort()) {
                            val len = resp.length - 4
                            output.write(d, 4, len)
                            receivedTotal += len
                            val ack = byteArrayOf(0, OP_ACK.toByte(), d[2], d[3])
                            sock.send(DatagramPacket(ack, ack.size, resp.address, resp.port))
                            if (len < blksize) {
                                output.flush()
                                log("PUT $name 完成 ($receivedTotal B)")
                                return
                            }
                            expect = (expect + 1) and 0xFFFF
                        } else if (block.toShort() == ((expect - 1) and 0xFFFF).toShort()) {
                            // duplicate block: re-ACK
                            val ack = byteArrayOf(0, OP_ACK.toByte(), d[2], d[3])
                            sock.send(DatagramPacket(ack, ack.size, resp.address, resp.port))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            file.delete()
            log("PUT $name 异常: ${e.message}")
        }
    }

    private fun buildData(block: Int, chunk: ByteArray, len: Int): ByteArray {
        val pkt = ByteArray(4 + len)
        pkt[0] = 0
        pkt[1] = OP_DATA.toByte()
        pkt[2] = ((block shr 8) and 0xFF).toByte()
        pkt[3] = (block and 0xFF).toByte()
        System.arraycopy(chunk, 0, pkt, 4, len)
        return pkt
    }

    private fun sendError(addr: InetAddress, port: Int, code: Int, msg: String) {
        try {
            val bytes = msg.toByteArray(Charsets.US_ASCII)
            val pkt = ByteArray(4 + bytes.size + 1)
            pkt[0] = 0
            pkt[1] = OP_ERR.toByte()
            pkt[2] = 0
            pkt[3] = code.toByte()
            System.arraycopy(bytes, 0, pkt, 4, bytes.size)
            DatagramSocket().use { s -> s.send(DatagramPacket(pkt, pkt.size, addr, port)) }
        } catch (_: Exception) {
        }
    }
}
