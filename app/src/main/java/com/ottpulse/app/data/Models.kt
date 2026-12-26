package com.ottpulse.app.data

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

enum class RegionFilter(val label: String) {
    ALL("All"),
    INDIAN("Indian"),
    HOLLYWOOD("Hollywood")
}

data class RawCatalog(
    val catalogUpdated: String? = null,
    val sourceNote: String? = null,
    val releases: List<RawMovieRelease>? = null
)

data class RawMovieRelease(
    val id: String? = null,
    val title: String? = null,
    val releaseDate: String? = null,
    val platform: String? = null,
    val region: String? = null,
    val languages: List<String>? = null,
    val genres: List<String>? = null,
    val runtime: String? = null,
    val releaseType: String? = null,
    val director: String? = null,
    val cast: List<String>? = null,
    val synopsis: String? = null,
    val rating: String? = null,
    val palette: String? = null,
    val posterUrl: String? = null
)

data class MovieRelease(
    val id: String,
    val title: String,
    val releaseDate: LocalDate,
    val platform: String,
    val region: RegionFilter,
    val languages: List<String>,
    val genres: List<String>,
    val runtime: String,
    val releaseType: String,
    val director: String,
    val cast: List<String>,
    val synopsis: String,
    val rating: String,
    val palette: String,
    val posterUrl: String = ""
) {
    val primaryLanguage: String
        get() = languages.firstOrNull().orEmpty()

    val formattedDate: String
        get() = releaseDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

    val shortDate: String
        get() = releaseDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))

    val yearMonth: YearMonth
        get() = YearMonth.from(releaseDate)

    val initials: String
        get() = title
            .split(" ", ":", "-")
            .filter { it.isNotBlank() && it.first().isLetterOrDigit() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "MV" }
}

data class MovieCatalog(
    val catalogUpdated: String,
    val sourceNote: String,
    val movies: List<MovieRelease>
)
