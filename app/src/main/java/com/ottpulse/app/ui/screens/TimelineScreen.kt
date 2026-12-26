package com.ottpulse.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ottpulse.app.data.MovieRelease
import com.ottpulse.app.data.RegionFilter
import com.ottpulse.app.ui.components.MonthNavigatorHeader
import com.ottpulse.app.ui.components.PosterTile
import com.ottpulse.app.ui.components.RegionAndPlatformFilters
import com.ottpulse.app.ui.state.OttUiState
import com.ottpulse.app.ui.theme.OttColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun TimelineScreen(
    state: OttUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToMonth: (YearMonth) -> Unit,
    onRegionSelected: (RegionFilter) -> Unit,
    onPlatformSelected: (String?) -> Unit,
    onLanguageSelected: (String?) -> Unit,
    onToggleShowEmptyDays: () -> Unit,
    onMovieClick: (MovieRelease) -> Unit,
    onToggleSave: (String) -> Unit
) {
    val allDates = remember(state.currentMonth, state.showEmptyDays, state.monthMoviesByDay) {
        val days = (1..state.currentMonth.lengthOfMonth()).map { state.currentMonth.atDay(it) }
        if (state.showEmptyDays) {
            days
        } else {
            days.filter { !state.monthMoviesByDay[it].isNullOrEmpty() }
        }
    }

    val today = LocalDate.now()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            MonthNavigatorHeader(
                month = state.currentMonth,
                releaseCount = state.monthReleaseCount,
                curatedMonths = state.curatedMonths,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onJumpToMonth = onJumpToMonth
            )
        }

        item {
            RegionAndPlatformFilters(
                selectedRegion = state.regionFilter,
                selectedPlatform = state.platformFilter,
                selectedLanguage = state.languageFilter,
                availablePlatforms = state.availablePlatforms,
                availableLanguages = state.availableLanguages,
                onRegionSelected = onRegionSelected,
                onPlatformSelected = onPlatformSelected,
                onLanguageSelected = onLanguageSelected
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Day-by-day release list",
                        style = MaterialTheme.typography.titleMedium,
                        color = OttColors.TextPrimary
                    )
                    Text(
                        text = if (state.showEmptyDays) {
                            "Showing all ${state.currentMonth.lengthOfMonth()} days of the month"
                        } else {
                            "Showing only days with OTT drops"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextMuted
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "All days",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextSecondary
                    )
                    Switch(
                        checked = state.showEmptyDays,
                        onCheckedChange = { onToggleShowEmptyDays() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OttColors.Background,
                            checkedTrackColor = OttColors.Gold,
                            uncheckedTrackColor = OttColors.SurfaceElevated
                        )
                    )
                }
            }
        }

        if (allDates.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = OttColors.Surface,
                    border = BorderStroke(1.dp, OttColors.Border)
                ) {
                    Text(
                        text = "No matching movie releases in ${state.currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OttColors.TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(allDates, key = { it.toString() }) { date ->
                val dayMovies = state.monthMoviesByDay[date].orEmpty()
                val isToday = date == today

                DayScheduleRow(
                    date = date,
                    isToday = isToday,
                    movies = dayMovies,
                    savedIds = state.savedMovieIds,
                    onMovieClick = onMovieClick,
                    onToggleSave = onToggleSave,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun DayScheduleRow(
    date: LocalDate,
    isToday: Boolean,
    movies: List<MovieRelease>,
    savedIds: Set<String>,
    onMovieClick: (MovieRelease) -> Unit,
    onToggleSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (movies.isNotEmpty()) OttColors.Surface else OttColors.Background,
        border = BorderStroke(
            width = if (isToday) 1.5.dp else 1.dp,
            color = when {
                isToday -> OttColors.Gold
                movies.isNotEmpty() -> OttColors.Border
                else -> OttColors.Border.copy(alpha = 0.45f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left date pillar
            Column(
                modifier = Modifier
                    .width(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isToday -> OttColors.GoldContainer
                            movies.isNotEmpty() -> OttColors.SurfaceElevated
                            else -> OttColors.Surface.copy(alpha = 0.6f)
                        }
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("EEE")).uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isToday) OttColors.Gold else OttColors.TextMuted
                )
                Text(
                    text = date.dayOfMonth.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        isToday -> OttColors.Gold
                        movies.isNotEmpty() -> OttColors.TextPrimary
                        else -> OttColors.TextMuted
                    }
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (movies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "No movie releases scheduled",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextMuted
                    )
                }
            } else {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    movies.forEach { movie ->
                        val platformColor = OttColors.platformColor(movie.platform)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(OttColors.SurfaceElevated)
                                .clickable { onMovieClick(movie) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PosterTile(
                                movie = movie,
                                width = 38.dp,
                                height = 54.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = movie.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OttColors.TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${movie.region.label} • ${movie.primaryLanguage}" +
                                        if (movie.releaseType != "Premiere") " • ${movie.releaseType}" else "",
                                    fontSize = 11.sp,
                                    color = OttColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(platformColor)
                                )
                                Text(
                                    text = movie.platform,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OttColors.TextPrimary
                                )
                                val isSaved = savedIds.contains(movie.id)
                                IconButton(
                                    onClick = { onToggleSave(movie.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = if (isSaved) "Remove from watchlist" else "Save to watchlist",
                                        tint = if (isSaved) OttColors.Gold else OttColors.TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
