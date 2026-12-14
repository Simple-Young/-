package com.atlantz.debugassist.ui.gateway

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.atlantz.debugassist.net.gateway.GatewaySessionRegistry

/**
 * 已连接网关 Tab：不显示设备列表，直接渲染当前网关的详情页。
 * 当前网关由侧边栏点击 / 扫描连接时设定；没有已连接网关时什么都不显示。
 */
@Composable
fun GatewaysScreen() {
    val sessions by GatewaySessionRegistry.sessions.collectAsState()
    val currentIp by GatewaySessionRegistry.currentIp.collectAsState()
    val entry = currentIp?.let { ip -> sessions.firstOrNull { it.ip == ip } }
        ?: sessions.lastOrNull()
    if (entry == null) return
    GatewayDetailScreen(ip = entry.ip, type = entry.type)
}
