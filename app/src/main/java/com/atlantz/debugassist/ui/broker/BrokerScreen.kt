package com.atlantz.debugassist.ui.broker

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
import com.atlantz.debugassist.net.broker.BrokerState
import com.atlantz.debugassist.util.NetUtil
import kotlinx.coroutines.launch

@Composable
fun BrokerScreen(vm: BrokerViewModel = viewModel(factory = BrokerViewModel.Factory())) {
    val state by vm.state.collectAsState()
    val clients by vm.clients.collectAsState()
    val messages by vm.messages.collectAsState()
    val logs by vm.logs.collectAsState()
    val port by vm.brokerPort.collectAsState()

    var portInput by remember(port) { mutableStateOf(port.toString()) }

    val ips = remember { NetUtil.localIpv4Addresses() }
    val running = state == BrokerState.RUNNING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            when (state) {
                BrokerState.STOPPED -> "MQTT broker: 已停止"
                BrokerState.STARTING -> "MQTT broker: 启动中..."
                BrokerState.RUNNING -> "MQTT broker: 运行中 :" + port
                BrokerState.ERROR -> "MQTT broker: 启动失败"
            },
            style = MaterialTheme.typography.labelMedium,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (running && ips.isNotEmpty()) {
                    Text(
                        "连接地址: " + ips.joinToString(" 或 ") { "$it:$port" },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = portInput,
                        onValueChange = { portInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("端口") },
                        enabled = !running,
                        modifier = Modifier.width(100.dp),
                        singleLine = true,
                    )
                    if (running) {
                        Button(onClick = { vm.stop() }) { Text("停止") }
                    } else {
                        Button(
                            onClick = { vm.start(portInput.toIntOrNull() ?: 1883) },
                            enabled = state != BrokerState.STARTING,
                        ) { Text(if (state == BrokerState.STARTING) "启动中..." else "启动") }
                    }
                }
            }
        }

        // -------- 网关 MQTT 劫持（重定向到 App broker）集中管理 --------
        GatewayHijackCard()

        // -------- 路由器级劫持（免改网关，一次覆盖全部网关） --------
        RouterHijackCard()

        // -------- connected clients --------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("已连接客户端 (${clients.size})", style = MaterialTheme.typography.titleMedium)
                if (clients.isEmpty()) {
                    Text("（无）", style = MaterialTheme.typography.labelSmall)
                }
                clients.forEach { c ->
                    Text("· ${c.clientId}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // -------- message log --------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("消息日志", style = MaterialTheme.typography.titleMedium)
                if (messages.isEmpty()) {
                    Text("（暂无消息）", style = MaterialTheme.typography.labelSmall)
                }
                messages.takeLast(20).reversed().forEach { line ->
                    Text(line, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // -------- system log --------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("运行日志", style = MaterialTheme.typography.titleMedium)
                logs.takeLast(15).reversed().forEach { line ->
                    Text(line, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                }
                if (logs.isEmpty()) {
                    Text("（暂无日志）", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** 网关 MQTT 劫持集中管理：显示已劫持网关 + 已连接网关的劫持入口。 */
@Composable
private fun GatewayHijackCard() {
    val hijacked by com.atlantz.debugassist.net.gateway.MqttHijackRegistry.hijacked.collectAsState()
    val sessions by com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.sessions.collectAsState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var status by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("网关 MQTT 劫持", style = MaterialTheme.typography.titleMedium)
            Text(
                "把网关的云端 MQTT 重定向到本 App 的 MQTT 服务端（zigbee：DNS 劫持 + gateway.db；" +
                    "PLC：mqtt.info）。劫持后网关消息可在下方查看；调试完请恢复。",
                style = MaterialTheme.typography.labelSmall,
            )

            if (hijacked.isNotEmpty()) {
                Text("已劫持网关 (${hijacked.size})", style = MaterialTheme.typography.titleSmall)
                hijacked.forEach { h ->
                    val typeLabel = when (h.type) {
                        com.atlantz.debugassist.net.scan.GwType.ZIGBEE -> "zigbee"
                        com.atlantz.debugassist.net.scan.GwType.PLC -> "plc"
                        com.atlantz.debugassist.net.scan.GwType.GENERIC -> "设备"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "${h.ip}（$typeLabel）",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                            )
                            Text(
                                "→ ${h.target} · ${h.time}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    status = h.restore()
                                }
                            },
                        ) { Text("恢复") }
                    }
                }
            } else {
                Text("（暂无被劫持的网关）", style = MaterialTheme.typography.labelSmall)
            }

            val toHijack = sessions.filter {
                it.type != com.atlantz.debugassist.net.scan.GwType.GENERIC &&
                    !com.atlantz.debugassist.net.gateway.MqttHijackRegistry.isHijacked(it.ip)
            }
            if (toHijack.isNotEmpty()) {
                Text("可劫持网关", style = MaterialTheme.typography.titleSmall)
                toHijack.forEach { s ->
                    val typeLabel = when (s.type) {
                        com.atlantz.debugassist.net.scan.GwType.ZIGBEE -> "zigbee"
                        com.atlantz.debugassist.net.scan.GwType.PLC -> "plc"
                        else -> "设备"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text("${s.ip}（$typeLabel）", style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = {
                                scope.launch {
                                    status = s.applyHijack?.invoke() ?: "该网关未打开过工具页"
                                }
                            },
                        ) { Text("劫持") }
                    }
                }
            }

            status?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}



/** 路由器级劫持：在路由器把 mqtt.ikingcity.com 解析/DNAT 到手机，网关重启即连 App broker。 */
@Composable
private fun RouterHijackCard() {
    val sessions by com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.sessions.collectAsState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var cloudIp by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var status by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    val phoneIp = androidx.compose.runtime.remember { NetUtil.localIpv4Addresses().firstOrNull() ?: "" }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            cloudIp = runCatching { java.net.InetAddress.getByName("mqtt.ikingcity.com").hostAddress }.getOrNull()
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("路由器级劫持（免改网关）", style = MaterialTheme.typography.titleMedium)
            Text(
                "在路由器上把 mqtt.ikingcity.com 指向手机，之后任意网关只需重启服务即可连入 App broker，" +
                    "无需逐台修改配置。要求手机 IP 固定（建议路由器 DHCP 静态绑定）。当前：手机 $phoneIp，云端 " +
                    (cloudIp ?: "解析中…"),
                style = MaterialTheme.typography.labelSmall,
            )
            Text("OpenWrt 路由器配置（SSH 后执行）：", style = MaterialTheme.typography.titleSmall)
            val cmds = buildString {
                appendLine("# 1) DNS 劫持：域名解析到手机")
                appendLine("uci add_list dhcp.@dnsmasq[0].address='/mqtt.ikingcity.com/$phoneIp'")
                appendLine("uci commit dhcp && /etc/init.d/dnsmasq restart")
                appendLine("# 2) 拦截设备直查外部 DNS（PLC 直连 114.114.114.114 时必须）")
                appendLine("iptables -t nat -A PREROUTING -i br-lan -p udp --dport 53 -j DNAT --to :53")
                appendLine("iptables -t nat -A PREROUTING -i br-lan -p tcp --dport 53 -j DNAT --to :53")
                cloudIp?.let {
                    appendLine("# 3) 或直接劫持 MQTT 连接（更彻底，不依赖 DNS）")
                    appendLine("iptables -t nat -A PREROUTING -p tcp -d $it --dport 1883 -j DNAT --to $phoneIp:1883")
                }
            }
            Text(
                cmds,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
            )
            Text(
                "普通路由器：管理页找「自定义 hosts / DNS 设置」加 mqtt.ikingcity.com → $phoneIp；" +
                    "不支持自定义 DNS 的路由器无法走路由级劫持。恢复：删除以上条目并重启网关服务。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
            val restartable = sessions.filter { it.restartService != null }
            if (restartable.isNotEmpty()) {
                Text("路由器配置生效后，重启网关服务使其重新连接：", style = MaterialTheme.typography.titleSmall)
                restartable.forEach { s ->
                    val typeLabel = when (s.type) {
                        com.atlantz.debugassist.net.scan.GwType.ZIGBEE -> "zigbee"
                        com.atlantz.debugassist.net.scan.GwType.PLC -> "plc"
                        else -> "设备"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text("${s.ip}（$typeLabel）", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = {
                            scope.launch { status = s.restartService?.invoke() ?: "" }
                        }) { Text("重启重连") }
                    }
                }
            }
            status?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
