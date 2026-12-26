package com.ottpulse.app.data

import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

sealed class SyncResult {
    data class Success(
        val catalogJson: String,
        val movieCount: Int,
        val sourceLabel: String
    ) : SyncResult()

    data class Failure(val message: String) : SyncResult()
}

/**
 * Fetches live OTT release schedules from TMDB, Watchmode, or a custom hosted JSON URL.
 * Pure parser helpers are internal/public so they can be verified offline with JUnit.
 */
object RemoteFeedClient {
    private val gson = Gson()
    private const val TIMEOUT_MS = 12_000

    private val TMDB_GENRES = mapOf(
        28 to "Action", 12 to "Adventure", 16 to "Animation", 35 to "Comedy",
        80 to "Crime", 99 to "Documentary", 18 to "Drama", 10751 to "Family",
        14 to "Fantasy", 36 to "History", 27 to "Horror", 10402 to "Music",
        9648 to "Mystery", 10749 to "Romance", 878 to "Sci-Fi", 53 to "Thriller",
        10752 to "War", 37 to "Western"
    )

    private val LANG_MAP = mapOf(
        "hi" to "Hindi", "te" to "Telugu", "ta" to "Tamil", "ml" to "Malayalam",
        "kn" to "Kannada", "bn" to "Bengali", "mr" to "Marathi", "pa" to "Punjabi",
        "gu" to "Gujarati", "en" to "English", "es" to "Spanish", "ko" to "Korean"
    )

    private val PALETTES = listOf("crimson", "amber", "cyan", "emerald", "violet", "rose", "orange", "teal", "indigo", "slate")

    suspend fun sync(settings: AppSettings, anchorMonth: YearMonth): SyncResult = withContext(Dispatchers.IO) {
        when (settings.activeSource) {
            FeedSource.BUNDLED -> SyncResult.Failure("Switch to TMDB, Watchmode, or Custom JSON URL to sync live data.")
            FeedSource.CUSTOM_JSON -> fetchCustomJson(settings.customJsonUrl)
            FeedSource.TMDB -> fetchFromTmdb(settings.tmdbApiKey, settings.watchRegion, anchorMonth)
            FeedSource.WATCHMODE -> fetchFromWatchmode(settings.watchmodeApiKey, settings.watchRegion, anchorMonth)
        }
    }

    private fun fetchCustomJson(urlString: String): SyncResult {
        val cleanUrl = urlString.trim()
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
            return SyncResult.Failure("Enter a valid http:// or https:// JSON feed URL.")
        }
        return runCatching {
            val body = httpGet(cleanUrl)
            val normalizedJson = parseCustomCatalogJson(body)
            val count = MovieRepository.fromJson(normalizedJson).allMovies.size
            if (count == 0) {
                return SyncResult.Failure("Feed returned 0 valid movie releases.")
            }
            SyncResult.Success(normalizedJson, count, "Custom JSON URL")
        }.getOrElse { error ->
            SyncResult.Failure("Custom JSON sync failed: ${error.localizedMessage ?: "Network error"}")
        }
    }

    private fun fetchFromTmdb(apiKey: String, region: String, anchorMonth: YearMonth): SyncResult {
        val key = apiKey.trim()
        if (key.isEmpty()) {
            return SyncResult.Failure("Enter your TMDB v3 API key in Settings first.")
        }
        val cleanRegion = region.trim().uppercase().ifBlank { "IN" }
        val startDate = anchorMonth.atDay(1).toString()
        val endDate = anchorMonth.plusMonths(1).atEndOfMonth().toString()
        val encodedKey = URLEncoder.encode(key, "UTF-8")

        return runCatching {
            val collected = mutableListOf<RawMovieRelease>()

            // Fetch Indian cinema + Hollywood cinema windows
            val queries = listOf(
                Triple("IN", RegionFilter.INDIAN, "hi|te|ta|ml|kn|bn|mr"),
                Triple("US|GB", RegionFilter.HOLLYWOOD, "en")
            )

            for ((countries, regionType, _) in queries) {
                val url = "https://api.themoviedb.org/3/discover/movie" +
                    "?api_key=$encodedKey" +
                    "&watch_region=$cleanRegion" +
                    "&with_origin_country=${URLEncoder.encode(countries, "UTF-8")}" +
                    "&primary_release_date.gte=$startDate" +
                    "&primary_release_date.lte=$endDate" +
                    "&sort_by=primary_release_date.asc" +
                    "&page=1"
                val discoverBody = httpGet(url)
                val partial = parseTmdbDiscoverJson(discoverBody, regionType)

                // Enrich each movie with its OTT provider in the chosen region
                partial.take(15).forEach { movie ->
                    val tmdbId = movie.id?.removePrefix("tmdb-") ?: return@forEach
                    val providerName = runCatching {
                        val provUrl = "https://api.themoviedb.org/3/movie/$tmdbId/watch/providers?api_key=$encodedKey"
                        extractTmdbProviderName(httpGet(provUrl), cleanRegion)
                    }.getOrNull() ?: "Streaming ($cleanRegion)"
                    collected.add(movie.copy(platform = providerName))
                }
            }

            if (collected.isEmpty()) {
                return SyncResult.Failure("TMDB returned no releases for $startDate to $endDate ($cleanRegion).")
            }

            val catalog = RawCatalog(
                catalogUpdated = LocalDate.now().toString(),
                sourceNote = "Synced live from TMDB API (Region: $cleanRegion, $startDate to $endDate).",
                releases = collected.distinctBy { it.id }
            )
            val json = gson.toJson(catalog)
            SyncResult.Success(json, catalog.releases.orEmpty().size, "TMDB Live API")
        }.getOrElse { error ->
            SyncResult.Failure("TMDB sync failed: ${error.localizedMessage ?: "Check API key or internet"}")
        }
    }

    private fun fetchFromWatchmode(apiKey: String, region: String, anchorMonth: YearMonth): SyncResult {
        val key = apiKey.trim()
        if (key.isEmpty()) {
            return SyncResult.Failure("Enter your Watchmode API key in Settings first.")
        }
        val cleanRegion = region.trim().uppercase().ifBlank { "IN" }
        val fmt = DateTimeFormatter.ofPattern("yyyyMMdd")
        val start = anchorMonth.atDay(1).format(fmt)
        val end = anchorMonth.plusMonths(1).atEndOfMonth().format(fmt)
        val encodedKey = URLEncoder.encode(key, "UTF-8")

        return runCatching {
            val url = "https://api.watchmode.com/v1/releases/" +
                "?apiKey=$encodedKey" +
                "&types=movie" +
                "&regions=$cleanRegion" +
                "&start_date=$start" +
                "&end_date=$end"
            val body = httpGet(url)
            val releases = parseWatchmodeReleasesJson(body)
            if (releases.isEmpty()) {
                return SyncResult.Failure("Watchmode returned no movie releases for $cleanRegion.")
            }
            val catalog = RawCatalog(
                catalogUpdated = LocalDate.now().toString(),
                sourceNote = "Synced live from Watchmode API (Region: $cleanRegion, ${anchorMonth.atDay(1)} to ${anchorMonth.plusMonths(1).atEndOfMonth()}).",
                releases = releases
            )
            SyncResult.Success(gson.toJson(catalog), releases.size, "Watchmode Live API")
        }.getOrElse { error ->
            SyncResult.Failure("Watchmode sync failed: ${error.localizedMessage ?: "Check API key or internet"}")
        }
    }

    fun parseCustomCatalogJson(rawJson: String): String {
        val trimmed = rawJson.trim()
        val parsed = JsonParser.parseString(trimmed)
        val catalog = if (parsed.isJsonArray) {
            val entries = parsed.asJsonArray.mapNotNull {
                runCatching { gson.fromJson(it, RawMovieRelease::class.java) }.getOrNull()
            }
            RawCatalog(
                catalogUpdated = LocalDate.now().toString(),
                sourceNote = "Synced from Custom JSON URL.",
                releases = entries
            )
        } else {
            gson.fromJson(trimmed, RawCatalog::class.java)
        }
        return gson.toJson(
            catalog.copy(
                catalogUpdated = catalog.catalogUpdated?.takeIf { it.isNotBlank() } ?: LocalDate.now().toString(),
                sourceNote = catalog.sourceNote?.takeIf { it.isNotBlank() } ?: "Synced from Custom JSON URL."
            )
        )
    }

    fun parseTmdbDiscoverJson(json: String, regionHint: RegionFilter): List<RawMovieRelease> {
        val root = JsonParser.parseString(json).asJsonObject
        val results = root.getAsJsonArray("results") ?: return emptyList()
        return results.mapNotNull { elem ->
            runCatching {
                val obj = elem.asJsonObject
                val id = obj.get("id")?.asString ?: return@mapNotNull null
                val title = obj.get("title")?.asString?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val date = obj.get("release_date")?.asString?.takeIf { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) }
                    ?: return@mapNotNull null
                val origLangCode = obj.get("original_language")?.asString.orEmpty()
                val lang = LANG_MAP[origLangCode] ?: if (regionHint == RegionFilter.INDIAN) "Hindi" else "English"
                val genres = obj.getAsJsonArray("genre_ids")
                    ?.mapNotNull { TMDB_GENRES[it.asInt] }
                    .orEmpty()
                val overview = obj.get("overview")?.asString.orEmpty()
                val voteAvg = obj.get("vote_average")?.asDouble ?: 0.0
                val rating = if (voteAvg > 0.0) String.format(java.util.Locale.US, "%.1f", voteAvg) else "TBD"
                val palette = PALETTES[kotlin.math.abs(id.hashCode()) % PALETTES.size]
                val posterPath = obj.get("poster_path")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                val posterUrl = if (posterPath.isNotBlank()) "https://image.tmdb.org/t/p/w342$posterPath" else ""

                RawMovieRelease(
                    id = "tmdb-$id",
                    title = title,
                    releaseDate = date,
                    platform = "Streaming",
                    region = regionHint.label,
                    languages = listOf(lang),
                    genres = genres,
                    runtime = "",
                    releaseType = "Premiere",
                    director = "TMDB Listing",
                    cast = emptyList(),
                    synopsis = overview.ifBlank { "Live listing fetched from TMDB." },
                    rating = rating,
                    palette = palette,
                    posterUrl = posterUrl
                )
            }.getOrNull()
        }
    }

    fun extractTmdbProviderName(providersJson: String, region: String): String? {
        val root = JsonParser.parseString(providersJson).asJsonObject
        val country = root.getAsJsonObject("results")?.getAsJsonObject(region.uppercase()) ?: return null
        val list = country.getAsJsonArray("flatrate")
            ?: country.getAsJsonArray("rent")
            ?: country.getAsJsonArray("buy")
            ?: return null
        if (list.size() == 0) return null
        val rawName = list[0].asJsonObject.get("provider_name")?.asString ?: return null
        return normalizePlatformName(rawName)
    }

    fun parseWatchmodeReleasesJson(json: String): List<RawMovieRelease> {
        val root = JsonParser.parseString(json).asJsonObject
        val releases = root.getAsJsonArray("releases") ?: return emptyList()
        val indianLangCodes = setOf("hi", "te", "ta", "ml", "kn", "bn", "mr", "pa", "gu")
        return releases.mapNotNull { elem ->
            runCatching {
                val obj = elem.asJsonObject
                val id = obj.get("id")?.asString ?: return@mapNotNull null
                val title = obj.get("title")?.asString?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val rawDate = obj.get("source_release_date")?.asString?.takeIf { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) }
                    ?: return@mapNotNull null
                val sourceName = normalizePlatformName(obj.get("source_name")?.asString ?: "Streaming")
                val origLangCode = obj.get("original_language")?.asString?.lowercase().orEmpty()
                val isIndian = indianLangCodes.contains(origLangCode)
                val lang = LANG_MAP[origLangCode] ?: if (isIndian) "Hindi" else "English"
                val palette = PALETTES[kotlin.math.abs(id.hashCode()) % PALETTES.size]
                val posterUrl = obj.get("poster_url")?.takeIf { !it.isJsonNull }?.asString
                    ?: obj.get("poster")?.takeIf { !it.isJsonNull }?.asString
                    ?: ""

                RawMovieRelease(
                    id = "wm-$id",
                    title = title,
                    releaseDate = rawDate,
                    platform = sourceName,
                    region = if (isIndian) "Indian" else "Hollywood",
                    languages = listOf(lang),
                    genres = emptyList(),
                    runtime = "",
                    releaseType = if (obj.get("is_original")?.asInt == 1) "Premiere" else "Streaming Release",
                    director = "Watchmode Listing",
                    cast = emptyList(),
                    synopsis = "$title releases on $sourceName ($rawDate).",
                    rating = "TBD",
                    palette = palette,
                    posterUrl = posterUrl
                )
            }.getOrNull()
        }
    }

    internal fun normalizePlatformName(raw: String): String = when {
        raw.contains("netflix", ignoreCase = true) -> "Netflix"
        raw.contains("prime video", ignoreCase = true) || raw.contains("amazon", ignoreCase = true) -> "Prime Video"
        raw.contains("hotstar", ignoreCase = true) -> "JioHotstar"
        raw.contains("zee5", ignoreCase = true) || raw.contains("zee 5", ignoreCase = true) -> "ZEE5"
        raw.contains("sonyliv", ignoreCase = true) || raw.contains("sony liv", ignoreCase = true) -> "SonyLIV"
        raw.contains("sun nxt", ignoreCase = true) -> "Sun NXT"
        raw.contains("lionsgate", ignoreCase = true) -> "Lionsgate Play"
        raw.equals("aha", ignoreCase = true) -> "Aha"
        else -> raw
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code from server")
            }
            return body
        } finally {
            conn.disconnect()
        }
    }
}
