package com.ottpulse.app.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.ottpulse.app.data.MovieRelease
import com.ottpulse.app.data.RegionFilter
import com.ottpulse.app.ui.theme.OttColors
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun MonthNavigatorHeader(
    month: YearMonth,
    releaseCount: Int,
    curatedMonths: List<YearMonth>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToMonth: (YearMonth) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(OttColors.SurfaceElevated)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous month",
                    tint = OttColors.TextPrimary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                    style = MaterialTheme.typography.titleLarge,
                    color = OttColors.TextPrimary
                )
                Text(
                    text = if (releaseCount == 1) "1 movie release" else "$releaseCount movie releases",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (releaseCount > 0) OttColors.Gold else OttColors.TextMuted
                )
            }

            IconButton(
                onClick = onNextMonth,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(OttColors.SurfaceElevated)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next month",
                    tint = OttColors.TextPrimary
                )
            }
        }

        if (curatedMonths.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(curatedMonths) { itemMonth ->
                    val selected = itemMonth == month
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) OttColors.GoldContainer else OttColors.Surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) OttColors.Gold else OttColors.Border
                        ),
                        modifier = Modifier.clickable { onJumpToMonth(itemMonth) }
                    ) {
                        Text(
                            text = itemMonth.format(DateTimeFormatter.ofPattern("MMM yy")),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) OttColors.Gold else OttColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RegionAndPlatformFilters(
    selectedRegion: RegionFilter,
    selectedPlatform: String?,
    selectedLanguage: String?,
    availablePlatforms: List<String>,
    availableLanguages: List<String>,
    onRegionSelected: (RegionFilter) -> Unit,
    onPlatformSelected: (String?) -> Unit,
    onLanguageSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Region chips (All / Indian / Hollywood)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RegionFilter.entries.forEach { region ->
                val isSelected = selectedRegion == region
                val accent = when (region) {
                    RegionFilter.ALL -> OttColors.Gold
                    RegionFilter.INDIAN -> OttColors.IndianAccent
                    RegionFilter.HOLLYWOOD -> OttColors.HollywoodAccent
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onRegionSelected(region) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) accent.copy(alpha = 0.16f) else OttColors.Surface,
                    border = BorderStroke(1.dp, if (isSelected) accent else OttColors.Border)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (region) {
                                RegionFilter.ALL -> "All Films"
                                RegionFilter.INDIAN -> "Indian"
                                RegionFilter.HOLLYWOOD -> "Hollywood"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) accent else OttColors.TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // OTT platform filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                PlatformFilterPill(
                    label = "All OTT",
                    dotColor = OttColors.Gold,
                    selected = selectedPlatform == null,
                    onClick = { onPlatformSelected(null) }
                )
            }
            items(availablePlatforms) { platform ->
                PlatformFilterPill(
                    label = platform,
                    dotColor = OttColors.platformColor(platform),
                    selected = selectedPlatform == platform,
                    onClick = { onPlatformSelected(platform) }
                )
            }
        }

        // Optional Indian language sub-filter when browsing Indian cinema
        if (selectedRegion == RegionFilter.INDIAN && availableLanguages.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selectedLanguage == null) OttColors.SurfaceHighlight else OttColors.Surface,
                        border = BorderStroke(
                            1.dp,
                            if (selectedLanguage == null) OttColors.IndianAccent else OttColors.Border
                        ),
                        modifier = Modifier.clickable { onLanguageSelected(null) }
                    ) {
                        Text(
                            text = "All Languages",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selectedLanguage == null) OttColors.IndianAccent else OttColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                items(availableLanguages) { language ->
                    val isSelected = selectedLanguage == language
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) OttColors.IndianAccent.copy(alpha = 0.16f) else OttColors.Surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) OttColors.IndianAccent else OttColors.Border
                        ),
                        modifier = Modifier.clickable { onLanguageSelected(language) }
                    ) {
                        Text(
                            text = language,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) OttColors.IndianAccent else OttColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformFilterPill(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) dotColor.copy(alpha = 0.2f) else OttColors.Surface,
        border = BorderStroke(1.dp, if (selected) dotColor else OttColors.Border),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) OttColors.TextPrimary else OttColors.TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun PlatformBadge(platform: String, modifier: Modifier = Modifier) {
    val color = OttColors.platformColor(platform)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = platform,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = OttColors.TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PosterTile(
    movie: MovieRelease,
    width: Dp = 64.dp,
    height: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val accent = OttColors.posterAccent(movie.palette)
    val corner = if (width < 48.dp) 8.dp else 12.dp
    val shape = RoundedCornerShape(corner)
    val context = LocalContext.current

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(shape)
            .background(OttColors.posterGradient(movie.palette))
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
    ) {
        if (movie.posterUrl.isNotBlank()) {
            val request = ImageRequest.Builder(context)
                .data(movie.posterUrl)
                .crossfade(true)
                .setHeader("User-Agent", "OttPulseAndroidApp/1.0 (https://github.com/AkashBalaram/ott-pulse)")
                .build()
            SubcomposeAsyncImage(
                model = request,
                contentDescription = "${movie.title} poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(width)
                    .height(height),
                loading = {
                    PosterFallbackContent(movie = movie, compact = width < 48.dp)
                },
                error = {
                    PosterFallbackContent(movie = movie, compact = width < 48.dp)
                }
            )
        } else {
            PosterFallbackContent(movie = movie, compact = width < 48.dp)
        }
    }
}

@Composable
private fun PosterFallbackContent(movie: MovieRelease, compact: Boolean) {
    val accent = OttColors.posterAccent(movie.palette)
    Box(
        modifier = Modifier
            .background(OttColors.posterGradient(movie.palette))
            .padding(if (compact) 4.dp else 6.dp)
    ) {
        if (!compact) {
            Text(
                text = if (movie.region == RegionFilter.INDIAN) "IND" else "HWD",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = accent.copy(alpha = 0.9f),
                modifier = Modifier.align(Alignment.TopStart)
            )
        }
        Text(
            text = movie.initials,
            fontSize = if (compact) 14.sp else 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.align(Alignment.Center)
        )
        if (!compact) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = movie.primaryLanguage.take(3).uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun MovieReleaseCard(
    movie: MovieRelease,
    isSaved: Boolean,
    showReleaseDate: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = OttColors.Surface,
        border = BorderStroke(1.dp, OttColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PosterTile(movie = movie)
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OttColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove from watchlist" else "Save to watchlist",
                            tint = if (isSaved) OttColors.Gold else OttColors.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Meta line: Region • Languages • Runtime
                Text(
                    text = buildString {
                        append(movie.region.label)
                        if (movie.languages.isNotEmpty()) {
                            append(" • ")
                            append(movie.languages.take(2).joinToString(", "))
                            if (movie.languages.size > 2) append(" +${movie.languages.size - 2}")
                        }
                        if (movie.runtime.isNotBlank()) {
                            append(" • ")
                            append(movie.runtime)
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = OttColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Prominent OTT platform + optional release date row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlatformBadge(platform = movie.platform)

                    if (showReleaseDate) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = OttColors.Gold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = movie.formattedDate,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OttColors.Gold
                            )
                        }
                    } else if (movie.rating != "TBD" && movie.rating.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = OttColors.Gold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = movie.rating,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OttColors.TextPrimary
                            )
                        }
                    }
                }

                if (movie.genres.isNotEmpty() || movie.releaseType != "Premiere") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = movie.genres.take(3).joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = OttColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (movie.releaseType != "Premiere") {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(OttColors.SurfaceHighlight)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = movie.releaseType,
                                    fontSize = 10.sp,
                                    color = OttColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
