package com.atlantz.debugassist.net.broker

import io.moquette.BrokerConstants
import io.moquette.broker.Server
import io.moquette.broker.config.IConfig
import io.moquette.broker.config.MemoryConfig
import io.moquette.interception.AbstractInterceptHandler
import io.moquette.interception.messages.InterceptAcknowledgedMessage
import io.moquette.interception.messages.InterceptConnectMessage
import io.moquette.interception.messages.InterceptDisconnectMessage
import io.moquette.interception.messages.InterceptPublishMessage
import io.moquette.interception.messages.InterceptSubscribeMessage
import io.moquette.interception.messages.InterceptUnsubscribeMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.net.InetSocketAddress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties

import java.util.concurrent.ConcurrentHashMap

data class BrokerClientInfo(
    val clientId: String,
    val address: String,
    val connectedAt: Long,
)

enum class BrokerState { STOPPED, STARTING, RUNNING, ERROR }

/**
 * Embedded Moquette MQTT broker, memory-backed (no disk persistence).
 * A BrokerInterceptor feeds connected-client list and message log to the UI.
 */
class BrokerManager {

    private val _state = MutableStateFlow(BrokerState.STOPPED)
    val state: StateFlow<BrokerState> = _state

    private val _clients = MutableStateFlow<List<BrokerClientInfo>>(emptyList())
    val clients: StateFlow<List<BrokerClientInfo>> = _clients

    private val _messages = MutableStateFlow<List<String>>(emptyList())
    val messages: StateFlow<List<String>> = _messages

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs

    private var server: Server? = null
    private val connectedClients = ConcurrentHashMap<String, BrokerClientInfo>()

    private val maxEntries = 500

    private fun log(msg: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val updated = _logs.value + "[$ts] $msg"
        _logs.value = if (updated.size > maxEntries) updated.takeLast(maxEntries) else updated
    }

    private fun msgLog(msg: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val updated = _messages.value + "[$ts] $msg"
        _messages.value = if (updated.size > maxEntries) updated.takeLast(maxEntries) else updated
    }

    private fun syncClients() {
        _clients.value = connectedClients.values.sortedBy { it.connectedAt }
    }

    fun start(port: Int): Boolean {
        if (_state.value == BrokerState.RUNNING || _state.value == BrokerState.STARTING) return true
        _state.value = BrokerState.STARTING
        log("启动 MQTT broker :$port ...")
        return try {
            val props = Properties().apply {
                // Moquette 0.15 raw property keys (IConfig constants were removed in
                // 0.15). Leaving "moquette.path" unset makes 0.15 run fully in-memory —
                // required on Android where the default data dir is not writable.
                put("port", port.toString())
                put("host", "0.0.0.0")
                put("allow_anonymous", true.toString())
                put(BrokerConstants.WEB_SOCKET_PORT_PROPERTY_NAME, BrokerConstants.DISABLED_PORT_BIND)
            }

            val s = Server()
            val interceptor = object : AbstractInterceptHandler() {
                override fun getID(): String = "DebugAssistInterceptor"

                override fun onConnect(msg: InterceptConnectMessage) {
                    connectedClients[msg.clientID] = BrokerClientInfo(
                        clientId = msg.clientID,
                        address = msg.username ?: "unknown",
                        connectedAt = System.currentTimeMillis(),
                    )
                    // InterceptConnectMessage lacks remote address in some builds; show client id only.
                    log("客户端接入: ${msg.clientID}")
                    syncClients()
                }

                override fun onDisconnect(msg: InterceptDisconnectMessage) {
                    connectedClients.remove(msg.clientID)
                    log("客户端断开: ${msg.clientID}")
                    syncClients()
                }

                override fun onSubscribe(msg: InterceptSubscribeMessage) {
                    log("订阅: ${msg.clientID} -> ${msg.topicFilter} (QoS ${msg.requestedQos})")
                }

                override fun onUnsubscribe(msg: InterceptUnsubscribeMessage) {
                    log("取消订阅: ${msg.clientID} -> ${msg.topicFilter}")
                }

                override fun onPublish(msg: InterceptPublishMessage) {
                    // Do NOT release the payload here: Moquette still needs the
                    // buffer to route the message to subscribers; releasing early
                    // silently breaks delivery.
                    val payload = msg.payload.toString(io.netty.util.CharsetUtil.UTF_8)
                    msgLog("${msg.topicName} <- ${msg.clientID}: $payload")
                }

                override fun onMessageAcknowledged(msg: InterceptAcknowledgedMessage) {}
            }

            s.startServer(MemoryConfig(props), listOf(interceptor))
            server = s
            _state.value = BrokerState.RUNNING
            log("MQTT broker 已运行 :$port（允许匿名）")
            true
        } catch (e: Exception) {
            _state.value = BrokerState.ERROR
            log("启动失败: ${e.message ?: e.javaClass.simpleName}（端口被占用？）")
            false
        }
    }

    fun stop() {
        val s = server ?: return
        runCatching { s.stopServer() }
        server = null
        connectedClients.clear()
        _clients.value = emptyList()
        _state.value = BrokerState.STOPPED
        log("MQTT broker 已停止")
    }
}
