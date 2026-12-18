package com.atlantz.debugassist.ui.gateway

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atlantz.debugassist.DebugAssistApp
import com.atlantz.debugassist.data.SettingsRepository
import com.atlantz.debugassist.net.mqtt.MqttClientWrapper
import com.atlantz.debugassist.net.scan.GatewayDiscovery
import com.atlantz.debugassist.net.scan.GatewayInfo
import com.atlantz.debugassist.net.scan.GwType
import com.atlantz.debugassist.net.ssh.SshSessionManager
import com.atlantz.debugassist.net.telnet.TelnetSessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

data class IpkPackage(val name: String, val version: String)

/**
 * Per-gateway tool page. Hosts the interactive terminal, IPK package management
 * (via SFTP upload + opkg), live log streaming (logread -f), web admin entry,
 * and an MQTT client aimed at the gateway's broker.
 */
class GatewayDetailViewModel(
    val ip: String,
    val type: GwType,
    private val settings: SettingsRepository,
) : ViewModel() {

    // Known platform defaults; overridden by previously saved per-device credentials.
    private fun defaultUser() = if (type == GwType.PLC) "root" else "root"
    private fun defaultPassword() = if (type == GwType.PLC) "1234321" else "admin"

    // 会话管理器挂在全局注册表上：页面切换后连接保持（侧边栏可见状态）
    private val sessionEntry =
        com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.getOrCreate(ip, type)
    val ssh = sessionEntry.ssh
    val telnet = sessionEntry.telnet
    val mqtt = MqttClientWrapper()
    val discovery = com.atlantz.debugassist.net.scan.GatewayDiscovery()

    private val _gwInfo = MutableStateFlow<com.atlantz.debugassist.net.scan.GatewayInfo?>(null)
    val gwInfo: StateFlow<com.atlantz.debugassist.net.scan.GatewayInfo?> = _gwInfo

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    // IPK management
    private val _ipkPackages = MutableStateFlow<List<IpkPackage>>(emptyList())
    val ipkPackages: StateFlow<List<IpkPackage>> = _ipkPackages

    private val _ipkLogs = MutableStateFlow<List<String>>(emptyList())
    val ipkLogs: StateFlow<List<String>> = _ipkLogs

    private val _logSource = MutableStateFlow("logread -f")
    val logSource: StateFlow<String> = _logSource

    private val _logSaving = MutableStateFlow(false)
    val logSaving: StateFlow<Boolean> = _logSaving

    private val _savedPath = MutableStateFlow<String?>(null)
    val savedPath: StateFlow<String?> = _savedPath

    // ---------------- HTTP overview (native replacement for WebView) ----------------
    // Gateway management web credentials differ from the SSH ones.
    private val api = com.atlantz.debugassist.net.gateway.GatewayApiClient(ip, 8080).apply {
        username = "admin"
        password = "87654321"
    }

    // ---------------- 设备控制（8080 物模型） ----------------
    suspend fun controlTsl(productKey: String) = api.getDeviceTsl(productKey)
    suspend fun controlGet(deviceName: String) = api.getDeviceAttributes(deviceName)

    /** 属性下发；返回 null=成功，否则错误描述。 */
    suspend fun controlSet(deviceName: String, props: Map<String, String>): String? {
        val err = api.setDeviceAttributes(deviceName, props)
        pairLog(if (err == null) "控制下发成功: $props" else "控制下发失败: $err")
        return err
    }

    /**
     * 16路空调网关的通道图（"1"=该通道接了空调）。
     * 网关上报 attrid=0x9010 只转发不落属性缓存，但会写日志，从日志取最新一条。
     * 返回 null=未找到（调用方回退为全通道）。
     */
    suspend fun acChannelMap(deviceName: String): String? {
        return runCatching {
            val out = gwExec(
                "grep -h 'Attribute Id=0x9010' /var/log/rex_gw_zbridge.log* 2>/dev/null | " +
                    "grep -oE 'Attribute Value=[01]{10,}' | tail -1 | sed 's/.*Attribute Value=//' | tr -d '\\r\\n'"
            ).trim()
            out.takeIf { it.length >= 10 && it.all { c -> c == '0' || c == '1' } }
        }.getOrNull()
    }

    private val _overview = MutableStateFlow<com.atlantz.debugassist.net.gateway.GatewayOverview?>(null)
    val overview: StateFlow<com.atlantz.debugassist.net.gateway.GatewayOverview?> = _overview

    private val _overviewError = MutableStateFlow<String?>(null)
    val overviewError: StateFlow<String?> = _overviewError

    private val _overviewLoading = MutableStateFlow(false)
    val overviewLoading: StateFlow<Boolean> = _overviewLoading

    fun fetchOverview(force: Boolean = false) {
        val cache = com.atlantz.debugassist.net.gateway.GatewayInfoCache
        if (!force && _overview.value != null) return // 已加载过，保持缓存
        if (!force && cache.overview != null) { // 页面重建 → 全局缓存恢复
            (cache.overview as? com.atlantz.debugassist.net.gateway.GatewayOverview)
                ?.let { _overview.value = it; return }
        }
        viewModelScope.launch {
            _overviewLoading.value = true
            _overviewError.value = null
            try {
                // 插件 MQTT 连接信息与设备元数据需 SSH 拉 gateway.db
                if (type != GwType.PLC) ensureTerminal()
                _overview.value = api.fetchOverview()
                com.atlantz.debugassist.net.gateway.GatewayInfoCache.overview = _overview.value
                // 版本同步到注册表（OTA 弹窗默认版本用），IPK 更新后保持最新
                _overview.value?.version?.takeIf { it.isNotBlank() }
                    ?.let { com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setVersion(ip, it) }
                enrichDevicesFromDb()
            } catch (e: Exception) {
                _overviewError.value = "获取失败: ${e.message}（确认网关 Web 服务在 :8080）"
            } finally {
                _overviewLoading.value = false
            }
        }
    }

    /** deviceName -> db metadata merged from gateway.db + database_rexsdk. */
    data class DeviceDbMeta(
        val version: String,   // SWBuildId from database_rexsdk.SDKExtend
        val createTime: String, // BaseInfo.CreateTime (calibrated)
        val modelId: String,   // BaseInfo.ModelId
        val vendor: String,    // SDKBase.ManufacturerName
        val dateCode: String,  // SDKExtend.DateCode
    )

    private val _deviceMeta = MutableStateFlow<Map<String, DeviceDbMeta>>(emptyMap())
    val deviceMeta: StateFlow<Map<String, DeviceDbMeta>> = _deviceMeta

    private val _dbMetaStatus = MutableStateFlow<String?>(null)
    val dbMetaStatus: StateFlow<String?> = _dbMetaStatus

    /**
     * Download gateway.db + database_rexsdk and merge per-device metadata the
     * HTTP API doesn't provide:
     *  - gateway.db.BaseInfo: add time (CreateTime), ModelId
     *  - database_rexsdk.SDKBase: ManufacturerName (vendor)
     *  - database_rexsdk.SDKExtend: SWBuildId (version), DateCode
     */
    private suspend fun enrichDevicesFromDb() {
        runCatching {
            val ctx = DebugAssistApp.get()
            val local = File(ctx.cacheDir, "meta_gateway.db")
            ssh.fetchFile("/root/gateway.db", local)
            val db = android.database.sqlite.SQLiteDatabase.openDatabase(
                local.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY
            )
            data class BaseRow(val version: String, val createTime: String, val modelId: String)
            val baseRows = mutableMapOf<String, BaseRow>()
            db.rawQuery(
                "SELECT MACAddress, Version, CreateTime, ModelId FROM BaseInfo", null
            ).use { cur ->
                while (cur.moveToNext()) {
                    val mac = cur.getString(0) ?: continue
                    baseRows[mac] = BaseRow(
                        version = cur.getString(1) ?: "",
                        createTime = formatDbTime(cur.getLong(2)),
                        modelId = cur.getString(3) ?: "",
                    )
                }
            }

            // vendor / SWBuildId / DateCode live in database_rexsdk
            val rexsdk = File(ctx.cacheDir, "meta_database_rexsdk")
            ssh.fetchFile("/root/database_rexsdk", rexsdk)
            val sdk = android.database.sqlite.SQLiteDatabase.openDatabase(
                rexsdk.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY
            )
            val vendors = mutableMapOf<String, String>()
            sdk.rawQuery("SELECT MACAddr, ManufacturerName FROM SDKBase", null).use { cur ->
                while (cur.moveToNext()) {
                    cur.getString(0)?.let { vendors[it] = cur.getString(1) ?: "" }
                }
            }
            val extends = mutableMapOf<String, Pair<String, String>>() // mac -> SWBuildId to DateCode
            sdk.rawQuery("SELECT MACAddr, SWBuildId, DateCode FROM SDKExtend", null).use { cur ->
                while (cur.moveToNext()) {
                    cur.getString(0)?.let {
                        extends[it] = (cur.getString(1) ?: "") to (cur.getString(2) ?: "")
                    }
                }
            }
            sdk.close()

            val map = mutableMapOf<String, DeviceDbMeta>()
            baseRows.forEach { (mac, base) ->
                val (swBuild, dateCode) = extends[mac] ?: ("" to "")
                map[mac] = DeviceDbMeta(
                    version = swBuild.ifBlank { base.version },
                    createTime = base.createTime,
                    modelId = base.modelId,
                    vendor = vendors[mac]?.ifBlank { "REXENSE" } ?: "REXENSE",
                    dateCode = dateCode,
                )
            }
            _deviceMeta.value = map

            // 插件的 MQTT 连接信息（gateway.db PluginConfInfo 键值对）
            val mqttInfo = linkedMapOf<String, String>()
            db.rawQuery(
                "SELECT Key, Value FROM PluginConfInfo WHERE Key IN " +
                    "('p_mqtt_host','p_mqtt_port','p_client_id','p_device_id','p_secure_key','p_http_url') " +
                    "ORDER BY SN",
                null
            ).use { cur ->
                while (cur.moveToNext()) {
                    val key = cur.getString(0) ?: continue
                    val value = runCatching { cur.getString(1) }.getOrNull()
                        ?: cur.valueOfBlob(1) ?: ""
                    mqttInfo[key] = value
                }
            }
            _pluginMqttInfo.value = mqttInfo
            db.close()
        }.onFailure {
            // 数据库无表/拉取失败（升级后重建中）：给出可理解的提示
            _deviceMeta.value = emptyMap()
            _dbMetaStatus.value = "网关数据库暂无 MQTT/设备元数据（升级后重建中），稍后下拉刷新重试"
        }
    }

    private fun android.database.Cursor.valueOfBlob(index: Int): String? =
        runCatching {
            val bytes = this.getBlob(index)
            String(bytes, Charsets.UTF_8)
        }.getOrNull()

    private val _pluginMqttInfo = MutableStateFlow<Map<String, String>>(emptyMap())
    val pluginMqttInfo: StateFlow<Map<String, String>> = _pluginMqttInfo

    private fun formatDbTime(raw: Long): String {
        // BaseInfo.CreateTime counts seconds from a gateway-fixed base.
        // Calibrated on-site against the management web UI: base = 946643971
        // renders the newest device (RH-2GW32-ZH18) as 2026/12/11 09:14 local.
        val base = 946643971L
        return java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.US)
            .format(java.util.Date((raw + base) * 1000))
    }

    // ---------------- 网关信息页（PLC：telnet + TFTP；zigbee：HTTP API） ----------------

    data class PlcGatewayInfo(
        val version: String,
        val model: String,
        val vendor: String,
        val mqttHost: String,
        val mqttPort: String,
        val mqttUser: String,
        val mqttPass: String,
        val mqttClientId: String,
        val mosquittoLines: List<String>,
    )

    data class PlcDeviceCard(
        val name: String,
        val mac: String,
        val model: String,
        val room: String,
        val state: String, // state_info JSON 摘要
    )

    private val _plcInfo = MutableStateFlow<PlcGatewayInfo?>(null)
    val plcInfo: StateFlow<PlcGatewayInfo?> = _plcInfo

    private val _plcDevices = MutableStateFlow<List<PlcDeviceCard>>(emptyList())
    val plcDevices: StateFlow<List<PlcDeviceCard>> = _plcDevices

    data class PlcWifiInfo(
        val ssid: String,
        val wifiIp: String,
        val wifiMac: String,
        val ethIp: String,
        val ethMac: String,
    )

    private val _plcWifi = MutableStateFlow<PlcWifiInfo?>(null)
    val plcWifi: StateFlow<PlcWifiInfo?> = _plcWifi

    private val _plcInfoLoading = MutableStateFlow(false)
    private val _plcLoadStatus = MutableStateFlow("")
    val plcLoadStatus: StateFlow<String> = _plcLoadStatus
    val plcInfoLoading: StateFlow<Boolean> = _plcInfoLoading

    private val _plcInfoError = MutableStateFlow<String?>(null)
    val plcInfoError: StateFlow<String?> = _plcInfoError

    /** 网关信息加载时拉到的 lme_devices.db 本地快照，数据库 Tab 直接复用。 */
    @Volatile private var plcDbSnapshot: File? = null

    /** 加载 PLC 网关信息：登录一次，网关侧 TFTP 推送全部文件到手机，本地解包分析。
     *  已成功加载过则直接复用缓存（本 VM 或全局缓存，仅下拉刷新 force=true 才重新拉取）。 */
    fun loadPlcGatewayInfo(force: Boolean = false) = loadPlcGatewayInternal(force, allowRetry = true)

    private fun loadPlcGatewayInternal(force: Boolean, allowRetry: Boolean) {
        val existing = _plcInfo.value
        if (existing != null &&
            (existing.model.isNotBlank() || existing.mqttHost.isNotBlank() ||
                existing.version != "未知")
        ) {
            if (!force) return
        } else {
            // 本 VM 没有数据（页面销毁重建过）→ 从全局缓存恢复，不重新拉取
            val cached = com.atlantz.debugassist.net.gateway.GatewayInfoCache.plcInfo as? PlcGatewayInfo
            if (!force && cached != null &&
                (cached.model.isNotBlank() || cached.mqttHost.isNotBlank() || cached.version != "未知")
            ) {
                _plcInfo.value = cached
                (com.atlantz.debugassist.net.gateway.GatewayInfoCache.plcWifi as? PlcWifiInfo)
                    ?.let { _plcWifi.value = it }
                (com.atlantz.debugassist.net.gateway.GatewayInfoCache.plcDevices as? List<PlcDeviceCard>)
                    ?.let { _plcDevices.value = it }
                com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setClientId(ip, cached.mqttClientId)
                com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setModel(ip, cached.model)
                com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setVersion(ip, cached.version)
                return
            }
        }
        viewModelScope.launch {
            _plcInfoLoading.value = true
            _plcInfoError.value = null
            try {
                stopPlcLogStream()
                _plcLoadStatus.value = "1/3 下发采集命令..."
                val phoneIp = com.atlantz.debugassist.util.NetUtil.localIpv4Addresses().firstOrNull()
                    ?: throw IllegalStateException("手机无局域网 IP")
                val ctx = DebugAssistApp.get()
                val recvDir = File(ctx.cacheDir, "tftp_recv").apply { mkdirs() }
                recvDir.listFiles()?.forEach { it.delete() }

                // App 侧 TFTP 服务器先就绪（系统分配临时端口）
                val server = com.atlantz.debugassist.net.tftp.SimpleTftpServer(recvDir, 0)
                if (!server.start()) throw IllegalStateException("临时 TFTP 服务器启动失败")
                var dbOk = false
                try {
                    val tftpPort = server.localPort
                    val cred = settings.deviceCred(ip).first()
                        ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())

                    // 登录一次 → 单条组合命令：只拉合并文本（带标记分隔）。
                    // 数据库延后：点「数据库」Tab 时才拉（gwFetchFile），子设备列表随之更新
                    val combined = "{ " +
                        "echo ===VER===; grep -aom1 'LME_V[0-9.]*' /customer/jinyun/plcp_run 2>/dev/null; " +
                        "echo ===MQTT===; cat /customer/jinyun/mqtt.info 2>/dev/null; " +
                        "echo ===PRODUCT===; cat /customer/jinyun/product.info 2>/dev/null; " +
                        "} > /tmp/gw_info.txt 2>/dev/null; " +
                        "tftp -b 4096 -p -l /tmp/gw_info.txt $phoneIp $tftpPort"

                    // 优先复用详情页已登录的 telnet 会话（PLC telnetd 单会话，
                    // oneShotBatch 会另开连接互踢）；会话不可用才回退一次性连接
                    var viaSession = false
                    val sessionOk =
                        telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED &&
                        telnet.loggedIn.value
                    if (sessionOk) {
                        telnet.send(combined)
                        viaSession = true
                    } else {
                        // 等详情页的自动连接完成登录（最多 10 秒）
                        val deadline = System.currentTimeMillis() + 10_000
                        while (System.currentTimeMillis() < deadline) {
                            if (telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED &&
                                telnet.loggedIn.value
                            ) {
                                telnet.send(combined)
                                viaSession = true
                                break
                            }
                            delay(300)
                        }
                    }
                    if (!viaSession) {
                        val all = com.atlantz.debugassist.net.telnet.TelnetSessionManager.oneShotBatch(
                            ip, telnetPort(), cred.user, cred.password, listOf(combined),
                            collectMs = 15000,
                        ) ?: throw IllegalStateException("Telnet 会话失败")
                    }

                    // 等待文本文件到达
                    val expectNames = listOf("gw_info.txt")
                    _plcLoadStatus.value = "2/3 等待网关 TFTP 推送..."
                    var resent = false
                    val deadline = System.currentTimeMillis() + 30_000
                    while (System.currentTimeMillis() < deadline) {
                        val got = expectNames.count {
                            val f = File(recvDir, it)
                            f.exists() && f.length() > 0
                        }
                        if (got >= expectNames.size) break
                        // 12 秒还没到且走了会话路径 → 补发一次（会话 send 可能被 shell 吞掉）
                        if (!resent && System.currentTimeMillis() > deadline - 18_000 && viaSession) {
                            telnet.send(combined)
                            resent = true
                        }
                        // 显示接收进度（已到文件的大小）
                        val parts = expectNames.mapNotNull { n ->
                            val f = File(recvDir, n)
                            if (f.exists()) "${n} ${f.length() / 1024}KB" else null
                        }
                        _plcLoadStatus.value = if (parts.isEmpty()) "2/3 等待网关 TFTP 推送..."
                        else "2/3 接收中 ${parts.joinToString(" / ")}"
                        delay(500)
                    }
                    _plcLoadStatus.value = "3/3 解析网关信息..."

                    // 本地按标记切分段落解析
                    fun read(name: String): String =
                        runCatching { File(recvDir, name).readText() }.getOrDefault("")

                    val infoRaw = read("gw_info.txt")
                    fun section(tag: String): String {
                        val st = infoRaw.indexOf("===$tag===")
                        if (st < 0) return ""
                        val rest = infoRaw.substring(st + tag.length + 6)
                        val next = Regex("===[A-Z]+===").find(rest)
                        return if (next != null) rest.substring(0, next.range.first) else rest
                    }

                    val version = Regex("LME_V[0-9.]+").find(section("VER"))?.value ?: "未知"
                    val mqttJson = extractJsonText(section("MQTT")) ?: "{}"
                    val productJson = extractJsonText(section("PRODUCT")) ?: "{}"
                    fun jf(json: String, field: String): String =
                        Regex("\"$field\":\\s*\"?([^\",}]+)\"?").find(json)?.groupValues?.get(1)?.trim() ?: ""

                    // 文件没到（差网络 TFTP 丢包）→ 自动重试一次
                    if (infoRaw.isBlank() && allowRetry) {
                        val recvList = recvDir.listFiles()?.joinToString { "${it.name}:${it.length()}B" } ?: "空"
                        _plcInfoError.value =
                            "加载失败，自动重试...（诊断: 手机IP=$phoneIp TFTP端口=$tftpPort " +
                                "会话通道=$viaSession 网关收到文件=$recvList）"
                        delay(2000)
                        loadPlcGatewayInternal(force, allowRetry = false)
                        return@launch
                    }

                    // 只有真拿到了合并文件才覆盖；失败时保留旧数据（不把好数据洗成空）
                    if (infoRaw.isNotBlank() || _plcInfo.value == null) {
                        val info = PlcGatewayInfo(
                            version = version,
                            model = jf(productJson, "modelCode"),
                            vendor = jf(productJson, "vendorCode"),
                            mqttHost = jf(mqttJson, "host"),
                            mqttPort = jf(mqttJson, "port"),
                            mqttUser = jf(mqttJson, "username"),
                            mqttPass = jf(mqttJson, "password"),
                            mqttClientId = jf(mqttJson, "clientId"),
                            mosquittoLines = emptyList(),
                        )
                        _plcInfo.value = info
                        com.atlantz.debugassist.net.gateway.GatewayInfoCache.plcInfo = info
                        com.atlantz.debugassist.net.gateway.GatewayInfoCache.plcWifi = _plcWifi.value
                        com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setClientId(ip, info.mqttClientId)
                        com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setModel(ip, info.model)
                        com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setVersion(ip, info.version)
                    }
                } finally {
                    server.stop()
                }
            } catch (e: Exception) {
                _plcInfoError.value = "获取失败: ${e.message}"
            } finally {
                _plcInfoLoading.value = false
                _plcLoadStatus.value = ""
            }
        }
    }


    private fun extractJsonText(text: String): String? {
        val st = text.indexOf("{"); val en = text.lastIndexOf("}")
        return if (st >= 0 && en > st) text.substring(st, en + 1) else null
    }

    private suspend fun enrichPlcDevicesFromDb(snapshot: File) {
        runCatching {
            val devices = mutableListOf<PlcDeviceCard>()
            val states = mutableMapOf<String, String>()
            android.database.sqlite.SQLiteDatabase.openDatabase(
                snapshot.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY
            ).use { db ->
                runCatching {
                    db.rawQuery("SELECT mac, data FROM state_info", null).use { cur ->
                        while (cur.moveToNext()) {
                            cur.getString(0)?.let { states[it] = cur.getString(1) ?: "" }
                        }
                    }
                }
                runCatching {
                    db.rawQuery(
                        "SELECT mac, pid, cloud_type, name, room FROM devices_info ORDER BY mac", null
                    ).use { cur ->
                        while (cur.moveToNext()) {
                            val mac = cur.getString(0) ?: continue
                            devices.add(
                                PlcDeviceCard(
                                    name = cur.getString(3) ?: mac,
                                    mac = mac,
                                    model = cur.getString(2) ?: "",
                                    room = cur.getString(4) ?: "",
                                    state = states[mac] ?: "",
                                )
                            )
                        }
                    }
                }.onFailure { if (devices.isEmpty()) throw it }
            }
            _plcDevices.value = devices
        }
    }

    // ---------------- 按网关类型的路径与执行通道 ----------------

    // 日志目录 glob：zigbee 为 /var/log/rex 系列文件，PLC 为 jinyun log 目录下的 log 文件
    private fun logGlob(): String =
        if (type == GwType.PLC) "/customer/jinyun/log/*.log" else "/var/log/rex*"

    /** 数据库 glob：zigbee=/root 下，PLC=/customer/jinyun/data */
    private fun dbGlob(): String =
        if (type == GwType.PLC) "/customer/jinyun/data/*.db" else "/root/*.db /root/database*"

    private companion object {
        const val PLC_DEVICES_DB = "/customer/jinyun/data/lme_devices.db"
    }

    private suspend fun defaultLogSource(): String =
        if (type == GwType.PLC) "tail -f /customer/jinyun/log/logclass-debug.log" else "logread -f"

    /** PLC 无 SSH：经 telnet 一次性连接执行命令（输出为文本）。 */
    private suspend fun gwExec(command: String): String {
        if (type != GwType.PLC) return ssh.execCmd(command)
        // PLC telnetd 单会话：先停掉实时日志流，避免并发会话挂起
        stopPlcLogStream()
        val cred = settings.deviceCred(ip).first()
            ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())
        return com.atlantz.debugassist.net.telnet.TelnetSessionManager.oneShotExec(
            ip, telnetPort(), cred.user, cred.password, command
        ) ?: throw IllegalStateException("Telnet 执行失败")
    }

    /** 下载远端文件；PLC 走 telnet + base64（pty 会损坏二进制直传）。 */
    private suspend fun gwFetchFile(remotePath: String, localFile: File) {
        if (type != GwType.PLC) {
            ssh.fetchFile(remotePath, localFile)
            return
        }
        // PLC：TFTP 推送方案——App 起临时 TFTP 服务器（独立端口 1068，避开
        // 文件服务的 1069），网关用 busybox tftp 把文件推过来（二进制安全、
        // 单条命令快速返回，不占 telnet 会话）。
        stopPlcLogStream()
        val phoneIp = com.atlantz.debugassist.util.NetUtil.localIpv4Addresses().firstOrNull()
            ?: throw IllegalStateException("手机无局域网 IP")
        val ctx = DebugAssistApp.get()
        val recvDir = File(ctx.cacheDir, "tftp_recv").apply { mkdirs() }
        // 清理旧接收文件
        recvDir.listFiles()?.forEach { it.delete() }

        // 端口 0 = 系统分配临时端口，彻底避免与文件服务/其他实例的端口冲突
        val server = com.atlantz.debugassist.net.tftp.SimpleTftpServer(recvDir, 0)
        if (!server.start()) throw IllegalStateException("临时 TFTP 服务器启动失败")
        val tftpPort = server.localPort
        try {
            val fileName = remotePath.substringAfterLast('/')
            val cred = settings.deviceCred(ip).first()
                ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())
            // 运行中的库文件可能正被写入，先 cp 出一致性快照再推（快照静态不会被改）
            val cmd = "cp '$remotePath' /tmp/gw_snap.db 2>/dev/null; " +
                "tftp -b 4096 -p -l /tmp/gw_snap.db $phoneIp $tftpPort"
            val cred2 = cred // telnet 命令（fire-and-forget，tftp 自己完成传输）
            com.atlantz.debugassist.net.telnet.TelnetSessionManager.oneShotExec(
                ip, telnetPort(), cred.user, cred.password, cmd,
                outputWaitMs = 8000, // 留足 tftp 传输时间，会话提前断开会杀掉 tftp 进程
            )

            // 等待文件到达（最多 20 秒）；接收名为 gw_snap.db
            val expected = File(recvDir, "gw_snap.db")
            val deadline = System.currentTimeMillis() + 20_000
            while (System.currentTimeMillis() < deadline) {
                if (expected.exists() && expected.length() > 0) break
                delay(500)
            }
            if (!expected.exists() || expected.length() == 0L) {
                throw IllegalStateException("网关未推送文件（检查网关 tftp 命令与网络）")
            }
            expected.copyTo(localFile, overwrite = true)
        } finally {
            server.stop()
        }
    }

    /**
     * PLC 通过「已连接的交互终端」执行命令：发送命令后从终端输出增量中
     * 提取结果行（避开 oneShotExec 与 PLC telnetd 的会话兼容问题）。
     * 返回新增输出行；连接失败返回 null。
     */
    private suspend fun plcExecViaTerminal(command: String): List<String>? {
        if (!ensureTerminal()) return null
        val before = telnet.lines.value.size
        telnet.send(command)
        delay(6000)
        return telnet.lines.value.drop(before)
            .map { it.text.trim() }
            .filter { it.isNotBlank() && it != command && !it.startsWith("~ #") }
    }

    /** 删除子设备（POST /device/remove），成功后刷新列表与数据库元数据。 */
    /**
     * 点名（toggle）：读设备当前开关属性并取反下发（开→关/关→开），
     * 现场看到哪个设备动作即完成定位。返回 null=成功。
     * 先拉一次物模型预热（实测不预热时 attribute/set 首次会失败），
     * 值兼容 "0"/"1"/"true"/"false"。
     */
    fun identifyDevice(deviceName: String, productKey: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val err = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    // 预热：物模型（实测首次点名前需要，否则下发不生效）
                    runCatching { api.getDeviceTsl(productKey) }
                    val values = controlGet(deviceName)
                    val onValues = setOf("1", "true")
                    val key = values.entries.firstOrNull { (k, v) ->
                        k.contains("power", ignoreCase = true) &&
                            (v == "0" || v == "1" || v == "true" || v == "false")
                    }?.key
                    if (key == null) {
                        // 属性为空：直接盲发 power 取反猜测值（多数开关属性为 power）
                        val guess = if ((values["power"] ?: "") in onValues) "0" else "1"
                        controlSet(deviceName, mapOf("power" to guess)).let { if (it == null) null else it }
                            ?: run {
                                // 盲发后回读校验一次，失败再报
                                controlSet(deviceName, mapOf("power" to guess))
                            }
                    } else {
                        val next = if (values[key] in onValues) "0" else "1"
                        controlSet(deviceName, mapOf(key to next))
                    }
                }.getOrElse { it.message }
            }
            onResult(err)
        }
    }

    fun deleteDevice(deviceName: String) {
        viewModelScope.launch {
            _overviewLoading.value = true
            try {
                val err = api.deleteDevice(deviceName)
                if (err.isNotBlank()) {
                    _overviewError.value = "删除失败: $err"
                } else {
                    _overviewError.value = null
                    fetchOverview(force = true)
                }
            } catch (e: Exception) {
                _overviewError.value = "删除失败: ${e.message}"
            } finally {
                _overviewLoading.value = false
            }
        }
    }

    // Child-device logs (POST /log/list)

    private val _deviceLogs = MutableStateFlow<List<com.atlantz.debugassist.net.gateway.DeviceLogEntry>>(emptyList())
    val deviceLogs: StateFlow<List<com.atlantz.debugassist.net.gateway.DeviceLogEntry>> = _deviceLogs

    private val _deviceLogsLoading = MutableStateFlow(false)
    val deviceLogsLoading: StateFlow<Boolean> = _deviceLogsLoading

    private val _logSourceFilter = MutableStateFlow<String?>(null) // null = all
    val logSourceFilter: StateFlow<String?> = _logSourceFilter

    fun setLogSourceFilter(source: String?) {
        _logSourceFilter.value = source
    }

    fun fetchDeviceLogs() {
        viewModelScope.launch {
            _deviceLogsLoading.value = true
            try {
                _deviceLogs.value = api.fetchDeviceLogs()
            } catch (_: Exception) {
            } finally {
                _deviceLogsLoading.value = false
            }
        }
    }

    private var mqttPort = 1883
    private var httpPort = 8080

    fun sshPort(): Int = 22
    fun telnetPort(): Int = 23
    fun httpPort(): Int = httpPort
    fun mqttPort(): Int = mqttPort

    private var connectJob: Job? = null

    /** Connect the appropriate terminal channel; auto-login for telnet. */
    fun connectTerminal() {
        if (connectJob?.isActive == true) return
        connectJob = viewModelScope.launch {
            // Learn ports from the UDP heartbeat if available.
            discovery.start()
            val info = discovery.waitFor(ip, 4000)
            _gwInfo.value = info
            info?.let {
                mqttPort = it.mqttPort
                httpPort = it.httpPort
                com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setClientId(ip, it.deviceId)
                com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setModel(ip, it.model)
                com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.setVersion(ip, it.otaVersion)
            }

            val cred = settings.deviceCred(ip).first()
                ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())

            when (type) {
                GwType.PLC -> {
                    // 会话已登录（如扫描页点击连接过）→ 不再重复发送账号密码，
                    // 否则会被 shell 当命令执行，产生一堆无用报错
                    if (telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED &&
                        telnet.loggedIn.value
                    ) {
                        return@launch
                    }
                    telnet.connect(ip, telnetPort())
                    if (telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED &&
                        !telnet.loggedIn.value
                    ) {
                        settings.saveDeviceCred(ip, cred.user, cred.password)
                        delay(1000)
                        telnet.send(cred.user)
                        delay(800)
                        if (cred.password.isNotBlank()) telnet.send(cred.password)
                        delay(1200) // 等 shell 提示符出现
                        telnet.markLoggedIn()
                    }
                }
                else -> {
                    ssh.connect(ip, sshPort(), cred.user, cred.password)
                    if (ssh.state.value == com.atlantz.debugassist.net.ssh.SshState.CONNECTED) {
                        settings.saveDeviceCred(ip, cred.user, cred.password)
                    }
                }
            }
        }
    }

    val terminalState: StateFlow<*> get() = if (type == GwType.PLC) telnet.state else ssh.state
    val terminalLines: StateFlow<List<com.atlantz.debugassist.ui.components.TerminalLine>>
        get() = if (type == GwType.PLC) telnet.lines else ssh.lines

    fun sendCommand(cmd: String) {
        viewModelScope.launch {
            if (type == GwType.PLC) telnet.send(cmd) else ssh.send(cmd)
        }
    }

    // ---------------- 场景与双控（zigbee：本地 API + cloud 目录 + BindInfo） ----------------

    /** 场景卡片：本地/云端徽章按 /usr/scene 与 /usr/scene/cloud 是否存在该 sceneId 判定。 */
    data class SceneCard(
        val sceneId: String,
        val name: String,
        val enable: Boolean,
        val actionCount: Int,
        val triggerCount: Int,
        val hasLocal: Boolean,
        val hasCloud: Boolean,
        val detail: String = "",
    )

    /** 双控绑定（gateway.db BindInfo：开关属性级绑定）。 */
    data class BindCard(
        val srcMac: String,
        val dstMac: String,
        val srcProp: String,
        val dstProp: String,
        val bindMode: Int,
    )

    private val _sceneCards = MutableStateFlow<List<SceneCard>>(emptyList())
    val sceneCards: StateFlow<List<SceneCard>> = _sceneCards

    private val _bindCards = MutableStateFlow<List<BindCard>>(emptyList())
    val bindCards: StateFlow<List<BindCard>> = _bindCards

    private val _sceneLoading = MutableStateFlow(false)
    val sceneLoading: StateFlow<Boolean> = _sceneLoading

    private val _sceneError = MutableStateFlow<String?>(null)
    val sceneError: StateFlow<String?> = _sceneError

    fun loadScenes() {
        if (type != GwType.ZIGBEE) return
        viewModelScope.launch {
            _sceneLoading.value = true
            _sceneError.value = null
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    // 1. 本地场景（8080 插件 API）
                    val scenes = runCatching { api.fetchScenes() }.getOrDefault(emptyList())

                    // 2. 本地/云端文件目录（sceneId → 是否存在 .sce）
                    val localOut = ssh.execCmd("ls /usr/scene 2>/dev/null")
                    val cloudOut = ssh.execCmd("ls /usr/scene/cloud 2>/dev/null")
                    fun idsOf(out: String): Set<String> = out.lineSequence()
                        .map { it.trim() }
                        .filter { it.endsWith(".sce") }
                        .map { it.removeSuffix(".sce") }
                        .toSet()
                    val localIds = idsOf(localOut)
                    val cloudIds = idsOf(cloudOut)

                    val cards = scenes.map { sc ->
                        SceneCard(
                            sceneId = sc.sceneId,
                            name = sc.name,
                            enable = sc.enable,
                            actionCount = sc.actionCount,
                            triggerCount = sc.triggerCount,
                            hasLocal = localIds.contains(sc.sceneId),
                            hasCloud = cloudIds.contains(sc.sceneId),
                            detail = sc.detail,
                        )
                    }
                    // 纯云端场景（API 列表没有但 cloud 目录有——兜底展示）
                    val known = cards.map { it.sceneId }.toSet()
                    _sceneCards.value = cards + cloudIds.filterNot { it in known }.map { sid ->
                        val head = runCatching { ssh.execCmd("head -c 300 /usr/scene/cloud/$sid.sce") }.getOrDefault("")
                        val name = Regex("\"name\":\"([^\"]+)\"").find(head)?.groupValues?.get(1) ?: sid
                        SceneCard(sid, name, true, 0, 0, hasLocal = false, hasCloud = true)
                    }

                    // 3. 双控绑定（gateway.db BindInfo）
                    val ctx = DebugAssistApp.get()
                    val local = File(ctx.cacheDir, "remote_gateway.db")
                    gwFetchFile("/root/gateway.db", local)
                    val db = android.database.sqlite.SQLiteDatabase.openDatabase(
                        local.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY
                    )
                    val binds = mutableListOf<BindCard>()
                    db.rawQuery(
                        "SELECT SrcMac, DstMac, SrcProperty, DstProperty, BindMode FROM BindInfo", null
                    ).use { c ->
                        while (c.moveToNext()) {
                            binds.add(
                                BindCard(
                                    srcMac = c.getString(0) ?: "",
                                    dstMac = c.getString(1) ?: "",
                                    srcProp = c.getString(2) ?: "",
                                    dstProp = c.getString(3) ?: "",
                                    bindMode = c.getInt(4),
                                )
                            )
                        }
                    }
                    db.close()
                    _bindCards.value = binds
                }
            } catch (e: Exception) {
                _sceneError.value = "加载失败: ${e.message}"
            } finally {
                _sceneLoading.value = false
            }
        }
    }

    // ---------------- IPK management (zigbee, SSH-based) ----------------

    private fun ipkLog(msg: String) {
        val ts = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date())
        val updated = _ipkLogs.value + "[$ts] $msg"
        _ipkLogs.value = if (updated.size > 300) updated.takeLast(300) else updated
    }

    fun listInstalledPackages() {
        viewModelScope.launch {
            _busy.value = true
            try {
                ipkLog("拉取已安装包列表...")
                val out = ssh.execCmd("opkg list-installed")
                val pkgs = out.lineSequence()
                    .map { it.trim() }
                    .filter { it.isNotBlank() && it.contains(' ') }
                    // 只显示业务包（zigbee_bridge 系列），系统包不展示
                    .filter { it.startsWith("zigbee_bridge") }
                    .map { line ->
                        val parts = line.split(" - ", limit = 2)
                        if (parts.size == 2) IpkPackage(parts[0].trim(), parts[1].trim())
                        else IpkPackage(line, "")
                    }
                    .toList()
                _ipkPackages.value = pkgs
                ipkLog("共 ${pkgs.size} 个包")
            } catch (e: Exception) {
                ipkLog("失败: ${e.message}")
            } finally {
                _busy.value = false
            }
        }
    }

    fun removePackage(pkg: String) {
        viewModelScope.launch {
            _busy.value = true
            try {
                ipkLog("卸载 $pkg ...")
                val out = ssh.execCmd("opkg remove $pkg").trim()
                ipkLog(out.ifBlank { "opkg remove $pkg 完成" })
            } catch (e: Exception) {
                ipkLog("卸载失败: ${e.message}")
            } finally {
                _busy.value = false
            }
        }
    }

    /** OpenWrt 探测：SSH 已连接时检查 opkg，识别成功则详情页显示 IPK 管理。 */
    private val _openwrtDetected = MutableStateFlow(false)
    val openwrtDetected: StateFlow<Boolean> = _openwrtDetected

    fun detectOpenwrt() {
        if (_openwrtDetected.value) return
        viewModelScope.launch {
            try {
                if (ssh.state.value != com.atlantz.debugassist.net.ssh.SshState.CONNECTED) return@launch
                val out = ssh.execCmd(
                    "cat /etc/openwrt_release 2>/dev/null | head -1; which opkg 2>/dev/null"
                ).trim()
                _openwrtDetected.value = out.contains("OpenWrt") || out.contains("/usr/bin/opkg") ||
                    out.contains("/bin/opkg")
            } catch (_: Exception) {
            }
        }
    }

    // ---------------- PLC 本地升级（ota/gateway.img 机制） ----------------

    private val _plcOtaStatus = MutableStateFlow<String?>(null)
    val plcOtaStatus: StateFlow<String?> = _plcOtaStatus

    private val _plcOtaUploaded = MutableStateFlow(false)
    val plcOtaUploaded: StateFlow<Boolean> = _plcOtaUploaded

    /**
     * 上传固件到网关 /customer/jinyun/ota/（gateway.img + update.md5）。
     * PLC 的升级由 Start.sh 在启动时执行：校验 update.md5 → 解压安装 → 清除 ota 目录与 mqtt.info。
     * 上传后需重启网关触发升级。
     */
    fun plcOtaUpload(imgFile: File, md5File: File?, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            var tftpServer: com.atlantz.debugassist.net.tftp.SimpleTftpServer? = null
            try {
                val ctx = DebugAssistApp.get()
                val tftpDir = java.io.File(ctx.cacheDir, "plc_ota").apply {
                    mkdirs(); listFiles()?.forEach { it.delete() }
                }
                // Start.sh 固定读取文件名 gateway.img / update.md5
                imgFile.copyTo(java.io.File(tftpDir, "gateway.img"), overwrite = true)
                md5File?.copyTo(java.io.File(tftpDir, "update.md5"), overwrite = true)
                val phoneIp = com.atlantz.debugassist.util.NetUtil.localIpv4Addresses().firstOrNull()
                    ?: throw IllegalStateException("手机无局域网 IP")
                val server = com.atlantz.debugassist.net.tftp.SimpleTftpServer(tftpDir, 0)
                if (!server.start()) throw IllegalStateException("TFTP 服务器启动失败")
                tftpServer = server
                val cred = settings.deviceCred(ip).first()
                    ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())

                _plcOtaStatus.value = "TFTP 传输 gateway.img (${imgFile.length() / 1024}KB) ..."
                val md5Part = if (md5File != null) "; tftp -g -r update.md5 $phoneIp ${server.localPort}" else ""
                com.atlantz.debugassist.net.telnet.TelnetSessionManager.oneShotExec(
                    ip, telnetPort(), cred.user, cred.password,
                    "mkdir -p /customer/jinyun/ota; cd /customer/jinyun/ota && " +
                        "tftp -g -r gateway.img $phoneIp ${server.localPort}$md5Part",
                    outputWaitMs = 45000, // 大固件传输时间
                )
                // 校验大小
                var remoteSize = -1L
                for (i in 1..10) {
                    kotlinx.coroutines.delay(2000)
                    val out = com.atlantz.debugassist.net.telnet.TelnetSessionManager.oneShotExec(
                        ip, telnetPort(), cred.user, cred.password,
                        "wc -c < /customer/jinyun/ota/gateway.img 2>/dev/null", outputWaitMs = 5000,
                    )?.trim() ?: ""
                    remoteSize = out.toLongOrNull() ?: -1L
                    if (remoteSize == imgFile.length()) break
                }
                if (remoteSize != imgFile.length()) {
                    throw IllegalStateException("传输不完整（远端 $remoteSize / 本地 ${imgFile.length()} 字节）")
                }
                _plcOtaStatus.value = "固件已上传到网关 /customer/jinyun/ota/（${imgFile.length() / 1024}KB）" +
                    if (md5File != null) "，含 update.md5" else "（⚠ 未传 update.md5，网关校验会失败）"
                _plcOtaUploaded.value = true
                onDone(true)
            } catch (e: Exception) {
                _plcOtaStatus.value = "上传失败: ${e.message}"
                _plcOtaUploaded.value = false
                onDone(false)
            } finally {
                tftpServer?.stop()
            }
        }
    }

    /** 重启网关触发 OTA 升级（Start.sh 检测 ota 目录的 gateway.img 后自动安装；会删除 mqtt.info）。 */
    fun plcRebootForOta() {
        viewModelScope.launch {
            val cred = settings.deviceCred(ip).first()
                ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())
            _plcOtaStatus.value = "重启网关，升级约 1-2 分钟，请等待网关重新上线..."
            com.atlantz.debugassist.net.telnet.TelnetSessionManager.oneShotExec(
                ip, telnetPort(), cred.user, cred.password, "reboot", outputWaitMs = 3000,
            )
        }
    }

    /** 最近一次成功传输到网关的 IPK 远端路径（null = 尚未传输）。 */
    private val _ipkRemotePath = MutableStateFlow<String?>(null)
    val ipkRemotePath: StateFlow<String?> = _ipkRemotePath

    /** 第一步：仅 SCP 传输 IPK 到网关 /root/，校验大小后即完成，不安装。 */
    fun transferPackage(localFile: File) {
        viewModelScope.launch {
            _busy.value = true
            try {
                val remotePath = "/root/${localFile.name}"
                ipkLog("SCP 传输 ${localFile.name} (${localFile.length() / 1024}KB) 到 $remotePath ...")
                var lastPct = 0
                ssh.scpPut(localFile, remotePath, onProgress = { sent, total ->
                    val pct = ((sent * 100) / total.coerceAtLeast(1)).toInt()
                    if (pct / 25 > lastPct / 25) {
                        lastPct = pct
                        ipkLog("传输中 $pct%（$sent / $total 字节）")
                    }
                })
                // 校验远端大小
                val remoteSize = ssh.execCmd("wc -c < '$remotePath' 2>/dev/null").trim().toLongOrNull() ?: -1L
                if (remoteSize != localFile.length()) {
                    throw IllegalStateException("传输不完整（远端 $remoteSize / 本地 ${localFile.length()} 字节）")
                }
                _ipkRemotePath.value = remotePath
                ipkLog("传输完成，校验通过（$remotePath）。点「安装」执行 opkg install。")
            } catch (e: Exception) {
                ipkLog("传输失败: ${e.message}")
            } finally {
                _busy.value = false
            }
        }
    }

    /** 第二步：对已传输的 IPK 执行 opkg install（先清 opkg 残留锁）。 */
    fun installTransferredPackage() {
        val remotePath = _ipkRemotePath.value
        if (remotePath == null) {
            ipkLog("尚未传输 IPK，请先点「传输 IPK」")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            try {
                ipkLog("执行 opkg install $remotePath ...")
                ssh.execCmd("rm -f /var/lock/opkg.lock")
                val out = ssh.execCmd("opkg install $remotePath").trim()
                ipkLog(out.ifBlank { "opkg install 完成" })
                // 安装成功后删除网关上的 ipk 文件（腾空间、避免残留）
                val del = ssh.execCmd("rm -f '$remotePath' && echo DELETED").trim()
                if (del.contains("DELETED")) {
                    ipkLog("已删除网关上的 $remotePath")
                    _ipkRemotePath.value = null
                }
            } catch (e: Exception) {
                ipkLog("安装失败: ${e.message}")
            } finally {
                _busy.value = false
            }
        }
    }

    // ---------------- live logs ----------------

    fun setLogSource(cmd: String) {
        _logSource.value = cmd
    }

    fun startLog() {
        viewModelScope.launch {
            if (!ensureTerminal()) return@launch
            if (type == GwType.PLC) telnet.send(_logSource.value) else ssh.send(_logSource.value)
        }
    }

    fun stopLog() {
        if (type == GwType.PLC) {
            stopPlcLogStream()
            return
        }
        viewModelScope.launch {
            // Ctrl-C to stop tailing
            ssh.sendRaw("\u0003")
        }
    }

    /** Save current terminal (log) content to Download/DebugAssist folder. */
    fun saveLogs() {
        viewModelScope.launch {
            _logSaving.value = true
            try {
                val ts = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US)
                    .format(java.util.Date())
                val name = "gateway_${ip.replace('.', '_')}_$ts.log"
                val text = (if (type == GwType.PLC) telnet.lines.value else ssh.lines.value)
                    .joinToString("\n") { "[${it.time}] ${it.text}" }
                val tmp = File(DebugAssistApp.get().cacheDir, "save_$name")
                tmp.writeText(text)
                val saved = saveToDownloads(name, tmp)
                _savedPath.value = saved
                tmp.delete()
            } catch (_: Exception) {
                _savedPath.value = null
            } finally {
                _logSaving.value = false
            }
        }
    }

    // ---------------- rex logs (/var/log/rex*) ----------------

    data class RexLogFile(val path: String, val sizeKb: Long, val mtime: String)

    private val _rexFiles = MutableStateFlow<List<RexLogFile>>(emptyList())
    val rexFiles: StateFlow<List<RexLogFile>> = _rexFiles

    private val _selectedRex = MutableStateFlow("")
    val selectedRex: StateFlow<String> = _selectedRex

    private val _logMode = MutableStateFlow(LogMode.REX)
    val logMode: StateFlow<LogMode> = _logMode

    enum class LogMode { REX, STARTUP }


    fun setLogMode(mode: LogMode) {
        _logMode.value = mode
    }

    /** 列出网关日志目录下的 .log 文件（活跃主文件排最前）。 */
    fun listRexLogs() {
        viewModelScope.launch {
            _busy.value = true
            try {
                val linesOut = if (type == GwType.PLC)
                    plcExecViaTerminal("ls -l --block-size=K ${logGlob()} 2>/dev/null || ls -l ${logGlob()}")
                else
                    ssh.execCmd("ls -l --block-size=K ${logGlob()} 2>/dev/null || ls -l ${logGlob()}").lines()
                if (linesOut == null) {
                    _savedPath.value = "列出日志失败: 终端未连接（请先在终端页连接）"
                    return@launch
                }
                val files = linesOut.asSequence()
                    .map { com.atlantz.debugassist.util.AnsiStripper.strip(it).trim() }
                    .filter { it.startsWith("-") }
                    .mapNotNull { line ->
                        // busybox ls -l: -rw-r--r-- 1 root root 531138 Dec 11 13:39 /path/file
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size < 9) return@mapNotNull null
                        val sizeKb = runCatching {
                            parts[4].removeSuffix("K").toLong() / 1024 + 1
                        }.getOrDefault(0)
                        RexLogFile(parts[8], sizeKb, "${parts[5]} ${parts[6]} ${parts[7]}")
                    }
                    // 活跃主文件（不带 .数字 轮转后缀）排最前
                    .sortedBy { if (Regex("\\.\\d+$").containsMatchIn(it.path)) 1 else 0 }
                    .toList()
                _rexFiles.value = files
                if (files.isNotEmpty() && _selectedRex.value.isBlank()) {
                    _selectedRex.value = files.first().path
                }
                if (_logSource.value == "logread -f" && type == GwType.PLC) {
                    _logSource.value = defaultLogSource()
                }
            } catch (e: Exception) {
                ipkLog("列出日志文件失败: ${e.message}")
                _savedPath.value = "列出日志失败: ${e.message}" // 显示在日志 Tab 供排查
            } finally {
                _busy.value = false
            }
        }
    }

    fun selectRexFile(path: String) {
        _selectedRex.value = path
    }

    /** 确保终端通道已连接（需要时自动连接并等待完成）。 */
    private suspend fun ensureTerminal(): Boolean {
        val deadline = System.currentTimeMillis() + 20_000
        connectTerminal()
        while (System.currentTimeMillis() < deadline) {
            if (type == GwType.PLC) {
                // TCP 连接后还需等 telnet 登录（用户名/密码）完成
                if (telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED &&
                    telnet.loggedIn.value
                ) return true
            } else {
                if (ssh.state.value == com.atlantz.debugassist.net.ssh.SshState.CONNECTED) return true
            }
            delay(300)
        }
        return false
    }

    /** Start tailing the selected log. PLC: standalone telnet stream; zigbee: terminal tail -f. */
    fun tailRexLog() {
        android.util.Log.i("PLC_LOG", "tailRexLog called, type=$type, selected=${_selectedRex.value}")
        if (type == GwType.PLC) {
            startPlcLogStream()
            return
        }
        viewModelScope.launch {
            if (!ensureTerminal()) {
                _savedPath.value = "实时查看失败: 请先在终端页连接 SSH"
                return@launch
            }
            ssh.send("tail -f ${_selectedRex.value}")
        }
    }

    // ---------------- PLC 独立 telnet 流式日志 ----------------

    private var plcLogStream: com.atlantz.debugassist.net.telnet.TelnetStream? = null

    private val _plcLogLines = MutableStateFlow<List<String>>(emptyList())
    val plcLogLines: StateFlow<List<String>> = _plcLogLines

    fun startPlcLogStream() {
        viewModelScope.launch {
            stopPlcLogStream()
            _plcLogLines.value = emptyList()
            val cred = settings.deviceCred(ip).first()
                ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())
            pairLog("实时日志: tail -f ${_selectedRex.value}（独立 telnet 会话）")
            plcLogStream = com.atlantz.debugassist.net.telnet.TelnetStream(
                ip, telnetPort(), cred.user, cred.password,
                "tail -f ${_selectedRex.value}",
            ) { line ->
                val updated = _plcLogLines.value + line
                _plcLogLines.value = if (updated.size > 1000) updated.takeLast(1000) else updated
            }.also { it.start() }
        }
    }

    fun stopPlcLogStream() {
        plcLogStream?.stop()
        plcLogStream = null
    }

    /** Download the selected log to the phone (SSH cat / PLC telnet base64). */
    /**
     * 保存文件到公共 Download/DebugAssist/ 文件夹（新建）。
     * Android 10+ 走 MediaStore（无需存储权限），旧版本直接写文件。
     * 返回用户可见的相对路径。
     */
    private fun openDbFile(local: File, path: String) {
        dbHandle?.close()
        dbHandle = android.database.sqlite.SQLiteDatabase.openDatabase(
            local.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY
        )
        _dbOpenFile.value = path
    }

    private fun saveToDownloads(fileName: String, source: File): String {
        val ctx = DebugAssistApp.get()
        return if (android.os.Build.VERSION.SDK_INT >= 29) {
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.Downloads.MIME_TYPE, "application/octet-stream")
                put(android.provider.MediaStore.Downloads.RELATIVE_PATH, "Download/DebugAssist")
            }
            // 同名文件先删除旧条目（MIUI 的 relative_path 带尾斜杠，按名称匹配最可靠）
            ctx.contentResolver.query(
                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                arrayOf(android.provider.MediaStore.Downloads._ID),
                "${android.provider.MediaStore.Downloads.DISPLAY_NAME}=?",
                arrayOf(fileName), null
            )?.use { cur ->
                val ids = mutableListOf<String>()
                while (cur.moveToNext()) ids.add(cur.getLong(0).toString())
                ids.forEach { id ->
                    ctx.contentResolver.delete(
                        android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        "${android.provider.MediaStore.Downloads._ID}=?", arrayOf(id)
                    )
                }
            }
            val uri = ctx.contentResolver.insert(
                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values
            ) ?: throw IllegalStateException("无法写入 Download 目录")
            ctx.contentResolver.openOutputStream(uri)?.use { out ->
                source.inputStream().use { it.copyTo(out) }
            }
            "Download/DebugAssist/$fileName"
        } else {
            val dir = java.io.File(
                android.os.Environment.getExternalStoragePublicDirectory(
                    android.os.Environment.DIRECTORY_DOWNLOADS
                ), "DebugAssist"
            ).apply { mkdirs() }
            val f = java.io.File(dir, fileName)
            source.copyTo(f, overwrite = true)
            f.absolutePath
        }
    }

    fun downloadRexLog() {
        viewModelScope.launch {
            _logSaving.value = true
            try {
                val ctx = DebugAssistApp.get()
                val base = _selectedRex.value.substringAfterLast('/')
                val ts = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(java.util.Date())
                val tmp = File(ctx.cacheDir, "dl_${base}_$ts")
                gwFetchFile(_selectedRex.value, tmp)
                val saved = saveToDownloads("${base}_$ts", tmp)
                _savedPath.value = "已下载: $saved (${tmp.length() / 1024}KB)"
            } catch (e: Exception) {
                _savedPath.value = "下载失败: ${e.message}"
            } finally {
                _logSaving.value = false
            }
        }
    }

    /** 一次下载全部 rex 日志到 Download/DebugAssist。 */
    fun downloadAllRexLogs() {
        viewModelScope.launch {
            _logSaving.value = true
            try {
                val files = _rexFiles.value
                if (files.isEmpty()) {
                    _savedPath.value = "（无日志文件，先点「刷新」）"
                    return@launch
                }
                val ctx = DebugAssistApp.get()
                val ts = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(java.util.Date())
                var ok = 0
                var lastSaved: String? = null
                for (f in files) {
                    val base = f.path.substringAfterLast('/')
                    try {
                        val tmp = File(ctx.cacheDir, "dl_${base}_$ts")
                        gwFetchFile(f.path, tmp)
                        lastSaved = saveToDownloads("${base}_$ts", tmp)
                        tmp.delete()
                        ok++
                    } catch (e: Exception) {
                        _savedPath.value = "下载 ${base} 失败: ${e.message}（已下 $ok/${files.size}）"
                    }
                }
                _savedPath.value = if (ok > 0) "已下载 $ok/${files.size} 个日志，最后: $lastSaved"
                else "全部下载失败"
            } finally {
                _logSaving.value = false
            }
        }
    }

    /**
     * Restart the zigbee service to capture its most complete startup logs.
     * WARNING: this resets the gateway's MQTT connection info — confirm first.
     * After restart, tails the freshly written rex log.
     */
    fun restartZigbeeAndCaptureLog() {
        viewModelScope.launch {
            if (type != GwType.ZIGBEE) return@launch
            _logSaving.value = true
            try {
                ssh.send("/etc/init.d/zigbee_bridge restart")
                delay(3000)
                ssh.send("tail -f /var/log/rex_gw_zbridge.log")
            } catch (e: Exception) {
                ipkLog("重启失败: ${e.message}")
            } finally {
                _logSaving.value = false
            }
        }
    }

    // ---------------- 数据库（/root 下 SQLite 文件） ----------------

    data class DbFile(val path: String, val sizeKb: Long, val mtime: String)

    data class DbTable(val name: String, val rowCount: Int)

    data class DbResult(val columns: List<String>, val rows: List<List<String>>)

    private val _dbFiles = MutableStateFlow<List<DbFile>>(emptyList())
    val dbFiles: StateFlow<List<DbFile>> = _dbFiles

    private val _dbOpenFile = MutableStateFlow<String?>(null)
    val dbOpenFile: StateFlow<String?> = _dbOpenFile

    private val _dbTables = MutableStateFlow<List<DbTable>>(emptyList())
    val dbTables: StateFlow<List<DbTable>> = _dbTables

    private val _dbSelectedTable = MutableStateFlow<String?>(null)
    val dbSelectedTable: StateFlow<String?> = _dbSelectedTable

    private val _dbRows = MutableStateFlow<DbResult?>(null)
    val dbRows: StateFlow<DbResult?> = _dbRows

    private val _dbBusy = MutableStateFlow(false)
    val dbBusy: StateFlow<Boolean> = _dbBusy

    private val _dbError = MutableStateFlow<String?>(null)
    val dbError: StateFlow<String?> = _dbError

    private var dbHandle: android.database.sqlite.SQLiteDatabase? = null

    fun listDbFiles() {
        viewModelScope.launch {
            _dbBusy.value = true
            try {
                // glob 形式使文件名自带完整路径
                val linesOut = if (type == GwType.PLC)
                    plcExecViaTerminal("ls -la ${dbGlob()} 2>/dev/null")
                else
                    ssh.execCmd("ls -la ${dbGlob()} 2>/dev/null").lines()
                if (linesOut == null) {
                    _dbError.value = "终端未连接，无法列出数据库"
                    return@launch
                }
                val files = linesOut.asSequence()
                    .map { com.atlantz.debugassist.util.AnsiStripper.strip(it).trim() }
                    .filter { it.startsWith("-") }
                    .mapNotNull { line ->
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size < 9) return@mapNotNull null
                        // busybox ls: -rw-r--r-- 1 root root 45056 Dec 11 10:42 /root/gateway.db
                        DbFile(
                            path = parts[8],
                            sizeKb = parts[4].toLongOrNull()?.div(1024)?.plus(1) ?: 0,
                            mtime = "${parts[5]} ${parts[6]} ${parts[7]}",
                        )
                    }
                    .filter { !it.path.endsWith("-wal") && !it.path.endsWith("-shm") }
                    .toList()
                _dbFiles.value = files
            } catch (e: Exception) {
                _dbError.value = "列出数据库失败: ${e.message}"
            } finally {
                _dbBusy.value = false
            }
        }
    }

    /** Download the db from the gateway and open it read-only locally. */
    fun openDb(path: String, force: Boolean = false) {
        viewModelScope.launch {
            _dbBusy.value = true
            _dbError.value = null
            try {
                val ctx = DebugAssistApp.get()
                val local = File(ctx.cacheDir, "remote_" + path.substringAfterLast('/'))
                // 缓存已有且非强制 → 直接打开，不重复下载
                if (local.exists() && local.length() > 0 && !force) {
                    openDbFile(local, path)
                    syncPlcDevicesFromDb(path, local)
                    return@launch
                }
                // 网关信息页已拉过快照且目标一致（PLC 的 lme_devices.db）→ 直接复用，不重复下载
                val snap = plcDbSnapshot
                val usingSnapshot = type == GwType.PLC &&
                    path == PLC_DEVICES_DB && snap != null && snap.exists() && snap.length() > 0
                if (!usingSnapshot) {
                    gwFetchFile(path, local)
                } else if (force) {
                    gwFetchFile(path, local)
                }
                runCatching { saveToDownloads(path.substringAfterLast('/'), local) }
                openDbFile(local, path)
                syncPlcDevicesFromDb(path, local)
                _dbOpenFile.value = path
                val tables = mutableListOf<DbTable>()
                dbHandle?.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' ORDER BY name",
                    null
                )?.use { cur ->
                    while (cur.moveToNext()) {
                        val name = cur.getString(0)
                        val count = runCatching {
                            dbHandle?.rawQuery("SELECT COUNT(*) FROM \"$name\"", null)?.use { c ->
                                if (c.moveToFirst()) c.getLong(0) else 0
                            } ?: 0
                        }.getOrDefault(0)
                        tables.add(DbTable(name, count.toInt()))
                    }
                }
                _dbTables.value = tables
                _dbSelectedTable.value = null
                _dbRows.value = null
            } catch (e: Exception) {
                _dbError.value = "打开失败: ${e.message}"
            } finally {
                _dbBusy.value = false
            }
        }
    }

    /** PLC：数据库拉到后同步更新子设备列表（文本信息阶段不拉库，点数据库时才拉）。 */
    private suspend fun syncPlcDevicesFromDb(path: String, local: File) {
        if (type != GwType.PLC || path != PLC_DEVICES_DB) return
        if (!local.exists() || local.length() <= 0) return
        plcDbSnapshot = local
        enrichPlcDevicesFromDb(local)
        com.atlantz.debugassist.net.gateway.GatewayInfoCache.plcDevices = _plcDevices.value
    }

    /** Browse a table (first 200 rows). */
    fun browseTable(name: String) {
        runDbQuery("SELECT * FROM \"$name\" LIMIT 200", name)
    }

    /** Run a read-only query entered by the user. */
    fun runUserQuery(sql: String) {
        val trimmed = sql.trim()
        if (!trimmed.startsWith("SELECT", ignoreCase = true) &&
            !trimmed.startsWith("PRAGMA", ignoreCase = true)
        ) {
            _dbError.value = "仅允许 SELECT / PRAGMA 查询（调试工具不做写操作）"
            return
        }
        runDbQuery(trimmed, null)
    }

    private fun runDbQuery(sql: String, tableName: String?) {
        viewModelScope.launch {
            val db = dbHandle ?: run {
                _dbError.value = "请先下载数据库"
                return@launch
            }
            _dbBusy.value = true
            _dbError.value = null
            try {
                db.rawQuery(sql, null).use { cur ->
                    val columns = (0 until cur.columnCount).map { cur.getColumnName(it) }
                    val rows = mutableListOf<List<String>>()
                    while (cur.moveToNext() && rows.size < 200) {
                        rows.add((0 until cur.columnCount).map { i ->
                            cur.getString(i) ?: "NULL"
                        })
                    }
                    _dbRows.value = DbResult(columns, rows)
                    _dbSelectedTable.value = tableName
                }
            } catch (e: Exception) {
                _dbError.value = "查询失败: ${e.message}"
            } finally {
                _dbBusy.value = false
            }
        }
    }

    // ---------------- 子设备配网 ----------------

    data class PairingLog(val time: String, val message: String)

    private val _pairingLogs = MutableStateFlow<List<PairingLog>>(emptyList())
    val pairingLogs: StateFlow<List<PairingLog>> = _pairingLogs

    private val _pairingSeconds = MutableStateFlow(60)
    val pairingSeconds: StateFlow<Int> = _pairingSeconds

    private fun pairLog(msg: String) {
        val ts = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date())
        val updated = _pairingLogs.value + PairingLog(ts, msg)
        _pairingLogs.value = if (updated.size > 200) updated.takeLast(200) else updated
    }



    private fun pairingCode(): String =
        if (type == GwType.PLC) "start_plc_join" else "start_zigbee_join"

    /** HTTP 8080 pairing: POST /gateway/permit/join {"time": seconds}. Verified working. */
    fun startPairingHttp() {
        viewModelScope.launch {
            pairLog("HTTP 配网: ${pairingCode()} 开窗 ${_pairingSeconds.value}s ...")
            try {
                val resp = api.postPermitJoin(_pairingSeconds.value)
                pairLog("HTTP 响应: $resp")
            } catch (e: Exception) {
                pairLog("HTTP 配网失败: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        stopPlcLogStream()
        runCatching { dbHandle?.close() }
        discovery.stop()
        super.onCleared()
    }

    fun connectMqtt() {
        viewModelScope.launch {
            mqtt.connect(ip, mqttPort, null, null)
        }
    }

    class Factory(private val ip: String, private val type: GwType) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GatewayDetailViewModel(ip, type, DebugAssistApp.get().settings) as T
    }
}
