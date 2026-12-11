package com.atlantz.debugassist.ui.gateway

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlantz.debugassist.net.scan.GwType
import com.atlantz.debugassist.net.ssh.SshState
import com.atlantz.debugassist.net.telnet.TelnetState
import com.atlantz.debugassist.ui.components.StatusBar
import com.atlantz.debugassist.ui.components.TerminalView

@Composable
fun GatewayDetailScreen(
    ip: String,
    type: GwType,
) {
    val vm: GatewayDetailViewModel = viewModel(
        key = ip,
        factory = GatewayDetailViewModel.Factory(ip, type),
    )

    // Connect the terminal on first entry (one-tap).
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.connectTerminal() }

    val tabs = remember(type) {
        when (type) {
            GwType.ZIGBEE -> listOf("终端", "IPK 管理", "日志", "Web", "MQTT")
            GwType.PLC -> listOf("终端", "日志", "MQTT")
            GwType.GENERIC -> listOf("终端", "MQTT")
        }
    }
    var tab by rememberSaveable { mutableStateOf(0) }

    val state by vm.terminalState.collectAsState()
    val info by vm.gwInfo.collectAsState()

    val stateText = when (state) {
        SshState.CONNECTED, TelnetState.CONNECTED -> "已连接 $ip"
        SshState.CONNECTING, TelnetState.CONNECTING -> "连接中..."
        SshState.ERROR, TelnetState.ERROR -> "连接错误"
        else -> "未连接"
    }
    val header = buildString {
        append(stateText)
        info?.let {
            append("  ${it.model}  OTA:${it.otaVersion}")
            append("  HTTP:${it.httpPort} MQTT:${it.mqttPort}")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StatusBar(text = header)
        TabRow(selectedTabIndex = tab.coerceIn(0, tabs.size - 1)) {
            tabs.forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
            }
        }
        when (tabs[tab.coerceIn(0, tabs.size - 1)]) {
            "终端" -> TerminalTab(vm)
            "IPK 管理" -> IpkTab(vm)
            "日志" -> LogTab(vm)
            "Web" -> WebTab(vm)
            "MQTT" -> MqttTab(vm)
        }
    }
}

// ---------------- 终端 ----------------

@Composable
private fun TerminalTab(vm: GatewayDetailViewModel) {
    val lines by vm.terminalLines.collectAsState()
    val connState by vm.terminalState.collectAsState()
    val connected = connState == SshState.CONNECTED || connState == TelnetState.CONNECTED

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.padding(horizontal = 8.dp)) {
            OutlinedButton(onClick = { vm.connectTerminal() }) { Text("重连") }
        }
        TerminalView(
            lines = lines,
            inputEnabled = connected,
            placeholder = if (connected) "输入命令..." else "未连接",
            onSend = { vm.sendCommand(it) },
        )
    }
}

// ---------------- IPK 管理 ----------------

@Composable
private fun IpkTab(vm: GatewayDetailViewModel) {
    val pkgs by vm.ipkPackages.collectAsState()
    val logs by vm.ipkLogs.collectAsState()
    val busy by vm.busy.collectAsState()
    var pkgInput by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Copy into cache then hand the real file to SFTP.
            val local = java.io.File(context.cacheDir, fileNameOf(uri, context))
            context.contentResolver.openInputStream(uri)?.use { input ->
                local.outputStream().use { input.copyTo(it) }
            }
            vm.installPackage(local)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.listInstalledPackages() }, enabled = !busy) { Text("刷新包列表") }
            Button(onClick = { filePicker.launch("*/*") }, enabled = !busy) { Text("安装本地 IPK") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = pkgInput,
                onValueChange = { pkgInput = it },
                label = { Text("包名") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            Button(
                onClick = {
                    vm.removePackage(pkgInput)
                    pkgInput = ""
                },
                enabled = !busy && pkgInput.isNotBlank(),
            ) { Text("卸载") }
        }

        if (logs.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    logs.takeLast(8).forEach {
                        Text(it, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        if (pkgs.isEmpty()) {
            Text("（点「刷新包列表」拉取 opkg list-installed）", style = MaterialTheme.typography.labelSmall)
        } else {
            Text("已安装 (${pkgs.size})", style = MaterialTheme.typography.titleSmall)
            pkgs.forEach { p ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                        if (p.version.isNotBlank()) {
                            Text(p.version, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    TextButton(onClick = { vm.removePackage(p.name) }, enabled = !busy) {
                        Text("卸载")
                    }
                }
            }
        }
    }
}

private fun fileNameOf(uri: Uri, context: android.content.Context): String {
    var name = "package.ipk"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) name = cursor.getString(idx) ?: name
    }
    return name
}

// ---------------- 日志 ----------------

@Composable
private fun LogTab(vm: GatewayDetailViewModel) {
    val lines by vm.terminalLines.collectAsState()
    val source by vm.logSource.collectAsState()
    val saving by vm.logSaving.collectAsState()
    val savedPath by vm.savedPath.collectAsState()
    var srcInput by rememberSaveable(source) { mutableStateOf(source) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = srcInput,
                    onValueChange = {
                        srcInput = it
                        vm.setLogSource(it)
                    },
                    label = { Text("日志命令（可选 logread -f / dmesg -w / 自定义）") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.startLog() }) { Text("开始拉取") }
                OutlinedButton(onClick = { vm.stopLog() }) { Text("停止") }
                Button(onClick = { vm.saveLogs() }, enabled = !saving) {
                    Text(if (saving) "保存中..." else "保存日志")
                }
            }
            savedPath?.let {
                Text("已保存: $it", style = MaterialTheme.typography.labelSmall)
            }
        }
        TerminalView(
            lines = lines,
            inputEnabled = false,
            placeholder = "（日志输出区）",
            onSend = {},
            modifier = Modifier,
        )
    }
}

// ---------------- Web ----------------

@Composable
private fun WebTab(vm: GatewayDetailViewModel) {
    val url = "http://${vm.ip}:${vm.httpPort()}"
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(url, style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
            OutlinedButton(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }) { Text("系统浏览器") }
        }
        Text(
            "登录账号 admin / 87654321（在网关登录页输入）",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    loadUrl(url)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

// ---------------- MQTT ----------------

@Composable
private fun MqttTab(vm: GatewayDetailViewModel) {
    val state by vm.mqtt.state.collectAsState()
    val messages by vm.mqtt.messages.collectAsState()
    val logs by vm.mqtt.logs.collectAsState()
    var subTopic by rememberSaveable { mutableStateOf("#") }
    var pubTopic by rememberSaveable { mutableStateOf("") }
    var pubPayload by rememberSaveable { mutableStateOf("") }
    var subQos by rememberSaveable { mutableStateOf(1) }

    val connected = state == com.atlantz.debugassist.net.mqtt.MqttClientState.CONNECTED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            when (state) {
                com.atlantz.debugassist.net.mqtt.MqttClientState.CONNECTED ->
                    "MQTT: 已连接 ${vm.ip}:${vm.mqttPort()}"
                com.atlantz.debugassist.net.mqtt.MqttClientState.CONNECTING -> "MQTT: 连接中..."
                else -> "MQTT: 未连接"
            },
            style = MaterialTheme.typography.labelMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (connected) {
                Button(onClick = { vm.mqtt.disconnect() }) { Text("断开") }
            } else {
                Button(onClick = { vm.connectMqtt() }) { Text("连接网关 MQTT") }
            }
        }
        if (connected) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = subTopic,
                    onValueChange = { subTopic = it },
                    label = { Text("订阅 Topic") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                Button(onClick = { vm.mqtt.subscribe(subTopic, subQos) }) { Text("订阅") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = pubTopic,
                    onValueChange = { pubTopic = it },
                    label = { Text("发布 Topic") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = pubPayload,
                    onValueChange = { pubPayload = it },
                    label = { Text("Payload") },
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = { vm.mqtt.publish(pubTopic, pubPayload, 1) },
                    enabled = pubTopic.isNotBlank(),
                ) { Text("发布") }
            }
            Text("消息", style = MaterialTheme.typography.titleSmall)
            messages.takeLast(20).reversed().forEach { m ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            (if (m.direction == com.atlantz.debugassist.net.mqtt.MqttMessageEvent.Direction.RECEIVED) "↓ " else "↑ ") +
                                "${m.topic}  ${m.time} Q${m.qos}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            m.payload.take(300),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
        if (logs.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    logs.takeLast(5).forEach {
                        Text(it, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
