package com.atlantz.debugassist.ui.command

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
import com.atlantz.debugassist.net.mqtt.MqttClientState
import com.atlantz.debugassist.net.scan.GwType
import kotlinx.coroutines.launch

// ---------------- 命令定义（新增命令在此追加一项 + buildCommand 分支） ----------------

private data class CommandDef(
    val name: String,          // UI 显示名
    val key: String,           // 内部标识
    val needsTarget: Boolean = false,   // 需要选择 网关/子设备 目标
    val needsSubDevice: Boolean = false,
)

private val COMMANDS = listOf(
    CommandDef("查询网关设备列表", "child_list"),
    CommandDef("设备重命名", "rename", needsTarget = true),
    CommandDef("查询子设备版本", "query.ota_version", needsTarget = true, needsSubDevice = true),
    CommandDef("OTA 升级", "ota", needsTarget = true, needsSubDevice = true),
    CommandDef("场景添加", "scene.add"),
    CommandDef("场景删除", "scene.remove"),
    CommandDef("删除双控", "double.remove"),
    CommandDef("PLC 配网", "pairing"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandScreen() {
    val registry = GatewaySessionRegistry
    val sessions by registry.sessions.collectAsState()
    val clientIds by registry.clientIds.collectAsState()
    val models by registry.models.collectAsState()
    val hijacked by com.atlantz.debugassist.net.gateway.MqttHijackRegistry.hijacked.collectAsState()
    val scope = rememberCoroutineScope()

    val wrapper = remember { com.atlantz.debugassist.net.mqtt.MqttClientWrapper() }
    val mqttState by wrapper.state.collectAsState()
    val messages by wrapper.messages.collectAsState()

    // 网关下拉：已连接且已知 clientId 的网关
    data class GwOption(val ip: String, val label: String, val mac: String, val model: String, val prefix: String, val vendor: String)
    val gwOptions = sessions.mapNotNull { s ->
        val mac = clientIds[s.ip] ?: return@mapNotNull null
        val model = models[s.ip] ?: if (s.type == GwType.PLC) "zhiju.gateway.pp2" else "zhiju.gateway.rg002"
        val prefix = if (s.type == GwType.PLC) "zhiju" else "rexense"
        GwOption(s.ip, "${mac}（${s.ip}）", mac, model, prefix, prefix)
    }

    var gwIdx by rememberSaveable { mutableStateOf(0) }
    val gw = gwOptions.getOrNull(gwIdx)

    var cmdIdx by rememberSaveable { mutableStateOf(0) }
    val cmd = COMMANDS[cmdIdx]

    // 目标：网关 / 子设备
    var targetSub by rememberSaveable { mutableStateOf(false) }
    // 参数
    var subMac by rememberSaveable { mutableStateOf("") }
    var subModel by rememberSaveable { mutableStateOf("") }
    var devType by rememberSaveable { mutableStateOf("switch") }
    var renameName by rememberSaveable { mutableStateOf("") }
    var renameRoom by rememberSaveable { mutableStateOf("") }
    var fwUrl by rememberSaveable { mutableStateOf("") }
    var fwVersion by rememberSaveable { mutableStateOf("2.0.0") }
    var sceneId by rememberSaveable { mutableStateOf("") }
    var sceneName by rememberSaveable { mutableStateOf("") }
    var sceneCond by rememberSaveable { mutableStateOf("and") }
    var sceneEntries by rememberSaveable { mutableStateOf("") } // action/launch JSON 数组
    var removeId by rememberSaveable { mutableStateOf("") }
    var joinSeconds by rememberSaveable { mutableStateOf("60") }
    // 默认通道：网关已劫持到 App → 本地；否则走云端（网页版同源）
    var channel by rememberSaveable {
        mutableStateOf(
            if (com.atlantz.debugassist.net.gateway.MqttHijackRegistry.hijacked.value.isEmpty()) "formal" else "local"
        )
    }

    var topic by rememberSaveable { mutableStateOf("") }
    var payload by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }

    val broker = com.atlantz.debugassist.service.ServerRegistry.broker
    val brokerState by broker.state.collectAsState()

    fun genCommand() {
        val g = gw ?: run { status = "缺少网关信息：请先在扫描页连接网关并加载网关信息"; return }
        val targetMac = if (targetSub) subMac.trim().uppercase() else g.mac
        val targetModel = if (targetSub) subModel.trim() else g.model
        val parent = if (targetSub) g.mac else ""
        if (targetSub && (targetMac.isBlank() || targetModel.isBlank())) {
            status = "请填写子设备 MAC 和 model"; return
        }
        val ts = System.currentTimeMillis().toString()
        var controlType = "control.func"
        val data = mutableMapOf<String, Any>(
            "deviceId" to targetMac,
            "model" to targetModel,
            "parentDeviceId" to parent,
        )
        when (cmd.key) {
            "child_list" -> {
                data.clear()
                data["code"] = "child_list"
            }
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
                data["value"] = devType
            }
            "ota" -> {
                if (fwUrl.isBlank()) { status = "固件下载地址不能为空"; return }
                controlType = "ota"
                data["value"] = fwUrl.trim().replace("https://", "http://")
                data["code"] = "firmwareUrl"
                data["type"] = devType
                if (g.prefix == "rexense") data["version"] = fwVersion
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
            "pairing" -> {
                data.clear()
                data["model"] = g.model
                data["parentDeviceId"] = ""
                data["deviceId"] = g.mac
                data["code"] = if (g.prefix == "zhiju") "start_plc_join" else "start_zigbee_join"
                data["value"] = org.json.JSONObject().put("join_second", (joinSeconds.toIntOrNull() ?: 60).toString())
            }
        }
        val message = org.json.JSONObject().apply {
            put("controlType", controlType)
            put("data", org.json.JSONArray().put(org.json.JSONObject(data)))
            put("flowDirection", "0")
            put("messageType", "")
            put("sequence", ts + "000")
            put("timestamp", ts)
            put("vendor", g.vendor)
            put("version", "2.0")
        }
        topic = "${g.prefix}/${g.model.replace(".", "_")}/${g.mac}/command/down"
        payload = message.toString()
        status = "命令已生成（${cmd.name} → ${targetMac}），点「下发」发送"
    }

    fun send() {
        if (topic.isBlank() || payload.isBlank()) { status = "请先生成命令"; return }
        val g = gw
        if (channel == "local") {
            if (com.atlantz.debugassist.net.gateway.MqttHijackRegistry.hijacked.value
                .none { it.ip == g?.ip }
            ) {
                status = "该网关未劫持到 App（当前连云端），本地通道无法送达；请改用「云端-正式/测试」通道"
                return
            }
            scope.launch {
                if (brokerState != com.atlantz.debugassist.net.broker.BrokerState.RUNNING) {
                    if (!broker.start(1883)) { status = "本地 MQTT 服务端启动失败"; return@launch }
                    com.atlantz.debugassist.service.DebugServerService.start(com.atlantz.debugassist.DebugAssistApp.get())
                }
                if (wrapper.state.value != MqttClientState.CONNECTED) {
                    wrapper.connect("127.0.0.1", 1883, null, null)
                    val deadline = System.currentTimeMillis() + 8000
                    while (wrapper.state.value == MqttClientState.CONNECTING && System.currentTimeMillis() < deadline) {
                        kotlinx.coroutines.delay(200)
                    }
                }
                if (wrapper.state.value != MqttClientState.CONNECTED) {
                    status = "连接本地 MQTT 服务端失败"; return@launch
                }
                wrapper.publishRaw(topic, payload, qos = 1)
                status = "已本地下发到 $topic"
            }
        } else {
            // 云端 HTTP API（网页版同款）：POST {clientId, topic, message}
            val urlStr = if (channel == "formal")
                "https://platform.ikingcity.com/api/v2/mqtt/cmd/send"
            else
                "https://platform-test.ikingcity.com/api/v2/mqtt/cmd/send"
            scope.launch {
                status = "云端下发中（$urlStr）..."
                val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching {
                        val body = org.json.JSONObject()
                            .put("clientId", g?.mac ?: "")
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "命令下发（本地 MQTT）：选网关 + 选命令，topic/payload 自动生成。",
            style = MaterialTheme.typography.titleMedium,
        )

        // 网关 MQTT 路径状态
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "本地 MQTT 服务端：" + when (brokerState) {
                            com.atlantz.debugassist.net.broker.BrokerState.RUNNING -> "运行中 :1883"
                            com.atlantz.debugassist.net.broker.BrokerState.STARTING -> "启动中..."
                            else -> "已停止"
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (brokerState == com.atlantz.debugassist.net.broker.BrokerState.RUNNING) {
                        OutlinedButton(onClick = { scope.launch { broker.stop() } }) { Text("停止") }
                    } else {
                        Button(onClick = {
                            scope.launch {
                                if (broker.start(1883)) {
                                    com.atlantz.debugassist.service.DebugServerService.start(com.atlantz.debugassist.DebugAssistApp.get())
                                }
                            }
                        }) { Text("启动") }
                    }
                }
                if (hijacked.isEmpty()) {
                    Text(
                        "暂无被劫持网关。网关需已重定向到 App（网关详情页劫持或路由器劫持）才能收到本地命令。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                } else {
                    Text(
                        "已劫持网关：" + hijacked.joinToString("、") { "${it.ip}（→${it.target}）" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // 命令构造
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("选择网关", style = MaterialTheme.typography.titleSmall)
                if (gwOptions.isEmpty()) {
                    Text(
                        "（无可用网关：先在扫描页连接网关并加载网关信息）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                gwOptions.forEachIndexed { i, opt ->
                    FilterChip(
                        selected = gwIdx == i,
                        onClick = { gwIdx = i },
                        label = { Text(opt.label) },
                    )
                }

                Text("选择命令", style = MaterialTheme.typography.titleSmall)
                COMMANDS.forEachIndexed { i, c ->
                    FilterChip(
                        selected = cmdIdx == i,
                        onClick = { cmdIdx = i },
                        label = { Text(c.name) },
                    )
                }

                if (cmd.needsTarget) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = !targetSub, onClick = { targetSub = false }, label = { Text("目标：网关") })
                        FilterChip(selected = targetSub, onClick = { targetSub = true }, label = { Text("目标：子设备") })
                    }
                }
                if (targetSub && cmd.needsTarget) {
                    OutlinedTextField(
                        value = subMac, onValueChange = { subMac = it },
                        label = { Text("子设备 MAC") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    OutlinedTextField(
                        value = subModel, onValueChange = { subModel = it },
                        label = { Text("子设备 model（如 zhiju.light.ztl24）") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                }
                if (cmd.key == "rename") {
                    OutlinedTextField(
                        value = renameName, onValueChange = { renameName = it },
                        label = { Text("设备名称（二选一）") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    OutlinedTextField(
                        value = renameRoom, onValueChange = { renameRoom = it },
                        label = { Text("房间名称（二选一）") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                }
                if (cmd.key == "query.ota_version" || cmd.key == "ota") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("switch", "light", "curtain").forEach { t ->
                            FilterChip(selected = devType == t, onClick = { devType = t }, label = { Text(t) })
                        }
                    }
                }
                if (cmd.key == "ota") {
                    OutlinedTextField(
                        value = fwUrl, onValueChange = { fwUrl = it },
                        label = { Text("固件下载地址 firmwareUrl") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    if (gw?.prefix == "rexense") {
                        OutlinedTextField(
                            value = fwVersion, onValueChange = { fwVersion = it },
                            label = { Text("固件版本号（zigbee）") }, modifier = Modifier.width(200.dp), singleLine = true,
                        )
                    }
                }
                if (cmd.key == "scene.add") {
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
                if (cmd.key == "scene.remove" || cmd.key == "double.remove") {
                    OutlinedTextField(
                        value = removeId, onValueChange = { removeId = it },
                        label = { Text(if (cmd.key == "scene.remove") "场景 ID" else "双控 ID identify") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                }
                if (cmd.key == "pairing") {
                    OutlinedTextField(
                        value = joinSeconds, onValueChange = { joinSeconds = it.filter { ch -> ch.isDigit() } },
                        label = { Text("组网时长(秒)") }, modifier = Modifier.width(140.dp), singleLine = true,
                    )
                }

                // 下发通道：本地 MQTT 或云端 HTTP API（网页版同款接口）
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("下发通道：", style = MaterialTheme.typography.titleSmall)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("local" to "本地 MQTT", "formal" to "云端-正式", "test" to "云端-测试").forEach { (k, label) ->
                        FilterChip(selected = channel == k, onClick = { channel = k }, label = { Text(label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { genCommand() }) { Text("生成命令") }
                    Button(
                        onClick = { send() },
                        enabled = topic.isNotBlank() && (channel != "local" || mqttState != MqttClientState.CONNECTING),
                    ) { Text(if (channel == "local") "下发" else "云端下发") }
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

        // 最近收到的上报（命令 ack 等）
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

