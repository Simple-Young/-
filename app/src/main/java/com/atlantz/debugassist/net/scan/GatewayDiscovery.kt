package com.atlantz.debugassist.net.scan

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean

/** Gateway families, from the open-port fingerprint. */
enum class GwType { ZIGBEE, PLC, GENERIC }

fun gwTypeOfPorts(ports: Set<Int>): GwType = when {
    // 8080 网页端口可能关闭，仅凭 SSH + MQTT 即可识别 zigbee 中枢网关
    22 in ports && 1883 in ports -> GwType.ZIGBEE
    23 in ports && 1883 in ports -> GwType.PLC
    22 in ports -> GwType.GENERIC
    23 in ports -> GwType.GENERIC
    else -> GwType.GENERIC
}

/** Gateway info learned from its UDP 18899 heartbeat broadcast (rexense protocol). */
data class GatewayInfo(
    val ip: String,
    val model: String,
    val deviceId: String,
    val mac: String,
    val httpPort: Int,
    val mqttPort: Int,
    val otaVersion: String,
)

/**
 * Listens on UDP 18899 for gateway heartbeat broadcasts.
 *
 * Wire format (JSON, one packet per line, ~every 2s):
 * {"version":"2.0","messageType":"heartbeat","vendor":"rexense","data":[
 *   {"model":"zhiju.gateway.rg002","deviceId":"...","code":"broadcast",
 *    "value":{"ip_address":"x.x.x.x","mac_address":"...","http_port":8080,
 *             "mqtt_port":1883,"ota_version":"2.5.11"}}]}
 */
class GatewayDiscovery {

    companion object {
        const val DISCOVERY_PORT = 18899
    }

    private val _gateways = MutableStateFlow<Map<String, GatewayInfo>>(emptyMap())
    val gateways: StateFlow<Map<String, GatewayInfo>> = _gateways

    private val _rawPackets = MutableStateFlow<List<String>>(emptyList())
    val rawPackets: StateFlow<List<String>> = _rawPackets

    private var thread: Thread? = null
    private val running = AtomicBoolean(false)
    private var socket: DatagramSocket? = null

    fun start() {
        if (running.getAndSet(true)) return
        thread = Thread {
            try {
                DatagramSocket(DISCOVERY_PORT, InetAddress.getByName("0.0.0.0")).use { s ->
                    socket = s
                    s.broadcast = true
                    val buf = ByteArray(4096)
                    while (running.get()) {
                        s.soTimeout = 1000
                        val pkt = DatagramPacket(buf, buf.size)
                        try {
                            s.receive(pkt)
                        } catch (_: java.net.SocketTimeoutException) {
                            continue
                        } catch (_: Exception) {
                            break // closed
                        }
                        val text = String(pkt.data, 0, pkt.length, Charsets.UTF_8)
                        handlePacket(text, pkt.address.hostAddress ?: "")
                    }
                }
            } catch (_: Exception) {
                // port busy or closed
            } finally {
                running.set(false)
            }
        }.apply { name = "udp-discovery"; isDaemon = true; start() }
    }

    /** Parse one heartbeat packet; returns GatewayInfo if it matches the protocol. */
    internal fun handlePacket(text: String, srcIp: String) {
        appendRaw(text)
        runCatching {
            val root = JSONObject(text)
            if (root.optString("messageType") != "heartbeat") return
            val data = root.optJSONArray("data") ?: return
            for (i in 0 until data.length()) {
                val item = data.optJSONObject(i) ?: continue
                if (item.optString("code") != "broadcast") continue
                val value = item.optJSONObject("value") ?: continue
                val ip = value.optString("ip_address", srcIp)
                val info = GatewayInfo(
                    ip = ip,
                    model = item.optString("model"),
                    deviceId = item.optString("deviceId"),
                    mac = value.optString("mac_address"),
                    httpPort = value.optInt("http_port", 8080),
                    mqttPort = value.optInt("mqtt_port", 1883),
                    otaVersion = value.optString("ota_version"),
                )
                val updated = _gateways.value + (info.ip to info)
                _gateways.value = updated
            }
        }
    }

    private fun appendRaw(text: String) {
        val ts = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US)
            .format(java.util.Date())
        val updated = _rawPackets.value + "[$ts] ${text.take(400)}"
        _rawPackets.value = if (updated.size > 200) updated.takeLast(200) else updated
    }

    /** Blocking wait for a specific gateway (up to timeoutMs); used by the detail page. */
    suspend fun waitFor(ip: String, timeoutMs: Long = 5000): GatewayInfo? =
        withContext(Dispatchers.IO) {
            val deadline = System.currentTimeMillis() + timeoutMs
            while (System.currentTimeMillis() < deadline) {
                _gateways.value[ip]?.let { return@withContext it }
                Thread.sleep(200)
            }
            _gateways.value[ip]
        }

    fun stop() {
        running.set(false)
        runCatching { socket?.close() }
        socket = null
        thread = null
    }
}
