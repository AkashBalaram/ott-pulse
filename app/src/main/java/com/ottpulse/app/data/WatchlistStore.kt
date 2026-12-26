package com.ottpulse.app.data

import android.content.Context

/**
 * Persists user-bookmarked OTT releases locally via SharedPreferences.
 */
class WatchlistStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadIds(): Set<String> {
        return prefs.getStringSet(KEY_SAVED_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun saveIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_SAVED_IDS, ids).apply()
    }

    companion object {
        private const val PREFS_NAME = "ott_pulse_watchlist"
        private const val KEY_SAVED_IDS = "saved_movie_ids"
    }
}
