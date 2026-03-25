package com.example.iotguardian.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.iotguardian.data.source.remote.MqttService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CommandExecutorService : Service() {

    @Inject
    lateinit var mqttService: MqttService

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val pin = intent?.getIntExtra("pin", 0) ?: 0
        val value = intent?.getIntExtra("value", 0) ?: 0

        mqttService.sendCommand(pin, value)
        Log.d("CommandExecutor", "Command sent: pin=$pin, value=$value")

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}