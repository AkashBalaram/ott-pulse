package com.ottpulse.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ottpulse.app.data.MovieRelease
import com.ottpulse.app.data.RegionFilter
import com.ottpulse.app.ui.components.MonthNavigatorHeader
import com.ottpulse.app.ui.components.MovieReleaseCard
import com.ottpulse.app.ui.components.RegionAndPlatformFilters
import com.ottpulse.app.ui.state.OttUiState
import com.ottpulse.app.ui.theme.OttColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    state: OttUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToMonth: (YearMonth) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onRegionSelected: (RegionFilter) -> Unit,
    onPlatformSelected: (String?) -> Unit,
    onLanguageSelected: (String?) -> Unit,
    onMovieClick: (MovieRelease) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenEveryDayView: () -> Unit,
    onClearFilters: () -> Unit
) {
    val today = LocalDate.now()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
            MonthlyCalendarGrid(
                month = state.currentMonth,
                selectedDate = state.selectedDate,
                today = today,
                moviesByDay = state.monthMoviesByDay,
                onSelectDate = onSelectDate,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Selected day header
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
                        text = state.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy")),
                        style = MaterialTheme.typography.titleMedium,
                        color = OttColors.TextPrimary
                    )
                    Text(
                        text = when (val count = state.selectedDateMovies.size) {
                            0 -> "No movie releases match this date"
                            1 -> "1 movie dropping on OTT"
                            else -> "$count movies dropping on OTT"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.selectedDateMovies.isNotEmpty()) OttColors.Gold else OttColors.TextMuted
                    )
                }

                TextButton(onClick = onOpenEveryDayView) {
                    Text(
                        text = "Full Month List",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OttColors.Gold
                    )
                }
            }
        }

        if (state.selectedDateMovies.isEmpty()) {
            item {
                val hasActiveFilters = state.regionFilter != RegionFilter.ALL ||
                    state.platformFilter != null ||
                    state.languageFilter != null
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = OttColors.Surface,
                    border = BorderStroke(1.dp, OttColors.Border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = OttColors.TextMuted,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (state.monthReleaseCount == 0 && !hasActiveFilters) {
                                "No curated releases loaded for ${state.currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))} yet"
                            } else {
                                "Quiet streaming day"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = OttColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (hasActiveFilters) {
                                "Try clearing your filters or pick a highlighted day on the calendar."
                            } else if (state.monthReleaseCount > 0) {
                                "Tap any day with colored dots above to inspect Indian & Hollywood OTT drops."
                            } else {
                                "Use the month chips above (Oct 26 – Jan 27) to browse scheduled OTT releases."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = OttColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        if (hasActiveFilters) {
                            TextButton(onClick = onClearFilters) {
                                Text("Clear Filters", color = OttColors.Gold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            items(state.selectedDateMovies, key = { it.id }) { movie ->
                MovieReleaseCard(
                    movie = movie,
                    isSaved = state.savedMovieIds.contains(movie.id),
                    showReleaseDate = false,
                    onClick = { onMovieClick(movie) },
                    onToggleSave = { onToggleSave(movie.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Legend
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = OttColors.IndianAccent, label = "Indian")
                LegendDot(color = OttColors.HollywoodAccent, label = "Hollywood")
                LegendDot(color = OttColors.Gold, label = "Selected")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OttColors.TextMuted
        )
    }
}

@Composable
private fun MonthlyCalendarGrid(
    month: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    moviesByDay: Map<LocalDate, List<MovieRelease>>,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val firstOfMonth = month.atDay(1)
    // Sunday-first calendar grid (Sun = 0 .. Sat = 6)
    val leadingBlanks = firstOfMonth.dayOfWeek.value % 7
    val daysInMonth = month.lengthOfMonth()
    val totalCells = ((leadingBlanks + daysInMonth + 6) / 7) * 7
    val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = OttColors.Surface,
        border = BorderStroke(1.dp, OttColors.Border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OttColors.TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            val weeks = totalCells / 7
            for (week in 0 until weeks) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0..6) {
                        val cellIndex = week * 7 + col
                        val dayNum = cellIndex - leadingBlanks + 1
                        if (dayNum in 1..daysInMonth) {
                            val date = month.atDay(dayNum)
                            val dayMovies = moviesByDay[date].orEmpty()
                            val isSelected = date == selectedDate
                            val isToday = date == today
                            val hasIndian = dayMovies.any { it.region == RegionFilter.INDIAN }
                            val hasHollywood = dayMovies.any { it.region == RegionFilter.HOLLYWOOD }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.92f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        when {
                                            isSelected -> OttColors.GoldContainer
                                            dayMovies.isNotEmpty() -> OttColors.SurfaceElevated
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        when {
                                            isSelected -> Modifier.border(
                                                1.5.dp,
                                                OttColors.Gold,
                                                RoundedCornerShape(11.dp)
                                            )
                                            isToday -> Modifier.border(
                                                1.dp,
                                                OttColors.TextMuted.copy(alpha = 0.6f),
                                                RoundedCornerShape(11.dp)
                                            )
                                            else -> Modifier
                                        }
                                    )
                                    .clickable { onSelectDate(date) }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        fontSize = 13.sp,
                                        fontWeight = when {
                                            isSelected || dayMovies.isNotEmpty() -> FontWeight.Bold
                                            else -> FontWeight.Normal
                                        },
                                        color = when {
                                            isSelected -> OttColors.Gold
                                            dayMovies.isNotEmpty() -> OttColors.TextPrimary
                                            else -> OttColors.TextMuted
                                        }
                                    )

                                    if (dayMovies.isNotEmpty()) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (hasIndian) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(OttColors.IndianAccent)
                                                )
                                            }
                                            if (hasHollywood) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(OttColors.HollywoodAccent)
                                                )
                                            }
                                            if (dayMovies.size > 1) {
                                                Text(
                                                    text = "${dayMovies.size}",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) OttColors.Gold else OttColors.TextSecondary
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        } else {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.92f)
                            )
                        }
                    }
                }
            }
        }
    }
}
