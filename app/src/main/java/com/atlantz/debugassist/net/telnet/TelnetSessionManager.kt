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
        runCatching { client?.disconnect() }
        client = null
        _state.value = TelnetState.DISCONNECTED
    }
}
