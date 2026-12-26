
package com.jarvis.wake

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder

import com.openwakeword.OpenWakeWord

class WakeService : Service() {

    private var detector: OpenWakeWord? = null

    companion object {
        private const val CHANNEL_ID = "jarvis_channel"
        private const val SERVICE_NOTIFICATION = 1
        private const val WAKE_NOTIFICATION = 2
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        startForeground(
            SERVICE_NOTIFICATION,
            createNotification("JARVIS is listening for Hey JARVIS")
        )

        if (detector == null) {
            try {
                detector = OpenWakeWord.Builder(this)
                    .setModel(OpenWakeWord.BuiltInModel.HEY_JARVIS)
                    .setThreshold(0.5f)
                    .build()

                detector?.start { score ->
                    showWakeNotification()
                }

            } catch (e: Exception) {
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun createNotification(message: String): Notification {
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("JARVIS Wake")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
    }

    private fun showWakeNotification() {

        val openChatGPT = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://chatgpt.com")
        )

        val pendingIntent = PendingIntent.getActivity(
            this,
            10,
            openChatGPT,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("JARVIS activated")
            .setContentText("Tap to open ChatGPT")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(
            NotificationManager::class.java
        )

        manager.notify(WAKE_NOTIFICATION, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "JARVIS Wake Detection",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        detector?.stop()
        detector?.release()
        detector = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
