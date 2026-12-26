package com.ottpulse.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ottpulse.app.data.MovieRepository
import com.ottpulse.app.data.RemoteFeedClient
import com.ottpulse.app.data.SettingsStore
import com.ottpulse.app.data.SyncResult
import com.ottpulse.app.data.WatchlistStore
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * Background WorkManager worker that runs daily to check today's OTT movie releases
 * (refreshing live feeds automatically if stale and auto-sync is enabled) and posts a notification.
 */
class DailyReleaseWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settingsStore = SettingsStore(applicationContext)
        val settings = settingsStore.load()
        if (!settings.remindersEnabled) return Result.success()

        // Ensure morning alerts reflect fresh OTT data when a live source is active and >23h old
        if (settings.canAutoSync && settings.isSyncStale(maxAgeMillis = TWENTY_THREE_HOURS_MILLIS)) {
            val syncResult = RemoteFeedClient.sync(settings, YearMonth.now())
            if (syncResult is SyncResult.Success) {
                val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"))
                settingsStore.saveCachedCatalogJson(syncResult.catalogJson)
                settingsStore.save(
                    settings.copy(
                        lastSyncTimestamp = stamp,
                        lastSyncEpochMillis = System.currentTimeMillis()
                    )
                )
            }
        }

        val cachedJson = settingsStore.loadCachedCatalogJson()
        val repository = if (cachedJson != null) {
            runCatching { MovieRepository.fromJson(cachedJson) }
                .getOrElse { MovieRepository.fromContext(applicationContext) }
        } else {
            MovieRepository.fromContext(applicationContext)
        }

        val savedIds = WatchlistStore(applicationContext).loadIds()
        val digest = NotificationHelper.buildDigest(
            today = LocalDate.now(),
            mode = settings.reminderMode,
            allMovies = repository.allMovies,
            savedIds = savedIds
        )

        if (digest != null) {
            NotificationHelper.showDigest(applicationContext, digest)
        }

        return Result.success()
    }

    companion object {
        private const val TWENTY_THREE_HOURS_MILLIS = 23L * 60L * 60L * 1000L
    }
}
