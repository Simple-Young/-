package com.atlantz.debugassist

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DebugAssistApp : Application() {

    lateinit var settings: com.atlantz.debugassist.data.SettingsRepository
        private set

    private val appScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )

    override fun onCreate() {
        super.onCreate()
        app = this
        settings = com.atlantz.debugassist.data.SettingsRepository.get(this)
        createNotificationChannels()
        startBuiltInServers()
    }

    /** 内置文件服务：TFTP + HTTP 随 App 自动启动（原「文件服务」页已移除）。 */
    private fun startBuiltInServers() {
        appScope.launch {
            val registry = com.atlantz.debugassist.service.ServerRegistry
            val root = java.io.File(
                getExternalFilesDir(null)?.absolutePath ?: filesDir.absolutePath
            ).apply { mkdirs() }
            val tftpPort = settings.tftpPort().first()
            val httpPort = settings.httpPort().first()
            if (registry.tftpServer == null) {
                val tftp = com.atlantz.debugassist.net.tftp.SimpleTftpServer(root, tftpPort)
                if (tftp.start()) registry.tftpServer = tftp
            }
            if (registry.httpServer == null) {
                val http = com.atlantz.debugassist.net.http.FileServerHttpd(root, httpPort)
                runCatching { http.start(5000) }.onSuccess { registry.httpServer = http }
            }
            // 前台服务只负责常驻通知；系统不允许启动时（如锁屏状态下被拉起，
            // Android 12+ 抛 ForegroundServiceStartNotAllowedException）不能让 App 崩溃，
            // TFTP/HTTP 此时已在进程内启动，照常可用
            runCatching {
                com.atlantz.debugassist.service.DebugServerService.start(this@DebugAssistApp)
            }.onFailure {
                android.util.Log.w(TAG, "前台服务启动被系统拒绝: ${it.message}")
            }
        }
    }

    private fun createNotificationChannels() {
        val channel = NotificationChannel(
            CHANNEL_SERVERS,
            getString(R.string.notif_channel_servers),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notif_channel_servers_desc)
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_SERVERS = "servers"
        private const val TAG = "DebugAssistApp"

        @Volatile private var app: DebugAssistApp? = null

        fun get(): DebugAssistApp = app ?: throw IllegalStateException("Application not created")

        fun settingsRepository(context: Context): com.atlantz.debugassist.data.SettingsRepository =
            get().settings
    }
}
