package com.example.iotguardian.scheduler

import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.iotguardian.service.CommandExecutorService
import kotlinx.coroutines.delay

class CommandWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val pin = inputData.getInt("pin", 0)
        val value = inputData.getInt("value", 0)
        val duration = inputData.getLong("duration", 0)

        sendCommand(pin, value)

        if (duration > 0 && value == 1) {
            delay(duration)
            sendCommand(pin, 0)
        }

        return Result.success()
    }

    private fun sendCommand(pin: Int, value: Int) {
        val intent = Intent(applicationContext, CommandExecutorService::class.java).apply {
            putExtra("pin", pin)
            putExtra("value", value)
        }
        applicationContext.startService(intent)
    }
}