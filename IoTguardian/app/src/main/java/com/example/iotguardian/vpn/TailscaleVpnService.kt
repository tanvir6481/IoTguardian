package com.example.iotguardian.vpn

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.iotguardian.MainActivity
import com.example.iotguardian.R

class TailscaleVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var isRunning = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val command = intent?.getStringExtra("command")

        when (command) {
            "start" -> startVPN()
            "stop" -> stopVPN()
        }

        return START_STICKY
    }

    private fun startVPN() {
        if (isRunning) return

        try {
            startForeground(1, createNotification())

            val builder = Builder()
                .setSession("IoT Guardian VPN")
                .setMtu(1500)
                .addAddress("10.0.0.2", 32)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("8.8.8.8")
                .addDnsServer("1.1.1.1")

            vpnInterface = builder.establish()
            isRunning = true

        } catch (e: Exception) {
            e.printStackTrace()
            stopVPN()
        }
    }

    private fun stopVPN() {
        try {
            vpnInterface?.close()
            vpnInterface = null
            isRunning = false
            stopForeground(true)
            stopSelf()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, "vpn_channel")
            .setContentTitle("IoT Guardian VPN")
            .setContentText("Secure tunnel active")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        stopVPN()
        super.onDestroy()
    }
}