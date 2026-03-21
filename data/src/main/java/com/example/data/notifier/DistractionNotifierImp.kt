package com.example.data.notifier

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.domain.entity.DistractionType
import com.example.domain.notifier.DistractionNotifier
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class DistractionNotifierImp @Inject constructor(
    @ApplicationContext private val context: Context
) : DistractionNotifier {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    override fun notify(reason: DistractionType) {
        val (title, message) = when (reason) {
            DistractionType.NOISE -> "Noise Detected" to "High noise level detected. Stay focused!"
            DistractionType.MOTION -> "Movement Detected" to "Device movement detected. Stay focused!"
            else -> { return }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(reason.ordinal, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for distractions detected during focus sessions"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "distraction_channel"
        private const val CHANNEL_NAME = "Distraction Alerts"
    }
}
