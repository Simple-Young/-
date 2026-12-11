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

    val ssh = SshSessionManager()
    val telnet = TelnetSessionManager()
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

    private val _overview = MutableStateFlow<com.atlantz.debugassist.net.gateway.GatewayOverview?>(null)
    val overview: StateFlow<com.atlantz.debugassist.net.gateway.GatewayOverview?> = _overview

    private val _overviewError = MutableStateFlow<String?>(null)
    val overviewError: StateFlow<String?> = _overviewError

    private val _overviewLoading = MutableStateFlow(false)
    val overviewLoading: StateFlow<Boolean> = _overviewLoading

    fun fetchOverview() {
        viewModelScope.launch {
            _overviewLoading.value = true
            _overviewError.value = null
            try {
                _overview.value = api.fetchOverview()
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
            }

            val cred = settings.deviceCred(ip).first()
                ?: SettingsRepository.DeviceCred(ip, defaultUser(), defaultPassword())

            when (type) {
                GwType.PLC -> {
                    telnet.connect(ip, telnetPort())
                    if (telnet.state.value == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED) {
                        settings.saveDeviceCred(ip, cred.user, cred.password)
                        delay(1000)
                        telnet.send(cred.user)
                        delay(800)
                        if (cred.password.isNotBlank()) telnet.send(cred.password)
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

    fun installPackage(localFile: File) {
        viewModelScope.launch {
            _busy.value = true
            try {
                val remotePath = "/tmp/${localFile.name}"
                ipkLog("上传 ${localFile.name} (${localFile.length() / 1024}KB) 到 $remotePath ...")
                // Gateways run dropbear without SFTP; stream via exec stdin instead.
                ssh.execWithStdin("cat > '$remotePath'", localFile.readBytes())
                ipkLog("上传完成，执行 opkg install ...")
                val out = ssh.execCmd("opkg install $remotePath").trim()
                ipkLog(out.ifBlank { "opkg install 完成" })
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
            if (type == GwType.PLC) telnet.send(_logSource.value) else ssh.send(_logSource.value)
        }
    }

    fun stopLog() {
        viewModelScope.launch {
            // Ctrl-C to stop tailing
            if (type == GwType.PLC) telnet.sendRaw("\u0003") else ssh.sendRaw("\u0003")
        }
    }

    /** Save current terminal (log) content to a timestamped file in app storage. */
    fun saveLogs() {
        viewModelScope.launch {
            _logSaving.value = true
            try {
                val ctx = DebugAssistApp.get()
                val dir = ctx.getExternalFilesDir("logs") ?: ctx.filesDir
                val ts = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US)
                    .format(java.util.Date())
                val f = File(dir, "gateway_${ip.replace('.', '_')}_$ts.log")
                val text = (if (type == GwType.PLC) telnet.lines.value else ssh.lines.value)
                    .joinToString("\n") { "[${it.time}] ${it.text}" }
                f.writeText(text)
                _savedPath.value = f.absolutePath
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

    private val _selectedRex = MutableStateFlow("/var/log/rex_gw_zbridge.log")
    val selectedRex: StateFlow<String> = _selectedRex

    private val _logMode = MutableStateFlow(LogMode.REX)
    val logMode: StateFlow<LogMode> = _logMode

    enum class LogMode { REX, STARTUP }


    fun setLogMode(mode: LogMode) {
        _logMode.value = mode
    }

    /** List /var/log/rex* files (newest first). */
    fun listRexLogs() {
        viewModelScope.launch {
            _busy.value = true
            try {
                val out = ssh.execCmd("ls -l --block-size=K /var/log/rex* 2>/dev/null || ls -l /var/log/rex*")
                val files = out.lineSequence()
                    .map { it.trim() }
                    .filter { it.contains("rex") }
                    .mapNotNull { line ->
                        // busybox ls -l: -rw-r--r-- 1 root root 531138 Dec 11 13:39 file
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size < 9) return@mapNotNull null
                        val sizeKb = runCatching {
                            parts[4].removeSuffix("K").toLong() / 1024 + 1
                        }.getOrDefault(0)
                        RexLogFile(parts[8], sizeKb, "${parts[5]} ${parts[6]} ${parts[7]}")
                    }
                    .sortedByDescending { it.path }
                    .toList()
                _rexFiles.value = files
                if (files.isNotEmpty() && _selectedRex.value.isBlank()) {
                    _selectedRex.value = files.first().path
                }
            } catch (e: Exception) {
                ipkLog("列出 rex 日志失败: ${e.message}")
            } finally {
                _busy.value = false
            }
        }
    }

    fun selectRexFile(path: String) {
        _selectedRex.value = path
    }

    /** Start tailing the selected rex log in the terminal area. */
    fun tailRexLog() {
        viewModelScope.launch {
            if (type == GwType.PLC) telnet.send("tail -f ${_selectedRex.value}")
            else ssh.send("tail -f ${_selectedRex.value}")
        }
    }

    /** Download the selected rex log to the phone (exec cat; dropbear has no SFTP). */
    fun downloadRexLog() {
        viewModelScope.launch {
            _logSaving.value = true
            try {
                val ctx = DebugAssistApp.get()
                val dir = ctx.getExternalFilesDir("logs") ?: ctx.filesDir
                val base = _selectedRex.value.substringAfterLast('/')
                val ts = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(java.util.Date())
                val f = File(dir, "${base}_$ts")
                ssh.fetchFile(_selectedRex.value, f)
                _savedPath.value = "已下载: ${f.absolutePath} (${f.length() / 1024}KB)"
            } catch (e: Exception) {
                _savedPath.value = "下载失败: ${e.message}"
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
                // glob form so filenames carry the full /root/ path
                val out = ssh.execCmd("ls -la /root/*.db /root/database* 2>/dev/null")
                val files = out.lineSequence()
                    .map { com.atlantz.debugassist.util.AnsiStripper.strip(it).trim() }
                    .filter { it.startsWith("-") && it.contains("/root/") }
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
    fun openDb(path: String) {
        viewModelScope.launch {
            _dbBusy.value = true
            _dbError.value = null
            try {
                val ctx = DebugAssistApp.get()
                val local = File(ctx.cacheDir, "remote_" + path.substringAfterLast('/'))
                ssh.fetchFile(path, local)
                dbHandle?.close()
                dbHandle = android.database.sqlite.SQLiteDatabase.openDatabase(
                    local.path, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY
                )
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

    private val _pairingMethod = MutableStateFlow("zigbee")
    val pairingMethod: StateFlow<String> = _pairingMethod

    private val _pairingSeconds = MutableStateFlow(60)
    val pairingSeconds: StateFlow<Int> = _pairingSeconds

    private var pairingMqttTopic: String? = null // auto-built from UDP heartbeat info

    fun setPairingMethod(m: String) {
        _pairingMethod.value = m
    }

    fun setPairingSeconds(s: Int) {
        _pairingSeconds.value = s.coerceIn(10, 600)
    }

    fun setPairingMqttTopic(topic: String?) {
        pairingMqttTopic = topic?.takeIf { it.isNotBlank() }
    }

    private fun pairLog(msg: String) {
        val ts = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date())
        val updated = _pairingLogs.value + PairingLog(ts, msg)
        _pairingLogs.value = if (updated.size > 200) updated.takeLast(200) else updated
    }

    private fun pairingCode(): String =
        if (_pairingMethod.value == "plc") "start_plc_join" else "start_zigbee_join"

    private fun buildPairingJson(): String {
        val info = _gwInfo.value
        val model = info?.model ?: "zhiju.gateway.rg002"
        val deviceId = info?.deviceId ?: info?.mac ?: ip
        val ts = System.currentTimeMillis()
        val body = org.json.JSONObject().apply {
            put("version", "2.0")
            put("flowDirection", "0")
            put("controlType", "control.func")
            put("messageType", "")
            put("vendor", "rexense")
            put("timestamp", ts.toString())
            // Per protocol spec: sequence = timestamp * 1000
            put("sequence", (ts * 1000).toString())
            put(
                "data",
                org.json.JSONArray().put(
                    org.json.JSONObject().apply {
                        put("model", model)
                        put("parentDeviceId", "")
                        put("deviceId", deviceId)
                        put("code", pairingCode())
                        put("value", org.json.JSONObject().put("join_second", _pairingSeconds.value))
                    }
                )
            )
        }
        return body.toString()
    }

    /** HTTP 8080 pairing: POST /gateway/permit/join {"time": seconds}. Verified working. */
    fun startPairingHttp() {
        viewModelScope.launch {
            pairLog("HTTP 配网: ${pairingCode()} 开窗 ${_pairingSeconds.value}s ...")
            try {
                val client = api
                val resp = client.postPermitJoin(_pairingSeconds.value)
                pairLog("HTTP 响应: $resp")
            } catch (e: Exception) {
                pairLog("HTTP 配网失败: ${e.message}")
            }
        }
    }

    /** MQTT pairing: publish control.func join command to the gateway message topic. */
    fun startPairingMqtt() {
        viewModelScope.launch {
            val payload = buildPairingJson()
            val info = _gwInfo.value
            val modelSnake = (info?.model ?: "zhiju.gateway.rg002").replace(".", "_")
            val deviceId = info?.deviceId ?: ip
            val topic = pairingMqttTopic ?: "rexense/$modelSnake/$deviceId/message/up"
            pairLog("MQTT 配网: 发布 ${pairingCode()} 到 [$topic]")
            pairLog("payload: ${payload.take(220)}")
            val connected = mqtt.ensureConnected(ip, mqttPort())
            if (connected) {
                mqtt.publishRaw(topic, payload, qos = 0)
                pairLog("已发布。组网窗口 ${_pairingSeconds.value}s，期间将子设备进入配对模式即可")
            } else {
                pairLog("MQTT 连接失败，无法下发")
            }
        }
    }

    override fun onCleared() {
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
