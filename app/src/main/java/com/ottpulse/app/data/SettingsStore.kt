package com.ottpulse.app.data

import android.content.Context
import android.content.SharedPreferences

enum class FeedSource(val label: String, val description: String) {
    BUNDLED("Curated Offline", "Preloaded Oct 2026 – Jan 2027 Indian & Hollywood schedule"),
    TMDB("TMDB Live API", "Fetches movies & Indian/US streaming providers via your TMDB v3 API key"),
    WATCHMODE("Watchmode Live API", "Fetches OTT release dates & streaming platforms via Watchmode key"),
    CUSTOM_JSON("Custom JSON URL", "Syncs any hosted ott_releases.json feed without app updates")
}

enum class ReminderMode(val label: String) {
    DAILY_ALL("Daily Summary (All + Watchlist)"),
    WATCHLIST_ONLY("Watchlist Releases Only"),
    FRIDAY_WEEKEND("Friday Weekend Drops")
}

data class AppSettings(
    val activeSource: FeedSource = FeedSource.BUNDLED,
    val tmdbApiKey: String = "",
    val watchmodeApiKey: String = "",
    val customJsonUrl: String = "",
    val watchRegion: String = "IN",
    val remindersEnabled: Boolean = false,
    val reminderMode: ReminderMode = ReminderMode.DAILY_ALL,
    val reminderHour: Int = 9,
    val lastSyncTimestamp: String = ""
)

class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val sourceName = prefs.getString(KEY_SOURCE, FeedSource.BUNDLED.name)
        val source = runCatching { FeedSource.valueOf(sourceName ?: FeedSource.BUNDLED.name) }
            .getOrDefault(FeedSource.BUNDLED)

        val modeName = prefs.getString(KEY_REMINDER_MODE, ReminderMode.DAILY_ALL.name)
        val mode = runCatching { ReminderMode.valueOf(modeName ?: ReminderMode.DAILY_ALL.name) }
            .getOrDefault(ReminderMode.DAILY_ALL)

        return AppSettings(
            activeSource = source,
            tmdbApiKey = prefs.getString(KEY_TMDB, "").orEmpty(),
            watchmodeApiKey = prefs.getString(KEY_WATCHMODE, "").orEmpty(),
            customJsonUrl = prefs.getString(KEY_CUSTOM_URL, "").orEmpty(),
            watchRegion = prefs.getString(KEY_WATCH_REGION, "IN").orEmpty().ifBlank { "IN" },
            remindersEnabled = prefs.getBoolean(KEY_REMINDERS_ENABLED, false),
            reminderMode = mode,
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 9).coerceIn(0, 23),
            lastSyncTimestamp = prefs.getString(KEY_LAST_SYNC, "").orEmpty()
        )
    }

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_SOURCE, settings.activeSource.name)
            .putString(KEY_TMDB, settings.tmdbApiKey.trim())
            .putString(KEY_WATCHMODE, settings.watchmodeApiKey.trim())
            .putString(KEY_CUSTOM_URL, settings.customJsonUrl.trim())
            .putString(KEY_WATCH_REGION, settings.watchRegion.trim().uppercase().ifBlank { "IN" })
            .putBoolean(KEY_REMINDERS_ENABLED, settings.remindersEnabled)
            .putString(KEY_REMINDER_MODE, settings.reminderMode.name)
            .putInt(KEY_REMINDER_HOUR, settings.reminderHour.coerceIn(0, 23))
            .putString(KEY_LAST_SYNC, settings.lastSyncTimestamp)
            .apply()
    }

    fun saveCachedCatalogJson(json: String) {
        prefs.edit().putString(KEY_CACHED_JSON, json).apply()
    }

    fun loadCachedCatalogJson(): String? {
        return prefs.getString(KEY_CACHED_JSON, null)?.takeIf { it.isNotBlank() }
    }

    fun clearCachedCatalog() {
        prefs.edit()
            .remove(KEY_CACHED_JSON)
            .putString(KEY_LAST_SYNC, "")
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "ott_pulse_settings"
        private const val KEY_SOURCE = "feed_source"
        private const val KEY_TMDB = "tmdb_api_key"
        private const val KEY_WATCHMODE = "watchmode_api_key"
        private const val KEY_CUSTOM_URL = "custom_json_url"
        private const val KEY_WATCH_REGION = "watch_region"
        private const val KEY_REMINDERS_ENABLED = "reminders_enabled"
        private const val KEY_REMINDER_MODE = "reminder_mode"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_LAST_SYNC = "last_sync_timestamp"
        private const val KEY_CACHED_JSON = "cached_catalog_json"
    }
}
