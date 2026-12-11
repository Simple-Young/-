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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlantz.debugassist.net.scan.ScanState
import com.atlantz.debugassist.net.scan.ScannedDevice

@Composable
fun GatewayScreen(
    onOpenDevice: (ip: String, type: com.atlantz.debugassist.net.scan.GwType) -> Unit,
    vm: GatewayViewModel = viewModel(factory = GatewayViewModel.Factory()),
) {
    val state by vm.scanState.collectAsState()
    val devices by vm.devices.collectAsState()
    val progress by vm.progress.collectAsState()
    val localIp by vm.localIp.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("网关连接", style = MaterialTheme.typography.titleMedium)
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
                DeviceCard(
                    device = device,
                    onOpen = { onOpenDevice(device.ip, device.gwType) },
                )
            }
        }
    }
}

@Composable
private fun DeviceCard(
    device: ScannedDevice,
    onOpen: () -> Unit,
) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .clickable { onOpen() }) {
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
            Text(
                "点击进入工具页 →",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
