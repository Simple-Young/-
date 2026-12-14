package com.atlantz.debugassist.ui.gateway

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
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

    // 终端不自动连接，由用户在终端页点击「连接」触发。

    // GENERIC 设备：拉到网关 overview（zigbee API 正常）或探测到 OpenWrt（opkg）时，
    // 自动显示 IPK 管理等完整 Tab
    val overviewState by vm.overview.collectAsState()
    val openwrtDetected by vm.openwrtDetected.collectAsState()
    LaunchedEffect(Unit) { if (type == GwType.GENERIC) vm.detectOpenwrt() }
    val tabs = remember(type, overviewState, openwrtDetected) {
        // zigbee：配网与 MQTT 劫持移入「网关信息」页（原独立 Tab 已去掉）
        val zigbeeTabs = listOf("终端", "IPK 管理", "日志", "网关信息", "数据库")
        when (type) {
            GwType.ZIGBEE -> zigbeeTabs
            GwType.PLC -> listOf("网关信息", "终端", "日志", "数据库", "配网", "MQTT")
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
            val tabName = tabs[tab.coerceIn(0, tabs.size - 1)]
            when {
                tabName == "终端" -> TerminalTab(vm)
                tabName == "IPK 管理" -> IpkTab(vm)
                tabName == "日志" -> LogTab(vm)
                tabName == "Web" || (tabName == "网关信息" && vm.type != com.atlantz.debugassist.net.scan.GwType.PLC) -> WebTab(vm)
                tabName == "网关信息" -> PlcInfoTab(vm)
                tabName == "数据库" -> DatabaseTab(vm)
                tabName == "配网" -> PairingTab(vm)
                tabName == "MQTT" -> MqttTab(vm)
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
        TerminalView(
            lines = lines,
            inputEnabled = false,
            placeholder = "（日志输出区）",
            onSend = {},
            modifier = Modifier,
        )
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

            // 子设备卡片（两列一排；版本/添加时间/厂商/模组ID 来自两个数据库）
            val deviceMeta by vm.deviceMeta.collectAsState()
            val dbMetaStatus by vm.dbMetaStatus.collectAsState()
            var confirmDelete by rememberSaveable { mutableStateOf<String?>(null) }
            Text(
                "子设备 (${o.deviceTotal})  在线 ${o.devices.count { it.online }} / 离线 ${o.devices.count { !it.online }}",
                style = MaterialTheme.typography.titleSmall,
            )
            dbMetaStatus?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
            o.devices.chunked(2).forEach { rowDevices ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowDevices.forEach { d ->
                        val meta = deviceMeta[d.deviceName]
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = androidx.compose.material3.CardDefaults.cardColors(
                                containerColor = if (d.online)
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (d.online) "● 在线" else "● 离线",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (d.online) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(
                                        onClick = {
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
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                                    ) {
                                        Text(
                                            "升级",
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                    TextButton(
                                        onClick = { confirmDelete = d.deviceName },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                                    ) {
                                        Text(
                                            "删除",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                                Text(
                                    d.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 2,
                                )
                                Text(
                                    d.deviceName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                )
                                InfoLine("厂商", meta?.vendor?.ifBlank { null } ?: "—")
                                InfoLine("版本", meta?.version?.ifBlank { null } ?: "—")
                                InfoLine("模组", meta?.modelId?.ifBlank { null } ?: "—")
                                InfoLine("添加", meta?.createTime?.ifBlank { null } ?: "—")
                            }
                        }
                    }
                    // 奇数个时补齐空位保持两列对齐
                    if (rowDevices.size == 1) Spacer(Modifier.weight(1f))
                }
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
                    dismissButton = {
                        TextButton(onClick = { confirmDelete = null }) { Text("取消") }
                    },
                )
            }
        }

        // 子设备日志卡（POST /log/list）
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

        // 配网（原「配网」Tab 移入网关信息页）
        ZigbeePairingCard(vm)
        // MQTT 劫持（原「MQTT」Tab 移入网关信息页）
        MqttRedirectCard(vm)
    }
}

/** 配网卡（zigbee 网关信息页内嵌）：组网方式 + 时长 + 8080 HTTP 开启组网窗口。 */
@Composable
private fun ZigbeePairingCard(vm: GatewayDetailViewModel) {
    val method by vm.pairingMethod.collectAsState()
    val seconds by vm.pairingSeconds.collectAsState()
    val logs by vm.pairingLogs.collectAsState()
    var secondsInput by rememberSaveable { mutableStateOf("60") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("子设备配网", style = MaterialTheme.typography.titleSmall)
            Text(
                "开启网关组网窗口后，将子设备进入配对模式即可入网。",
                style = MaterialTheme.typography.bodySmall,
            )
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("zigbee" to "ZigBee", "bluetooth" to "蓝牙", "zwave" to "Z-Wave", "plc" to "PLC")
                    .forEach { (code, label) ->
                        androidx.compose.material3.FilterChip(
                            selected = method == code,
                            onClick = { vm.setPairingMethod(code) },
                            label = { Text(label) },
                        )
                    }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = secondsInput,
                    onValueChange = { v ->
                        secondsInput = v.filter { it.isDigit() }
                        v.toIntOrNull()?.let { vm.setPairingSeconds(it) }
                    },
                    label = { Text("组网时长(秒)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.startPairingHttp() }) { Text("通过 8080 HTTP 配网") }
            }
            if (logs.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    logs.takeLast(12).forEach { l ->
                        Text(
                            "[${l.time}] ${l.message}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
    }
}

private fun formatLogTime(ms: Long): String =
    if (ms <= 0) "?" else java.text.SimpleDateFormat(
        "MM-dd HH:mm:ss", java.util.Locale.US
    ).format(java.util.Date(ms))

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
private fun MqttPairingCard(vm: GatewayDetailViewModel) {
    val windowUntil by vm.pairingWindowUntil.collectAsState()
    val joinDevices by vm.joinDevices.collectAsState()
    val upLog by vm.pairingUpLog.collectAsState()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("MQTT 组网（本地服务端下发）", style = MaterialTheme.typography.titleSmall)
                val now = remember { System.currentTimeMillis() }
                if (windowUntil > now) {
                    Text(
                        "窗口开启中",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text(
                "通过本 App 的 MQTT 服务端向网关下发组网命令（command/down），" +
                    "并监听网关上报（message/up）展示新入网设备。需网关已重定向到 App MQTT。",
                style = MaterialTheme.typography.labelSmall,
            )
            Button(onClick = { vm.startPairingViaLocalMqtt() }) { Text("发送 MQTT 组网命令") }

            if (joinDevices.isNotEmpty()) {
                Text("组网成功设备 (${joinDevices.size})", style = MaterialTheme.typography.titleSmall)
                joinDevices.forEach { d ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(8.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    d.deviceId,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                )
                                Text(
                                    "${d.model}  ${d.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            Text(d.time, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (upLog.isNotEmpty()) {
                Text("网关上报（最近 ${upLog.size} 条）", style = MaterialTheme.typography.labelMedium)
                upLog.takeLast(8).forEach { (topic, payload) ->
                    Text(
                        "↓ ${topic.substringAfterLast('/')}  ${payload.take(140)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}

// ---------------- 网关信息（PLC，数据来自 telnet + lme_devices.db） ----------------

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

            Text("子设备 (${devices.size})", style = MaterialTheme.typography.titleSmall)
            if (devices.isEmpty()) {
                Text(
                    "子设备列表随「数据库」拉取更新：到数据库 Tab 点 lme_devices.db（或重新下载）后显示",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            devices.chunked(2).forEach { rowDevices ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowDevices.forEach { d ->
                        Card(modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(d.name, style = MaterialTheme.typography.labelLarge, maxLines = 2,
                                        modifier = Modifier.weight(1f))
                                    TextButton(
                                        onClick = {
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
                                        },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                                    ) {
                                        Text("升级", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(
                                    d.mac,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                )
                                InfoLine("型号", d.model)
                                InfoLine("房间", d.room.ifBlank { "—" })
                            }
                        }
                    }
                    if (rowDevices.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// ---------------- 网关 MQTT 重定向 ----------------

@Composable
private fun MqttRedirectCard(vm: GatewayDetailViewModel) {
    val busy by vm.mqttRedirectBusy.collectAsState()
    val stateMsg by vm.mqttRedirectState.collectAsState()
    val backupExists by vm.mqttBackupExists.collectAsState()
    val currentHost by vm.mqttCurrentHost.collectAsState()
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) { vm.checkMqttRedirectState() }

    val redirected = currentHost != null && currentHost != "mqtt.ikingcity.com"

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("网关 MQTT 重定向", style = MaterialTheme.typography.titleSmall)
                Text(
                    when {
                        currentHost == null -> "?"
                        redirected -> "已重定向 → $currentHost"
                        else -> "云端模式"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (redirected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                )
            }
            Text(
                "一键把网关插件的 MQTT 连接改到本 App 内嵌的 MQTT 服务端（手机 IP:1883），" +
                    "网关消息即可在本 App「MQTT 服务端」页查看；" +
                    "业务 topic：rexense/zhiju_gateway_rg002/00301BBA02DB/{command/ack,command/down,message/up,ota/ack}",
                style = MaterialTheme.typography.labelSmall,
            )
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                Button(onClick = { showConfirm = true }, enabled = !busy) {
                    Text(if (busy) "处理中..." else "一键配置到 App MQTT")
                }
                OutlinedButton(
                    onClick = { vm.restoreMqttConfig() },
                    enabled = !busy && backupExists,
                ) { Text("恢复 MQTT 连接信息") }
            }
            if (!backupExists) {
                Text("（尚无备份，恢复按钮在首次一键配置后可用）", style = MaterialTheme.typography.labelSmall)
            }
            stateMsg?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }

    if (showConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("确认重定向网关 MQTT？") },
            text = {
                Text("将修改网关数据库的插件 MQTT 配置并重启 zigbee_bridge（网关服务短暂中断，" +
                    "云端 MQTT 连接状态被重置）。原配置会自动备份，可随时恢复。")
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    vm.redirectMqttToApp()
                }) { Text("确定重定向") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("取消") }
            },
        )
    }
}

// ---------------- 配网 ----------------

@Composable
private fun PairingTab(vm: GatewayDetailViewModel) {
    // PLC 网关：仅支持 MQTT 下发组网命令，走独立页面
    if (vm.type == com.atlantz.debugassist.net.scan.GwType.PLC) {
        PlcPairingTab(vm)
        return
    }
    val method by vm.pairingMethod.collectAsState()
    val seconds by vm.pairingSeconds.collectAsState()
    val logs by vm.pairingLogs.collectAsState()
    var secondsInput by rememberSaveable { mutableStateOf("60") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("子设备配网", style = MaterialTheme.typography.titleMedium)
        Text(
            "开启网关组网窗口后，将子设备进入配对模式即可入网。",
            style = MaterialTheme.typography.bodySmall,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("组网方式", style = MaterialTheme.typography.titleSmall)
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                    listOf("zigbee" to "ZigBee", "bluetooth" to "蓝牙", "zwave" to "Z-Wave", "plc" to "PLC")
                        .forEach { (code, label) ->
                            androidx.compose.material3.FilterChip(
                                selected = method == code,
                                onClick = { vm.setPairingMethod(code) },
                                label = { Text(label) },
                            )
                        }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = secondsInput,
                        onValueChange = { v ->
                            secondsInput = v.filter { it.isDigit() }
                            v.toIntOrNull()?.let { vm.setPairingSeconds(it) }
                        },
                        label = { Text("组网时长(秒)") },
                        modifier = Modifier.width(140.dp),
                        singleLine = true,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { vm.startPairingHttp() }) { Text("通过 8080 HTTP 配网") }
                }
            }
        }

        if (vm.type == com.atlantz.debugassist.net.scan.GwType.ZIGBEE) {
            Text(
                "配网等 MQTT 命令已移至「命令下发」页（本地直连网关 broker 或云端下发）。",
                style = MaterialTheme.typography.labelSmall,
            )
        }

        if (logs.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    logs.takeLast(12).forEach { l ->
                        Text(
                            "[${l.time}] ${l.message}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
    }
}

// ---------------- 配网（PLC：直连 MQTT 服务器下发组网命令） ----------------

@Composable
private fun PlcPairingTab(vm: GatewayDetailViewModel) {
    val seconds by vm.pairingSeconds.collectAsState()
    val logs by vm.pairingLogs.collectAsState()
    val windowUntil by vm.pairingWindowUntil.collectAsState()
    val joinDevices by vm.joinDevices.collectAsState()
    val upLog by vm.pairingUpLog.collectAsState()
    val redirectState by vm.plcRedirectState.collectAsState()
    val redirectBusy by vm.plcRedirectBusy.collectAsState()
    var secondsInput by rememberSaveable { mutableStateOf("60") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("PLC 配网（MQTT 下发）", style = MaterialTheme.typography.titleMedium)
        Text(
            "PLC 网关仅支持通过 MQTT 下发组网命令。云端 broker 只接受网关自身的 clientId，" +
                "App 无法直连，需先把网关 MQTT 重定向到 App 内嵌 broker，再从本地下发 start_plc_join。" +
                "调试完请恢复云端配置。",
            style = MaterialTheme.typography.bodySmall,
        )

        // 劫持入口已移至「MQTT 服务端」页
        Text(
            "第 1 步：请先到「MQTT 服务端」页对该网关执行「劫持」（重定向到 App broker）。" +
                (redirectState?.let { "\n状态：$it" } ?: ""),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        // 第二步：经本地 broker 下发组网命令
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("第 2 步：开启组网窗口", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = secondsInput,
                    onValueChange = { v ->
                        secondsInput = v.filter { it.isDigit() }
                        v.toIntOrNull()?.let { vm.setPairingSeconds(it) }
                    },
                    label = { Text("组网时长(秒)") },
                    modifier = Modifier.width(140.dp),
                    singleLine = true,
                )
                val now = remember { System.currentTimeMillis() }
                Button(onClick = { vm.startPairingViaLocalMqtt() }) {
                    Text(if (windowUntil > now) "组网窗口开启中…" else "发送 MQTT 组网命令")
                }
            }
        }

        if (joinDevices.isNotEmpty()) {
            Text("组网成功设备 (${joinDevices.size})", style = MaterialTheme.typography.titleSmall)
            joinDevices.forEach { d ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                d.deviceId,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                            )
                            Text("${d.model}  ${d.code}", style = MaterialTheme.typography.labelSmall)
                        }
                        Text(d.time, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        if (upLog.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("网关上报（最近 ${upLog.size} 条）", style = MaterialTheme.typography.labelMedium)
                    upLog.takeLast(8).forEach { (topic, payload) ->
                        Text(
                            "↓ ${topic.substringAfterLast('/')}  ${payload.take(140)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }

        if (logs.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    logs.takeLast(12).forEach { l ->
                        Text(
                            "[${l.time}] ${l.message}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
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


/** OTA 升级弹窗参数（详情页网关/子设备卡片入口）。 */
private data class OtaTarget(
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
