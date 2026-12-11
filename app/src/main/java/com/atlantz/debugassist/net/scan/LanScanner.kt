package com.atlantz.debugassist.net.scan

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

/** One discovered device: IP + which well-known debug ports responded. */
data class ScannedDevice(
    val ip: String,
    val openPorts: List<PortInfo>,
) {
    val label: String
        get() = openPorts.firstOrNull()?.label ?: ip

    /** Device-type guess from the open-port fingerprint. */
    val deviceType: String
        get() = when (gwType) {
            GwType.ZIGBEE -> "zigbee中枢网关"
            GwType.PLC -> "plc中枢网关"
            GwType.GENERIC -> when {
                22 in openPorts.map { it.port } -> "SSH 设备"
                23 in openPorts.map { it.port } -> "Telnet 设备"
                1883 in openPorts.map { it.port } -> "MQTT 服务"
                else -> "网络设备"
            }
        }

    val gwType: GwType
        get() = gwTypeOfPorts(openPorts.map { it.port }.toSet())
}

data class PortInfo(
    val port: Int,
    val label: String,
)

enum class ScanState { IDLE, SCANNING, DONE, CANCELLED }

/**
 * LAN device discovery by parallel TCP connect scan over the phone's /24 subnet.
 * Well-known debug ports probed: SSH 22, Telnet 23, HTTP 80/8080, MQTT 1883, TFTP(udp 不适用)。
 */
class LanScanner {

    companion object {
        val DEFAULT_PORTS = listOf(
            PortInfo(22, "SSH"),
            PortInfo(23, "Telnet"),
            PortInfo(80, "HTTP"),
            PortInfo(8080, "HTTP"),
            PortInfo(1883, "MQTT"),
        )
        const val TIMEOUT_MS = 300
        const val PARALLELISM = 128
    }

    private val _state = MutableStateFlow(ScanState.IDLE)
    val state: StateFlow<ScanState> = _state

    private val _devices = MutableStateFlow<List<ScannedDevice>>(emptyList())
    val devices: StateFlow<List<ScannedDevice>> = _devices

    private val _progress = MutableStateFlow(0f) // 0..1
    val progress: StateFlow<Float> = _progress

    @Volatile private var cancelled = false

    /** Derive the /24 CIDR host list from a local IP, e.g. 192.168.110.68 -> 192.168.110.1..254. */
    fun subnetHosts(localIp: String): List<String> {
        val parts = localIp.split(".")
        if (parts.size != 4) return emptyList()
        val prefix = parts.take(3).joinToString(".")
        return (1..254).map { "$prefix.$it" }.filterNot { it == localIp }
    }

    suspend fun scan(localIp: String, ports: List<PortInfo> = DEFAULT_PORTS) {
        if (_state.value == ScanState.SCANNING) return
        _devices.value = emptyList()
        _progress.value = 0f
        cancelled = false
        _state.value = ScanState.SCANNING

        val hosts = subnetHosts(localIp)
        withContext(Dispatchers.IO) {
            coroutineScope {
                val semaphore = Semaphore(PARALLELISM)
                val total = hosts.size
                var completed = 0
                val jobs = hosts.map { host ->
                    async {
                        if (cancelled) return@async
                        semaphore.withPermit {
                            val open = ports.filter { p -> portOpen(host, p.port) }
                            if (open.isNotEmpty()) {
                                val current = _devices.value
                                _devices.value = (current + ScannedDevice(host, open))
                                    .sortedBy { it.ip.split(".").let { p -> (p[0].toInt() shl 24) or (p[1].toInt() shl 16) or (p[2].toInt() shl 8) or p[3].toInt() } }
                            }
                        }
                        synchronized(this@LanScanner) {
                            completed++
                            _progress.value = completed.toFloat() / total
                        }
                    }
                }
                jobs.forEach { it.await() }
            }
        }
        _state.value = if (cancelled) ScanState.CANCELLED else ScanState.DONE
    }

    private fun portOpen(host: String, port: Int): Boolean {
        if (cancelled) return false
        return try {
            Socket().use { s ->
                s.connect(InetSocketAddress(host, port), TIMEOUT_MS)
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun cancel() {
        cancelled = true
        _state.value = ScanState.CANCELLED
    }
}
