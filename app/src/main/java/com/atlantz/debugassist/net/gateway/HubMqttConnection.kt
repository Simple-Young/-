package com.atlantz.debugassist.net.gateway

import com.atlantz.debugassist.net.mqtt.MqttClientWrapper

/**
 * App 与 zigbee 中枢网关 broker（:1883）的全局常驻 MQTT 连接。
 * 命令直连下发、OTA 升级共用这一条连接；扫描发现 zigbee 中枢网关后自动连接，
 * 之后所有下发复用，不再每次发送时重连。
 */
object HubMqttConnection {
    val wrapper = MqttClientWrapper()

    @Volatile var hubIp: String? = null

    /** 确保已连上 hub broker（连上后自动订阅 #）；连上返回 wrapper，失败返回 null。 */
    suspend fun ensure(ip: String): MqttClientWrapper? {
        hubIp = ip
        return if (wrapper.ensureConnected(ip, 1883)) {
            if (wrapper.subscriptions.value.isEmpty()) wrapper.subscribe("#", 1)
            wrapper
        } else null
    }
}
