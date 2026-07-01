package com.echolens.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class EchoLensApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)

        val captureChannel = NotificationChannel(
            CHANNEL_CAPTURE,
            "EchoLens Listening",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Persistent notification while EchoLens is capturing audio in the background"
            setShowBadge(false)
        }

        val alertChannel = NotificationChannel(
            CHANNEL_ALERTS,
            "Memory Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for nearby memories and saved echoes"
        }

        val geofenceChannel = NotificationChannel(
            CHANNEL_GEOFENCE,
            "Nearby Memories",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alert when you return to a place where you captured a memory"
        }

        notificationManager.createNotificationChannels(
            listOf(captureChannel, alertChannel, geofenceChannel)
        )
    }

    companion object {
        const val CHANNEL_CAPTURE = "channel_capture"
        const val CHANNEL_ALERTS = "channel_alerts"
        const val CHANNEL_GEOFENCE = "channel_geofence"
    }
}
