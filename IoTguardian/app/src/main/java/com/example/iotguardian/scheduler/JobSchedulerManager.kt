package com.example.iotguardian.scheduler

import android.content.Context
import android.content.Intent
import androidx.work.*
import com.example.iotguardian.service.CommandExecutorService
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JobSchedulerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val workManager = WorkManager.getInstance(context)

    fun scheduleJob(
        pin: Int,
        value: Int,
        startTime: Long,
        duration: Long,
        repeatType: String
    ) {
        val data = workDataOf(
            "pin" to pin,
            "value" to value,
            "duration" to duration
        )

        val workRequest = OneTimeWorkRequestBuilder<CommandWorker>()
            .setInitialDelay(startTime - System.currentTimeMillis(), TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        workManager.enqueue(workRequest)

        if (repeatType != "Once") {
            val repeatInterval = when (repeatType) {
                "Daily" -> TimeUnit.DAYS.toMillis(1)
                "Weekly" -> TimeUnit.DAYS.toMillis(7)
                "Monthly" -> TimeUnit.DAYS.toMillis(30)
                else -> 0
            }

            if (repeatInterval > 0) {
                val periodicRequest = PeriodicWorkRequestBuilder<CommandWorker>(
                    repeatInterval, TimeUnit.MILLISECONDS
                )
                    .setInputData(data)
                    .build()

                workManager.enqueue(periodicRequest)
            }
        }
    }

    fun cancelAllJobs() {
        workManager.cancelAllWork()
    }
}