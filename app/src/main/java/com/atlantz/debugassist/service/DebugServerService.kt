package com.atlantz.debugassist.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.atlantz.debugassist.DebugAssistApp
import com.atlantz.debugassist.MainActivity
import com.atlantz.debugassist.R
import com.atlantz.debugassist.net.broker.BrokerManager
import com.atlantz.debugassist.net.http.FileServerHttpd
import com.atlantz.debugassist.net.tftp.SimpleTftpServer
import java.io.File

/**
 * Foreground service (dataSync) hosting the long-running debug servers:
 * TFTP, HTTP file server, and the Moquette MQTT broker.
 *
 * The actual server instances live in the singleton ServerRegistry so the UI
 * can observe their logs/state even across service restarts.
 */
object ServerRegistry {
    var tftpServer: SimpleTftpServer? = null
    var httpServer: FileServerHttpd? = null
    val broker = BrokerManager()
}

class DebugServerService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startInForeground()
        // Servers themselves are started/stopped by the UI via ServerRegistry;
        // the service only keeps the process foregrounded while any of them run.
        return START_STICKY
    }

    private fun startInForeground() {
        val notif = buildNotification()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(
                NOTIF_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }

    private fun buildNotification(): Notification {
        val tapIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val registry = ServerRegistry
        val running = buildList {
            if (registry.tftpServer?.isRunning == true) add("TFTP")
            if (registry.httpServer != null) add("HTTP")
            if (registry.broker.state.value == com.atlantz.debugassist.net.broker.BrokerState.RUNNING) add("MQTT")
        }
        val text = if (running.isEmpty()) "调试服务运行中" else "运行中: " + running.joinToString(" / ")

        return NotificationCompat.Builder(this, DebugAssistApp.CHANNEL_SERVERS)
            .setSmallIcon(R.drawable.ic_stat_server)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(tapIntent)
            .build()
    }

    companion object {
        const val NOTIF_ID = 1001

        fun start(context: android.content.Context) {
            val intent = Intent(context, DebugServerService::class.java)
            context.startForegroundService(intent)
        }
    }
}
