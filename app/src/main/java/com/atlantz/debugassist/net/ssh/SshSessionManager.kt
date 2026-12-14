package com.atlantz.debugassist.net.ssh

import com.atlantz.debugassist.ui.components.TerminalLine
import com.atlantz.debugassist.util.AnsiStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import net.schmizz.sshj.SSHClient
import net.schmizz.sshj.connection.channel.direct.Session
import net.schmizz.sshj.transport.verification.PromiscuousVerifier
import net.schmizz.sshj.userauth.password.PasswordUtils
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.charset.CharsetDecoder
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.security.Security
import java.util.concurrent.atomic.AtomicBoolean
import org.bouncycastle.jce.provider.BouncyCastleProvider

enum class SshState { DISCONNECTED, CONNECTING, CONNECTED, ERROR }

/**
 * Interactive SSH session using sshj.
 * One instance per screen; holds the connection on a dedicated reader thread.
 */
class SshSessionManager {

    private val _state = MutableStateFlow(SshState.DISCONNECTED)
    val state: StateFlow<SshState> = _state

    private val _lines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val lines: StateFlow<List<TerminalLine>> = _lines

    private var client: SSHClient? = null
    private var session: Session? = null
    private var channel: Session.Shell? = null
    private var readerThread: Thread? = null
    private val running = AtomicBoolean(false)

    private val decoder: CharsetDecoder = StandardCharsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPLACE)
        .onUnmappableCharacter(CodingErrorAction.REPLACE)

    private val maxLines = 5000

    init {
        installBouncyCastle()
    }

    /**
     * Android ships a stripped-down "BC" provider that breaks sshj handshakes
     * (intermittent ECDSA/Ed25519 failures). Replace it with the full one.
     */
    private fun installBouncyCastle() {
        runCatching {
            Security.removeProvider(BouncyCastleProvider.PROVIDER_NAME)
            Security.insertProviderAt(BouncyCastleProvider(), 1)
        }
    }

    private fun appendLine(line: TerminalLine) {
        val updated = _lines.value + line
        _lines.value = if (updated.size > maxLines) updated.takeLast(maxLines) else updated
    }

    private fun system(msg: String) =
        appendLine(TerminalLine(msg, TerminalLine.Kind.SYSTEM))

    private fun error(msg: String) =
        appendLine(TerminalLine(msg, TerminalLine.Kind.ERROR))

    suspend fun connect(host: String, port: Int, user: String, password: String) =
        withContext(Dispatchers.IO) {
            if (running.get()) return@withContext
            _lines.value = emptyList()
            _state.value = SshState.CONNECTING
            system("连接 $host:$port ...")
            try {
                val config = net.schmizz.sshj.DefaultConfig().apply {
                    keepAliveProvider = net.schmizz.keepalive.KeepAliveProvider.KEEP_ALIVE
                }
                val c = SSHClient(config)
                c.addHostKeyVerifier(PromiscuousVerifier()) // debug tool: accept any host key
                c.connect(host, port)
                c.authPassword(user, password)

                val s = c.startSession()
                s.allocateDefaultPTY()

                client = c
                session = s
                val shell = s.startShell()
                channel = shell

                startReader(shell.inputStream)
                running.set(true)
                _state.value = SshState.CONNECTED
                system("已连接（主机指纹未校验）")
            } catch (e: Exception) {
                _state.value = SshState.ERROR
                error("连接失败: ${e.message ?: e.javaClass.simpleName}")
                cleanup()
            }
        }

    private fun startReader(stream: InputStream) {
        readerThread = Thread {
            val buf = ByteArray(4096)
            try {
                while (running.get()) {
                    val n = stream.read(buf)
                    if (n < 0) break
                    if (n == 0) continue
                    val decoded = decoder.decode(java.nio.ByteBuffer.wrap(buf, 0, n)).toString()
                    emitChunk(decoded)
                }
            } catch (_: IOException) {
            } finally {
                if (running.getAndSet(false)) {
                    _state.value = SshState.DISCONNECTED
                    system("连接已断开")
                    cleanup()
                }
            }
        }.apply { name = "ssh-reader"; isDaemon = true; start() }
    }

    /** Split incoming chunk into lines; strip ANSI unless requested. */
    private var pending = StringBuilder()
    var stripAnsi = true

    private fun emitChunk(chunk: String) {
        pending.append(chunk)
        val text = pending.toString()
        // Normalize CRLF / CR, then split on newlines; keep the tail without \n pending.
        val normalized = AnsiStripper.normalizeNewlines(text)
        val parts = normalized.split("\n")
        for (i in 0 until parts.size - 1) {
            val raw = parts[i]
            val shown = if (stripAnsi) AnsiStripper.strip(raw) else raw
            appendLine(TerminalLine(shown, TerminalLine.Kind.OUTPUT))
        }
        pending = StringBuilder(parts.last())
        // A chunk without trailing newline: flush conservatively only when it's large
        // (device prompt without newline, e.g. "> ").
        if (pending.isNotEmpty() && pending.length > 256) {
            val shown = if (stripAnsi) AnsiStripper.strip(pending.toString()) else pending.toString()
            appendLine(TerminalLine(shown, TerminalLine.Kind.OUTPUT))
            pending = StringBuilder()
        }
    }

    suspend fun send(command: String) = withContext(Dispatchers.IO) {
        val ch = channel ?: return@withContext
        try {
            appendLine(TerminalLine("> $command", TerminalLine.Kind.ECHO))
            ch.outputStream.write((command + "\n").toByteArray(StandardCharsets.UTF_8))
            ch.outputStream.flush()
        } catch (e: IOException) {
            error("发送失败: ${e.message}")
        }
    }

    suspend fun sendRaw(data: String) = withContext(Dispatchers.IO) {
        try {
            channel?.outputStream?.write(data.toByteArray(StandardCharsets.UTF_8))
            channel?.outputStream?.flush()
        } catch (_: IOException) {
        }
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        if (running.getAndSet(false)) {
            system("主动断开")
        }
        cleanup()
    }

    // ---------- tool-page helpers (independent of the interactive shell) ----------

    /** Run a one-shot command over a separate SSH exec channel; returns stdout+stderr. */
    suspend fun execCmd(command: String): String = withContext(Dispatchers.IO) {
        val c = client ?: throw IllegalStateException("SSH 未连接")
        val s = c.startSession()
        try {
            val cmd = s.exec(command)
            cmd.join()
            val out = java.io.ByteArrayOutputStream()
            cmd.inputStream.copyTo(out)
            cmd.errorStream.copyTo(out)
            out.toString("UTF-8")
        } finally {
            runCatching { s.close() }
        }
    }

    /** Upload a local file via SFTP to the given remote path. Returns remote path. */
    suspend fun sftpPut(localFile: java.io.File, remotePath: String): String =
        withContext(Dispatchers.IO) {
            val c = client ?: throw IllegalStateException("SSH 未连接")
            c.newSFTPClient().use { sftp ->
                sftp.put(localFile.path, remotePath)
            }
            remotePath
        }

    /** Download a remote file via SFTP to a local path. Returns local path. */
    suspend fun sftpGet(remotePath: String, localFile: java.io.File): String =
        withContext(Dispatchers.IO) {
            val c = client ?: throw IllegalStateException("SSH 未连接")
            c.newSFTPClient().use { sftp ->
                sftp.get(remotePath, localFile.path)
            }
            localFile.path
        }

    /**
     * Stream raw bytes into a remote command's stdin (e.g. `cat > /tmp/x.ipk`).
     * Works on dropbear-only devices that lack an SFTP subsystem.
     */
    suspend fun execWithStdin(command: String, data: ByteArray): String =
        withContext(Dispatchers.IO) {
            val c = client ?: throw IllegalStateException("SSH 未连接")
            val s = c.startSession()
            try {
                val cmd = s.exec(command)
                cmd.outputStream.use { it.write(data) } // close == EOF for remote reader
                cmd.join()
                val out = java.io.ByteArrayOutputStream()
                cmd.inputStream.copyTo(out)
                cmd.errorStream.copyTo(out)
                out.toString("UTF-8")
            } finally {
                runCatching { s.close() }
            }
        }

    /**
     * SCP 推送（sink 协议，需远端有 scp 程序——OpenWrt 的 dropbear 自带）。
     * 二进制安全，比 exec stdin 流式写入可靠。
     * 带看门狗超时：远端无应答/网络中断时中止，不再无限期挂起；
     * onProgress(sentBytes, totalBytes) 用于 UI 显示传输进度。
     */
    suspend fun scpPut(
        localFile: java.io.File,
        remotePath: String,
        timeoutMs: Long = 120_000,
        onProgress: ((Long, Long) -> Unit)? = null,
    ): Unit = withContext(Dispatchers.IO) {
        val c = client ?: throw IllegalStateException("SSH 未连接")
        val s = c.startSession()
        val timedOut = java.util.concurrent.atomic.AtomicBoolean(false)
        val watchdog = java.util.Timer(true)
        watchdog.schedule(object : java.util.TimerTask() {
            override fun run() {
                timedOut.set(true)
                runCatching { s.close() } // 强制中断阻塞中的读写
            }
        }, timeoutMs)
        try {
            val remoteDir = remotePath.substringBeforeLast('/')
            val fileName = remotePath.substringAfterLast('/')
            val cmd = s.exec("scp -qt '$remoteDir'")

            fun readAck() {
                val code = cmd.inputStream.read()
                if (code == 0) return
                if (code < 0) throw IllegalStateException("远端 scp 无应答（连接中断或设备无 scp 命令）")
                val msg = StringBuilder()
                while (true) {
                    val ch = cmd.inputStream.read()
                    if (ch < 0 || ch == '\n'.code) break
                    msg.append(ch.toChar())
                }
                throw IllegalStateException("scp 失败($code): $msg")
            }

            readAck() // scp -t 初始应答
            val header = "C0644 ${localFile.length()} $fileName\n"
            cmd.outputStream.write(header.toByteArray(Charsets.UTF_8))
            cmd.outputStream.flush()
            readAck()
            val buf = ByteArray(32768)
            var sent = 0L
            localFile.inputStream().use { input ->
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    cmd.outputStream.write(buf, 0, n)
                    cmd.outputStream.flush()
                    sent += n
                    onProgress?.invoke(sent, localFile.length())
                }
            }
            cmd.outputStream.write(0) // 数据结束标记
            cmd.outputStream.flush()
            // 必须关闭 stdin 发送 EOF：远端 scp 写完文件后会继续等下一条命令，
            // 不关 stdin 它永远不退出，join() 就卡死在「传输中100%」
            runCatching { cmd.outputStream.close() }
            readAck()
            cmd.join()
            if (timedOut.get()) throw IllegalStateException("SCP 传输超时（${timeoutMs / 1000}s），已中止")
        } catch (e: Exception) {
            if (timedOut.get()) throw IllegalStateException("SCP 传输超时（${timeoutMs / 1000}s），已中止")
            throw e
        } finally {
            watchdog.cancel()
            runCatching { s.close() }
        }
    }

    /** Fetch a remote file's content over exec `cat` (no SFTP needed). */
    suspend fun fetchFile(remotePath: String, localFile: java.io.File): String =
        withContext(Dispatchers.IO) {
            val c = client ?: throw IllegalStateException("SSH 未连接")
            val s = c.startSession()
            try {
                val cmd = s.exec("cat '$remotePath'")
                cmd.join()
                val bytes = java.io.ByteArrayOutputStream()
                cmd.inputStream.copyTo(bytes)
                localFile.writeBytes(bytes.toByteArray())
                localFile.path
            } finally {
                runCatching { s.close() }
            }
        }

    val isConnected: Boolean get() = running.get() && client != null

    private fun cleanup() {
        runCatching { channel?.close() }
        runCatching { session?.close() }
        runCatching { client?.disconnect() }
        runCatching { client?.close() }
        channel = null
        session = null
        client = null
        _state.value = SshState.DISCONNECTED
    }
}
