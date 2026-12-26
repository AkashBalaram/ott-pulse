package com.ottpulse.app.data

import android.content.Context
import com.google.gson.Gson
import com.ottpulse.app.R
import java.io.InputStream
import java.time.LocalDate
import java.time.YearMonth

/**
 * Provides access to the OTT movie release catalog.
 * Backed by the bundled raw JSON feed so the app works smoothly offline,
 * and structured cleanly so a live API (e.g., TMDB/Watchmode or a remote JSON URL)
 * can be plugged in behind this class without changing any UI code.
 */
class MovieRepository(private val catalog: MovieCatalog) {

    val allMovies: List<MovieRelease> = catalog.movies
        .sortedWith(compareBy<MovieRelease> { it.releaseDate }.thenBy { it.title.lowercase() })

    val catalogUpdated: String = catalog.catalogUpdated
    val sourceNote: String = catalog.sourceNote

    val availablePlatforms: List<String> = allMovies
        .map { it.platform }
        .distinct()
        .sorted()

    val availableIndianLanguages: List<String> = allMovies
        .filter { it.region == RegionFilter.INDIAN }
        .flatMap { it.languages }
        .distinct()
        .sorted()

    fun moviesForMonth(
        month: YearMonth,
        region: RegionFilter = RegionFilter.ALL,
        platform: String? = null,
        language: String? = null
    ): List<MovieRelease> {
        return filterMovies(
            source = allMovies.filter { it.yearMonth == month },
            region = region,
            platform = platform,
            language = language
        )
    }

    fun moviesByDayForMonth(
        month: YearMonth,
        region: RegionFilter = RegionFilter.ALL,
        platform: String? = null,
        language: String? = null
    ): Map<LocalDate, List<MovieRelease>> {
        return moviesForMonth(month, region, platform, language)
            .groupBy { it.releaseDate }
    }

    fun moviesForDate(
        date: LocalDate,
        region: RegionFilter = RegionFilter.ALL,
        platform: String? = null,
        language: String? = null
    ): List<MovieRelease> {
        return filterMovies(
            source = allMovies.filter { it.releaseDate == date },
            region = region,
            platform = platform,
            language = language
        )
    }

    /**
     * Searches across all months by movie title, OTT platform, cast, director, genre, or language.
     * Exact/prefix title matches are ranked first so typing a movie name immediately surfaces its
     * release date and streaming platform.
     */
    fun search(
        query: String,
        region: RegionFilter = RegionFilter.ALL,
        platform: String? = null
    ): List<MovieRelease> {
        val trimmed = query.trim().lowercase()
        val scoped = filterMovies(allMovies, region = region, platform = platform, language = null)
        if (trimmed.isEmpty()) return scoped

        return scoped.mapNotNull { movie ->
            val titleLower = movie.title.lowercase()
            val platformLower = movie.platform.lowercase()
            val directorLower = movie.director.lowercase()
            val castMatch = movie.cast.any { it.lowercase().contains(trimmed) }
            val genreMatch = movie.genres.any { it.lowercase().contains(trimmed) }
            val languageMatch = movie.languages.any { it.lowercase().contains(trimmed) }

            val score = when {
                titleLower == trimmed -> 0
                titleLower.startsWith(trimmed) -> 1
                titleLower.split(" ", ":", "-").any { it.startsWith(trimmed) } -> 2
                titleLower.contains(trimmed) -> 3
                platformLower.contains(trimmed) -> 4
                castMatch -> 5
                directorLower.contains(trimmed) -> 6
                languageMatch -> 7
                genreMatch -> 8
                else -> -1
            }

            if (score >= 0) movie to score else null
        }.sortedWith(
            compareBy<Pair<MovieRelease, Int>> { it.second }
                .thenBy { it.first.releaseDate }
                .thenBy { it.first.title.lowercase() }
        ).map { it.first }
    }

    private fun filterMovies(
        source: List<MovieRelease>,
        region: RegionFilter,
        platform: String?,
        language: String?
    ): List<MovieRelease> {
        return source.filter { movie ->
            val regionOk = region == RegionFilter.ALL || movie.region == region
            val platformOk = platform == null || movie.platform.equals(platform, ignoreCase = true)
            val languageOk = language == null || movie.languages.any { it.equals(language, ignoreCase = true) }
            regionOk && platformOk && languageOk
        }
    }

    companion object {
        private val gson = Gson()

        fun fromContext(context: Context): MovieRepository {
            context.resources.openRawResource(R.raw.ott_releases).use { stream ->
                return fromStream(stream)
            }
        }

        fun fromStream(inputStream: InputStream): MovieRepository {
            val json = inputStream.bufferedReader().use { it.readText() }
            return fromJson(json)
        }

        fun fromJson(json: String): MovieRepository {
            val raw = gson.fromJson(json, RawCatalog::class.java)
            val parsed = raw.releases.orEmpty().mapNotNull { entry ->
                runCatching {
                    val title = entry.title?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val releaseDateStr = entry.releaseDate?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val parsedDate = LocalDate.parse(releaseDateStr)
                    val safeId = entry.id?.takeIf { it.isNotBlank() }
                        ?: "${title.lowercase().replace(Regex("[^a-z0-9]+"), "-")}-$releaseDateStr"
                    MovieRelease(
                        id = safeId,
                        title = title,
                        releaseDate = parsedDate,
                        platform = entry.platform?.takeIf { it.isNotBlank() } ?: "Streaming",
                        region = if (entry.region.equals("Indian", ignoreCase = true)) {
                            RegionFilter.INDIAN
                        } else {
                            RegionFilter.HOLLYWOOD
                        },
                        languages = entry.languages.orEmpty(),
                        genres = entry.genres.orEmpty(),
                        runtime = entry.runtime.orEmpty(),
                        releaseType = entry.releaseType?.takeIf { it.isNotBlank() } ?: "Premiere",
                        director = entry.director.orEmpty(),
                        cast = entry.cast.orEmpty(),
                        synopsis = entry.synopsis.orEmpty(),
                        rating = entry.rating?.takeIf { it.isNotBlank() } ?: "TBD",
                        palette = entry.palette?.takeIf { it.isNotBlank() } ?: "indigo",
                        posterUrl = entry.posterUrl?.trim().orEmpty()
                    )
                }.getOrNull()
            }
            return MovieRepository(
                MovieCatalog(
                    catalogUpdated = raw.catalogUpdated.orEmpty(),
                    sourceNote = raw.sourceNote.orEmpty(),
                    movies = parsed
                )
            )
        }
    }
}
