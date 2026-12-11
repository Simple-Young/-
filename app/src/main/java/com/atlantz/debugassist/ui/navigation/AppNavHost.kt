package com.atlantz.debugassist.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.atlantz.debugassist.ui.broker.BrokerScreen
import com.atlantz.debugassist.ui.files.FilesScreen
import com.atlantz.debugassist.ui.gateway.GatewayDetailScreen
import com.atlantz.debugassist.ui.gateway.GatewayScreen
import com.atlantz.debugassist.ui.mqtt.MqttClientScreen
import com.atlantz.debugassist.ui.ssh.SshScreen
import com.atlantz.debugassist.ui.telnet.TelnetScreen

enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    GATEWAY("gateway", "网关连接", Icons.Filled.Router),
    FILES("files", "文件服务", Icons.Filled.Folder),
    MQTT("mqtt", "MQTT 客户端", Icons.Filled.SubdirectoryArrowRight),
    BROKER("broker", "MQTT 服务端", Icons.Filled.Storage),
}

@Composable
fun AppScaffold() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                Dest.entries.forEach { dest ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == dest.route
                    } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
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
                    onOpenDevice = { ip, type ->
                        navController.navigate("gateway_detail?ip=$ip&type=$type")
                    },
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
            composable(Dest.FILES.route) { FilesScreen() }
            composable(Dest.MQTT.route) { MqttClientScreen() }
            composable(Dest.BROKER.route) { BrokerScreen() }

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
