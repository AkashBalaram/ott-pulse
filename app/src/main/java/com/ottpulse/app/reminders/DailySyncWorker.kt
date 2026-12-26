package com.ottpulse.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ottpulse.app.data.RemoteFeedClient
import com.ottpulse.app.data.SettingsStore
import com.ottpulse.app.data.SyncResult
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * Periodic WorkManager job that refreshes OTT movie release dates, platforms, and posters
 * once every 24 hours whenever a live data source (TMDB, Watchmode, or Custom JSON URL) is enabled.
 */
class DailySyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settingsStore = SettingsStore(applicationContext)
        val settings = settingsStore.load()
        if (!settings.canAutoSync) {
            return Result.success()
        }

        return when (val result = RemoteFeedClient.sync(settings, YearMonth.now())) {
            is SyncResult.Success -> {
                val nowMillis = System.currentTimeMillis()
                val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"))
                settingsStore.saveCachedCatalogJson(result.catalogJson)
                settingsStore.save(
                    settings.copy(
                        lastSyncTimestamp = stamp,
                        lastSyncEpochMillis = nowMillis
                    )
                )
                Result.success()
            }

            is SyncResult.Failure -> {
                if (shouldRetryFailure(result.message, runAttemptCount)) {
                    Result.retry()
                } else {
                    Result.failure()
                }
            }
        }
    }

    companion object {
        private const val MAX_RETRY_ATTEMPTS = 2

        internal fun shouldRetryFailure(message: String, runAttemptCount: Int): Boolean {
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) return false
            val lower = message.lowercase()
            // Don't retry configuration errors (missing key or invalid URL)
            if (lower.contains("enter your") || lower.contains("valid http")) return false
            return true
        }
    }
}
