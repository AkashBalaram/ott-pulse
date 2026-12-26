package com.ottpulse.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ottpulse.app.data.FeedSource
import com.ottpulse.app.ui.components.MovieDetailSheet
import com.ottpulse.app.ui.components.SettingsSheet
import com.ottpulse.app.ui.screens.CalendarScreen
import com.ottpulse.app.ui.screens.SavedScreen
import com.ottpulse.app.ui.screens.SearchScreen
import com.ottpulse.app.ui.screens.TimelineScreen
import com.ottpulse.app.ui.state.AppTab
import com.ottpulse.app.ui.state.OttViewModel
import com.ottpulse.app.ui.theme.OttColors

@Composable
fun OttPulseApp(viewModel: OttViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = OttColors.Background,
        topBar = {
            OttTopBar(
                activeTab = state.activeTab,
                activeSource = state.settings.activeSource,
                remindersEnabled = state.settings.remindersEnabled,
                onQuickSearch = viewModel::openQuickSearch,
                onSettingsClick = { viewModel.toggleSettingsSheet(true) },
                onInfoClick = { viewModel.toggleCatalogInfo(true) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = OttColors.Surface,
                tonalElevation = 0.dp
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = state.activeTab == tab
                    val icon = when (tab) {
                        AppTab.CALENDAR -> Icons.Rounded.CalendarMonth
                        AppTab.TIMELINE -> Icons.Rounded.ViewAgenda
                        AppTab.SEARCH -> Icons.Rounded.Search
                        AppTab.SAVED -> Icons.Rounded.Bookmark
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            if (tab == AppTab.SAVED && state.savedMovieIds.isNotEmpty()) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = OttColors.Gold,
                                            contentColor = Color(0xFF1C1400)
                                        ) {
                                            Text(state.savedMovieIds.size.toString())
                                        }
                                    }
                                ) {
                                    Icon(imageVector = icon, contentDescription = tab.label)
                                }
                            } else {
                                Icon(imageVector = icon, contentDescription = tab.label)
                            }
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OttColors.Gold,
                            selectedTextColor = OttColors.Gold,
                            unselectedIconColor = OttColors.TextMuted,
                            unselectedTextColor = OttColors.TextMuted,
                            indicatorColor = OttColors.GoldContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.activeTab) {
                AppTab.CALENDAR -> CalendarScreen(
                    state = state,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onJumpToMonth = viewModel::jumpToMonth,
                    onSelectDate = viewModel::selectDate,
                    onRegionSelected = viewModel::setRegionFilter,
                    onPlatformSelected = viewModel::setPlatformFilter,
                    onLanguageSelected = viewModel::setLanguageFilter,
                    onMovieClick = viewModel::openMovieDetails,
                    onToggleSave = viewModel::toggleSaved,
                    onOpenEveryDayView = { viewModel.selectTab(AppTab.TIMELINE) },
                    onClearFilters = viewModel::clearFilters
                )

                AppTab.TIMELINE -> TimelineScreen(
                    state = state,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onJumpToMonth = viewModel::jumpToMonth,
                    onRegionSelected = viewModel::setRegionFilter,
                    onPlatformSelected = viewModel::setPlatformFilter,
                    onLanguageSelected = viewModel::setLanguageFilter,
                    onToggleShowEmptyDays = viewModel::toggleShowEmptyDays,
                    onMovieClick = viewModel::openMovieDetails,
                    onToggleSave = viewModel::toggleSaved
                )

                AppTab.SEARCH -> SearchScreen(
                    state = state,
                    onQueryChanged = viewModel::updateSearchQuery,
                    onRegionSelected = viewModel::setRegionFilter,
                    onPlatformSelected = viewModel::setPlatformFilter,
                    onMovieClick = viewModel::openMovieDetails,
                    onToggleSave = viewModel::toggleSaved
                )

                AppTab.SAVED -> SavedScreen(
                    state = state,
                    onMovieClick = viewModel::openMovieDetails,
                    onToggleSave = viewModel::toggleSaved,
                    onBrowseCalendar = { viewModel.selectTab(AppTab.CALENDAR) }
                )
            }
        }
    }

    state.selectedMovie?.let { movie ->
        MovieDetailSheet(
            movie = movie,
            isSaved = state.savedMovieIds.contains(movie.id),
            onDismiss = viewModel::dismissMovieDetails,
            onToggleSave = { viewModel.toggleSaved(movie.id) },
            onViewOnCalendar = { viewModel.jumpToMovieOnCalendar(movie) }
        )
    }

    if (state.showSettingsSheet) {
        SettingsSheet(
            settings = state.settings,
            isSyncing = state.isSyncing,
            syncMessage = state.syncMessage,
            syncIsError = state.syncIsError,
            onDismiss = { viewModel.toggleSettingsSheet(false) },
            onSaveSettings = viewModel::saveSettings,
            onSyncNow = { viewModel.syncLiveFeed(it) },
            onResetToBundled = viewModel::resetToBundledCatalog,
            onSendTestNotification = viewModel::sendTestNotification
        )
    }

    if (state.showCatalogInfo) {
        AlertDialog(
            onDismissRequest = { viewModel.toggleCatalogInfo(false) },
            containerColor = OttColors.SurfaceElevated,
            titleContentColor = OttColors.TextPrimary,
            textContentColor = OttColors.TextSecondary,
            title = { Text("About OTT Pulse Catalog", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.sourceNote, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Active source: ${state.settings.activeSource.label} • Updated: ${state.catalogUpdated}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OttColors.Gold
                    )
                    Text(
                        text = if (state.settings.canAutoSync) {
                            "Auto-sync is ON (every 24 hours${if (state.settings.wifiOnlySync) ", Wi-Fi only" else ""}). Tap the gear icon to adjust reminders or sync immediately."
                        } else {
                            "Tap the gear icon in the top bar anytime to turn on daily reminders or switch to TMDB, Watchmode, or a Custom JSON URL with automatic 24-hour syncing."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.toggleCatalogInfo(false) }) {
                    Text("Got it", color = OttColors.Gold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun OttTopBar(
    activeTab: AppTab,
    activeSource: FeedSource,
    remindersEnabled: Boolean,
    onQuickSearch: () -> Unit,
    onSettingsClick: () -> Unit,
    onInfoClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OttColors.Background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(OttColors.GoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OP",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OttColors.Gold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "OTT Pulse",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OttColors.TextPrimary
                    )
                    Text(
                        text = buildString {
                            append(if (activeSource == FeedSource.BUNDLED) "Indian & Hollywood" else activeSource.label)
                            if (remindersEnabled) append(" • Alerts ON")
                        },
                        fontSize = 11.sp,
                        color = if (remindersEnabled) OttColors.Gold else OttColors.TextMuted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (activeTab != AppTab.SEARCH) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = OttColors.SurfaceElevated,
                        modifier = Modifier.clickable(onClick = onQuickSearch)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search movies",
                                tint = OttColors.Gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Search",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OttColors.TextPrimary
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Reminders and live feed settings",
                        tint = if (remindersEnabled || activeSource != FeedSource.BUNDLED) OttColors.Gold else OttColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onInfoClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Catalog info",
                        tint = OttColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
