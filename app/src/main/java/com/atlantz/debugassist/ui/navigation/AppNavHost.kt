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
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Info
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
import com.atlantz.debugassist.ui.gateway.GatewaysScreen
import com.atlantz.debugassist.ui.mqtt.MqttClientScreen
import com.atlantz.debugassist.ui.ssh.SshScreen
import com.atlantz.debugassist.ui.telnet.TelnetScreen
import kotlinx.coroutines.launch

enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    GATEWAY("gateway", "设备扫描", Icons.Filled.Router),
    GATEWAYS("gateways", "已连接网关", Icons.Filled.Devices),
    MQTT("mqtt", "MQTT 日志", Icons.Filled.SubdirectoryArrowRight),
    BROKER("broker", "命令下发", Icons.Filled.Storage),
    ABOUT("about", "关于", Icons.Filled.Info),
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
                    onOpenGateway = { ip, type ->
                        scope.launch { drawerState.close() }
                        GatewaySessionRegistry.setCurrent(ip, type)
                        // 跳到底部「已连接网关」Tab（其内部直接渲染详情页）
                        navController.popBackStack(Dest.GATEWAYS.route, inclusive = false, saveState = true)
                        if (navController.currentDestination?.route != Dest.GATEWAYS.route) {
                            navController.navigate(Dest.GATEWAYS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                )
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        // 网关详情页：标题区显示 类型 + 连接状态/IP/MAC（与三条杠同一行）
                        // 覆盖两个入口：gateway_detail 路由与「已连接网关」Tab（gateways）
                        val onDetail = currentDestination?.route == "gateway_detail?ip={ip}&type={type}" ||
                            currentDestination?.route == "gateways"
                        if (onDetail) {
                            val sessions by GatewaySessionRegistry.sessions.collectAsState()
                            val clientIds by GatewaySessionRegistry.clientIds.collectAsState()
                            val macs by GatewaySessionRegistry.macs.collectAsState()
                            val dip = backStackEntry?.arguments?.getString("ip")
                                ?.takeIf { it.isNotBlank() }
                                ?: GatewaySessionRegistry.currentIp.collectAsState().value ?: ""
                            val s = sessions.firstOrNull { it.ip == dip }
                            val sshState by s?.ssh?.state?.collectAsState()
                                ?: androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(null) }
                            val telnetState by s?.telnet?.state?.collectAsState()
                                ?: androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(null) }
                            val connected = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTED ||
                                telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTED
                            val connecting = sshState == com.atlantz.debugassist.net.ssh.SshState.CONNECTING ||
                                telnetState == com.atlantz.debugassist.net.telnet.TelnetState.CONNECTING
                            val typeLabel = when (s?.type) {
                                com.atlantz.debugassist.net.scan.GwType.ZIGBEE -> "zigbee中枢网关"
                                com.atlantz.debugassist.net.scan.GwType.PLC -> "plc中枢网关"
                                else -> "设备"
                            }
                            val cid = clientIds[dip] ?: macs[dip] ?: ""
                            val macText = if (cid.contains(":")) cid
                                else cid.chunked(2).joinToString(":").uppercase()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    typeLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${
                                            when {
                                                connected -> "已连接"
                                                connecting -> "连接中"
                                                else -> "未连接"
                                            }
                                        } · $dip",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = when {
                                            connected -> MaterialTheme.colorScheme.primary
                                            connecting -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.outline
                                        },
                                    )
                                    if (macText.isNotBlank()) {
                                        Text(
                                            "MAC $macText",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.outline,
                                        )
                                    }
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "菜单")
                        }
                    },
                )
            },
            bottomBar = {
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
                                } else if (dest == Dest.GATEWAYS) {
                                    // 从详情页点「已连接网关」：直接弹回该页
                                    navController.popBackStack(Dest.GATEWAYS.route, inclusive = false, saveState = true)
                                    if (navController.currentDestination?.route != Dest.GATEWAYS.route) {
                                        navController.navigate(Dest.GATEWAYS.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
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
            composable(Dest.GATEWAYS.route) {
                GatewaysScreen()
            }
            composable(Dest.MQTT.route) { MqttClientScreen() }
            composable(Dest.ABOUT.route) { com.atlantz.debugassist.ui.about.AboutScreen() }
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
    onOpenGateway: (String, GwType) -> Unit,
) {
    val sessions by GatewaySessionRegistry.sessions.collectAsState()
    val clientIds by GatewaySessionRegistry.clientIds.collectAsState()
    val macs by GatewaySessionRegistry.macs.collectAsState()
    val scope = rememberCoroutineScope()

    LazyColumn(modifier = Modifier.padding(8.dp)) {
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
