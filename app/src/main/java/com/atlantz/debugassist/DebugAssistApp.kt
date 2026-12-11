package com.atlantz.debugassist

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

class DebugAssistApp : Application() {

    lateinit var settings: com.atlantz.debugassist.data.SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        app = this
        settings = com.atlantz.debugassist.data.SettingsRepository.get(this)
        createNotificationChannels()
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

        @Volatile private var app: DebugAssistApp? = null

        fun get(): DebugAssistApp = app ?: throw IllegalStateException("Application not created")

        fun settingsRepository(context: Context): com.atlantz.debugassist.data.SettingsRepository =
            get().settings
    }
}
