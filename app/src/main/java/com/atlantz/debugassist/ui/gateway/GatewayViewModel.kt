package com.atlantz.debugassist.ui.gateway

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atlantz.debugassist.net.scan.LanScanner
import com.atlantz.debugassist.net.scan.PortInfo
import com.atlantz.debugassist.net.scan.ScanState
import com.atlantz.debugassist.net.scan.ScannedDevice
import com.atlantz.debugassist.util.NetUtil
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GatewayViewModel : ViewModel() {

    val scanner = LanScanner()
    private val discovery = com.atlantz.debugassist.net.scan.GatewayDiscovery()

    val scanState: StateFlow<ScanState> = scanner.state
    val devices: StateFlow<List<ScannedDevice>> = scanner.devices
    val progress: StateFlow<Float> = scanner.progress

    private val _localIp = MutableStateFlow(NetUtil.localIpv4Addresses().firstOrNull() ?: "")
    val localIp: StateFlow<String> = _localIp

    /** 扫描网段前缀（如 192.168.31），默认按本机 IP 推导，可手动改（模拟器/多网卡场景）。 */
    private val _scanPrefix = MutableStateFlow(_localIp.value.substringBeforeLast('.'))
    val scanPrefix: StateFlow<String> = _scanPrefix

    private var scanJob: Job? = null

    /** 切换 Wi-Fi/网络后刷新本机 IP（页面重新进入时也会调用）。 */
    fun refreshLocalIp() {
        _localIp.value = NetUtil.localIpv4Addresses().firstOrNull() ?: ""
        if (_scanPrefix.value.isBlank()) _scanPrefix.value = _localIp.value.substringBeforeLast('.')
    }

    fun setScanPrefix(prefix: String) {
        _scanPrefix.value = prefix.trim()
    }

    fun startScan() {
        refreshLocalIp()
        val prefix = _scanPrefix.value
        if (prefix.isBlank()) return
        scanJob = viewModelScope.launch {
            scanner.scanSubnet(prefix)
            // 扫到 zigbee 中枢网关就自动连接：SSH（工具页用）+ MQTT broker（直连下发/OTA 共用常驻连接）
            scanner.devices.value.firstOrNull { it.gwType == com.atlantz.debugassist.net.scan.GwType.ZIGBEE }
                ?.let { dev ->
                    com.atlantz.debugassist.net.gateway.DeviceConnector.connect(dev.ip, com.atlantz.debugassist.net.scan.GwType.ZIGBEE)
                    launch { com.atlantz.debugassist.net.gateway.HubMqttConnection.ensure(dev.ip) }
                }
            // ARP 表在 Android 10+ 对 app 不可读，用网关 UDP 心跳补 MAC
            // （zigbee 每秒广播，手机接收时好时坏，持续监听随到随补）
            discovery.start()
            launch {
                discovery.gateways.collect { gw ->
                    scanner.enrichWithGatewayInfo(gw)
                }
            }
            // 登记 MQTT 客户端页的可连接 broker（zigbee 网关优先展示）
            com.atlantz.debugassist.net.gateway.MqttBrokerRegistry.updateFromDevices(scanner.devices.value)
            // 路由器 API 补全设备 MAC + 连接方式（有线/2.4G/5G）；网络请求须在 IO 线程。
            // 优先缓存 token（记住登录状态），失效则用保存的管理密码自动登录
            val routerDevs: List<com.atlantz.debugassist.net.router.MiWifiClient.RouterDevice> =
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val routerIp = "$prefix.1"
                    val settings = com.atlantz.debugassist.DebugAssistApp.get().settings
                    var d = com.atlantz.debugassist.net.router.MiWifiClient.devicesWithCache(routerIp)
                    if (d == null) {
                        val pwd = settings.routerPassword().first()
                        if (com.atlantz.debugassist.net.router.MiWifiClient.login(routerIp, pwd) != null) {
                            d = com.atlantz.debugassist.net.router.MiWifiClient.devicesWithCache(routerIp)
                        }
                    }
                    d ?: emptyList()
                }
            if (routerDevs.isNotEmpty()) {
                val byIp = HashMap<String, Pair<String, String>>()
                for (d in routerDevs) {
                    for (ip in d.ips) byIp[ip] = Pair(d.mac, d.conn)
                }
                scanner.enrichWithRouterInfo(byIp)
            }
        }
    }

    fun stopScan() {
        scanner.cancel()
        scanJob?.cancel()
    }

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GatewayViewModel() as T
    }
}
