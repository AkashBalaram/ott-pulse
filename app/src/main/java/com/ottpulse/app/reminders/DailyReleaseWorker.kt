package com.ottpulse.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ottpulse.app.data.MovieRepository
import com.ottpulse.app.data.SettingsStore
import com.ottpulse.app.data.WatchlistStore
import java.time.LocalDate

/**
 * Background WorkManager worker that runs daily to check today's OTT movie releases
 * (from cached live feed if synced, otherwise the bundled catalog) and posts a notification.
 */
class DailyReleaseWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settingsStore = SettingsStore(applicationContext)
        val settings = settingsStore.load()
        if (!settings.remindersEnabled) return Result.success()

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
}
