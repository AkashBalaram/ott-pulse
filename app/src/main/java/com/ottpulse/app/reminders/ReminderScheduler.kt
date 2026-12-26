package com.ottpulse.app.reminders

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val UNIQUE_WORK_NAME = "ott_pulse_daily_reminder"

    fun computeInitialDelayMinutes(targetHour: Int, now: LocalDateTime = LocalDateTime.now()): Long {
        val safeHour = targetHour.coerceIn(0, 23)
        var nextRun = now.withHour(safeHour).withMinute(0).withSecond(0).withNano(0)
        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1)
        }
        return Duration.between(now, nextRun).toMinutes().coerceAtLeast(1L)
    }

    fun scheduleDaily(context: Context, targetHour: Int) {
        NotificationHelper.ensureChannel(context)
        val initialDelay = computeInitialDelayMinutes(targetHour)
        val request = PeriodicWorkRequestBuilder<DailyReleaseWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MINUTES)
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
