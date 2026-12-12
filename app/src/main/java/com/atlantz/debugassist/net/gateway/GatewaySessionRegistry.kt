package com.atlantz.debugassist.net.gateway

import com.atlantz.debugassist.net.scan.GwType
import com.atlantz.debugassist.net.ssh.SshSessionManager
import com.atlantz.debugassist.net.telnet.TelnetSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 全局网关会话注册表：按 IP 保存 ssh/telnet 会话管理器，
 * 网关详情页切换/销毁后连接依然保持（侧边栏可见状态并可跳回）。
 */
object GatewaySessionRegistry {

    class Entry(
        val ip: String,
        val type: GwType,
        val ssh: SshSessionManager,
        val telnet: TelnetSessionManager,
        val createdAt: Long,
        /** 劫持到 App broker（由网关详情页注册；页面销毁后闭包仍可用）。 */
        var applyHijack: (suspend () -> String)? = null,
        var restoreHijack: (suspend () -> String)? = null,
        /** 路由器劫持模式下：不改网关配置，仅重启网关服务使其重新解析/重连。 */
        var restartService: (suspend () -> String)? = null,
    )

    private val _sessions = MutableStateFlow<List<Entry>>(emptyList())
    val sessions: StateFlow<List<Entry>> = _sessions

    /** 各网关已知 clientId（deviceId），侧边栏展示用。 */
    private val _clientIds = MutableStateFlow<Map<String, String>>(emptyMap())
    val clientIds: StateFlow<Map<String, String>> = _clientIds

    fun setClientId(ip: String, id: String?) {
        if (!id.isNullOrBlank()) _clientIds.value = _clientIds.value + (ip to id)
    }

    /** 各网关已知型号（zhiju.gateway.pp2 等），拼 MQTT topic 用。 */
    private val _models = MutableStateFlow<Map<String, String>>(emptyMap())
    val models: StateFlow<Map<String, String>> = _models

    fun setModel(ip: String, model: String?) {
        if (!model.isNullOrBlank()) _models.value = _models.value + (ip to model)
    }

    /** 各网关已知固件版本（OTA 升级默认版本号用）。 */
    private val _versions = MutableStateFlow<Map<String, String>>(emptyMap())
    val versions: StateFlow<Map<String, String>> = _versions

    fun setVersion(ip: String, version: String?) {
        if (!version.isNullOrBlank()) _versions.value = _versions.value + (ip to version)
    }

    /** 各网关已知 MAC 地址（连接后主动查询获得），扫描卡片展示用。 */
    private val _macs = MutableStateFlow<Map<String, String>>(emptyMap())
    val macs: StateFlow<Map<String, String>> = _macs

    fun setMac(ip: String, mac: String?) {
        if (!mac.isNullOrBlank()) _macs.value = _macs.value + (ip to mac.uppercase())
    }

    fun getOrCreate(ip: String, type: GwType): Entry {
        _sessions.value.firstOrNull { it.ip == ip }?.let { return it }
        val e = Entry(ip, type, SshSessionManager(), TelnetSessionManager(), System.currentTimeMillis())
        _sessions.value = _sessions.value + e
        return e
    }

    fun entry(ip: String): Entry? = _sessions.value.firstOrNull { it.ip == ip }

    /** 主动断开该网关的 ssh/telnet 会话（连接对象仍保留在注册表中）。 */
    suspend fun disconnect(ip: String) {
        entry(ip)?.let {
            runCatching { it.ssh.disconnect() }
            runCatching { it.telnet.disconnect() }
        }
    }
}

/**
 * 跨页面网关信息缓存：网关详情页销毁重建（如 zigbee ↔ plc 来回切换）后
 * 直接复用，避免重新 telnet/SSH 拉取。存 Any? 以解耦 UI 层数据类型。
 */
object GatewayInfoCache {
    var plcInfo: Any? = null        // GatewayDetailViewModel.PlcGatewayInfo
    var plcWifi: Any? = null        // GatewayDetailViewModel.PlcWifiInfo
    var plcDevices: List<Any> = emptyList() // List<PlcDeviceCard>
    var overview: Any? = null       // net.gateway.GatewayOverview
}

/**
 * 扫描页点击设备：注册到侧边栏并自动连接（PLC telnet 自动登录 / zigbee SSH）。
 * 连接保持与会话同生命周期，详情页从侧边栏进入。
 */
object DeviceConnector {
    private val scope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )

    fun connect(ip: String, type: GwType) {
        val entry = GatewaySessionRegistry.getOrCreate(ip, type)
        val connected = entry.ssh.state.value == com.atlantz.debugassist.net.ssh.SshState.CONNECTED ||
            entry.telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED
        val connecting = entry.ssh.state.value == com.atlantz.debugassist.net.ssh.SshState.CONNECTING ||
            entry.telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTING
        if (connected || connecting) return
        val settings = com.atlantz.debugassist.data.SettingsRepository.get(
            com.atlantz.debugassist.DebugAssistApp.get()
        )
        scope.launch {
            val defaultPassword = if (type == GwType.PLC) "1234321" else "admin"
            val cred = settings.deviceCred(ip).firstOrNull()
                ?: com.atlantz.debugassist.data.SettingsRepository.DeviceCred(ip, "root", defaultPassword)
            when (type) {
                GwType.PLC -> {
                    val telnet = entry.telnet
                    telnet.connect(ip, 23)
                    if (telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED) {
                        settings.saveDeviceCred(ip, cred.user, cred.password)
                        kotlinx.coroutines.delay(1000)
                        telnet.send(cred.user)
                        kotlinx.coroutines.delay(800)
                        if (cred.password.isNotBlank()) telnet.send(cred.password)
                        kotlinx.coroutines.delay(1200) // 等 shell 提示符
                        telnet.markLoggedIn()
                        // 顺手抓取 clientId（即设备 MAC），登记给侧边栏与扫描卡片；
                        // 已经拿到过的不重复发命令
                        if (GatewaySessionRegistry.clientIds.value[ip] == null) {
                            val before = telnet.lines.value.size
                            telnet.send("cat /customer/jinyun/mqtt.info")
                            kotlinx.coroutines.delay(1200)
                            // mqtt.info 是无换行的单行 JSON，会滞留在行缓冲；发空行冲刷出来
                            telnet.send("")
                            kotlinx.coroutines.delay(600)
                            val out = telnet.lines.value.drop(before).joinToString("\n")
                            Regex("\"clientId\"\\s*:\\s*\"([0-9A-Fa-f]{12})\"").find(out)
                                ?.groupValues?.get(1)?.let { cid ->
                                    GatewaySessionRegistry.setClientId(ip, cid)
                                    // clientId 即设备 MAC（如 4C5A001DEF70 → 4C:5A:00:1D:EF:70）
                                    GatewaySessionRegistry.setMac(
                                        ip, cid.chunked(2).joinToString(":").uppercase()
                                    )
                                }
                        }
                    }
                }
                else -> {
                    val ssh = entry.ssh
                    ssh.connect(ip, 22, cred.user, cred.password)
                    if (ssh.state.value == com.atlantz.debugassist.net.ssh.SshState.CONNECTED) {
                        settings.saveDeviceCred(ip, cred.user, cred.password)
                        // 主动查 MAC（OpenWrt busybox ifconfig）
                        kotlinx.coroutines.delay(800)
                        val out = runCatching {
                            ssh.execCmd("ifconfig 2>/dev/null | grep -m1 -E 'HWaddr|ether'")
                        }.getOrDefault("")
                        Regex("HWaddr\\s+([0-9A-Fa-f:]{17})|ether\\s+([0-9A-Fa-f:]{17})").find(out)
                            ?.let { m ->
                                val mac = (m.groupValues[1].ifBlank { m.groupValues[2] }).uppercase()
                                GatewaySessionRegistry.setMac(ip, mac)
                                // zigbee 网关的 clientId 即 wifi MAC（去冒号，如 C49894C2FFBD），
                                // 与 UDP 心跳里的 deviceId 一致；心跳收不到时用查询结果补
                                if (GatewaySessionRegistry.clientIds.value[ip] == null) {
                                    GatewaySessionRegistry.setClientId(ip, mac.replace(":", ""))
                                }
                                GatewaySessionRegistry.setModel(ip, "zhiju.gateway.rg002")
                            }
                    }
                }
            }
        }
    }
}

/**
 * 可连接 broker 注册表：扫描发现的开放 1883 端口设备 + App 本地 broker。
 * MQTT 客户端页展示并可一键连接；zigbee 中枢网关排最前（主要连接对象）。
 */
object MqttBrokerRegistry {

    data class Broker(
        val host: String,
        val port: Int = 1883,
        val label: String,
        val preferred: Boolean = false,
    )

    private val _brokers = MutableStateFlow<List<Broker>>(emptyList())
    val brokers: StateFlow<List<Broker>> = _brokers

    /** 扫描完成后调用：把开放 MQTT 端口的设备登记为可连接 broker。 */
    fun updateFromDevices(devices: List<com.atlantz.debugassist.net.scan.ScannedDevice>) {
        val found = devices.filter { d -> d.openPorts.any { it.port == 1883 } }.map { d ->
            when (d.gwType) {
                GwType.ZIGBEE -> Broker(d.ip, label = "zigbee 中枢网关", preferred = true)
                GwType.PLC -> Broker(d.ip, label = "plc 中枢网关（本地 mosquitto）")
                else -> Broker(d.ip, label = "MQTT 设备")
            }
        }
        _brokers.value = (found + Broker("127.0.0.1", label = "App 本地 broker"))
            .sortedByDescending { it.preferred }
    }
}

/**
 * 网关 MQTT 劫持（重定向到 App 内嵌 broker）状态注册表。
 * 在「MQTT 服务端」页集中展示所有被劫持的网关并可一键恢复。
 */
object MqttHijackRegistry {

    class Record(
        val ip: String,
        val type: GwType,
        val target: String,
        val time: String,
        val restore: suspend () -> String,
    )

    private val _hijacked = MutableStateFlow<List<Record>>(emptyList())
    val hijacked: StateFlow<List<Record>> = _hijacked

    fun mark(ip: String, type: GwType, target: String, restore: suspend () -> String) {
        val ts = SimpleDateFormat("MM-dd HH:mm", Locale.US).format(Date())
        _hijacked.value = _hijacked.value.filter { it.ip != ip } + Record(ip, type, target, ts, restore)
    }

    fun unmark(ip: String) {
        _hijacked.value = _hijacked.value.filter { it.ip != ip }
    }

    fun isHijacked(ip: String): Boolean = _hijacked.value.any { it.ip == ip }
}
