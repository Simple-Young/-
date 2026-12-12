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
    )

    private val _sessions = MutableStateFlow<List<Entry>>(emptyList())
    val sessions: StateFlow<List<Entry>> = _sessions

    /** 各网关已知 clientId（deviceId），侧边栏展示用。 */
    private val _clientIds = MutableStateFlow<Map<String, String>>(emptyMap())
    val clientIds: StateFlow<Map<String, String>> = _clientIds

    fun setClientId(ip: String, id: String?) {
        if (!id.isNullOrBlank()) _clientIds.value = _clientIds.value + (ip to id)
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
                    }
                }
                else -> {
                    val ssh = entry.ssh
                    ssh.connect(ip, 22, cred.user, cred.password)
                    if (ssh.state.value == com.atlantz.debugassist.net.ssh.SshState.CONNECTED) {
                        settings.saveDeviceCred(ip, cred.user, cred.password)
                    }
                }
            }
        }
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
