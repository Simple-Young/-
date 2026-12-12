package com.atlantz.debugassist.ui.files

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlantz.debugassist.util.NetUtil

@Composable
fun FilesScreen(vm: FilesViewModel = viewModel(factory = FilesViewModel.Factory())) {
    // App 进程重启后自动恢复上次的 HTTP 文件服务
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.autoRestoreHttp() }

    val tftpLogs by vm.tftpLogs.collectAsState()
    val httpLogs by vm.httpLogs.collectAsState()
    val tftpRunning by vm.tftpRunning.collectAsState()
    val httpRunning by vm.httpRunning.collectAsState()
    val tftpRoot by vm.tftpRoot.collectAsState()
    val tftpPort by vm.tftpPort.collectAsState()
    val httpRoot by vm.httpRoot.collectAsState()
    val httpPort by vm.httpPort.collectAsState()

    var tftpRootInput by remember(tftpRoot) { mutableStateOf(tftpRoot) }
    var tftpPortInput by remember(tftpPort) { mutableStateOf(tftpPort.toString()) }
    var httpRootInput by remember(httpRoot) { mutableStateOf(httpRoot) }
    var httpPortInput by remember(httpPort) { mutableStateOf(httpPort.toString()) }

    val ips = remember { NetUtil.localIpv4Addresses() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "本机 IP: " + (if (ips.isEmpty()) "无网络" else ips.joinToString("  ")),
            style = MaterialTheme.typography.labelMedium,
        )

        // ---------------- TFTP ----------------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("TFTP 服务", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (tftpRunning) "运行中 :$tftpPort" else "已停止（UDP $tftpPort）",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = tftpRootInput,
                    onValueChange = { tftpRootInput = it },
                    label = { Text("根目录") },
                    enabled = !tftpRunning,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tftpPortInput,
                        onValueChange = { tftpPortInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("端口") },
                        enabled = !tftpRunning,
                        modifier = Modifier.width(100.dp),
                        singleLine = true,
                    )
                    if (tftpRunning) {
                        Button(onClick = { vm.stopTftp() }) { Text("停止") }
                    } else {
                        Button(onClick = { vm.startTftp(tftpRootInput, tftpPortInput.toIntOrNull() ?: 1069) }) {
                            Text("启动")
                        }
                    }
                }
                LogBox(tftpLogs)
            }
        }

        // ---------------- HTTP ----------------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("HTTP 文件服务", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (httpRunning)
                        "运行中 http://" + (ips.firstOrNull() ?: "<ip>") + ":" + httpPort + "/"
                    else
                        "已停止（TCP $httpPort）",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = httpRootInput,
                    onValueChange = { httpRootInput = it },
                    label = { Text("根目录") },
                    enabled = !httpRunning,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = httpPortInput,
                        onValueChange = { httpPortInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("端口") },
                        enabled = !httpRunning,
                        modifier = Modifier.width(100.dp),
                        singleLine = true,
                    )
                    if (httpRunning) {
                        Button(onClick = { vm.stopHttp() }) { Text("停止") }
                    } else {
                        Button(onClick = { vm.startHttp(httpRootInput, httpPortInput.toIntOrNull() ?: 8080) }) {
                            Text("启动")
                        }
                    }
                }
                LogBox(httpLogs)
            }
        }
    }
}

@Composable
private fun LogBox(logs: List<String>) {
    // Plain Column, not LazyColumn: this box lives inside a verticalScroll Column,
    // and a nested lazy list would be measured with infinite height and crash.
    val recent = logs.takeLast(8)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp).fillMaxWidth()) {
            if (recent.isEmpty()) {
                Text("（暂无日志）", style = MaterialTheme.typography.labelSmall)
            }
            recent.forEach { line ->
                Text(
                    line,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}
