package com.atlantz.debugassist.ui.gateway

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlantz.debugassist.net.scan.ScanState
import com.atlantz.debugassist.net.scan.ScannedDevice
import com.atlantz.debugassist.net.router.MiWifiClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GatewayScreen(
    vm: GatewayViewModel = viewModel(factory = GatewayViewModel.Factory()),
) {
    val state by vm.scanState.collectAsState()
    // 切换 Wi-Fi/网络后回到本页时刷新本机 IP
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.refreshLocalIp() }

    // 路由器设备列表弹窗（点击路由器卡片打开）
    var showRouterDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val devices by vm.devices.collectAsState()
    val progress by vm.progress.collectAsState()
    val localIp by vm.localIp.collectAsState()
    val routerIp = localIp.substringBeforeLast('.') + ".1"

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("设备扫描", style = MaterialTheme.typography.titleMedium)
                Text(
                    "本机: $localIp" + if (localIp.isBlank()) "（无网络）" else "，网段 /24",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            when (state) {
                ScanState.SCANNING -> OutlinedButton(onClick = { vm.stopScan() }) { Text("停止") }
                else -> Button(onClick = { vm.startScan() }, enabled = localIp.isNotBlank()) { Text("扫描") }
            }
        }

        if (state == ScanState.SCANNING) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
            Text(
                "正在扫描局域网... ${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
            )
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state == ScanState.DONE && devices.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "未发现设备。确认手机与设备在同一网段，且设备开放了 SSH(22)/Telnet(23)/HTTP(80,8080)/MQTT(1883) 端口。",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
            items(devices, key = { it.ip }) { device ->
                DeviceCard(device = device, onRouterList = { showRouterDialog = true })
            }
        }

        Text(
            "点击设备自动连接并加入侧边栏「已连接网关」，工具页从侧边栏进入。小米路由器点击可查看其设备列表。",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }

    if (showRouterDialog) {
        RouterDeviceListDialog(routerIp = routerIp, onDismiss = { showRouterDialog = false })
    }
}

/** 路由器设备列表弹窗：登录小米路由器拉取设备 MAC/连接方式；登录失败时提示输入管理密码。 */
@Composable
private fun RouterDeviceListDialog(routerIp: String, onDismiss: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val savedPassword = androidx.compose.runtime.remember {
        com.atlantz.debugassist.DebugAssistApp.get().settings.run {
            // 同步读取默认值；实际值由 DataStore 提供，这里先给默认
            "wxjy8888"
        }
    }
    var password by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(savedPassword) }
    var devices by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(
            listOf<com.atlantz.debugassist.net.router.MiWifiClient.RouterDevice>()
        )
    }
    var needLogin by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    var busy by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var error by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    fun tryLogin() {
        busy = true; error = ""
        scope.launch {
            try {
                val list = withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val token = MiWifiClient.login(routerIp, password)
                        ?: throw IllegalStateException("登录失败（密码错误或非小米路由器）")
                    MiWifiClient.deviceList(routerIp, token)
                }
                devices = list
                needLogin = false
                error = ""
            } catch (e: Exception) {
                error = e.message ?: "登录失败"
            } finally {
                busy = false
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) { if (!needLogin || password.isNotBlank()) tryLogin() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("路由器设备列表（$routerIp）") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (needLogin) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("路由器管理密码") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Button(onClick = { tryLogin() }, enabled = !busy) {
                        Text(if (busy) "登录中..." else "登录")
                    }
                } else if (devices.isEmpty()) {
                    Text("（设备列表为空）", style = MaterialTheme.typography.labelSmall)
                } else {
                    Text(
                        "在线设备 (${devices.size})",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        devices.forEach { d ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        d.name,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        "${d.mac} · ${d.ip}" +
                                            (com.atlantz.debugassist.net.router.MiWifiClient.typeLabel(d.type)
                                                .takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.outline,
                                    )
                                }
                            }
                        }
                    }
                }
                if (error.isNotBlank()) {
                    Text(
                        error,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("关闭") }
        },
    )
}

@Composable
private fun DeviceCard(device: ScannedDevice, onRouterList: () -> Unit = {}) {
    // 响应式订阅注册表：点击后 entry 才被创建，须随 sessions 变化重新组合
    val sessions by com.atlantz.debugassist.net.gateway.GatewaySessionRegistry.sessions.collectAsState()
    val entry = sessions.firstOrNull { it.ip == device.ip }
    val disconnected = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf("DISCONNECTED")
    }
    val sshState = entry?.ssh?.state?.collectAsState()?.value
        ?: com.atlantz.debugassist.net.ssh.SshState.valueOf(disconnected.value)
    val telnetState = entry?.telnet?.state?.collectAsState()?.value
        ?: com.atlantz.debugassist.net.telnet.TelnetState.valueOf(disconnected.value)
    val connected = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTED ||
        telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED
    val connecting = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTING ||
        telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTING
    // MAC 显示：UDP 心跳 > 连接后主动查询 > clientId 推导（网关 deviceId 即 MAC）
    val registry = com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()
    val macs by registry.macs.collectAsState()
    val mac = device.mac ?: macs[device.ip] ?: clientIds[device.ip]
        ?.takeIf { it.matches(Regex("[0-9A-Fa-f]{12}")) }
        ?.chunked(2)?.joinToString(":")?.uppercase()

    Card(modifier = Modifier
        .fillMaxWidth()
        .clickable {
            if (device.isRouter) onRouterList()
            else com.atlantz.debugassist.net.gateway.DeviceConnector.connect(device.ip, device.gwType)
        }) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(device.ip, style = MaterialTheme.typography.titleSmall, fontFamily = FontFamily.Monospace)
                Text(
                    device.deviceType,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                device.openPorts.forEach { p ->
                    AssistChip(onClick = {}, label = { Text("${p.label}:${p.port}") })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                mac?.let {
                    Text(
                        "MAC $it",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
                device.connType?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
            Text(
                when {
                    connected -> "已连接 · 从侧边栏进入工具页"
                    connecting -> "连接中..."
                    device.isRouter -> "点击查看设备列表 →"
                    else -> "点击连接 →"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    connected -> MaterialTheme.colorScheme.primary
                    connecting -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.outline
                },
            )
        }
    }
}
