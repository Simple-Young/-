@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.atlantz.debugassist.ui.mqtt

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
import com.atlantz.debugassist.net.gateway.HubMqttConnection
import com.atlantz.debugassist.net.mqtt.MqttClientState
import com.atlantz.debugassist.util.NetUtil

private val MAC_IN_TOPIC = Regex("[0-9A-Fa-f]{12}")

/** 从 payload 提取 code 字段（根级或 data[0]）。 */
private fun codeOf(payload: String): String {
    val root = runCatching { org.json.JSONObject(payload) }.getOrNull() ?: return ""
    val direct = root.optString("code")
    if (direct.isNotBlank()) return direct
    val arr = root.optJSONArray("data") ?: return ""
    (0 until arr.length()).forEach { i ->
        val c = arr.optJSONObject(i)?.optString("code")
        if (!c.isNullOrBlank()) return c
    }
    return ""
}

/** 从 payload 提取 messageType 字段。 */
private fun messageTypeOf(payload: String): String {
    val root = runCatching { org.json.JSONObject(payload) }.getOrNull() ?: return ""
    return root.optString("messageType")
}

/**
 * MQTT 日志页：自动连 zigbee 中枢网关 broker 并订阅 #，
 * 显示全部收到的消息，可按 topic 里的 MAC / payload 的 code 筛选。
 */
@Composable
fun MqttClientScreen() {
    val wrapper = HubMqttConnection.wrapper
    val state by wrapper.state.collectAsState()
    val messages by wrapper.messages.collectAsState()
    val sessions by GatewaySessionRegistry.sessions.collectAsState()

    var macFilter by rememberSaveable { mutableStateOf("") }
    var codeFilter by rememberSaveable { mutableStateOf("") }
    var msgTypeFilter by rememberSaveable { mutableStateOf("") }

    // 进入页面兜底连接（扫描页没跑过也能看日志）
    LaunchedEffect(sessions.map { it.ip }) {
        val hubIp = sessions.firstOrNull { it.type == com.atlantz.debugassist.net.scan.GwType.ZIGBEE }?.ip
            ?: (NetUtil.localIpv4Addresses().firstOrNull()?.substringBeforeLast('.') ?: "192.168.31") + ".201"
        HubMqttConnection.ensure(hubIp)
    }

    // 统计可选的 MAC / code
    val macs = remember2(messages) {
        messages.mapNotNull { m -> MAC_IN_TOPIC.find(m.topic)?.value?.uppercase() }.distinct()
    }
    val codes = remember2(messages) {
        messages.mapNotNull { m -> codeOf(m.payload).takeIf { it.isNotBlank() } }.distinct()
    }
    val msgTypes = remember2(messages) {
        messages.mapNotNull { m -> messageTypeOf(m.payload).takeIf { it.isNotBlank() } }.distinct()
    }

    val filtered = messages.reversed().filter { e ->
        (macFilter.isBlank() || e.topic.uppercase().contains(macFilter.uppercase())) &&
            (codeFilter.isBlank() || codeOf(e.payload).equals(codeFilter, ignoreCase = true)) &&
            (msgTypeFilter.isBlank() || messageTypeOf(e.payload).equals(msgTypeFilter, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // 连接状态头
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("MQTT 日志", style = MaterialTheme.typography.titleMedium)
                Text(
                    when (state) {
                        MqttClientState.CONNECTED -> "已订阅 # · ${HubMqttConnection.hubIp ?: "?"}:1883 · ${messages.size} 条"
                        MqttClientState.CONNECTING -> "连接中枢网关 broker..."
                        else -> "未连接（扫描页扫描后自动连接）"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state == MqttClientState.CONNECTED) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline,
                )
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        when (state) {
                            MqttClientState.CONNECTED -> MaterialTheme.colorScheme.primary
                            MqttClientState.CONNECTING -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.outline
                        },
                        CircleShape,
                    ),
            )
        }
        if (state == MqttClientState.CONNECTING) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        // MAC 筛选
        Text("按 MAC 筛选", style = MaterialTheme.typography.titleSmall)
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = macFilter.isBlank(),
                onClick = { macFilter = "" },
                label = { Text("全部", style = MaterialTheme.typography.labelSmall) },
            )
            macs.take(8).forEach { mac ->
                FilterChip(
                    selected = macFilter.equals(mac, ignoreCase = true),
                    onClick = { macFilter = if (macFilter.equals(mac, true)) "" else mac },
                    label = {
                        Text(
                            mac.takeLast(6),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    },
                )
            }
        }

        // code 筛选
        Text("按 code 筛选", style = MaterialTheme.typography.titleSmall)
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = codeFilter.isBlank(),
                onClick = { codeFilter = "" },
                label = { Text("全部", style = MaterialTheme.typography.labelSmall) },
            )
            codes.take(8).forEach { c ->
                FilterChip(
                    selected = codeFilter.equals(c, ignoreCase = true),
                    onClick = { codeFilter = if (codeFilter.equals(c, true)) "" else c },
                    label = { Text(c, style = MaterialTheme.typography.labelSmall) },
                )
            }
        }

        // messageType 筛选
        Text("按 messageType 筛选", style = MaterialTheme.typography.titleSmall)
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = msgTypeFilter.isBlank(),
                onClick = { msgTypeFilter = "" },
                label = { Text("全部", style = MaterialTheme.typography.labelSmall) },
            )
            msgTypes.take(8).forEach { t ->
                FilterChip(
                    selected = msgTypeFilter.equals(t, ignoreCase = true),
                    onClick = { msgTypeFilter = if (msgTypeFilter.equals(t, true)) "" else t },
                    label = { Text(t, style = MaterialTheme.typography.labelSmall) },
                )
            }
        }

        // 消息列表（最新在最上）
        Text(
            "消息 ${filtered.size}/${messages.size}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(filtered, key = { it.timestamp.toString() + it.topic + it.payload.hashCode() }) { e ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    val expanded = androidx.compose.runtime.remember {
                        androidx.compose.runtime.mutableStateOf(false)
                    }
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                e.topic,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                e.time,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                        // 完整 payload：默认 4 行折叠，点击展开全部（不再截断 400 字符）
                        Text(
                            e.payload,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = if (expanded.value) Int.MAX_VALUE else 4,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded.value = !expanded.value },
                        )
                        if (!expanded.value && e.payload.length > 160) {
                            Text(
                                "点击展开全文",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
            if (filtered.isEmpty()) {
                item {
                    Text(
                        if (messages.isEmpty()) "（暂无消息，确认已扫描连接 zigbee 中枢网关）" else "（当前筛选无消息）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
        }
    }
}

/** 简易 remember(key) 计算：key 变化才重算。 */
@Composable
private fun <K, R> remember2(key: K, calc: () -> R): R {
    return androidx.compose.runtime.remember(key) { calc() }
}
