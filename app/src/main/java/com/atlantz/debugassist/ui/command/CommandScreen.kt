package com.atlantz.debugassist.ui.command

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
import com.atlantz.debugassist.net.mqtt.MqttClientState
import com.atlantz.debugassist.net.scan.GwType
import kotlinx.coroutines.launch

// ---------------- 网关类型（网页版同款清单） ----------------

private data class GatewayTypeOpt(
    val label: String, val protocol: String, val model: String, val vendor: String,
)

/** 云端通道：网页版完整网关清单（保持不变）。 */
private val CLOUD_GATEWAY_TYPES = listOf(
    GatewayTypeOpt("PLC 网关（一代）", "plc", "zhiju.gateway.pp1", "zhiju"),
    GatewayTypeOpt("二代 PLC 中枢/从网关", "plc", "zhiju.gateway.pp2", "zhiju"),
    GatewayTypeOpt("Zigbee 网关（rg4100）", "zigbee", "rexense.gateway.rg4100_v6", "rexense"),
    GatewayTypeOpt("二代 Zigbee 中枢网关", "zigbee", "zhiju.gateway.rg002", "rexense"),
    GatewayTypeOpt("翼数蓝牙网关", "bluetooth", "zhiju.gateway.ble", "zhiju"),
    GatewayTypeOpt("WiFi 直连设备", "wifi", "", "zhiju"),
)

/** MQTT 直连通道：仅支持经 zigbee 中枢网关接入的三种。 */
private val DIRECT_GATEWAY_TYPES = listOf(
    GatewayTypeOpt("PLC 中枢网关", "plc", "zhiju.gateway.pp2", "zhiju"),
    GatewayTypeOpt("Zigbee 中枢网关", "zigbee", "zhiju.gateway.rg002", "rexense"),
    // 四寸屏本地版面板经 MQTT 接入 zigbee 中枢网关，系统内 model 为 lr10
    GatewayTypeOpt("四寸屏本地版", "panel", "zhiju.switch.lr10", "rexense"),
)

// ---------------- 子设备类型（随网关类型联动） ----------------

private data class DeviceTypeOpt(
    val label: String, val model: String, val isGateway: Boolean, val type: String,
)

private val GATEWAY_SELF = DeviceTypeOpt("网关（网关自身）", "", true, "")
private val DEVICE_CUSTOM = DeviceTypeOpt("自定义", "", false, "")

private val PLC_DEVICES = listOf(
    GATEWAY_SELF, DEVICE_CUSTOM,
    DeviceTypeOpt("PLC 一键开关", "zhiju.switch.px1k1", false, "plc"),
    DeviceTypeOpt("PLC 二键开关", "zhiju.switch.px1k2", false, "plc"),
    DeviceTypeOpt("PLC 三键开关", "zhiju.switch.px1k3", false, "plc"),
    DeviceTypeOpt("PLC 四键开关", "zhiju.switch.px1k4", false, "plc"),
)

private val ZIGBEE_DEVICES = listOf(
    GATEWAY_SELF, DEVICE_CUSTOM,
    DeviceTypeOpt("L系列一键拉斐开关", "rexense.laffey.switch1.d8", false, "switch"),
    DeviceTypeOpt("L系列二键拉斐开关", "rexense.laffey.switch2.d8", false, "switch"),
    DeviceTypeOpt("L系列三键拉斐开关", "rexense.laffey.switch3.d8", false, "switch"),
    DeviceTypeOpt("L系列四键拉斐开关", "rexense.laffey.switch4.d8", false, "switch"),
    DeviceTypeOpt("M系列一键拉斐开关", "rexense.laffey.switch1.d8b", false, "switch"),
    DeviceTypeOpt("M系列二键拉斐开关", "rexense.laffey.switch2.d8b", false, "switch"),
    DeviceTypeOpt("M系列三键拉斐开关", "rexense.laffey.switch3.d8b", false, "switch"),
    DeviceTypeOpt("M系列四键拉斐开关", "rexense.laffey.switch4.d8b", false, "switch"),
    DeviceTypeOpt("H系列一键拉斐开关", "rexense.laffey.switch1.d9", false, "switch"),
    DeviceTypeOpt("H系列二键拉斐开关", "rexense.laffey.switch2.d9", false, "switch"),
    DeviceTypeOpt("H系列三键拉斐开关", "rexense.laffey.switch3.d9", false, "switch"),
    DeviceTypeOpt("H系列四键拉斐开关", "rexense.laffey.switch4.d9", false, "switch"),
    DeviceTypeOpt("Zigbee 三合一温控器", "rexense.laffey.thermostat7.d8", false, ""),
    DeviceTypeOpt("Zigbee 空调网关", "rexense.zhonghong.airrtc.b18k", false, ""),
    DeviceTypeOpt("Zigbee 240W 灯驱", "zhiju.light.ztl24", false, "light"),
    DeviceTypeOpt("Zigbee 12W 灯驱", "zhiju.light.rhtl12", false, "light"),
    DeviceTypeOpt("Zigbee 卷帘电机x2 老版", "zhiju.curtain_motor.rhdm25", false, "curtain"),
    DeviceTypeOpt("Zigbee 卷帘电机x2 新版", "zhiju.curtain.rhdm25", false, "curtain"),
    DeviceTypeOpt("智居窗帘电机D1", "rexense.dooya.curtain.dt82tn", false, "curtain"),
)

private val WIFI_DEVICES = listOf(
    GATEWAY_SELF, DEVICE_CUSTOM,
    DeviceTypeOpt("3M 净水器", "zhiju.waterpuri.wm1", true, ""),
    DeviceTypeOpt("金云红外宝", "zhiju.ir.wm1", true, ""),
    DeviceTypeOpt("金云晾衣架", "zhiju.airer.wl1m24", true, ""),
    DeviceTypeOpt("金云门锁", "wifi_gateway", true, ""),
)

private val BT_DEVICES = listOf(
    GATEWAY_SELF, DEVICE_CUSTOM,
    DeviceTypeOpt("3M 净水器（蓝牙）", "zhiju.waterpuri.wm1", true, ""),
)

private val PANEL_DEVICES = listOf(GATEWAY_SELF, DEVICE_CUSTOM)

private fun devicesFor(protocol: String): List<DeviceTypeOpt> = when (protocol) {
    "plc" -> PLC_DEVICES
    "zigbee" -> ZIGBEE_DEVICES
    "wifi" -> WIFI_DEVICES
    "bluetooth" -> BT_DEVICES
    "panel" -> PANEL_DEVICES
    else -> listOf(GATEWAY_SELF, DEVICE_CUSTOM)
}

// ---------------- 命令（新增命令在此追加 + genCommand 分支） ----------------

private data class CommandDef(val name: String, val key: String)

private val COMMANDS = listOf(
    CommandDef("OTA 升级", "ota"),
    CommandDef("设备重命名", "rename"),
    CommandDef("查询子设备版本", "query.ota_version"),
    CommandDef("场景添加", "scene.add"),
    CommandDef("场景删除", "scene.remove"),
    CommandDef("删除双控", "double.remove"),
    CommandDef("查询网关设备列表", "child_list"),
    CommandDef("配网", "pairing"),
)

// ---------------- 通用只读下拉 ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { i, opt ->
                DropdownMenuItem(
                    text = { Text(opt, style = MaterialTheme.typography.bodySmall) },
                    onClick = { onSelect(i); expanded = false },
                )
            }
        }
    }
}

@Composable
fun CommandScreen() {
    val registry = GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()
    val models by registry.models.collectAsState()
    val sessions by registry.sessions.collectAsState()

    val wrapper = remember { com.atlantz.debugassist.net.mqtt.MqttClientWrapper() }
    val mqttState by wrapper.state.collectAsState()
    val messages by wrapper.messages.collectAsState()
    val scope = rememberCoroutineScope()

    // ---- 四个下拉 ----
    var cmdIdx by rememberSaveable { mutableStateOf(6) } // 默认查询网关设备列表
    val cmd = COMMANDS[cmdIdx]
    var gwIdx by rememberSaveable { mutableStateOf(-1) } // -1 = 未选
    var devIdx by rememberSaveable { mutableStateOf(0) } // 默认网关自身
    var channel by rememberSaveable { mutableStateOf("formal") }
    // 网关类型清单按通道切换：云端=网页版全量，直连=三种中枢/面板
    val activeGwTypes = if (channel == "local") DIRECT_GATEWAY_TYPES else CLOUD_GATEWAY_TYPES
    if (gwIdx >= activeGwTypes.size) gwIdx = 0
    val gwType = activeGwTypes.getOrNull(gwIdx)
    val devices = devicesFor(gwType?.protocol ?: "")
    if (devIdx >= devices.size) devIdx = 0
    // 配网 / 查询设备列表是网关级命令：目标锁定网关自身
    val gatewayOnlyCmd = cmd.key == "pairing" || cmd.key == "child_list"
    if (gatewayOnlyCmd) devIdx = 0
    val devType = devices.getOrNull(devIdx) ?: GATEWAY_SELF

    // ---- 参数 ----
    var gwMac by rememberSaveable { mutableStateOf("") }
    var subMac by rememberSaveable { mutableStateOf("") }
    var subModelCustom by rememberSaveable { mutableStateOf("") }
    var customType by rememberSaveable { mutableStateOf("") }
    var renameName by rememberSaveable { mutableStateOf("") }
    var renameRoom by rememberSaveable { mutableStateOf("") }
    var fwUrl by rememberSaveable { mutableStateOf("") }
    var fwVersion by rememberSaveable { mutableStateOf("2.0.0") }
    var sceneId by rememberSaveable { mutableStateOf("") }
    var sceneName by rememberSaveable { mutableStateOf("") }
    var sceneCond by rememberSaveable { mutableStateOf("and") }
    var sceneEntries by rememberSaveable { mutableStateOf("") }
    var removeId by rememberSaveable { mutableStateOf("") }
    // 场景删除：从中枢网关拉取场景列表（下拉选择 + 显示名称）
    var gwScenes by remember { mutableStateOf(listOf<com.atlantz.debugassist.net.gateway.GwScene>()) }
    var gwSceneName by rememberSaveable { mutableStateOf("") }
    var gwSceneLoading by rememberSaveable { mutableStateOf(false) }
    var gwSceneHint by rememberSaveable { mutableStateOf("") }

    fun loadGatewayScenes() {
        val hubIp = registry.sessions.value
            .firstOrNull { it.type == GwType.ZIGBEE }?.ip
        if (hubIp == null) {
            gwSceneHint = "未连接 zigbee 中枢网关，先在扫描页连接"; return
        }
        scope.launch {
            gwSceneLoading = true; gwSceneHint = "加载场景列表..."
            try {
                val list = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    com.atlantz.debugassist.net.gateway.GatewayApiClient(hubIp, 8080).fetchScenes()
                }
                gwScenes = list
                gwSceneHint = "共 ${list.size} 个场景"
            } catch (e: Exception) {
                gwSceneHint = "加载失败: ${e.message}"
            } finally {
                gwSceneLoading = false
            }
        }
    }
    var joinSeconds by rememberSaveable { mutableStateOf("60") }
    // 选网关类型时，自动从已连接网关里匹配 MAC（可直接改）
    val matchedMac = remember(gwIdx, clientIds, models) {
        if (gwType == null) "" else
            clientIds.entries.firstOrNull { (ip, mac) -> models[ip] == gwType.model }?.value ?: ""
    }
    LaunchedEffect(matchedMac) {
        if (matchedMac.isNotBlank()) gwMac = matchedMac
    }
    // 选了场景删除命令 + 直连通道 → 自动加载中枢网关场景列表
    LaunchedEffect(cmd.key, channel) {
        if (cmd.key == "scene.remove" && channel == "local" && gwScenes.isEmpty()) loadGatewayScenes()
    }

    val isGatewayTarget = devType.isGateway
    val devTag = if (devType.label == "自定义") customType else devType.type
    val zigbeeProto = gwType?.protocol == "zigbee"

    var topic by rememberSaveable { mutableStateOf("") }
    var payload by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }

    // ---- 空调网关：子设备多选（从中枢设备列表拉取，下发时逐台发送） ----
    val isAcGateway = devType.label.contains("空调网关") && !devType.isGateway
    var acDevices by remember { mutableStateOf(listOf<Pair<String, String>>()) } // (显示名, MAC)
    var acLoading by rememberSaveable { mutableStateOf(false) }
    var acHint by rememberSaveable { mutableStateOf("") }
    var selectedAcMacs by remember { mutableStateOf(setOf<String>()) }
    var showAcDialog by remember { mutableStateOf(false) }

    fun loadAcDevices() {
        val hubIp = registry.sessions.value
            .firstOrNull { it.type == GwType.ZIGBEE }?.ip
        if (hubIp == null) {
            acHint = "未连接 zigbee 中枢网关，先在扫描页连接"; return
        }
        scope.launch {
            acLoading = true; acHint = "加载中枢设备列表..."
            try {
                val list = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val api = com.atlantz.debugassist.net.gateway.GatewayApiClient(hubIp, 8080)
                    api.fetchOverview().devices
                }
                val ac = list.filter { (it.productName + it.displayName).contains("空调") }
                // 空调相关优先；没有匹配则展示全部子设备供挑选
                acDevices = (if (ac.isNotEmpty()) ac else list).map {
                    (it.displayName.ifBlank { it.productName }) to it.deviceName
                }
                acHint = if (ac.isNotEmpty()) "共 ${ac.size} 台空调设备"
                    else "（无名称含「空调」的子设备，已展示全部 ${list.size} 台）"
            } catch (e: Exception) {
                acHint = "加载失败: ${e.message}"
            } finally {
                acLoading = false
            }
        }
    }
    LaunchedEffect(isAcGateway, gwMac) {
        if (isAcGateway && gwMac.isNotBlank() && acDevices.isEmpty()) loadAcDevices()
    }

    fun genCommand() {
        val gt = gwType ?: run { status = "请选择网关类型"; return }
        val mac = gwMac.trim().uppercase()
        if (mac.isBlank()) { status = "请填写网关 MAC（已连接的网关会自动带出）"; return }
        val targetMac = if (isGatewayTarget) mac else subMac.trim().uppercase()
        val targetModel = if (isGatewayTarget) gt.model
            else if (devType.label == "自定义") subModelCustom else devType.model
        // zhiju.switch.lr10（四寸屏本地版）经 MQTT 直连中枢网关，无父设备
        val parent = if (isGatewayTarget || targetModel == "zhiju.switch.lr10") "" else mac
        if (!isGatewayTarget && (targetMac.isBlank() || targetModel.isBlank())) {
            status = "请填写子设备 MAC（自定义类型还需子设备 model）"; return
        }
        val ts = System.currentTimeMillis().toString()
        var controlType = "control.func"
        val data = linkedMapOf<String, Any>(
            "deviceId" to targetMac,
            "model" to targetModel,
            "parentDeviceId" to parent,
        )
        when (cmd.key) {
            "rename" -> {
                if (renameName.isBlank() && renameRoom.isBlank()) {
                    status = "设备名称与房间名称至少填一个"; return
                }
                if (renameRoom.isNotBlank()) data["room"] = renameRoom
                if (renameName.isNotBlank()) data["name"] = renameName
                data["value"] = ""
                data["code"] = "rename"
            }
            "query.ota_version" -> {
                controlType = "query.ota_version"
                data["code"] = "ota_version"
                data["value"] = devTag
            }
            "ota" -> {
                if (fwUrl.isBlank()) { status = "固件下载地址不能为空"; return }
                controlType = "ota"
                data["value"] = fwUrl.trim().replace("https://", "http://")
                data["code"] = "firmwareUrl"
                data["type"] = devTag
                if (zigbeeProto) data["version"] = fwVersion
            }
            "scene.add" -> {
                if (sceneId.isBlank() || sceneName.isBlank()) {
                    status = "场景 ID 与场景名称不能为空"; return
                }
                data.clear()
                data["condition"] = sceneCond
                data["name"] = sceneName
                data["sceneId"] = sceneId
                val entries = runCatching { org.json.JSONArray(sceneEntries.ifBlank { "[]" }) }
                    .getOrNull() ?: run { status = "launch/action JSON 格式错误"; return }
                data["launch"] = entries
                data["action"] = entries
                data["time"] = org.json.JSONObject().put("before", "23:59").put("after", "0:0")
                controlType = "scene.config"
            }
            "scene.remove" -> {
                if (removeId.isBlank()) { status = "场景 ID 不能为空"; return }
                data.clear(); data["code"] = "identify"; data["value"] = removeId
                controlType = "scene.remove.config"
            }
            "double.remove" -> {
                if (removeId.isBlank()) { status = "双控 ID 不能为空"; return }
                data.clear(); data["code"] = "identify"; data["value"] = removeId
                controlType = "double.remove.config"
            }
            "child_list" -> {
                // data[0] 保留网关自身 deviceId/model/parentDeviceId，补 code 即查询子设备
                data["code"] = "child_list"
            }
            "pairing" -> {
                data.clear()
                data["model"] = gt.model
                data["parentDeviceId"] = ""
                data["deviceId"] = mac
                data["code"] = if (gt.protocol == "plc") "start_plc_join" else "start_zigbee_join"
                data["value"] = org.json.JSONObject()
                    .put("join_second", (joinSeconds.toIntOrNull() ?: 60).toString())
            }
        }
        // 所有命令统一带设备身份字段（部分分支 data.clear() 后在此补齐）：
        // deviceId=网关 MAC、model=网关 model（zhiju.gateway.rg002 等）、parentDeviceId 为空
        if (!data.containsKey("deviceId")) data["deviceId"] = mac
        if (!data.containsKey("model")) data["model"] = gt.model
        if (!data.containsKey("parentDeviceId")) data["parentDeviceId"] = ""
        val message = org.json.JSONObject().apply {
            put("controlType", controlType)
            put("data", org.json.JSONArray().put(org.json.JSONObject(data)))
            put("flowDirection", "0")
            put("messageType", "")
            put("sequence", ts + "000")
            put("timestamp", ts)
            put("vendor", gt.vendor)
            put("version", "2.0")
        }
        topic = "${gt.vendor}/${gt.model.replace(".", "_")}/$mac/command/down"
        payload = message.toString()
        status = "命令已生成（${cmd.name} → ${if (isGatewayTarget) "网关" else targetMac}）"
    }

    fun send() {
        if (topic.isBlank() || payload.isBlank()) { status = "请先生成命令"; return }
        val gt = gwType ?: run { status = "请选择网关类型"; return }
        val mac = gwMac.trim().uppercase()
        // 直连 = 一律走中枢网关本地 broker（含 zigbee 网关自身命令）
        if (channel == "local") {
            // PLC / 四寸屏：经 MQTT 接在 zigbee 中枢网关上，命令发中枢 broker 按 topic 路由
            val ip = registry.sessions.value
                .firstOrNull { it.type == GwType.ZIGBEE }?.ip
                ?: (com.atlantz.debugassist.util.NetUtil.localIpv4Addresses().firstOrNull()
                    ?.substringBeforeLast('.') ?: "192.168.31") + ".201"
            val acTargets = selectedAcMacs.toList()
            scope.launch {
                status = "连接中枢网关 broker $ip:1883 ..."
                val w = com.atlantz.debugassist.net.gateway.HubMqttConnection.ensure(ip)
                if (w == null) {
                    status = "连接网关 broker 失败"; return@launch
                }
                if (isAcGateway && acTargets.size > 1) {
                    // 空调多选：逐台替换子设备 MAC 生成并下发
                    var ok = 0
                    acTargets.forEach { m ->
                        subMac = m
                        genCommand()
                        if (topic.isNotBlank()) {
                            w.publishRaw(topic, payload, qos = 1); ok++
                        }
                    }
                    status = "已逐台下发 $ok/${acTargets.size} 台空调设备"
                } else {
                    w.publishRaw(topic, payload, qos = 1)
                    status = "已发布到网关 broker $ip:1883 → $topic"
                }
            }
        } else {
            // 云端 HTTP API（网页版同款）：POST {clientId, topic, message}
            // 云端-测试 通道用测试环境 API，其余用正式
            val urlStr = if (channel == "test")
                "https://platform-test.ikingcity.com/api/v2/mqtt/cmd/send"
            else
                "https://platform.ikingcity.com/api/v2/mqtt/cmd/send"
            val acTargets = selectedAcMacs.toList()
            scope.launch {
                status = "云端下发中（$urlStr）..."
                if (isAcGateway && acTargets.size > 1) {
                    var ok = 0
                    acTargets.forEach { m ->
                        subMac = m
                        genCommand()
                        if (topic.isBlank()) return@forEach
                        val r = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            runCatching {
                                val body = org.json.JSONObject()
                                    .put("clientId", mac)
                                    .put("topic", topic)
                                    .put("message", payload)
                                val conn = java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection
                                conn.requestMethod = "POST"; conn.doOutput = true
                                conn.setRequestProperty("Content-Type", "application/json")
                                conn.connectTimeout = 10000
                                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                                conn.inputStream.bufferedReader().readText()
                            }.getOrElse { "ERR:${it.message}" }
                        }
                        if (!r.startsWith("ERR")) ok++
                    }
                    status = "云端已逐台下发 $ok/${acTargets.size} 台空调设备"
                } else {
                val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching {
                        val body = org.json.JSONObject()
                            .put("clientId", mac)
                            .put("topic", topic)
                            .put("message", payload)
                        val conn = java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection
                        conn.requestMethod = "POST"
                        conn.doOutput = true
                        conn.setRequestProperty("Content-Type", "application/json")
                        conn.connectTimeout = 10000
                        conn.outputStream.use { it.write(body.toString().toByteArray()) }
                        val code = conn.responseCode
                        val resp = (if (code in 200..299) conn.inputStream else conn.errorStream)
                            ?.bufferedReader()?.readText() ?: ""
                        "HTTP $code ${resp.take(200)}"
                    }.getOrElse { "发送失败: ${it.message}" }
                }
                status = "云端下发结果：$result"
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "命令下发：命令 + 环境 + 网关类型 + 子设备类型，topic/payload 自动生成。",
            style = MaterialTheme.typography.titleMedium,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectField(
                    label = "命令",
                    selected = cmd.name,
                    options = COMMANDS.map { it.name },
                    onSelect = { cmdIdx = it },
                )
                SelectField(
                    label = "网关类型",
                    selected = gwType?.label ?: "请选择网关",
                    options = activeGwTypes.map { it.label },
                    onSelect = {
                        gwIdx = it
                        devIdx = 0
                    },
                )
                if (gwType != null) {
                    if (!gatewayOnlyCmd) {
                        SelectField(
                            label = "子设备类型（${gwType.label}）",
                            selected = devType.label,
                            options = devices.map { it.label },
                            onSelect = { devIdx = it },
                        )
                    }
                    if (channel == "local") {
                        // 直连通道：model 随网关类型自动填充
                        OutlinedTextField(
                            value = gwType?.model ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Model 号（随网关类型自动填充）") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        // MAC 下拉按所选网关类型过滤，保证 topic model 与 MAC 匹配
                        val macFilter = when (gwType?.protocol) {
                            "plc" -> GwType.PLC
                            "zigbee" -> GwType.ZIGBEE
                            else -> null // 四寸屏（panel）：无已知会话类型的设备
                        }
                        val macOptions = clientIds.mapNotNull { (ip, mac) ->
                            val sessionType = sessions.firstOrNull { it.ip == ip }?.type
                            val match = when (macFilter) {
                                GwType.PLC -> sessionType == GwType.PLC
                                GwType.ZIGBEE -> sessionType == GwType.ZIGBEE
                                else -> sessionType == null || sessionType == GwType.GENERIC
                            }
                            if (match) "$mac（$ip）" else null
                        }
                        if (macOptions.isEmpty()) {
                            Text(
                                "（无匹配的网关 MAC：确认网关类型选对、且已在扫描页连接该网关）",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        SelectField(
                            label = "网关 MAC 地址",
                            selected = gwMac.ifBlank { "请选择 MAC" },
                            options = macOptions,
                            onSelect = { i ->
                                val entry = macOptions.getOrNull(i)?.substringBefore("（")
                                if (entry != null) gwMac = entry.uppercase()
                            },
                        )
                    } else {
                        OutlinedTextField(
                            value = gwMac,
                            onValueChange = { gwMac = it },
                            label = { Text("网关 MAC 地址") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    }
                    if (!devType.isGateway) {
                        if (isAcGateway) {
                            // 空调网关：多选多个空调设备（从中枢设备列表拉取）
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Button(onClick = { showAcDialog = true }, enabled = !acLoading) {
                                    Text(if (selectedAcMacs.isEmpty()) "选择空调设备" else "已选 ${selectedAcMacs.size} 台")
                                }
                                OutlinedButton(onClick = { loadAcDevices() }, enabled = !acLoading) {
                                    Text(if (acLoading) "加载中..." else "重新加载")
                                }
                            }
                            if (acHint.isNotBlank()) {
                                Text(acHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                            if (selectedAcMacs.isNotEmpty()) {
                                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                                androidx.compose.foundation.layout.FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    selectedAcMacs.forEach { m ->
                                        FilterChip(
                                            selected = true,
                                            onClick = { selectedAcMacs = selectedAcMacs - m },
                                            label = { Text(m.takeLast(6), style = MaterialTheme.typography.labelSmall) },
                                        )
                                    }
                                }
                                Text(
                                    "下发时逐台发送到每个选中的空调设备",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                        } else OutlinedTextField(
                            value = subMac,
                            onValueChange = { subMac = it },
                            label = { Text("子设备 MAC 地址") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        if (devType.label == "自定义") {
                            OutlinedTextField(
                                value = subModelCustom,
                                onValueChange = { subModelCustom = it },
                                label = { Text("子设备 model") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                            )
                        }
                    }
                }

                // 命令参数
                if (cmd.key == "rename" && gwType != null) {
                    OutlinedTextField(
                        value = renameName, onValueChange = { renameName = it },
                        label = { Text("设备名称（二选一）") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    OutlinedTextField(
                        value = renameRoom, onValueChange = { renameRoom = it },
                        label = { Text("房间名称（二选一）") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                }
                if ((cmd.key == "query.ota_version" || cmd.key == "ota") && gwType != null &&
                    !devType.isGateway && devType.label == "自定义"
                ) {
                    OutlinedTextField(
                        value = customType, onValueChange = { customType = it },
                        label = { Text("设备类型 type（如 switch/light/curtain）") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                }
                if (cmd.key == "ota" && gwType != null) {
                    OutlinedTextField(
                        value = fwUrl, onValueChange = { fwUrl = it },
                        label = { Text("固件下载地址 firmwareUrl") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    if (zigbeeProto) {
                        OutlinedTextField(
                            value = fwVersion, onValueChange = { fwVersion = it },
                            label = { Text("固件版本号（zigbee）") }, modifier = Modifier.width(200.dp), singleLine = true,
                        )
                    }
                }
                if (cmd.key == "scene.add" && gwType != null) {
                    OutlinedTextField(
                        value = sceneId, onValueChange = { sceneId = it },
                        label = { Text("场景 ID scene_id") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    OutlinedTextField(
                        value = sceneName, onValueChange = { sceneName = it },
                        label = { Text("场景名称 name") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("and", "or").forEach { c ->
                            FilterChip(selected = sceneCond == c, onClick = { sceneCond = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(
                        value = sceneEntries, onValueChange = { sceneEntries = it },
                        label = { Text("launch/action JSON（同数组同时用于两者）") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if ((cmd.key == "scene.remove" || cmd.key == "double.remove") && gwType != null) {
                    if (cmd.key == "scene.remove") {
                        // 场景删除：场景 ID 从中枢网关拉取（下拉选择，显示名称）
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            SelectField(
                                label = "场景 ID（从网关获取）",
                                selected = if (removeId.isBlank()) "请选择场景"
                                    else "$gwSceneName（…${removeId.takeLast(6)}）",
                                options = gwScenes.map { "${it.name}（…${it.sceneId.takeLast(6)}）" },
                                onSelect = { i ->
                                    val sc = gwScenes.getOrNull(i)
                                    if (sc != null) {
                                        removeId = sc.sceneId
                                        gwSceneName = sc.name
                                    }
                                },
                            )
                            OutlinedButton(onClick = { loadGatewayScenes() }, enabled = !gwSceneLoading) {
                                Text(if (gwSceneLoading) "加载中..." else "加载场景")
                            }
                        }
                        if (gwSceneHint.isNotBlank()) {
                            Text(gwSceneHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        }
                    } else OutlinedTextField(
                        value = removeId, onValueChange = { removeId = it },
                        label = { Text("双控 ID identify") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                }
                if (cmd.key == "pairing" && gwType != null) {
                    OutlinedTextField(
                        value = joinSeconds, onValueChange = { joinSeconds = it.filter { ch -> ch.isDigit() } },
                        label = { Text("组网时长(秒)") }, modifier = Modifier.width(140.dp), singleLine = true,
                    )
                }
            }
        }

        // 下发通道 + 按钮
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("下发通道", style = MaterialTheme.typography.titleSmall)
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf("local" to "直连网关(实验)", "formal" to "云端-正式(推荐)", "test" to "云端-测试")
                        .forEach { (k, label) ->
                            FilterChip(selected = channel == k, onClick = {
                                channel = k
                                gwIdx = 0
                                devIdx = 0
                            }, label = { Text(label) })
                        }
                }
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Button(onClick = { genCommand() }) { Text("生成命令") }
                    Button(
                        onClick = { send() },
                        enabled = topic.isNotBlank() && (channel != "local" || mqttState != MqttClientState.CONNECTING),
                    ) { Text(if (channel == "local") "直连下发" else "云端下发") }
                }
                if (showAcDialog) {
                    AcSelectDialog(
                        devices = acDevices,
                        selected = selectedAcMacs,
                        onConfirm = { selectedAcMacs = it },
                        onDismiss = { showAcDialog = false },
                    )
                }
                if (topic.isNotBlank()) {
                    Text(
                        "Topic\n$topic",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        "Payload\n${payload.take(400)}${if (payload.length > 400) "…" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                    )
                }
                if (status.isNotBlank()) {
                    Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (messages.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("网关上报（最近 ${messages.size} 条）", style = MaterialTheme.typography.labelMedium)
                    messages.takeLast(5).reversed().forEach { m ->
                        Text(
                            "↓ ${m.topic}\n${m.payload.take(160)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
    }
}

/** 空调设备多选弹窗：从已加载的中枢设备列表勾选多台，确定后加入已选集合。 */
@Composable
private fun AcSelectDialog(
    devices: List<Pair<String, String>>,
    selected: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var picked by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(selected)
    }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择空调设备（${picked.size} 台）") },
        text = {
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                devices.forEach { (name, mac) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(
                            checked = mac in picked,
                            onCheckedChange = {
                                picked = if (it) picked + mac else picked - mac
                            },
                        )
                        Column {
                            Text(name, style = MaterialTheme.typography.bodySmall)
                            Text(
                                mac,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(picked); onDismiss() }) { Text("确定") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("取消") }
        },
    )
}
