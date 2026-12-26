package com.ottpulse.app.reminders

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ottpulse.app.data.AppSettings
import java.util.concurrent.TimeUnit

/**
 * Schedules or cancels the unique 24-hour periodic OTT catalog sync worker.
 */
object AutoSyncScheduler {
    const val UNIQUE_WORK_NAME = "ott_pulse_daily_sync"
    const val SYNC_INTERVAL_HOURS = 24L

    fun syncForSettings(context: Context, settings: AppSettings) {
        if (settings.canAutoSync) {
            scheduleEvery24Hours(context, wifiOnly = settings.wifiOnlySync)
        } else {
            cancel(context)
        }
    }

    fun scheduleEvery24Hours(context: Context, wifiOnly: Boolean) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<DailySyncWorker>(
            SYNC_INTERVAL_HOURS,
            TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }
}
