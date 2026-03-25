package com.example.iotguardian

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class IoTGuardianApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val iotChannel = NotificationChannel(
                "iot_channel",
                "IoT Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical IoT device alerts"
                enableVibration(true)
            }

            val vpnChannel = NotificationChannel(
                "vpn_channel",
                "VPN Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Tailscale VPN connection status"
            }

            val heartbeatChannel = NotificationChannel(
                "heartbeat_channel",
                "Heartbeat Service",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(iotChannel)
            manager.createNotificationChannel(vpnChannel)
            manager.createNotificationChannel(heartbeatChannel)
        }
    }
}