package com.ottpulse.app

import com.ottpulse.app.data.MovieRepository
import com.ottpulse.app.data.RegionFilter
import com.ottpulse.app.data.ReminderMode
import com.ottpulse.app.data.RemoteFeedClient
import com.ottpulse.app.reminders.NotificationHelper
import com.ottpulse.app.reminders.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime

class RemoteFeedAndReminderTest {

    private fun loadBundledRepository(): MovieRepository {
        val candidates = listOf(
            File("src/main/res/raw/ott_releases.json"),
            File("app/src/main/res/raw/ott_releases.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate ott_releases.json")
        return MovieRepository.fromJson(file.readText())
    }

    @Test
    fun parsesTmdbDiscoverAndWatchProviderJson() {
        val discoverJson = """
            {
              "results": [
                {
                  "id": 99123,
                  "title": "Sample Hindi Thriller",
                  "release_date": "2027-02-14",
                  "original_language": "hi",
                  "genre_ids": [53, 80],
                  "overview": "A gripping mystery.",
                  "vote_average": 7.8
                }
              ]
            }
        """.trimIndent()

        val parsed = RemoteFeedClient.parseTmdbDiscoverJson(discoverJson, RegionFilter.INDIAN)
        assertEquals(1, parsed.size)
        assertEquals("tmdb-99123", parsed.first().id)
        assertEquals("Hindi", parsed.first().languages?.first())
        assertEquals(listOf("Thriller", "Crime"), parsed.first().genres)
        assertEquals("7.8", parsed.first().rating)

        val providersJson = """
            {
              "results": {
                "IN": {
                  "flatrate": [
                    { "provider_name": "Amazon Prime Video" }
                  ]
                }
              }
            }
        """.trimIndent()
        assertEquals("Prime Video", RemoteFeedClient.extractTmdbProviderName(providersJson, "IN"))
        assertNull(RemoteFeedClient.extractTmdbProviderName(providersJson, "US"))
    }

    @Test
    fun parsesWatchmodeReleasesJson() {
        val json = """
            {
              "releases": [
                {
                  "id": 555,
                  "title": "Skyline Run",
                  "source_release_date": "2027-02-05",
                  "source_name": "Disney Plus Hotstar",
                  "original_language": "en",
                  "is_original": 1
                },
                {
                  "id": 556,
                  "title": "Katha",
                  "source_release_date": "2027-02-06",
                  "source_name": "Sony LIV",
                  "original_language": "te",
                  "is_original": 0
                }
              ]
            }
        """.trimIndent()

        val releases = RemoteFeedClient.parseWatchmodeReleasesJson(json)
        assertEquals(2, releases.size)
        assertEquals("JioHotstar", releases[0].platform)
        assertEquals("Hollywood", releases[0].region)
        assertEquals("SonyLIV", releases[1].platform)
        assertEquals("Indian", releases[1].region)
        assertEquals(listOf("Telugu"), releases[1].languages)
    }

    @Test
    fun parsesCustomJsonArrayFeed() {
        val rawArray = """
            [
              {
                "id": "custom-1",
                "title": "Midnight Express 2027",
                "releaseDate": "2027-03-01",
                "platform": "Netflix",
                "region": "Hollywood",
                "languages": ["English"]
              }
            ]
        """.trimIndent()

        val normalized = RemoteFeedClient.parseCustomCatalogJson(rawArray)
        val repo = MovieRepository.fromJson(normalized)
        assertEquals(1, repo.allMovies.size)
        assertEquals("Midnight Express 2027", repo.allMovies.first().title)
        assertEquals(LocalDate.of(2027, 3, 1), repo.allMovies.first().releaseDate)
    }

    @Test
    fun buildsDailyWatchlistAndFridayReminderDigests() {
        val repo = loadBundledRepository()
        val christmas = LocalDate.of(2026, 12, 25) // Friday!

        val daily = NotificationHelper.buildDigest(christmas, ReminderMode.DAILY_ALL, repo.allMovies, emptySet())
        assertNotNull(daily)
        assertTrue(daily!!.movieCount >= 5)
        assertTrue(daily.body.contains("Haiwaan"))

        val watchlistNone = NotificationHelper.buildDigest(christmas, ReminderMode.WATCHLIST_ONLY, repo.allMovies, emptySet())
        assertNull(watchlistNone)

        val watchlistOne = NotificationHelper.buildDigest(christmas, ReminderMode.WATCHLIST_ONLY, repo.allMovies, setOf("haiwaan-2026"))
        assertNotNull(watchlistOne)
        assertEquals(1, watchlistOne!!.movieCount)
        assertTrue(watchlistOne.body.contains("SonyLIV"))

        val fridayWeekend = NotificationHelper.buildDigest(christmas, ReminderMode.FRIDAY_WEEKEND, repo.allMovies, emptySet())
        assertNotNull(fridayWeekend)
        assertTrue(fridayWeekend!!.title.contains("weekend OTT"))

        val thursdaySkip = NotificationHelper.buildDigest(LocalDate.of(2026, 12, 24), ReminderMode.FRIDAY_WEEKEND, repo.allMovies, emptySet())
        assertNull(thursdaySkip)
    }

    @Test
    fun computesInitialReminderDelayToNextTargetHour() {
        val morningNow = LocalDateTime.of(2026, 12, 26, 7, 30)
        assertEquals(90L, ReminderScheduler.computeInitialDelayMinutes(targetHour = 9, now = morningNow))

        val eveningNow = LocalDateTime.of(2026, 12, 26, 20, 0)
        assertEquals(13 * 60L, ReminderScheduler.computeInitialDelayMinutes(targetHour = 9, now = eveningNow))
    }

    @Test
    fun checks24HourSyncStalenessAndAutoSyncEligibility() {
        val bundled = com.ottpulse.app.data.AppSettings(
            activeSource = com.ottpulse.app.data.FeedSource.BUNDLED,
            autoSyncEnabled = true
        )
        assertEquals(false, bundled.canAutoSync)

        val tmdb = bundled.copy(
            activeSource = com.ottpulse.app.data.FeedSource.TMDB,
            tmdbApiKey = "demo-key"
        )
        assertTrue(tmdb.canAutoSync)
        assertTrue(tmdb.isSyncStale(nowMillis = 1_000_000L))

        val now = 100L * 60L * 60L * 1000L
        val fresh = tmdb.copy(lastSyncEpochMillis = now - (12L * 60L * 60L * 1000L))
        assertEquals(false, fresh.isSyncStale(nowMillis = now))

        val expired = tmdb.copy(lastSyncEpochMillis = now - com.ottpulse.app.data.AppSettings.TWENTY_FOUR_HOURS_MILLIS)
        assertTrue(expired.isSyncStale(nowMillis = now))
    }

    @Test
    fun retriesTransientSyncFailuresButNotConfigErrors() {
        assertTrue(com.ottpulse.app.reminders.DailySyncWorker.shouldRetryFailure("TMDB sync failed: HTTP 503", runAttemptCount = 0))
        assertEquals(false, com.ottpulse.app.reminders.DailySyncWorker.shouldRetryFailure("TMDB sync failed: HTTP 503", runAttemptCount = 2))
        assertEquals(false, com.ottpulse.app.reminders.DailySyncWorker.shouldRetryFailure("Enter your TMDB v3 API key in Settings first.", runAttemptCount = 0))
        assertEquals(false, com.ottpulse.app.reminders.DailySyncWorker.shouldRetryFailure("Enter a valid http:// or https:// JSON feed URL.", runAttemptCount = 0))
    }
}
