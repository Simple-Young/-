package com.atlantz.debugassist.ui.gateway

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
import kotlinx.coroutines.launch
import com.atlantz.debugassist.net.scan.GwType

/**
 * 已连接网关页（底部 Tab）：显示所有已连接的网关（无则不显示任何条目），
 * 点击进入详情页；已在详情页时点击对应网关会重新进入（刷新）。
 */
@Composable
fun GatewaysScreen(onOpenGateway: (String, GwType) -> Unit) {
    val sessions by GatewaySessionRegistry.sessions.collectAsState()
    val clientIds by GatewaySessionRegistry.clientIds.collectAsState()
    val macs by GatewaySessionRegistry.macs.collectAsState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(sessions.asReversed(), key = { it.ip }) { s ->
            val sshState = s.ssh.state.collectAsState().value
            val telnetState = s.telnet.state.collectAsState().value
            val connected = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTED ||
                telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED
            val connecting = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTING ||
                telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTING
            val typeLabel = when (s.type) {
                GwType.ZIGBEE -> "zigbee中枢网关"
                GwType.PLC -> "plc中枢网关"
                GwType.GENERIC -> "设备"
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenGateway(s.ip, s.type) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            clientIds[s.ip] ?: macs[s.ip] ?: s.ip,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace,
                        )
                        Text(
                            "$typeLabel · ${s.ip}" + when {
                                connected -> " · 已连接"
                                connecting -> " · 连接中"
                                else -> " · 已断开"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                connected -> MaterialTheme.colorScheme.primary
                                connecting -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.outline
                            },
                        )
                    }
                    TextButton(onClick = {
                        scope.launch { GatewaySessionRegistry.disconnect(s.ip) }
                    }) { Text("断开") }
                }
            }
        }
    }
}
