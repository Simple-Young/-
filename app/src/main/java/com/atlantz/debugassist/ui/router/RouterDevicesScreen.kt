package com.atlantz.debugassist.ui.router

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.atlantz.debugassist.DebugAssistApp
import com.atlantz.debugassist.net.router.MiWifiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 小米路由器设备列表页（卡片式）。点击扫描页路由器卡片进入。
 * 进入时优先用缓存 token（记住登录状态），失效则用保存的管理密码自动登录。
 */
@Composable
fun RouterDevicesScreen(routerIp: String) {
    val settings = DebugAssistApp.get().settings
    val scope = rememberCoroutineScope()

    var devices by remember { mutableStateOf(listOf<MiWifiClient.RouterDevice>()) }
    var needLogin by rememberSaveable { mutableStateOf(false) }
    var busy by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var password by rememberSaveable { mutableStateOf("") }
    var reloadTick by rememberSaveable { mutableStateOf(0) }

    /**
     * withPassword 非空时：缓存 token 失效就用该密码登录（成功后记住密码）。
     * 全部失败时弹密码输入框。
     */
    fun load(withPassword: String?) {
        busy = true; error = ""
        scope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    var d = MiWifiClient.devicesWithCache(routerIp)
                    if (d == null && !withPassword.isNullOrBlank()) {
                        val token = MiWifiClient.login(routerIp, withPassword)
                            ?: throw IllegalStateException("登录失败（密码错误或非小米路由器）")
                        // 登录成功，记住密码下次免输入
                        settings.setRouterPassword(withPassword)
                        d = MiWifiClient.devicesWithCache(routerIp)
                            ?: throw IllegalStateException("登录成功但拉取设备列表失败")
                    }
                    d
                }
                if (list != null) {
                    // 本机排最前，已知类型（网关/屏）次之，其余按原顺序
                    val localIp = com.atlantz.debugassist.util.NetUtil.localIpv4Addresses().firstOrNull()
                    devices = list.orEmpty().sortedBy { d ->
                        when {
                            localIp != null && d.ips.contains(localIp) -> 0
                            MiWifiClient.deviceTypeOfMac(d.mac).isNotBlank() -> 1
                            else -> 2
                        }
                    }
                    needLogin = false
                    error = ""
                } else {
                    needLogin = true
                }
            } catch (e: Exception) {
                error = e.message ?: "加载失败"
                needLogin = true
            } finally {
                busy = false
                loaded = true
            }
        }
    }

    LaunchedEffect(routerIp, reloadTick) {
        // 先试缓存 token，失败用保存的密码自动登录
        val saved = settings.routerPassword().first()
        load(saved)
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("路由器设备列表", style = MaterialTheme.typography.titleMedium)
                Text(
                    routerIp + if (devices.isNotEmpty()) " · 在线 ${devices.size} 台" else "",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            OutlinedButton(onClick = { reloadTick++ }, enabled = !busy && !needLogin) {
                Text("刷新")
            }
        }

        if (busy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
            Text("正在连接路由器...", style = MaterialTheme.typography.labelSmall)
        }

        Spacer(Modifier.height(8.dp))

        if (needLogin) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("路由器登录已失效，请输入管理密码", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("路由器管理密码") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Button(onClick = { load(password) }, enabled = password.isNotBlank() && !busy) {
                        Text("登录")
                    }
                }
            }
        } else if (loaded && devices.isEmpty() && !busy) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "（设备列表为空）",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(devices, key = { it.mac }) { d ->
                    RouterDeviceCard(d)
                }
            }
        }

        if (error.isNotBlank()) {
            Text(
                error,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun RouterDeviceCard(d: MiWifiClient.RouterDevice) {
    // 本机 = 设备 IP 与手机当前 IP 相同；已知类型按 MAC 前缀识别
    val localIp = com.atlantz.debugassist.util.NetUtil.localIpv4Addresses().firstOrNull()
    val isLocal = localIp != null && d.ips.contains(localIp)
    val typeLabel = MiWifiClient.deviceTypeOfMac(d.mac)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (isLocal) "${d.name}（本机）" else d.name,
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (typeLabel.isNotBlank()) {
                        AssistChip(onClick = {}, label = { Text(typeLabel) })
                    }
                    if (d.conn.isNotBlank()) {
                        AssistChip(onClick = {}, label = { Text(d.conn) })
                    }
                }
            }
            Text(
                "MAC ${d.mac}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.outline,
            )
            if (d.ips.isNotEmpty()) {
                Text(
                    "IP ${d.ips.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}
