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
