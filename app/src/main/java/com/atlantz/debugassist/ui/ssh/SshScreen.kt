package com.atlantz.debugassist.ui.ssh

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atlantz.debugassist.net.ssh.SshState
import com.atlantz.debugassist.ui.components.StatusBar
import com.atlantz.debugassist.ui.components.TerminalView

@Composable
fun SshScreen(
    prefillHost: String = "",
    prefillPort: String = "22",
    vm: SshViewModel = viewModel(factory = SshViewModel.Factory()),
) {
    val state by vm.state.collectAsState()
    val lines by vm.lines.collectAsState()
    val history by vm.history.collectAsState()

    var host by rememberSaveable { mutableStateOf(prefillHost.ifBlank { history.firstOrNull()?.host ?: "" }) }
    var port by rememberSaveable { mutableStateOf(prefillPort.ifBlank { history.firstOrNull()?.port?.toString() ?: "22" }) }
    var user by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showForm by rememberSaveable { mutableStateOf(true) }
    var autoTried by rememberSaveable { mutableStateOf(false) }

    val connected = state == SshState.CONNECTED
    val connecting = state == SshState.CONNECTING

    // Coming from a gateway-scan tap: load saved credentials for this device,
    // auto-fill, and auto-connect on the first entry (one-tap connect).
    LaunchedEffect(prefillHost) {
        if (prefillHost.isNotBlank()) {
            vm.loadCred(prefillHost)
            showForm = false
        }
    }
    val savedCred by vm.savedCred.collectAsState()
    LaunchedEffect(savedCred) {
        savedCred?.let { cred ->
            if (cred.user.isNotBlank()) {
                user = cred.user
                password = cred.password
                if (!autoTried) {
                    autoTried = true
                    vm.connect(host, port.toIntOrNull() ?: 22, cred.user, cred.password)
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StatusBar(
            text = when (state) {
                SshState.DISCONNECTED -> "SSH: 未连接"
                SshState.CONNECTING -> "SSH: 连接中..."
                SshState.CONNECTED -> "SSH: 已连接 $host:$port"
                SshState.ERROR -> "SSH: 连接错误"
            }
        )

        if (showForm) {
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = user,
                            onValueChange = { user = it },
                            label = { Text("用户名") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("密码") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                showForm = false
                                vm.connect(host, port.toIntOrNull() ?: 22, user, password)
                            },
                            enabled = host.isNotBlank() && !connecting,
                        ) { Text(if (connecting) "连接中..." else "连接") }
                        if (history.isNotEmpty()) {
                            OutlinedButton(onClick = { showForm = false }) { Text("隐藏") }
                        }
                        if (history.isNotEmpty()) {
                            Text(
                                "最近: " + history.take(3).joinToString("  ") { "${it.user}@${it.host}" },
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.align(Alignment.CenterVertically),
                            )
                        }
                    }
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
