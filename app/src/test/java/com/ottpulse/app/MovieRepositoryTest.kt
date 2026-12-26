package com.ottpulse.app

import com.ottpulse.app.data.MovieRepository
import com.ottpulse.app.data.RegionFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

class MovieRepositoryTest {

    private fun loadBundledRepository(): MovieRepository {
        val candidates = listOf(
            File("src/main/res/raw/ott_releases.json"),
            File("app/src/main/res/raw/ott_releases.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate ott_releases.json from ${File(".").absolutePath}")
        return MovieRepository.fromJson(file.readText())
    }

    @Test
    fun bundledCatalogParsesIndianAndHollywoodReleases() {
        val repo = loadBundledRepository()
        assertTrue("Expected curated catalog to contain movies", repo.allMovies.size >= 40)
        assertTrue(repo.allMovies.any { it.region == RegionFilter.INDIAN })
        assertTrue(repo.allMovies.any { it.region == RegionFilter.HOLLYWOOD })
    }

    @Test
    fun december25HasMultipleReleasesGroupedByDay() {
        val repo = loadBundledRepository()
        val decByDay = repo.moviesByDayForMonth(YearMonth.of(2026, 12))
        val christmasDrops = decByDay[LocalDate.of(2026, 12, 25)].orEmpty()
        assertTrue("Expected multiple movies on Dec 25, 2026", christmasDrops.size >= 5)
        assertTrue(christmasDrops.any { it.title == "Haiwaan" && it.platform == "SonyLIV" })
        assertTrue(christmasDrops.any { it.title == "Aakasamlo Oka Tara" && it.platform == "Netflix" })
        assertTrue(christmasDrops.any { it.title == "Vrushakarma" && it.platform == "ZEE5" })
    }

    @Test
    fun searchFindsMovieAcrossMonthsWithReleaseDateAndPlatform() {
        val repo = loadBundledRepository()

        val baawri = repo.search("baawri")
        assertEquals(1, baawri.size)
        assertEquals(LocalDate.of(2027, 1, 8), baawri.first().releaseDate)
        assertEquals("Prime Video", baawri.first().platform)

        val cliff = repo.search("cliff booth")
        assertTrue(cliff.isNotEmpty())
        assertEquals("Netflix", cliff.first().platform)
        assertEquals(LocalDate.of(2026, 12, 23), cliff.first().releaseDate)
    }

    @Test
    fun regionAndPlatformFiltersNarrowResultsAccurately() {
        val repo = loadBundledRepository()
        val decHollywoodNetflix = repo.moviesForMonth(
            month = YearMonth.of(2026, 12),
            region = RegionFilter.HOLLYWOOD,
            platform = "Netflix"
        )
        assertTrue(decHollywoodNetflix.isNotEmpty())
        assertTrue(decHollywoodNetflix.all { it.region == RegionFilter.HOLLYWOOD })
        assertTrue(decHollywoodNetflix.all { it.platform == "Netflix" })

        val teluguDec = repo.moviesForMonth(
            month = YearMonth.of(2026, 12),
            region = RegionFilter.INDIAN,
            language = "Telugu"
        )
        assertTrue(teluguDec.isNotEmpty())
        assertTrue(teluguDec.all { it.languages.contains("Telugu") })
    }

    @Test
    fun posterUrlsAreParsedAndPopulated() {
        val repo = loadBundledRepository()
        val withPosters = repo.allMovies.count { it.posterUrl.startsWith("https://") }
        assertTrue("Expected most curated movies to include https posterUrl, found $withPosters", withPosters >= 40)
        val haiwaan = repo.search("haiwaan").first()
        assertTrue(haiwaan.posterUrl.startsWith("https://"))
    }
}
