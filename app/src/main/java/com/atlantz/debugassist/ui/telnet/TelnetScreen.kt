package com.atlantz.debugassist.ui.telnet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlantz.debugassist.net.telnet.TelnetState
import com.atlantz.debugassist.ui.components.StatusBar
import com.atlantz.debugassist.ui.components.TerminalView

@Composable
fun TelnetScreen(
    prefillHost: String = "",
    prefillPort: String = "23",
    vm: TelnetViewModel = viewModel(factory = TelnetViewModel.Factory()),
) {
    val state by vm.state.collectAsState()
    val lines by vm.lines.collectAsState()
    val history by vm.history.collectAsState()

    var host by rememberSaveable { mutableStateOf(prefillHost.ifBlank { history.firstOrNull()?.host ?: "" }) }
    var port by rememberSaveable { mutableStateOf(prefillPort.ifBlank { history.firstOrNull()?.port?.toString() ?: "23" }) }
    var showForm by rememberSaveable { mutableStateOf(true) }
    var autoTried by rememberSaveable { mutableStateOf(false) }

    val connected = state == TelnetState.CONNECTED
    val connecting = state == TelnetState.CONNECTING

    // Coming from a gateway-scan tap: load saved credentials and auto-connect
    // with interactive telnet login.
    LaunchedEffect(prefillHost) {
        if (prefillHost.isNotBlank()) {
            vm.loadCred(prefillHost)
            showForm = false
        }
    }
    val savedCred by vm.savedCred.collectAsState()
    LaunchedEffect(savedCred) {
        savedCred?.let { cred ->
            if (cred.user.isNotBlank() && !autoTried) {
                autoTried = true
                vm.connect(host, port.toIntOrNull() ?: 23, cred.user, cred.password)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StatusBar(
            text = when (state) {
                TelnetState.DISCONNECTED -> "Telnet: 未连接"
                TelnetState.CONNECTING -> "Telnet: 连接中..."
                TelnetState.CONNECTED -> "Telnet: 已连接 $host:$port"
                TelnetState.ERROR -> "Telnet: 连接错误"
            }
        )

        if (showForm) {
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        label = { Text("主机") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = port,
                        onValueChange = { port = it.filter { ch -> ch.isDigit() } },
                        label = { Text("端口") },
                        modifier = Modifier.width(90.dp),
                        singleLine = true,
                    )
                    Button(
                        onClick = {
                            showForm = false
                            vm.connect(host, port.toIntOrNull() ?: 23)
                        },
                        enabled = host.isNotBlank() && !connecting,
                    ) { Text(if (connecting) "连接中..." else "连接") }
                }
            }
        } else if (!connected && !connecting) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            ) {
                OutlinedButton(onClick = { showForm = true }) { Text("连接设置") }
            }
        }

        if (connected || connecting) {
            Button(
                onClick = { vm.disconnect() },
                modifier = Modifier.padding(horizontal = 8.dp),
            ) { Text("断开") }
        }

        TerminalView(
            lines = lines,
            inputEnabled = connected,
            placeholder = if (connected) "输入命令..." else "未连接",
            onSend = { vm.send(it) },
        )
    }
}
