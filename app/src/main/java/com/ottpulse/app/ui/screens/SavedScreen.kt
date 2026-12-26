package com.ottpulse.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ottpulse.app.data.MovieRelease
import com.ottpulse.app.ui.components.MovieReleaseCard
import com.ottpulse.app.ui.state.OttUiState
import com.ottpulse.app.ui.theme.OttColors

@Composable
fun SavedScreen(
    state: OttUiState,
    onMovieClick: (MovieRelease) -> Unit,
    onToggleSave: (String) -> Unit,
    onBrowseCalendar: () -> Unit
) {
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "My Watchlist",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OttColors.TextPrimary
                )
                Text(
                    text = if (state.savedMovies.isEmpty()) {
                        "Save upcoming Indian & Hollywood OTT drops to track their release dates."
                    } else {
                        "${state.savedMovies.size} saved release${if (state.savedMovies.size == 1) "" else "s"} sorted by date."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OttColors.TextSecondary
                )
            }
        }

        if (state.savedMovies.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = OttColors.Surface,
                    border = BorderStroke(1.dp, OttColors.Border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = OttColors.Gold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No movies saved yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = OttColors.TextPrimary
                        )
                        Text(
                            text = "Tap the bookmark icon on any movie from the Calendar, Every Day list, or Search tab.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OttColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onBrowseCalendar,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OttColors.Gold,
                                contentColor = Color(0xFF1C1400)
                            )
                        ) {
                            Text("Explore Calendar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(state.savedMovies, key = { it.id }) { movie ->
                MovieReleaseCard(
                    movie = movie,
                    isSaved = true,
                    showReleaseDate = true,
                    onClick = { onMovieClick(movie) },
                    onToggleSave = { onToggleSave(movie.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
