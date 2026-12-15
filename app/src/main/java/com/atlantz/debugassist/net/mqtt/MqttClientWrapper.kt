package com.atlantz.debugassist.net.mqtt

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttAsyncClient
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MqttMessageEvent(
    val topic: String,
    val payload: String,
    val qos: Int,
    val retained: Boolean,
    val direction: Direction,
    val timestamp: Long = System.currentTimeMillis(),
) {
    enum class Direction { RECEIVED, PUBLISHED }

    val time: String
        get() = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(timestamp))
}

enum class MqttClientState { DISCONNECTED, CONNECTING, CONNECTED, ERROR }

/**
 * MQTT client built on Paho's MqttAsyncClient with in-memory persistence.
 * Paho callbacks fire on its own threads; state/flows are consumed from UI.
 */
class MqttClientWrapper {

    private val _state = MutableStateFlow(MqttClientState.DISCONNECTED)
    val state: StateFlow<MqttClientState> = _state

    private val _messages = MutableStateFlow<List<MqttMessageEvent>>(emptyList())
    val messages: StateFlow<List<MqttMessageEvent>> = _messages

    private val _subscriptions = MutableStateFlow<Map<String, Int>>(emptyMap())
    val subscriptions: StateFlow<Map<String, Int>> = _subscriptions

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs

    private var client: MqttAsyncClient? = null
    private val maxMessages = 500

    private fun log(msg: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val updated = _logs.value + "[$ts] $msg"
        _logs.value = if (updated.size > 500) updated.takeLast(500) else updated
    }

    private fun addMessage(event: MqttMessageEvent) {
        // 落库（本地持久化，供历史查询）
        MqttLogStore.insertAsync(event)
        // 内存列表节流刷入：订阅 # 的消息风暴下不再每条都触发 UI 重组
        synchronized(pendingMessages) { pendingMessages.add(event) }
        val now = System.currentTimeMillis()
        if (now - lastFlushMs >= 1000) flushPending()
    }

    private val pendingMessages = mutableListOf<MqttMessageEvent>()
    private var lastFlushMs = 0L

    private fun flushPending() {
        val add = synchronized(pendingMessages) {
            if (pendingMessages.isEmpty()) return
            val list = pendingMessages.toList()
            pendingMessages.clear()
            lastFlushMs = System.currentTimeMillis()
            list
        }
        val updated = _messages.value + add
        _messages.value = if (updated.size > maxMessages) updated.takeLast(maxMessages) else updated
    }

    suspend fun connect(
        host: String,
        port: Int,
        user: String?,
        password: String?,
        cleanSession: Boolean = true,
    ) {
        if (_state.value == MqttClientState.CONNECTING || _state.value == MqttClientState.CONNECTED) return
        _state.value = MqttClientState.CONNECTING
        log("连接 $host:$port ...")
        try {
            val uri = "tcp://$host:$port"
            val c = MqttAsyncClient(uri, "debugassist-" + System.currentTimeMillis(), MemoryPersistence())
            client = c

            c.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                    if (reconnect) log("已重连 $serverURI") else log("已连接")
                    // resubscribe after (re)connect
                    val subs = _subscriptions.value
                    if (subs.isNotEmpty()) {
                        subs.forEach { (topic, qos) ->
                            runCatching { c.subscribe(topic, qos) }
                        }
                        log("恢复订阅 ${subs.size} 个 topic")
                    }
                }

                override fun connectionLost(cause: Throwable?) {
                    _state.value = MqttClientState.DISCONNECTED
                    log("连接断开: ${cause?.message ?: "unknown"}")
                }

                override fun messageArrived(topic: String, message: MqttMessage) {
                    addMessage(
                        MqttMessageEvent(
                            topic = topic,
                            payload = String(message.payload),
                            qos = message.qos,
                            retained = message.isRetained,
                            direction = MqttMessageEvent.Direction.RECEIVED,
                        )
                    )
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })

            val opts = MqttConnectOptions().apply {
                isCleanSession = cleanSession
                isAutomaticReconnect = true
                connectionTimeout = 10
                keepAliveInterval = 30
                if (!user.isNullOrEmpty()) {
                    userName = user
                    password?.let { this.password = it.toCharArray() }
                }
            }

            _state.value = MqttClientState.CONNECTING
            c.connect(opts, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    _state.value = MqttClientState.CONNECTED
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    _state.value = MqttClientState.ERROR
                    log("连接失败: ${exception?.message ?: "unknown"}")
                }
            })
        } catch (e: Exception) {
            _state.value = MqttClientState.ERROR
            log("连接失败: ${e.message ?: e.javaClass.simpleName}")
        }
    }

    fun subscribe(topic: String, qos: Int = 1) {
        val c = client ?: run { log("未连接，无法订阅"); return }
        c.subscribe(topic, qos, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                _subscriptions.value = _subscriptions.value + (topic to qos)
                log("已订阅 $topic (QoS $qos)")
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                log("订阅失败 $topic: ${exception?.message ?: "unknown"}")
            }
        })
    }

    fun unsubscribe(topic: String) {
        val c = client ?: return
        runCatching { c.unsubscribe(topic) }
        _subscriptions.value = _subscriptions.value - topic
        log("已取消订阅 $topic")
    }

    fun publish(topic: String, payload: String, qos: Int = 1, retained: Boolean = false) {
        val c = client ?: run { log("未连接，无法发布"); return }
        val msg = MqttMessage(payload.toByteArray()).apply {
            this.qos = qos
            isRetained = retained
        }
        c.publish(topic, msg, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                addMessage(
                    MqttMessageEvent(topic, payload, qos, retained, MqttMessageEvent.Direction.PUBLISHED)
                )
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                log("发布失败 $topic: ${exception?.message ?: "unknown"}")
            }
        })
    }

    /** Publish without recording to the message list (control commands). */
    fun publishRaw(topic: String, payload: String, qos: Int = 0) {
        val c = client ?: return
        val msg = MqttMessage(payload.toByteArray()).apply { this.qos = qos }
        c.publish(topic, msg)
    }

    /** Connect if not already; suspend until connected (or timeout). */
    suspend fun ensureConnected(host: String, port: Int): Boolean =
        ensureConnected(host, port, null, null)

    /** Connect with credentials if not already; suspend until connected (or timeout). */
    suspend fun ensureConnected(host: String, port: Int, user: String?, password: String?): Boolean {
        if (_state.value == MqttClientState.CONNECTED) return true
        connect(host, port, user, password)
        val deadline = System.currentTimeMillis() + 12_000
        while (System.currentTimeMillis() < deadline) {
            when (_state.value) {
                MqttClientState.CONNECTED -> return true
                MqttClientState.ERROR -> return false
                else -> {}
            }
            kotlinx.coroutines.delay(300)
        }
        return _state.value == MqttClientState.CONNECTED
    }

    fun disconnect() {
        val c = client ?: return
        runCatching { c.disconnect() }
        runCatching { c.close() }
        client = null
        _subscriptions.value = emptyMap()
        _state.value = MqttClientState.DISCONNECTED
        log("已断开")
    }
}
