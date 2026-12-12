package com.atlantz.debugassist.ui.mqtt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlantz.debugassist.net.mqtt.MqttClientState
import com.atlantz.debugassist.net.mqtt.MqttMessageEvent

@Composable
fun MqttClientScreen(vm: MqttClientViewModel = viewModel(factory = MqttClientViewModel.Factory())) {
    val state by vm.state.collectAsState()
    val messages by vm.messages.collectAsState()
    val subscriptions by vm.subscriptions.collectAsState()
    val history by vm.history.collectAsState()
    val topics by vm.topics.collectAsState()

    var host by rememberSaveable { mutableStateOf(history.firstOrNull()?.host ?: "") }
    var port by rememberSaveable { mutableStateOf(history.firstOrNull()?.port?.toString() ?: "1883") }
    var user by rememberSaveable { mutableStateOf(history.firstOrNull()?.user ?: "") }
    var password by rememberSaveable { mutableStateOf("") }

    var subTopic by rememberSaveable { mutableStateOf("") }
    var subQos by rememberSaveable { mutableStateOf(1) }
    var pubTopic by rememberSaveable { mutableStateOf("") }
    var pubPayload by rememberSaveable { mutableStateOf("") }
    var pubQos by rememberSaveable { mutableStateOf(1) }

    val connected = state == MqttClientState.CONNECTED

    // topic 下拉选项：网关标准 topic（按型号/clientId 生成）+ 收到过消息的 topic
    val registry = com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()
    val models by registry.models.collectAsState()
    val registry2 = com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
    val clientIdsForBase by registry2.clientIds.collectAsState()
    val modelsForBase by registry2.models.collectAsState()

    // 从收到的消息 topic 反推网关基路径（去掉末段 message/up 等），生成同组的其余 topic 候选
    val discoveredBases = remember(messages) {
        messages.map { it.topic }
            .filter { it.isNotBlank() }
            .map { t ->
                // rexense/model/deviceId/message/up -> 基路径 rexense/model/deviceId
                var b = t.substringBeforeLast('/')
                listOf("/message", "/command", "/ota").forEach { suf ->
                    if (b.endsWith(suf)) b = b.removeSuffix(suf)
                }
                b
            }
            .distinct()
    }
    val gatewayTopics = remember(discoveredBases) {
        discoveredBases.flatMap { base ->
            listOf("$base/message/up", "$base/command/down", "$base/command/ack", "$base/ota/ack")
        }.distinct()
    }
    val seenTopics = remember(messages) {
        messages.map { it.topic }.filter { it.isNotBlank() }.distinct()
    }
    val subOptions = (listOf("#") + gatewayTopics + seenTopics).distinct()
    val pubOptions = (gatewayTopics + seenTopics).distinct()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusBarText(
            when (state) {
                MqttClientState.DISCONNECTED -> "MQTT: 未连接"
                MqttClientState.CONNECTING -> "MQTT: 连接中..."
                MqttClientState.CONNECTED -> "MQTT: 已连接"
                MqttClientState.ERROR -> "MQTT: 错误（见日志）"
            }
        )

        // -------- 可连接 broker（扫描发现 + 本地，一键连接） --------
        val brokers by com.atlantz.debugassist.net.gateway.MqttBrokerRegistry.brokers.collectAsState()
        if (brokers.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("可连接 Broker", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "来自设备扫描；zigbee 中枢网关为主要连接对象。",
                        style = MaterialTheme.typography.labelSmall,
                    )
                    brokers.forEach { b ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    b.label + if (b.preferred) "（主要）" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (b.preferred) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    "${b.host}:${b.port}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                            Button(
                                onClick = {
                                    host = b.host
                                    port = b.port.toString()
                                    user = ""
                                    password = ""
                                    vm.connect(b.host, b.port, "", "")
                                },
                                enabled = state != MqttClientState.CONNECTING,
                            ) { Text("连接") }
                        }
                    }
                }
            }
        }

        // -------- connection --------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("连接 Broker", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        label = { Text("主机") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = port,
                        onValueChange = { port = it.filter { ch -> ch.isDigit() } },
                        label = { Text("端口") },
                        modifier = Modifier.width(90.dp),
                        singleLine = true,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = user,
                        onValueChange = { user = it },
                        label = { Text("用户名(可选)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("密码(可选)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (connected) {
                        Button(onClick = { vm.disconnect() }) { Text("断开") }
                    } else {
                        Button(
                            onClick = { vm.connect(host, port.toIntOrNull() ?: 1883, user, password) },
                            enabled = host.isNotBlank() && state != MqttClientState.CONNECTING,
                        ) { Text(if (state == MqttClientState.CONNECTING) "连接中..." else "连接") }
                    }
                }
            }
        }

        // -------- subscribe --------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("订阅", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    TopicDropdown(
                        label = "Topic（可选 # 订阅所有）",
                        value = subTopic,
                        onValueChange = { subTopic = it },
                        options = subOptions,
                        modifier = Modifier.weight(1f),
                    )
                    QosSelector(subQos, enabled = true) { subQos = it }
                    Button(
                        onClick = {
                            vm.subscribe(subTopic, subQos)
                            subTopic = ""
                        },
                        enabled = connected && subTopic.isNotBlank(),
                    ) { Text("订阅") }
                }
                if (topics.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        topics.take(4).forEach { t ->
                            AssistChip(onClick = { subTopic = t }, label = { Text(t) })
                        }
                    }
                }
                subscriptions.forEach { (topic, qos) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text("$topic (QoS $qos)", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { vm.unsubscribe(topic) }) { Text("退订") }
                    }
                }
            }
        }

        // -------- publish --------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("发布", style = MaterialTheme.typography.titleMedium)
                TopicDropdown(
                    label = "Topic（只能选具体 topic）",
                    value = pubTopic,
                    onValueChange = { pubTopic = it },
                    options = pubOptions,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = pubPayload,
                    onValueChange = { pubPayload = it },
                    label = { Text("Payload") },
                    modifier = Modifier.fillMaxWidth(),
                )
                // -------- 命令模板（后续新命令往 PRESETS 里加即可） --------
                var presetIdx by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
                var joinSeconds by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("60") }
                var cmdStatus by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    COMMAND_PRESETS.forEachIndexed { i, preset ->
                        FilterChip(
                            selected = presetIdx == i,
                            onClick = { presetIdx = i },
                            label = { Text(preset.name) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = joinSeconds,
                        onValueChange = { joinSeconds = it.filter { ch -> ch.isDigit() } },
                        label = { Text("组网时长(秒)") },
                        modifier = Modifier.width(140.dp),
                        singleLine = true,
                    )
                    Button(onClick = {
                        val preset = COMMAND_PRESETS[presetIdx]
                        val base = discoveredBases.firstOrNull { it.startsWith(preset.prefix + "/") }
                            ?: clientIdsForBase.entries.mapNotNull { (ip, dev) ->
                                val model = modelsForBase[ip] ?: preset.defaultModel
                                "${preset.prefix}/${model.replace(".", "_")}/$dev"
                            }.firstOrNull { it.startsWith(preset.prefix + "/") }
                        if (base == null) {
                            cmdStatus = "缺少网关 deviceId：请先在扫描页连接网关或加载网关信息"
                        } else {
                            pubTopic = "$base/command/down"
                            pubPayload = pairingPayload(
                                model = base.split("/")[1].replace("_", "."),
                                deviceId = base.split("/")[2],
                                code = preset.code,
                                seconds = joinSeconds.toIntOrNull() ?: 60,
                            )
                            cmdStatus = "已生成 ${preset.name} 命令（${base.split("/")[2]}），点「发布」下发"
                        }
                    }) { Text("生成命令") }
                }
                cmdStatus?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QosSelector(pubQos, enabled = true) { pubQos = it }
                    Button(
                        onClick = { vm.publish(pubTopic, pubPayload, pubQos) },
                        enabled = connected && pubTopic.isNotBlank(),
                    ) { Text("发布") }
                }
            }
        }

        // -------- messages --------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("消息", style = MaterialTheme.typography.titleMedium)
                if (messages.isEmpty()) {
                    Text("（暂无消息）", style = MaterialTheme.typography.labelSmall)
                }
                messages.takeLast(30).reversed().forEach { m ->
                    MessageRow(m)
                }
            }
        }
    }
}

/** 可编辑的 topic 下拉：展示候选列表，也允许手动输入（发布侧不带 #）。 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun TopicDropdown(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>,
    modifier: Modifier = Modifier,
) {
    var expanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier
                .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryEditable)
                .fillMaxWidth(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("（暂无候选，先订阅 # 收消息）") },
                    onClick = { expanded = false },
                )
            }
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall) },
                    onClick = {
                        onValueChange(opt)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun StatusBarText(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium)
}

@Composable
fun QosSelector(qos: Int, enabled: Boolean, onPick: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        (0..2).forEach { q ->
            FilterChip(
                selected = qos == q,
                onClick = { onPick(q) },
                enabled = enabled,
                label = { Text("Q$q") },
            )
        }
    }
}

@Composable
private fun MessageRow(m: MqttMessageEvent) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (m.direction == MqttMessageEvent.Direction.RECEIVED) "↓ ${m.topic}" else "↑ ${m.topic}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                )
                Text(
                    "${m.time} Q${m.qos}" + if (m.retained) " R" else "",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                m.payload.take(300),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}

// ---------------- 命令模板（新增命令在此追加一项即可） ----------------

private data class CommandPreset(
    val name: String,       // UI 显示名
    val prefix: String,     // topic 前缀：zhiju / rexense
    val code: String,       // 协议 code，如 start_plc_join
    val defaultModel: String,
)

private val COMMAND_PRESETS = listOf(
    CommandPreset("PLC 配网", "zhiju", "start_plc_join", "zhiju.gateway.pp2"),
    CommandPreset("zigbee 配网", "rexense", "start_zigbee_join", "zhiju.gateway.rg002"),
)

/** rexense 组网命令 payload：sequence = timestamp * 1000，join_second 必须字符串。 */
private fun pairingPayload(model: String, deviceId: String, code: String, seconds: Int): String {
    val ts = System.currentTimeMillis()
    return org.json.JSONObject().apply {
        put("version", "2.0")
        put("flowDirection", "0")
        put("controlType", "control.func")
        put("messageType", "")
        put("vendor", "rexense")
        put("timestamp", ts.toString())
        put("sequence", (ts * 1000).toString())
        put("data", org.json.JSONArray().put(org.json.JSONObject().apply {
            put("model", model)
            put("parentDeviceId", "")
            put("deviceId", deviceId)
            put("code", code)
            put("value", org.json.JSONObject().put("join_second", seconds.toString()))
        }))
    }.toString()
}
