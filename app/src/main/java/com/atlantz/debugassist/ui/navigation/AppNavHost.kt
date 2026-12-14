package com.atlantz.debugassist.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
import com.atlantz.debugassist.net.scan.GwType
import com.atlantz.debugassist.ui.gateway.GatewayDetailScreen
import com.atlantz.debugassist.ui.gateway.GatewayScreen
import com.atlantz.debugassist.ui.mqtt.MqttClientScreen
import com.atlantz.debugassist.ui.ssh.SshScreen
import com.atlantz.debugassist.ui.telnet.TelnetScreen
import kotlinx.coroutines.launch

enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    GATEWAY("gateway", "设备扫描", Icons.Filled.Router),
    MQTT("mqtt", "MQTT 客户端", Icons.Filled.SubdirectoryArrowRight),
    BROKER("broker", "命令下发", Icons.Filled.Storage),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                GatewayDrawer(
                    onNavigateDest = { dest ->
                        scope.launch { drawerState.close() }
                        if (dest == Dest.GATEWAY) {
                            navController.popBackStack(Dest.GATEWAY.route, inclusive = false, saveState = true)
                        } else {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onOpenGateway = { ip, type ->
                        scope.launch { drawerState.close() }
                        navController.navigate("gateway_detail?ip=$ip&type=$type")
                    },
                )
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("调试助手") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "菜单")
                        }
                    },
                )
            },
            bottomBar = {
                Column {
                ConnectedGatewaysBar(navController)
                NavigationBar {
                    Dest.entries.forEach { dest ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == dest.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (dest == Dest.GATEWAY) {
                                    // 从详情页点「设备扫描」：直接弹回扫描页
                                    navController.popBackStack(Dest.GATEWAY.route, inclusive = false, saveState = true)
                                } else {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) },
                        )
                    }
                }
                }
            },
        ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Dest.GATEWAY.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Dest.GATEWAY.route) {
                GatewayScreen(
                    onOpenRouter = { routerIp ->
                        navController.navigate("router_devices?ip=$routerIp")
                    },
                )
            }
            composable(
                route = "router_devices?ip={ip}",
                arguments = listOf(
                    navArgument("ip") { type = NavType.StringType },
                ),
            ) { entry ->
                com.atlantz.debugassist.ui.router.RouterDevicesScreen(
                    routerIp = entry.arguments?.getString("ip") ?: "",
                )
            }
            composable(
                route = "gateway_detail?ip={ip}&type={type}",
                arguments = listOf(
                    navArgument("ip") { type = NavType.StringType },
                    navArgument("type") { type = NavType.StringType; defaultValue = "GENERIC" },
                ),
            ) { entry ->
                val type = runCatching {
                    com.atlantz.debugassist.net.scan.GwType.valueOf(
                        entry.arguments?.getString("type") ?: "GENERIC"
                    )
                }.getOrDefault(com.atlantz.debugassist.net.scan.GwType.GENERIC)
                GatewayDetailScreen(
                    ip = entry.arguments?.getString("ip") ?: "",
                    type = type,
                )
            }
            composable(Dest.MQTT.route) { MqttClientScreen() }
            composable(Dest.BROKER.route) { com.atlantz.debugassist.ui.command.CommandScreen() }

            // SSH / Telnet are reached from gateway scan results, with host prefilled.
            composable(
                route = "ssh?host={host}&port={port}",
                arguments = listOf(
                    navArgument("host") { type = NavType.StringType; defaultValue = "" },
                    navArgument("port") { type = NavType.StringType; defaultValue = "22" },
                ),
            ) { entry ->
                SshScreen(
                    prefillHost = entry.arguments?.getString("host") ?: "",
                    prefillPort = entry.arguments?.getString("port") ?: "22",
                )
            }
            composable(
                route = "telnet?host={host}&port={port}",
                arguments = listOf(
                    navArgument("host") { type = NavType.StringType; defaultValue = "" },
                    navArgument("port") { type = NavType.StringType; defaultValue = "23" },
                ),
            ) { entry ->
                TelnetScreen(
                    prefillHost = entry.arguments?.getString("host") ?: "",
                    prefillPort = entry.arguments?.getString("port") ?: "23",
                )
            }
        }
    }
    }
}

/** 侧边栏：主页面快捷入口 + 所有网关会话（跨页面保持连接）。 */
@Composable
private fun GatewayDrawer(
    onNavigateDest: (Dest) -> Unit,
    onOpenGateway: (String, GwType) -> Unit,
) {
    val sessions by GatewaySessionRegistry.sessions.collectAsState()
    val clientIds by GatewaySessionRegistry.clientIds.collectAsState()
    val macs by GatewaySessionRegistry.macs.collectAsState()
    val scope = rememberCoroutineScope()

    LazyColumn(modifier = Modifier.padding(8.dp)) {
        item {
            Text("调试助手", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(12.dp))
        }
        items(Dest.entries.toList()) { dest ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateDest(dest) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(dest.icon, contentDescription = dest.label, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(dest.label, style = MaterialTheme.typography.bodyMedium)
            }
        }

        item {
            Text(
                "已连接网关 (${sessions.size})",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 4.dp),
            )
        }
        if (sessions.isEmpty()) {
            item {
                Text(
                    "暂无。扫描到网关进入工具页后显示在这里。",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
        items(sessions.asReversed()) { s ->
            val sshState by s.ssh.state.collectAsState()
            val telnetState by s.telnet.state.collectAsState()
            val connected = sshState.name == "CONNECTED" || telnetState.name == "CONNECTED"
            val connecting = sshState.name == "CONNECTING" || telnetState.name == "CONNECTING"
            val typeLabel = when (s.type) {
                GwType.ZIGBEE -> "zigbee中枢网关"
                GwType.PLC -> "plc中枢网关"
                GwType.GENERIC -> "设备"
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .clickable { onOpenGateway(s.ip, s.type) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        // 主行显示 clientId（zigbee/PLC 均 = wifi MAC 去冒号），未知时回退 MAC、IP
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
                    TextButton(onClick = { scope.launch { GatewaySessionRegistry.disconnect(s.ip) } }) {
                        Text("断开")
                    }
                }
            }
        }
    }
}

/** 底部常驻「已连接网关」栏：所有页面可见，点击进详情页。 */
@Composable
private fun ConnectedGatewaysBar(navController: androidx.navigation.NavController) {
    val sessions by GatewaySessionRegistry.sessions.collectAsState()
    if (sessions.isEmpty()) return
    val clientIds by GatewaySessionRegistry.clientIds.collectAsState()
    val macs by GatewaySessionRegistry.macs.collectAsState()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "已连接网关 (${sessions.size})",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp),
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(sessions.asReversed(), key = { it.ip }) { s ->
                val sshState by s.ssh.state.collectAsState()
                val telnetState by s.telnet.state.collectAsState()
                val connected = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTED ||
                    telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED
                val connecting = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTING ||
                    telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTING
                Card(
                    modifier = Modifier.clickable {
                        navController.navigate("gateway_detail?ip=${s.ip}&type=${s.type.name}")
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    when {
                                        connected -> MaterialTheme.colorScheme.primary
                                        connecting -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                ),
                        )
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text(
                                clientIds[s.ip] ?: macs[s.ip] ?: s.ip,
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = FontFamily.Monospace,
                            )
                            Text(
                                when {
                                    connected -> "已连接"
                                    connecting -> "连接中"
                                    else -> "已断开"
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
            }
        }
    }
}
