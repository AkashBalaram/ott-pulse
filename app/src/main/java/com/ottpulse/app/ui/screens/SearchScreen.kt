package com.ottpulse.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ottpulse.app.data.MovieRelease
import com.ottpulse.app.data.RegionFilter
import com.ottpulse.app.ui.components.MovieReleaseCard
import com.ottpulse.app.ui.components.RegionAndPlatformFilters
import com.ottpulse.app.ui.state.OttUiState
import com.ottpulse.app.ui.theme.OttColors

@Composable
fun SearchScreen(
    state: OttUiState,
    onQueryChanged: (String) -> Unit,
    onRegionSelected: (RegionFilter) -> Unit,
    onPlatformSelected: (String?) -> Unit,
    onMovieClick: (MovieRelease) -> Unit,
    onToggleSave: (String) -> Unit
) {
    val quickSuggestions = listOf("Haiwaan", "Cliff Booth", "Aakasamlo", "Baawri", "The Take", "Ramayana")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Find Release Date & OTT",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OttColors.TextPrimary
                )
                Text(
                    text = "Type a movie name, actor, language, or platform to see when and where it streams.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OttColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = {
                        Text(
                            text = "Search movie (e.g., Haiwaan, The Take, Baawri)…",
                            color = OttColors.TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = OttColors.Gold
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = OttColors.TextSecondary
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OttColors.Gold,
                        unfocusedBorderColor = OttColors.Border,
                        focusedContainerColor = OttColors.Surface,
                        unfocusedContainerColor = OttColors.Surface,
                        focusedTextColor = OttColors.TextPrimary,
                        unfocusedTextColor = OttColors.TextPrimary,
                        cursorColor = OttColors.Gold
                    )
                )
            }
        }

        if (state.searchQuery.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Popular searches",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.TextMuted,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(quickSuggestions) { term ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = OttColors.SurfaceElevated,
                                border = BorderStroke(1.dp, OttColors.Border),
                                modifier = Modifier.clickable { onQueryChanged(term) }
                            ) {
                                Text(
                                    text = term,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OttColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            RegionAndPlatformFilters(
                selectedRegion = state.regionFilter,
                selectedPlatform = state.platformFilter,
                selectedLanguage = null,
                availablePlatforms = state.availablePlatforms,
                availableLanguages = emptyList(),
                onRegionSelected = onRegionSelected,
                onPlatformSelected = onPlatformSelected,
                onLanguageSelected = {}
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (state.searchQuery.isBlank()) {
                        "All movies in catalog (${state.searchResults.size})"
                    } else {
                        "${state.searchResults.size} result${if (state.searchResults.size == 1) "" else "s"} for \"${state.searchQuery.trim()}\""
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.searchResults.isNotEmpty()) OttColors.Gold else OttColors.TextMuted
                )
                Text(
                    text = "Shows Date + OTT",
                    fontSize = 11.sp,
                    color = OttColors.TextMuted
                )
            }
        }

        if (state.searchResults.isEmpty()) {
            item {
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
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = OttColors.TextMuted,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "No matching movie found",
                            style = MaterialTheme.typography.titleMedium,
                            color = OttColors.TextPrimary
                        )
                        Text(
                            text = "Try searching with a shorter title, an actor's name, or clear your region/OTT filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OttColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(state.searchResults, key = { it.id }) { movie ->
                MovieReleaseCard(
                    movie = movie,
                    isSaved = state.savedMovieIds.contains(movie.id),
                    showReleaseDate = true,
                    onClick = { onMovieClick(movie) },
                    onToggleSave = { onToggleSave(movie.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
