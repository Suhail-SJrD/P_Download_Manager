package com.example.smartdownload

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import android.content.pm.ServiceInfo
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.smartdownload.repository.DownloadRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DownloadService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val channelId = "download_channel"
    private val notificationId = 1001

    override fun onCreate() {
        super.onCreate()
        Log.d("DownloadService", "onCreate")
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?, flags: Int, startId: Int
    ): Int {

        val url = intent?.getStringExtra("DOWNLOAD_URL")


        Log.d("DownloadService", "$url")

        if (url.isNullOrBlank()) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        // Start foreground immediately
        startDownloadNotification()

        serviceScope.launch {
            val notificationManager = getSystemService(NotificationManager::class.java)

            try {

                val downloader = DownloadRepository(this@DownloadService)
//
//
                downloader.downloadFile(url)

                showCompletedNotification(notificationManager , message = "completed")
                // We will connect your existing repository here.
                // Actual download implementation comes in Step 5.

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf(startId)
            }
        }

        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Downloads", NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }
    }

    private fun startDownloadNotification() {

        val notification = NotificationCompat.Builder(
            this, channelId
        ).setContentTitle("Downloading file")
            .setContentText("Your download is in progress")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setProgress(100, 0, true).build()

        ServiceCompat.startForeground(
            this, notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
    }

    private fun showCompletedNotification(manager: NotificationManager, message: String) {
        val completedNotification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Download Complete")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setAutoCancel(true) // User can tap/swipe away
            .setOngoing(false)   // Not ongoing anymore
            .build()

        manager.notify(1002, completedNotification)
    }

    companion object {

        fun start(context: Context, url: String) {

            val intent = Intent(
                context, DownloadService::class.java
            ).apply {
                putExtra("DOWNLOAD_URL", url)
            }

            ContextCompat.startForegroundService(
                context, intent
            )
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
