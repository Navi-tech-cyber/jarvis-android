
package com.jarvis.wake

import android.app.*
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder

class WakeService : Service() {

    private val channelId = "jarvis_wake"

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val manager = getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "JARVIS Wake",
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }

        val notification = Notification.Builder(this, channelId)
            .setContentTitle("JARVIS")
            .setContentText("JARVIS service is active")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()

        startForeground(1, notification)

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
