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
                    OutlinedTextField(
                        value = subTopic,
                        onValueChange = { subTopic = it },
                        label = { Text("Topic（支持 # +）") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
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
                OutlinedTextField(
                    value = pubTopic,
                    onValueChange = { pubTopic = it },
                    label = { Text("Topic") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = pubPayload,
                    onValueChange = { pubPayload = it },
                    label = { Text("Payload") },
                    modifier = Modifier.fillMaxWidth(),
                )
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
