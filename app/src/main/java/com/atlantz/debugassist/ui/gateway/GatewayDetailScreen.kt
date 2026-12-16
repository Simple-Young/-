package com.atlantz.debugassist.ui.gateway

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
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

    // 终端不自动连接，由用户在终端页点击「连接」触发。

    // GENERIC 设备：拉到网关 overview（zigbee API 正常）或探测到 OpenWrt（opkg）时，
    // 自动显示 IPK 管理等完整 Tab
    val overviewState by vm.overview.collectAsState()
    val openwrtDetected by vm.openwrtDetected.collectAsState()
    LaunchedEffect(Unit) { if (type == GwType.GENERIC) vm.detectOpenwrt() }
    val tabs = remember(type, overviewState, openwrtDetected) {
        // 网关信息第一、设备列表第二；标签缩短避免小屏换行
        val zigbeeTabs = listOf("网关信息", "设备列表", "终端", "IPK", "日志", "数据库", "场景")
        when (type) {
            GwType.ZIGBEE -> zigbeeTabs
            GwType.PLC -> listOf("网关信息", "设备列表", "终端", "日志", "数据库")
            GwType.GENERIC -> buildList {
                add("终端")
                if (openwrtDetected) add("IPK 管理")
                add("网关信息")
                add("数据库")
                add("配网")
                add("MQTT")
            }
        }
    }
    var tab by rememberSaveable { mutableStateOf(0) }
    if (tab >= tabs.size) tab = 0

    val state by vm.terminalState.collectAsState()
    val info by vm.gwInfo.collectAsState()

    val stateText = when (state) {
        SshState.CONNECTED, TelnetState.CONNECTED -> "已连接"
        SshState.CONNECTING, TelnetState.CONNECTING -> "连接中..."
        SshState.ERROR, TelnetState.ERROR -> "连接错误"
        else -> "未连接"
    }
    val header = buildString {
        info?.let {
            append("${it.model}  OTA:${it.otaVersion}")
            append("  HTTP:${it.httpPort} MQTT:${it.mqttPort}")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部网关类型标识
        val typeLabel = when (vm.type) {
            com.atlantz.debugassist.net.scan.GwType.ZIGBEE -> "zigbee中枢网关"
            com.atlantz.debugassist.net.scan.GwType.PLC -> "plc中枢网关"
            com.atlantz.debugassist.net.scan.GwType.GENERIC -> "设备"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 左：网关类型（紧邻侧边栏三条杠下方）
            Text(
                typeLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            // 右：连接状态 + IP 地址
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    stateText,
                    style = MaterialTheme.typography.labelMedium,
                    color = when (state) {
                        SshState.CONNECTED, TelnetState.CONNECTED -> MaterialTheme.colorScheme.primary
                        SshState.CONNECTING, TelnetState.CONNECTING -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.outline
                    },
                )
                Text(
                    ip,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
        androidx.compose.material3.ScrollableTabRow(
            selectedTabIndex = tab.coerceIn(0, tabs.size - 1),
            edgePadding = 8.dp,
        ) {
            tabs.forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
            }
        }
            val tabName = tabs[tab.coerceIn(0, tabs.size - 1)]
            when {
                tabName == "终端" -> TerminalTab(vm)
                tabName == "设备列表" -> DeviceListTab(vm)
                tabName == "IPK" -> IpkTab(vm)
                tabName == "日志" -> LogTab(vm)
                tabName == "Web" || (tabName == "网关信息" && vm.type != com.atlantz.debugassist.net.scan.GwType.PLC) -> WebTab(vm)
                tabName == "网关信息" -> PlcInfoTab(vm)
                tabName == "数据库" -> DatabaseTab(vm)
                tabName == "场景" -> SceneTab(vm)
            }
    }
}

// ---------------- 终端 ----------------

@Composable
private fun TerminalTab(vm: GatewayDetailViewModel) {
    val lines by vm.terminalLines.collectAsState()
    val connState by vm.terminalState.collectAsState()
    val connecting = connState == SshState.CONNECTING || connState == TelnetState.CONNECTING
    val connected = connState == SshState.CONNECTED || connState == TelnetState.CONNECTED
    var showRebootConfirm by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = { vm.connectTerminal() }, enabled = !connecting && !connected) {
                Text(
                    when {
                        connecting -> "连接中..."
                        connected -> "已连接"
                        else -> "连接"
                    }
                )
            }
            // 快捷命令：重启网关（OpenWrt reboot）
            OutlinedButton(
                onClick = { showRebootConfirm = true },
                enabled = connected,
            ) { Text("重启网关") }
        }
        TerminalView(
            lines = lines,
            inputEnabled = connected,
            placeholder = if (connected) "输入命令..." else "未连接（点上方「连接」）",
            onSend = { vm.sendCommand(it) },
        )
    }

    if (showRebootConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showRebootConfirm = false },
            title = { Text("确认重启网关？") },
            text = { Text("将执行 reboot 重启网关设备，SSH/Telnet 连接会断开，需等待约 1 分钟后重新连接。") },
            confirmButton = {
                TextButton(onClick = {
                    showRebootConfirm = false
                    vm.sendCommand("reboot")
                }) { Text("确定重启", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showRebootConfirm = false }) { Text("取消") }
            },
        )
    }
}

// ---------------- IPK 管理 ----------------

@Composable
private fun IpkTab(vm: GatewayDetailViewModel) {
    val pkgs by vm.ipkPackages.collectAsState()
    val logs by vm.ipkLogs.collectAsState()
    val busy by vm.busy.collectAsState()
    val ipkRemotePath by vm.ipkRemotePath.collectAsState()
    var pkgInput by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Copy into cache then hand the real file to SCP transfer (step 1).
            val local = java.io.File(context.cacheDir, fileNameOf(uri, context))
            context.contentResolver.openInputStream(uri)?.use { input ->
                local.outputStream().use { input.copyTo(it) }
            }
            vm.transferPackage(local)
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
        }
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
            Button(onClick = { filePicker.launch("*/*") }, enabled = !busy) { Text("传输 IPK") }
            Button(
                onClick = { vm.installTransferredPackage() },
                enabled = !busy && ipkRemotePath != null,
            ) { Text("安装") }
        }
        if (ipkRemotePath != null) {
            Text(
                "已传输：$ipkRemotePath（点「安装」开始安装）",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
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
    val saving by vm.logSaving.collectAsState()
    val savedPath by vm.savedPath.collectAsState()
    val mode by vm.logMode.collectAsState()
    val rexFiles by vm.rexFiles.collectAsState()
    val selectedRex by vm.selectedRex.collectAsState()
    var showRestartConfirm by rememberSaveable { mutableStateOf(false) }
    // PLC: dedicated telnet stream lines; zigbee: interactive terminal lines
    val plcLines by vm.plcLogLines.collectAsState()
    val termLines by vm.terminalLines.collectAsState()
    val lines: List<com.atlantz.debugassist.ui.components.TerminalLine> =
        if (vm.type == com.atlantz.debugassist.net.scan.GwType.PLC)
            plcLines.map { com.atlantz.debugassist.ui.components.TerminalLine(it, com.atlantz.debugassist.ui.components.TerminalLine.Kind.OUTPUT) }
        else termLines

    androidx.compose.runtime.LaunchedEffect(Unit) { vm.listRexLogs() }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Mode switch
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                androidx.compose.material3.FilterChip(
                    selected = mode == GatewayDetailViewModel.LogMode.REX,
                    onClick = { vm.setLogMode(GatewayDetailViewModel.LogMode.REX) },
                    label = { Text("rex 运行日志") },
                )
                androidx.compose.material3.FilterChip(
                    selected = mode == GatewayDetailViewModel.LogMode.STARTUP,
                    onClick = { vm.setLogMode(GatewayDetailViewModel.LogMode.STARTUP) },
                    label = { Text("启动日志") },
                )
            }

            if (mode == GatewayDetailViewModel.LogMode.REX) {
                // rex file picker
                if (rexFiles.isNotEmpty()) {
                    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rexFiles.take(3).forEach { f ->
                            androidx.compose.material3.FilterChip(
                                selected = selectedRex == f.path,
                                onClick = { vm.selectRexFile(f.path) },
                                label = {
                                    Text(
                                        "${f.path.substringAfterLast('/')}\n${f.mtime} ${f.sizeKb}KB",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }
                // 小屏适配：按钮放不下时自动换行（FlowRow），避免「实时查看/下载」被挤出屏幕
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Button(onClick = { vm.tailRexLog() }) { Text("实时查看") }
                    OutlinedButton(onClick = { vm.stopLog() }) { Text("停止") }
                    Button(onClick = { vm.downloadRexLog() }, enabled = !saving) {
                        Text(if (saving) "下载中..." else "下载")
                    }
                    Button(onClick = { vm.downloadAllRexLogs() }, enabled = !saving && rexFiles.isNotEmpty()) {
                        Text(if (saving) "下载中..." else "全部下载")
                    }
                }
            } else {
                // Startup logs: restart zigbee service — destructive confirmation
                Text(
                    "重启 zigbee 服务并捕获最全面的启动日志。\n注意：会重置网关的 MQTT 连接信息！",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                Button(
                    onClick = { showRestartConfirm = true },
                    enabled = !saving,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                    ),
                ) { Text("重启服务并捕获启动日志") }
            }

            savedPath?.let {
                Text(it, style = MaterialTheme.typography.labelSmall)
            }
        }
    }

    if (showRestartConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showRestartConfirm = false },
            title = { Text("确认重启 zigbee 服务？") },
            text = { Text("重启会中断网关当前的 MQTT 连接信息（需重新配置）。确定继续？") },
            confirmButton = {
                TextButton(onClick = {
                    showRestartConfirm = false
                    vm.restartZigbeeAndCaptureLog()
                }) { Text("确定重启") }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirm = false }) { Text("取消") }
            },
        )
    }
}

// ---------------- 网关概览（原生 HTTP API，替代 WebView） ----------------

@Composable
private fun WebTab(vm: GatewayDetailViewModel) {
    val overview by vm.overview.collectAsState()
    val error by vm.overviewError.collectAsState()
    val loading by vm.overviewLoading.collectAsState()
    val registry = com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()
    val models by registry.models.collectAsState()
    val versions by registry.versions.collectAsState()
    var otaTarget by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<OtaTarget?>(null) }
    var showPairingDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val gatewayMacZ = clientIds[vm.ip] ?: ""

    androidx.compose.runtime.LaunchedEffect(Unit) { vm.fetchOverview() }

    otaTarget?.let { t ->
        OtaUpgradeDialog(
            targetMac = t.targetMac,
            targetModel = t.targetModel,
            parentMac = t.parentMac,
            gatewayMac = t.gatewayMac,
            gatewayModel = t.gatewayModel,
            vendor = t.vendor,
            zigbeeProto = t.zigbeeProto,
            defaultVersion = t.defaultVersion,
            defaultType = t.defaultType,
            onDismiss = { otaTarget = null },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 8080 HTTP 配网确认弹窗（最新状态显示在配网按钮下方卡片里）
        if (showPairingDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showPairingDialog = false },
                title = { Text("8080 HTTP 配网") },
                text = {
                    Text(
                        "通过网关 Web API 开启子设备组网窗口（${vm.pairingSeconds.value} 秒）。\n" +
                            "开启后将子设备进入配对模式即可入网。"
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showPairingDialog = false
                        vm.startPairingHttp()
                    }) { Text("开启组网") }
                },
                dismissButton = {
                    TextButton(onClick = { showPairingDialog = false }) { Text("取消") }
                },
            )
        }
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
            Text(
                "http://${vm.ip}:${vm.httpPort()}",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
            )
            // force=true：真正重新拉取（否则命中缓存，IPK 更新后版本号不变）
            OutlinedButton(onClick = { vm.fetchOverview(force = true) }, enabled = !loading) {
                Text(if (loading) "加载中..." else "刷新")
            }
        }

        error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        overview?.let { o ->
            // 基本信息卡
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("网关信息", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (o.state == 2) "在线" else "state:${o.state}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (o.state == 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        )
                    }
                    InfoLine("型号", o.productKey)
                    InfoLine("MAC", o.mac)
                    InfoLine("固件版本", o.version)
                    InfoLine("设备总数", "${o.deviceTotal}（在线 ${o.devices.count { it.online }}）")
                    if (gatewayMacZ.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                // MQTT 层 model 用注册表登记值（rg002），productKey 可能是 R101Gateway 不能用于 topic
                                val mqttModel = models[vm.ip] ?: "zhiju.gateway.rg002"
                                otaTarget = OtaTarget(
                                    targetMac = gatewayMacZ,
                                    targetModel = mqttModel,
                                    parentMac = "",
                                    gatewayMac = gatewayMacZ,
                                    gatewayModel = mqttModel,
                                    vendor = "rexense",
                                    zigbeeProto = true,
                                    defaultVersion = versions[vm.ip] ?: o.version,
                                    defaultType = "app",
                                )
                            }) { Text("网关固件升级") }
                            OutlinedButton(onClick = { showPairingDialog = true }) {
                                Text("8080 HTTP 配网")
                            }
                        }
                        // 最新配网状态（弹窗确认后这里显示结果）
                        vm.pairingLogs.collectAsState().value.lastOrNull()?.let {
                            Text(
                                "[${it.time}] ${it.message}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                }
            }

            // Zigbee 网络信息卡
            if (o.network.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Zigbee 网络", style = MaterialTheme.typography.titleSmall)
                        o.network.forEach { (k, v) -> InfoLine(k, v) }
                    }
                }
            }

            // 组件版本卡
            if (o.components.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("组件版本", style = MaterialTheme.typography.titleSmall)
                        o.components.forEach { c ->
                            InfoLine(c.name, c.version)
                        }
                    }
                }
            }

            // 插件卡
            if (o.plugins.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("插件", style = MaterialTheme.typography.titleSmall)
                        o.plugins.forEach { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("${p.name} ${p.version}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    if (p.state == 1) "运行中" else "state:${p.state}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (p.state == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                )
                            }
                        }

                    }
                }
            }

            // MQTT 连接信息（gateway.db PluginConfInfo）——独立卡片，不依赖插件列表
            val pluginMqtt by vm.pluginMqttInfo.collectAsState()
            if (pluginMqtt.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("MQTT 连接信息", style = MaterialTheme.typography.titleSmall)
                        val labels = linkedMapOf(
                            "p_mqtt_host" to "服务器",
                            "p_mqtt_port" to "端口",
                            "p_client_id" to "Client ID",
                            "p_device_id" to "Device ID",
                            "p_secure_key" to "Secure Key",
                            "p_http_url" to "授权 URL",
                        )
                        labels.forEach { (key, label) ->
                            pluginMqtt[key]?.let { v ->
                                InfoLine(label, v)
                            }
                        }
                    }
                }
            }
        }

    }
}


// ---------------- 设备列表 Tab（zigbee/PLC 子设备 + 子设备日志） ----------------

@Composable
private fun DeviceListTab(vm: GatewayDetailViewModel) {
    if (vm.type == com.atlantz.debugassist.net.scan.GwType.PLC) {
        PlcDeviceListContent(vm)
        return
    }
    val overview by vm.overview.collectAsState()
    val registry = com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()
    val models by registry.models.collectAsState()
    val versions by registry.versions.collectAsState()
    val gatewayMacZ = clientIds[vm.ip] ?: ""
    var otaTarget by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<OtaTarget?>(null) }
    otaTarget?.let { t ->
        OtaUpgradeDialog(
            targetMac = t.targetMac,
            targetModel = t.targetModel,
            parentMac = t.parentMac,
            gatewayMac = t.gatewayMac,
            gatewayModel = t.gatewayModel,
            vendor = t.vendor,
            zigbeeProto = t.zigbeeProto,
            defaultVersion = t.defaultVersion,
            defaultType = t.defaultType,
            onDismiss = { otaTarget = null },
        )
    }
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.fetchDeviceLogs() }
    var controlDevice by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<com.atlantz.debugassist.net.gateway.GatewayOverview.Device?>(null)
    }
    controlDevice?.let { d ->
        DeviceControlDialog(d, vm) { controlDevice = null }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val o = overview
        if (o == null) {
            Text("（网关信息未加载，先到「网关信息」页点刷新）", style = MaterialTheme.typography.labelSmall)
        } else {
            Text(
                "子设备 (${o.deviceTotal})  在线 ${o.devices.count { it.online }} / 离线 ${o.devices.count { !it.online }}",
                style = MaterialTheme.typography.titleSmall,
            )
            val deviceMeta by vm.deviceMeta.collectAsState()
            var confirmDelete by androidx.compose.runtime.saveable.rememberSaveable {
                androidx.compose.runtime.mutableStateOf<String?>(null)
            }
            if (o.devices.isEmpty()) {
                Text(
                    "（无子设备，试试点「刷新」或检查网关）",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            o.devices.forEach { d ->
                val meta = deviceMeta[d.deviceName]
                // 传感器类（水浸/门窗/烟雾/红外等）无开关属性，不显示点名按钮
                val canIdentify = !listOf("传感器", "磁", "烟", "水浸", "探测", "门磁")
                    .any { (d.productName + d.displayName).contains(it) }
                ZigbeeDeviceCard(
                    d = d,
                    meta = meta,
                    onControl = { controlDevice = d },
                    onIdentify = { mac, pk, cb -> vm.identifyDevice(mac, pk, cb) },
                    canIdentify = canIdentify,
                    onUpgrade = {
                        otaTarget = OtaTarget(
                            targetMac = d.deviceName,
                            targetModel = meta?.modelId ?: "",
                            parentMac = gatewayMacZ,
                            gatewayMac = gatewayMacZ,
                            gatewayModel = models[vm.ip] ?: "zhiju.gateway.rg002",
                            vendor = "rexense",
                            zigbeeProto = true,
                            defaultVersion = meta?.version ?: versions[vm.ip] ?: "",
                            defaultType = "switch",
                        )
                    },
                    onDelete = { confirmDelete = d.deviceName },
                )
            }
            confirmDelete?.let { name ->
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { confirmDelete = null },
                    title = { Text("确认删除子设备？") },
                    text = { Text("将从网关移除 $name，该操作不可撤销。") },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmDelete = null
                            vm.deleteDevice(name)
                        }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("取消") } },
                )
            }
        }

        DeviceLogsCard(vm)
    }
}

/** 品类小标签。 */
@Composable
private fun DeviceCategoryChip(text: String) {
    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/** 在线状态胶囊。 */
@Composable
private fun DeviceOnlineBadge(online: Boolean) {
    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        color = if (online) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(
                        if (online) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline,
                        androidx.compose.foundation.shape.CircleShape,
                    ),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                if (online) "在线" else "离线",
                style = MaterialTheme.typography.labelSmall,
                color = if (online) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** zigbee 子设备卡片（品类 + 在线徽章 + 元信息 + 操作）。 */
@Composable
private fun ZigbeeDeviceCard(
    d: com.atlantz.debugassist.net.gateway.GatewayOverview.Device,
    meta: GatewayDetailViewModel.DeviceDbMeta?,
    onControl: () -> Unit,
    onUpgrade: () -> Unit,
    onDelete: () -> Unit,
    onIdentify: (String, String, (String?) -> Unit) -> Unit = { _, _, _ -> },
    canIdentify: Boolean = true,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (d.online) Modifier else Modifier.border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                )
            ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            // 在线卡片用完整 surfaceVariant（比页面背景深一档），离线淡化+描边区分
            containerColor = if (d.online) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(
            defaultElevation = if (d.online) 2.dp else 0.dp,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DeviceCategoryChip(d.productName.ifBlank { "子设备" })
                DeviceOnlineBadge(d.online)
            }
            Text(d.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 2)
            Text(
                d.deviceName,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.outline,
            )
            val metas = listOf(
                "厂商" to meta?.vendor,
                "版本" to meta?.version,
                "模组" to meta?.modelId,
                "添加" to meta?.createTime,
            ).filter { !it.second.isNullOrBlank() }
            if (metas.isNotEmpty()) {
                Text(
                    metas.joinToString("  ·  ") { "${it.first} ${it.second}" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (d.online) {
                    TextButton(onClick = onControl, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) {
                        Text("控制", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (canIdentify) {
                        var idying = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                        TextButton(
                            onClick = {
                                idying.value = true
                                onIdentify(d.deviceName, d.productKey) { err -> idying.value = false }
                            },
                            enabled = !idying.value,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                        ) {
                            Text(
                                if (idying.value) "点名中" else "点名",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
                TextButton(onClick = onUpgrade, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) {
                    Text("升级", style = MaterialTheme.typography.labelSmall)
                }
                TextButton(onClick = onDelete, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) {
                    Text("删除", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

/** PLC 子设备卡片（品类 = 型号）。 */
@Composable
private fun PlcDeviceCard(d: com.atlantz.debugassist.ui.gateway.GatewayDetailViewModel.PlcDeviceCard, onUpgrade: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DeviceCategoryChip(d.model.ifBlank { "子设备" })
            }
            Text(d.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
            Text(
                d.mac,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.outline,
            )
            InfoLine("房间", d.room.ifBlank { "—" })
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onUpgrade, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) {
                    Text("升级", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** 子设备日志卡（POST /log/list），设备列表 Tab 底部。 */
@Composable
private fun DeviceLogsCard(vm: GatewayDetailViewModel) {
    val deviceLogs by vm.deviceLogs.collectAsState()
    val logsLoading by vm.deviceLogsLoading.collectAsState()
    val logFilter by vm.logSourceFilter.collectAsState()
    val sources = remember(deviceLogs) {
        deviceLogs.map { it.source }.filter { it.isNotBlank() }.distinct()
    }
    val shownLogs = remember(deviceLogs, logFilter) {
        val list = if (logFilter.isNullOrBlank()) deviceLogs
        else deviceLogs.filter { it.source == logFilter }
        list.takeLast(100).reversed()
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("子设备日志", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(onClick = { vm.fetchDeviceLogs() }, enabled = !logsLoading) {
                    Text(if (logsLoading) "拉取中..." else "刷新")
                }
            }
            if (sources.isNotEmpty()) {
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    androidx.compose.material3.FilterChip(
                        selected = logFilter.isNullOrBlank(),
                        onClick = { vm.setLogSourceFilter(null) },
                        label = { Text("全部", style = MaterialTheme.typography.labelSmall) },
                    )
                    sources.take(3).forEach { s ->
                        androidx.compose.material3.FilterChip(
                            selected = logFilter == s,
                            onClick = { vm.setLogSourceFilter(s) },
                            label = {
                                Text(
                                    s.takeLast(6),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                )
                            },
                        )
                    }
                }
            }
            if (shownLogs.isEmpty()) {
                Text(
                    if (deviceLogs.isEmpty()) "（点「刷新」拉取设备日志）" else "（当前过滤无日志）",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            shownLogs.forEach { entry ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            formatLogTime(entry.timestampMs),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                        )
                        Text(
                            entry.source.ifBlank { "gateway" },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        entry.content.take(200),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlcDeviceListContent(vm: GatewayDetailViewModel) {
    val devices by vm.plcDevices.collectAsState()
    val info by vm.plcInfo.collectAsState()
    val registry = com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()
    val gatewayMacP = clientIds[vm.ip] ?: ""
    var otaTarget by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<OtaTarget?>(null) }
    otaTarget?.let { t ->
        OtaUpgradeDialog(
            targetMac = t.targetMac,
            targetModel = t.targetModel,
            parentMac = t.parentMac,
            gatewayMac = t.gatewayMac,
            gatewayModel = t.gatewayModel,
            vendor = t.vendor,
            zigbeeProto = t.zigbeeProto,
            defaultVersion = t.defaultVersion,
            defaultType = t.defaultType,
            onDismiss = { otaTarget = null },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("子设备 (${devices.size})", style = MaterialTheme.typography.titleSmall)
        if (devices.isEmpty()) {
            Text(
                "子设备列表随「数据库」拉取更新：到数据库 Tab 点 lme_devices.db（或重新下载）后显示",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
        devices.forEach { d ->
            PlcDeviceCard(d = d, onUpgrade = {
                otaTarget = OtaTarget(
                    targetMac = d.mac,
                    targetModel = d.model,
                    parentMac = gatewayMacP,
                    gatewayMac = gatewayMacP,
                    gatewayModel = info?.model ?: "zhiju.gateway.pp2",
                    vendor = "zhiju",
                    zigbeeProto = false,
                    defaultVersion = "",
                    defaultType = "plc",
                )
            })
        }
    }
}

/** 设备控制弹窗：8080 物模型属性读取 + 下发（扁平 {deviceName, 属性:值}）。 */
@Composable
private fun DeviceControlDialog(
    device: com.atlantz.debugassist.net.gateway.GatewayOverview.Device,
    vm: GatewayDetailViewModel,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()

    // 16路空调网关：专用通道控制界面
    if (device.productKey == "TZE200_EMR1ZHJY") {
        AcGatewayControlDialog(device, vm, onDismiss)
        return
    }

    var props by remember {
        mutableStateOf(listOf<com.atlantz.debugassist.net.gateway.GatewayApiClient.TslProperty>())
    }
    var values by remember { mutableStateOf(emptyMap<String, String>()) }
    var inputs by remember { mutableStateOf(emptyMap<String, String>()) }
    var status by rememberSaveable { mutableStateOf("") }
    var busy by rememberSaveable { mutableStateOf(true) }

    fun reload() {
        scope.launch {
            busy = true
            try {
                props = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    vm.controlTsl(device.productKey)
                }
                values = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    vm.controlGet(device.deviceName)
                }
                inputs = props.associate { it.identifier to (values[it.identifier] ?: "") }
                status = ""
            } catch (e: Exception) {
                status = "读取失败: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(device.deviceName) { reload() }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("控制 · ${device.displayName}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    device.deviceName,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.outline,
                )
                if (busy) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        androidx.compose.material3.CircularProgressIndicator()
                    }
                } else if (props.isEmpty()) {
                    Text("（物模型为空或无可控属性）", style = MaterialTheme.typography.labelSmall)
                } else {
                    // 只保留网页端可操作的属性：开/关、暂停、亮度、色温、上电勿扰
                    val whitelist = listOf("power", "pause", "brightness", "color_temperature", "poweroff_no_disturb")
                    val items = props.filter { it.identifier in whitelist }
                    if (items.isEmpty()) {
                        Text("（该设备无网页端可控属性）", style = MaterialTheme.typography.labelSmall)
                    }
                    items.forEach { p ->
                        // 点击即下发的选项：enum 用 specs；数值用常用预设
                        val options: List<Pair<String, String>> = when (p.identifier) {
                            "brightness" -> listOf(
                                "10" to "10%", "30" to "30%", "50" to "50%", "75" to "75%", "100" to "100%",
                            )
                            "color_temperature" -> listOf(
                                "2700" to "2700K", "4000" to "4000K", "5000" to "5000K", "6500" to "6500K",
                            )
                            else -> p.specs.entries
                                .sortedBy { it.key.toIntOrNull() ?: 0 }
                                .map { (k, v) -> k to if (v.isNotBlank()) v else k }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    p.name.ifBlank { p.identifier },
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                val cur = values[p.identifier]?.takeIf { it.isNotBlank() }
                                Text(
                                    cur?.let { c -> "当前: " + (p.specs[c] ?: c) } ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                            androidx.compose.foundation.layout.FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                options.forEach { (v, label) ->
                                    androidx.compose.material3.FilterChip(
                                        selected = values[p.identifier] == v,
                                        onClick = {
                                            scope.launch {
                                                busy = true
                                                val err = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                    vm.controlSet(device.deviceName, mapOf(p.identifier to v))
                                                }
                                                status = if (err == null) "${p.name.ifBlank { p.identifier }} = $label 已下发"
                                                else "下发失败: $err"
                                                if (err == null) values = values + (p.identifier to v)
                                                busy = false
                                            }
                                        },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }
                        }
                    }
                }
                // 固定高度状态行（避免高度变化闪烁）
                androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                    Text(
                        status,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (!busy) reload() }) { Text("刷新") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

/** 16路空调网关控制：通道选择 + 开关/模式/风速/温度（点击即下发）。 */
@Composable
private fun AcGatewayControlDialog(
    device: com.atlantz.debugassist.net.gateway.GatewayOverview.Device,
    vm: GatewayDetailViewModel,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var values by remember { mutableStateOf(emptyMap<String, String>()) }
    var status by rememberSaveable { mutableStateOf("") }
    var busy by rememberSaveable { mutableStateOf(true) }
    // 多选模式：开启后通道可多选并批量下发；默认单选
    var multiMode by rememberSaveable { mutableStateOf(false) }
    var selectedChannels by remember { mutableStateOf(setOf(1)) }
    // 通道图（"1"=有空调的通道）；未拿到时全部 16 通道可用
    var activeChannels by rememberSaveable { mutableStateOf(listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16)) }

    fun load() {
        scope.launch {
            busy = true
            try {
                values = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    vm.controlGet(device.deviceName)
                }
                // 与网页端一致：有属性值的通道才算有空调（网页显示"无"的即全空通道）
                val withValues = (1..16).filter { n ->
                    val suffix = "%02d".format(n)
                    values.any { (k, v) ->
                        v.isNotBlank() && (k.endsWith("_$suffix") || k == "channel_map")
                    }
                }
                if (withValues.isNotEmpty()) {
                    activeChannels = withValues
                    selectedChannels = selectedChannels.filter { it in withValues }.toSet()
                        .ifEmpty { setOf(withValues.first()) }
                } else {
                    // 属性全空时兜底：通道图日志（最新一次上报）
                    val map = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        vm.acChannelMap(device.deviceName)
                    }
                    if (map != null) {
                        val chans = map.mapIndexed { i, c -> if (c == '1') i + 1 else null }.filterNotNull()
                        if (chans.isNotEmpty()) {
                            activeChannels = chans
                            selectedChannels = selectedChannels.filter { it in chans }.toSet()
                                .ifEmpty { setOf(chans.first()) }
                        }
                    }
                }
                status = ""
            } catch (e: Exception) {
                status = "读取失败: ${e.message}"
            } finally {
                busy = false
            }
        }
    }
    androidx.compose.runtime.LaunchedEffect(device.deviceName) { load() }

    /** 批量下发：一次控制所有选中通道（多台空调一起动作）。 */
    fun send(prefix: String, v: String, label: String) {
        scope.launch {
            busy = true
            val chans = selectedChannels.toList()
            val props = chans.associate { "%02d".format(it).let { ch -> "${prefix}_$ch" to v } }
            val err = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                vm.controlSet(device.deviceName, props)
            }
            status = if (err == null) {
                if (multiMode) "$label($v) 已下发到 ${chans.size} 台空调（通道 ${chans.joinToString(",")}）"
                else "$label($v) 已下发（通道 ${chans.joinToString(",")}）"
            } else "下发失败: $err"
            if (err == null) values = values + props
            busy = false
        }
    }

    // 显示当前值用第一个选中通道
    val ch = "%02d".format(selectedChannels.firstOrNull() ?: 1)
    fun cur(prefix: String) = values["${prefix}_$ch"]?.takeIf { it.isNotBlank() }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            val chans = selectedChannels.joinToString(",")
            Text("空调控制 · 通道$chans")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    device.deviceName,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.outline,
                )
                // 首次加载才显示加载圈；下发时保持内容不动（只禁用选项），避免弹窗闪烁
                if (busy && values.isEmpty()) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        androidx.compose.material3.CircularProgressIndicator()
                    }
                }
                if (!busy || values.isNotEmpty()) {
                    // 固定高度进度条占位（避免内容高度变化导致弹窗重播窗口动画）
                    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth().height(4.dp)) {
                        if (busy) {
                            androidx.compose.material3.LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    // 通道选择
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "选择通道（${activeChannels.size} 台" +
                                if (multiMode) "，多选模式：已选 ${selectedChannels.size} 台）" else "）",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        androidx.compose.material3.FilterChip(
                            selected = multiMode,
                            onClick = {
                                multiMode = !multiMode
                                if (!multiMode) {
                                    // 退出多选：收敛为第一个选中通道
                                    selectedChannels = setOf(selectedChannels.firstOrNull() ?: 1)
                                }
                            },
                            label = { Text("多选", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        activeChannels.forEach { n ->
                            androidx.compose.material3.FilterChip(
                                selected = n in selectedChannels,
                                onClick = {
                                    selectedChannels = if (multiMode) {
                                        if (n in selectedChannels) {
                                            val left = selectedChannels - n
                                            left.ifEmpty { setOf(n) }
                                        } else selectedChannels + n
                                    } else setOf(n)
                                },
                                label = { Text("$n", style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }

                    // 室内温度（只读显示）
                    val indoor = cur("indoor_temperature")
                    Text(
                        "室内温度：${indoor ?: "—"}°C",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // 电源开关
                    Text("电源开关", style = MaterialTheme.typography.titleSmall)
                    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("0" to "关闭", "1" to "开启").forEach { (v, label) ->
                            androidx.compose.material3.FilterChip(
                                selected = cur("power") == v,
                                onClick = { send("power", v, label) },
                                enabled = !busy,
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }

                    // 工作模式
                    Text("工作模式", style = MaterialTheme.typography.titleSmall)
                    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("0" to "制冷", "1" to "制热", "2" to "送风", "3" to "除湿").forEach { (v, label) ->
                            androidx.compose.material3.FilterChip(
                                selected = cur("mode") == v,
                                onClick = { send("mode", v, label) },
                                enabled = !busy,
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }

                    // 风速
                    Text("风速", style = MaterialTheme.typography.titleSmall)
                    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("0" to "自动", "1" to "一级", "2" to "二级", "3" to "三级").forEach { (v, label) ->
                            androidx.compose.material3.FilterChip(
                                selected = cur("fan_level") == v,
                                onClick = { send("fan_level", v, label) },
                                enabled = !busy,
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }

                    // 目标温度（+/- 步进，点击即下发）
                    Text("目标温度", style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                val t = (cur("target_temperature")?.toIntOrNull() ?: 26) - 1
                                if (t >= 16) send("target_temperature", t.toString(), "${t}°C")
                            },
                            enabled = !busy,
                        ) { Text("−") }
                        Text(
                            "${cur("target_temperature") ?: "—"}°C",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        OutlinedButton(
                            onClick = {
                                val t = (cur("target_temperature")?.toIntOrNull() ?: 26) + 1
                                if (t <= 32) send("target_temperature", t.toString(), "${t}°C")
                            },
                            enabled = !busy,
                        ) { Text("+") }
                    }

                    // 固定高度状态行（避免高度变化闪烁）
                    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                        Text(
                            status,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (!busy) load() }) { Text("刷新") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
}

// ---------------- 场景与双控（zigbee） ----------------

@Composable
private fun SceneTab(vm: GatewayDetailViewModel) {
    val scenes by vm.sceneCards.collectAsState()
    val binds by vm.bindCards.collectAsState()
    val loading by vm.sceneLoading.collectAsState()
    val error by vm.sceneError.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) { vm.loadScenes() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("场景与双控", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { vm.loadScenes() }, enabled = !loading) {
                Text(if (loading) "加载中..." else "刷新")
            }
        }
        error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        // 场景列表（本地/云端徽章）
        Text("场景 (${scenes.size})", style = MaterialTheme.typography.titleSmall)
        scenes.forEach { sc ->
            // 点击卡片展开/收起：显示触发条件、执行条件、执行动作明细
            val expanded = androidx.compose.runtime.remember(sc.sceneId) {
                androidx.compose.runtime.mutableStateOf(false)
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded.value = !expanded.value },
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(sc.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 2)
                        Text(
                            if (sc.enable) "已启用" else "已停用",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sc.enable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        )
                    }
                    if (expanded.value) {
                        Text(
                            sc.detail.ifBlank { "（无明细）" },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            "点击查看触发条件与执行动作",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
        if (scenes.isEmpty() && !loading && error == null) {
            Text("（无场景）", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }

        Spacer(Modifier.height(8.dp))
        Text("双控绑定 (${binds.size})", style = MaterialTheme.typography.titleSmall)
        binds.forEach { b ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${b.srcMac.takeLast(6)} · ${b.srcProp}  →  ${b.dstMac.takeLast(6)} · ${b.dstProp}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        "BindMode ${b.bindMode}（开关属性级联动，任一侧按键同步控制另一侧）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
        if (binds.isEmpty() && !loading) {
            Text("（无双控绑定）", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }
    }
}

// ---------------- 数据库 ----------------

@Composable
private fun DatabaseTab(vm: GatewayDetailViewModel) {
    val files by vm.dbFiles.collectAsState()
    val openFile by vm.dbOpenFile.collectAsState()
    val tables by vm.dbTables.collectAsState()
    val selectedTable by vm.dbSelectedTable.collectAsState()
    val rows by vm.dbRows.collectAsState()
    val busy by vm.dbBusy.collectAsState()
    val error by vm.dbError.collectAsState()
    var sqlInput by rememberSaveable { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(Unit) { vm.listDbFiles() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            if (vm.type == com.atlantz.debugassist.net.scan.GwType.PLC)
                "网关 /customer/jinyun/data 下的 SQLite 数据库"
            else "网关 /root 下的 SQLite 数据库",
            style = MaterialTheme.typography.titleSmall,
        )

        if (files.isEmpty()) {
            Text("（未发现数据库文件，点重试）", style = MaterialTheme.typography.labelSmall)
            OutlinedButton(onClick = { vm.listDbFiles() }, enabled = !busy) { Text("重试") }
        }
        files.forEach { f ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !busy) { vm.openDb(f.path) },
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(f.path, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${f.sizeKb}KB · ${f.mtime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                        )
                        Text(
                            f.path.substringAfterLast('/'),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                        )
                        Text(
                            "${f.mtime}  ${f.sizeKb}KB",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            if (openFile == f.path) "已打开" else "点击打开",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (openFile == f.path) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                        )
                        TextButton(
                            onClick = { vm.openDb(f.path, force = true) },
                            enabled = !busy,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                        ) { Text("重新下载", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }

        error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        if (openFile != null && tables.isNotEmpty()) {
            Text("表（点击浏览前 200 行）", style = MaterialTheme.typography.titleSmall)
            tables.forEach { t ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.browseTable(t.name) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        (if (selectedTable == t.name) "▸ " else "") + t.name,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text("${t.rowCount} 行", style = MaterialTheme.typography.labelSmall)
                }
            }

            OutlinedTextField(
                value = sqlInput,
                onValueChange = { sqlInput = it },
                label = { Text("自定义查询（仅 SELECT / PRAGMA）") },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            )
            Button(
                onClick = { vm.runUserQuery(sqlInput) },
                enabled = !busy && sqlInput.isNotBlank(),
            ) { Text("执行查询") }

            rows?.let { r ->
                Text(
                    "结果 ${r.rows.size} 行 × ${r.columns.size} 列" +
                        (selectedTable?.let { " — $it" } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            r.columns.joinToString(" | "),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        r.rows.forEach { row ->
                            Text(
                                row.joinToString(" | ") { it.take(40) },
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- MQTT 组网 ----------------


@Composable
private fun PlcInfoTab(vm: GatewayDetailViewModel) {
    val info by vm.plcInfo.collectAsState()
    val devices by vm.plcDevices.collectAsState()
    val registry = com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()
    val models by registry.models.collectAsState()
    val versions by registry.versions.collectAsState()
    var otaTarget by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<OtaTarget?>(null) }
    val gatewayMacP = clientIds[vm.ip] ?: ""

    otaTarget?.let { t ->
        OtaUpgradeDialog(
            targetMac = t.targetMac,
            targetModel = t.targetModel,
            parentMac = t.parentMac,
            gatewayMac = t.gatewayMac,
            gatewayModel = t.gatewayModel,
            vendor = t.vendor,
            zigbeeProto = t.zigbeeProto,
            defaultVersion = t.defaultVersion,
            defaultType = t.defaultType,
            onDismiss = { otaTarget = null },
        )
    }
    val loading by vm.plcInfoLoading.collectAsState()
    val loadStatus by vm.plcLoadStatus.collectAsState()
    val error by vm.plcInfoError.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        vm.connectTerminal()       // 自动连接并完成 telnet 登录
        vm.loadPlcGatewayInfo()    // 随后拉取网关信息（内部等待登录完成）
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
            Text("网关信息", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { vm.loadPlcGatewayInfo(force = true) }, enabled = !loading) {
                Text(if (loading) "加载中..." else "刷新")
            }
        }
        if (loading) {
            androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(
                loadStatus.ifBlank { "加载中..." },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        // 固件升级入口不依赖网关信息加载：MAC/model/version 从 UDP 心跳注册表取（连接后几秒就有），
        // 全部缺失时回退 PLC 默认值，避免等 TFTP 拉完信息才能升级
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("网关固件升级（MQTT 直连）", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(onClick = {
                    val mqttModel = models[vm.ip] ?: info?.model ?: "zhiju.gateway.pp2"
                    otaTarget = OtaTarget(
                        targetMac = gatewayMacP,
                        targetModel = mqttModel,
                        parentMac = "",
                        gatewayMac = gatewayMacP,
                        gatewayModel = mqttModel,
                        vendor = "zhiju",
                        zigbeeProto = false,
                        defaultVersion = versions[vm.ip] ?: info?.version ?: "",
                        defaultType = "app",
                    )
                }) { Text("升级网关固件") }
                if (gatewayMacP.isBlank()) {
                    Text(
                        "提示：MAC 未知（心跳未收到），稍等几秒或点「刷新」后再升级。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }

        info?.let { o ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("网关信息", style = MaterialTheme.typography.titleSmall)
                    InfoLine("型号", o.model)
                    InfoLine("厂商", o.vendor)
                    InfoLine("版本号", o.version)
                    InfoLine("子设备数", "${devices.size}")
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("MQTT 连接信息（云端）", style = MaterialTheme.typography.titleSmall)
                    InfoLine("服务器", o.mqttHost)
                    InfoLine("端口", o.mqttPort)
                    InfoLine("用户名", o.mqttUser)
                    InfoLine("密码", o.mqttPass)
                    InfoLine("Client ID", o.mqttClientId)
                }
            }

        }
    }
}

// ---------------- OTA 升级弹窗参数 ----------------

/** OTA 升级弹窗参数（详情页网关/子设备卡片入口）。 */
data class OtaTarget(
    val targetMac: String,
    val targetModel: String,
    val parentMac: String,
    val gatewayMac: String,
    val gatewayModel: String,
    val vendor: String,
    val zigbeeProto: Boolean,
    val defaultVersion: String,
    val defaultType: String,
)

private fun formatLogTime(ms: Long): String =
    if (ms <= 0) "?" else java.text.SimpleDateFormat(
        "MM-dd HH:mm:ss", java.util.Locale.US
    ).format(java.util.Date(ms))

