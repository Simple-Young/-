package com.atlantz.debugassist.net.telnet

import com.atlantz.debugassist.ui.components.TerminalLine
import com.atlantz.debugassist.util.AnsiStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.apache.commons.net.telnet.EchoOptionHandler
import org.apache.commons.net.telnet.SimpleOptionHandler
import org.apache.commons.net.telnet.TelnetClient
import org.apache.commons.net.telnet.TelnetNotificationHandler
import org.apache.commons.net.telnet.TerminalTypeOptionHandler
import java.io.IOException
import java.io.InputStream
import java.nio.charset.CharsetDecoder
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicBoolean

enum class TelnetState { DISCONNECTED, CONNECTING, CONNECTED, ERROR }

/**
 * Interactive Telnet session built on commons-net TelnetClient.
 * Registers option handlers so negotiation bytes never leak into the data stream.
 */
class TelnetSessionManager {

    private val _state = MutableStateFlow(TelnetState.DISCONNECTED)

    /** TCP 已连且登录流程（用户名/密码）已完成的标志。 */
    private val _loggedIn = MutableStateFlow(false)
    val loggedIn: StateFlow<Boolean> = _loggedIn

    /** 由外部（ViewModel autoLogin）在登录序列完成后调用。 */
    fun markLoggedIn() {
        _loggedIn.value = true
    }
    val state: StateFlow<TelnetState> = _state

    private val _lines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val lines: StateFlow<List<TerminalLine>> = _lines

    private var client: TelnetClient? = null
    private var readerThread: Thread? = null
    private val running = AtomicBoolean(false)

    private val decoder: CharsetDecoder = StandardCharsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPLACE)
        .onUnmappableCharacter(CodingErrorAction.REPLACE)

    private val maxLines = 5000
    private var pending = StringBuilder()
    var stripAnsi = true

    private fun appendLine(line: TerminalLine) {
        val updated = _lines.value + line
        _lines.value = if (updated.size > maxLines) updated.takeLast(maxLines) else updated
    }

    private fun system(msg: String) =
        appendLine(TerminalLine(msg, TerminalLine.Kind.SYSTEM))

    private fun error(msg: String) =
        appendLine(TerminalLine(msg, TerminalLine.Kind.ERROR))

    suspend fun connect(host: String, port: Int) = withContext(Dispatchers.IO) {
        if (running.get()) return@withContext
        _lines.value = emptyList()
        _loggedIn.value = false
        _state.value = TelnetState.CONNECTING
        system("连接 $host:$port ...")
        try {
            val c = TelnetClient()
            c.addOptionHandler(TerminalTypeOptionHandler("vt100", false, false, false, false))
            c.addOptionHandler(EchoOptionHandler(true, false, true, false))
            c.addOptionHandler(SimpleOptionHandler(3, false, false, false, false)) // suppress-ga
            c.registerNotifHandler { negotiationCode, optionCode ->
                if (negotiationCode == TelnetNotificationHandler.RECEIVED_WILL &&
                    (optionCode == 23 || optionCode == 1)
                ) {
                    // accept remote echo / terminal-type offers silently
                }
            }
            c.connect(host, port)
            client = c

            startReader(c.inputStream)
            running.set(true)
            _state.value = TelnetState.CONNECTED
            system("已连接")
        } catch (e: Exception) {
            _state.value = TelnetState.ERROR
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
                    emitChunk(decoder.decode(java.nio.ByteBuffer.wrap(buf, 0, n)).toString())
                }
            } catch (_: IOException) {
            } finally {
                if (running.getAndSet(false)) {
                    _state.value = TelnetState.DISCONNECTED
                    system("连接已断开")
                    cleanup()
                }
            }
        }.apply { name = "telnet-reader"; isDaemon = true; start() }
    }

    private fun emitChunk(chunk: String) {
        pending.append(chunk)
        val normalized = AnsiStripper.normalizeNewlines(pending.toString())
        val parts = normalized.split("\n")
        for (i in 0 until parts.size - 1) {
            val raw = parts[i]
            val shown = if (stripAnsi) AnsiStripper.strip(raw) else raw
            appendLine(TerminalLine(shown, TerminalLine.Kind.OUTPUT))
        }
        pending = StringBuilder(parts.last())
        if (pending.isNotEmpty() && pending.length > 256) {
            val shown = if (stripAnsi) AnsiStripper.strip(pending.toString()) else pending.toString()
            appendLine(TerminalLine(shown, TerminalLine.Kind.OUTPUT))
            pending = StringBuilder()
        }
    }

    suspend fun send(command: String) = withContext(Dispatchers.IO) {
        val out = client?.outputStream ?: return@withContext
        try {
            appendLine(TerminalLine("> $command", TerminalLine.Kind.ECHO))
            out.write((command + "\n").toByteArray(StandardCharsets.UTF_8))
            out.flush()
        } catch (e: IOException) {
            error("发送失败: ${e.message}")
        }
    }

    /** Send raw bytes (e.g. Ctrl-C = 0x03) without echo. */
    suspend fun sendRaw(data: String) = withContext(Dispatchers.IO) {
        try {
            client?.outputStream?.write(data.toByteArray(StandardCharsets.UTF_8))
            client?.outputStream?.flush()
        } catch (_: IOException) {
        }
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        if (running.getAndSet(false)) {
            system("主动断开")
        }
        cleanup()
    }

    private fun cleanup() {
        _loggedIn.value = false
        runCatching { client?.disconnect() }
        client = null
        _state.value = TelnetState.DISCONNECTED
    }

    companion object {        /**
         * One-shot telnet session for devices without SSH: login, run a single
         * command, collect its output, disconnect. Used for PLC gateways to
         * list/download files (binary content should be base64-encoded remotely).
         */
        suspend fun oneShotExec(
            host: String,
            port: Int,
            user: String,
            pass: String,
            command: String,
            outputWaitMs: Long = 8000,
        ): String? = withContext(Dispatchers.IO) {
            runCatching {
                val c = TelnetClient()
                c.connectTimeout = 5000
                c.connect(host, port)
                try {
                    val ins = c.inputStream
                    val out = c.outputStream

                    fun drain(ms: Long): String {
                        val buf = StringBuilder()
                        val deadline = System.currentTimeMillis() + ms
                        while (System.currentTimeMillis() < deadline) {
                            if (ins.available() > 0) {
                                val b = ins.read()
                                if (b < 0) break
                                buf.append(b.toChar())
                            } else {
                                Thread.sleep(30)
                            }
                        }
                        return AnsiStripper.strip(buf.toString())
                    }

                    /** 响应式等待：读到任一标记才继续（盲发固定延时会在慢设备上错位卡死认证）。 */
                    fun waitUntil(vararg markers: String, ms: Long): String {
                        val buf = StringBuilder()
                        val deadline = System.currentTimeMillis() + ms
                        while (System.currentTimeMillis() < deadline) {
                            if (ins.available() > 0) {
                                val b = ins.read()
                                if (b < 0) break
                                buf.append(b.toChar())
                                val s = AnsiStripper.strip(buf.toString())
                                if (markers.any { s.contains(it) }) return s
                            } else {
                                Thread.sleep(30)
                            }
                        }
                        return AnsiStripper.strip(buf.toString())
                    }

                    // 盲发节奏（sleep 驱动）——真机验证可靠；高频 recv 轮询
                    // 会使 PLC 的 telnetd/shell 会话进入异常状态
                    drain(1500) // banner / login prompt
                    out.write((user + "\n").toByteArray()); out.flush()
                    drain(1500)
                    out.write((pass + "\n").toByteArray()); out.flush()
                    drain(2000) // shell prompt
                    out.write((command + "\n").toByteArray()); out.flush()
                    drain(outputWaitMs)
                    // 正常登出，避免设备端会话进程残留堆积
                    out.write("exit\n".toByteArray()); out.flush()
                    drain(500)
                } finally {
                    runCatching { c.disconnect() }
                }
            }.getOrNull()
        }

        /**
         * 单会话批量执行：登录一次，依次发送多条命令，收集全部输出后登出。
         * 命令应自带标记（echo __X__ ... echo __X_END__）供调用方切分。
         */
        suspend fun oneShotBatch(
            host: String,
            port: Int,
            user: String,
            pass: String,
            commands: List<String>,
            collectMs: Long = 12000,
        ): String? = withContext(Dispatchers.IO) {
            runCatching {
                val c = TelnetClient()
                c.setConnectTimeout(5000)
                c.connect(host, port)
                try {
                    val ins = c.inputStream
                    val out = c.outputStream

                    fun drain(ms: Long): String {
                        val buf = StringBuilder()
                        val deadline = System.currentTimeMillis() + ms
                        while (System.currentTimeMillis() < deadline) {
                            if (ins.available() > 0) {
                                val b = ins.read()
                                if (b < 0) break
                                buf.append(b.toChar())
                            } else {
                                Thread.sleep(30)
                            }
                        }
                        return AnsiStripper.strip(buf.toString())
                    }

                    // 盲发节奏登录（真机验证可靠的时序）
                    drain(1500) // banner / login prompt
                    out.write((user + "\n").toByteArray()); out.flush()
                    drain(1500)
                    out.write((pass + "\n").toByteArray()); out.flush()
                    drain(2000) // shell prompt
                    commands.forEach { cmd ->
                        out.write((cmd + "\n").toByteArray()); out.flush()
                        Thread.sleep(150) // 命令间稍作间隔
                    }
                    drain(collectMs)
                    out.write("exit\n".toByteArray()); out.flush()
                    drain(500)
                } finally {
                    runCatching { c.disconnect() }
                }
            }.getOrNull()
        }
    }
}

/**
 * 独立的 telnet 流式会话：登录后执行持续输出命令（如 tail -f），
 * 按行回调输出。与交互式终端通道互不影响，用于 PLC 网关实时日志。
 */
class TelnetStream(
    private val host: String,
    private val port: Int,
    private val user: String,
    private val pass: String,
    private val command: String,
    private val onLine: (String) -> Unit,
) {
    private var client: TelnetClient? = null

    @Volatile private var running = false
    private var thread: Thread? = null

    fun start(): Boolean {
        if (running) return true
        running = true
        thread = Thread {
            runCatching {
                android.util.Log.i("PLC_LOG", "stream connecting $host:$port")
                val c = TelnetClient()
                c.setConnectTimeout(5000)
                c.connect(host, port)
                client = c
                android.util.Log.i("PLC_LOG", "connected, logging in")
                val ins = c.inputStream
                val out = c.outputStream

                fun drain(ms: Long): String {
                    val buf = StringBuilder()
                    val deadline = System.currentTimeMillis() + ms
                    while (System.currentTimeMillis() < deadline) {
                        if (ins.available() > 0) {
                            val b = ins.read()
                            if (b < 0) break
                            buf.append(b.toChar())
                        } else Thread.sleep(30)
                    }
                    return AnsiStripper.strip(buf.toString())
                }

                /** 响应式等待：读到标记才继续（避免慢设备登录错位）。 */
                fun waitUntil(vararg markers: String, ms: Long): String {
                    val buf = StringBuilder()
                    val deadline = System.currentTimeMillis() + ms
                    while (System.currentTimeMillis() < deadline) {
                        if (ins.available() > 0) {
                            val b = ins.read()
                            if (b < 0) break
                            buf.append(b.toChar())
                            val s = AnsiStripper.strip(buf.toString())
                            if (markers.any { s.contains(it) }) return s
                        } else Thread.sleep(30)
                    }
                    return AnsiStripper.strip(buf.toString())
                }

                // 盲发节奏（同 oneShotExec，真机验证可靠）
                drain(1500) // banner / login
                out.write((user + "\n").toByteArray()); out.flush()
                drain(1500)
                out.write((pass + "\n").toByteArray()); out.flush()
                drain(2000) // shell prompt
                out.write((command + "\n").toByteArray()); out.flush()
                android.util.Log.i("PLC_LOG", "command sent: $command")

                val lineBuf = StringBuilder()
                var lineCount = 0
                while (running) {
                    if (ins.available() > 0) {
                        val b = ins.read()
                        if (b < 0) break
                        lineBuf.append(b.toChar())
                        if (b == '\n'.code) {
                            val line = AnsiStripper.strip(
                                lineBuf.toString().replace("\r", "")
                            )
                            lineCount++
                            if (lineCount <= 3) android.util.Log.i("PLC_LOG", "line: $line")
                            if (line.isNotBlank()) onLine(line)
                            lineBuf.clear()
                        }
                    } else Thread.sleep(30)
                }
                android.util.Log.i("PLC_LOG", "stream ended, lines=$lineCount")
            }
            running = false
            android.util.Log.e("PLC_LOG", "stream thread exited")
        }.apply { name = "telnet-stream"; isDaemon = true; start() }
        android.util.Log.i("PLC_LOG", "stream thread started")
        return true
    }

    fun stop() {
        running = false
        // 先尝试正常登出（exit），再断开连接，避免设备端会话残留
        runCatching {
            client?.outputStream?.write("exit\n".toByteArray())
            client?.outputStream?.flush()
            Thread.sleep(300)
        }
        runCatching { client?.disconnect() }
        client = null
    }
}
