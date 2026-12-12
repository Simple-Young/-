package com.atlantz.debugassist.net.gateway

import com.atlantz.debugassist.net.scan.GwType
import com.atlantz.debugassist.net.ssh.SshSessionManager
import com.atlantz.debugassist.net.telnet.TelnetSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
