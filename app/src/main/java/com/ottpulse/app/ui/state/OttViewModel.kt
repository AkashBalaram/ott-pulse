package com.ottpulse.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ottpulse.app.data.AppSettings
import com.ottpulse.app.data.FeedSource
import com.ottpulse.app.data.MovieRelease
import com.ottpulse.app.data.MovieRepository
import com.ottpulse.app.data.RegionFilter
import com.ottpulse.app.data.RemoteFeedClient
import com.ottpulse.app.data.SettingsStore
import com.ottpulse.app.data.SyncResult
import com.ottpulse.app.data.WatchlistStore
import com.ottpulse.app.reminders.AutoSyncScheduler
import com.ottpulse.app.reminders.NotificationHelper
import com.ottpulse.app.reminders.ReminderDigest
import com.ottpulse.app.reminders.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

enum class AppTab(val label: String) {
    CALENDAR("Calendar"),
    TIMELINE("Every Day"),
    SEARCH("Search"),
    SAVED("Watchlist")
}

data class OttUiState(
    val activeTab: AppTab = AppTab.CALENDAR,
    val currentMonth: YearMonth = YearMonth.of(2026, 12),
    val selectedDate: LocalDate = LocalDate.of(2026, 12, 25),
    val regionFilter: RegionFilter = RegionFilter.ALL,
    val platformFilter: String? = null,
    val languageFilter: String? = null,
    val showEmptyDays: Boolean = true,
    val searchQuery: String = "",
    val selectedMovie: MovieRelease? = null,
    val showCatalogInfo: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val syncIsError: Boolean = false,
    val savedMovieIds: Set<String> = emptySet(),
    val availablePlatforms: List<String> = emptyList(),
    val availableLanguages: List<String> = emptyList(),
    val catalogUpdated: String = "",
    val sourceNote: String = "",
    val monthMoviesByDay: Map<LocalDate, List<MovieRelease>> = emptyMap(),
    val monthReleaseCount: Int = 0,
    val selectedDateMovies: List<MovieRelease> = emptyList(),
    val searchResults: List<MovieRelease> = emptyList(),
    val savedMovies: List<MovieRelease> = emptyList(),
    val curatedMonths: List<YearMonth> = emptyList()
)

class OttViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val watchlistStore = WatchlistStore(appContext)
    private val settingsStore = SettingsStore(appContext)

    private var repository: MovieRepository = loadInitialRepository()

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<OttUiState> = _uiState.asStateFlow()

    private fun loadInitialRepository(): MovieRepository {
        val settings = settingsStore.load()
        if (settings.activeSource != FeedSource.BUNDLED) {
            val cached = settingsStore.loadCachedCatalogJson()
            if (cached != null) {
                runCatching { return MovieRepository.fromJson(cached) }
            }
        }
        return MovieRepository.fromContext(appContext)
    }

    private fun buildInitialState(): OttUiState {
        val settings = settingsStore.load()
        if (settings.remindersEnabled) {
            ReminderScheduler.scheduleDaily(appContext, settings.reminderHour)
        }
        AutoSyncScheduler.syncForSettings(appContext, settings)

        val today = LocalDate.now()
        val curatedMonths = repository.allMovies.map { it.yearMonth }.distinct().sorted()
        val defaultDate = when {
            repository.moviesForDate(today).isNotEmpty() -> today
            curatedMonths.contains(YearMonth.from(today)) -> today
            curatedMonths.isNotEmpty() -> repository.allMovies.last().releaseDate
            else -> today
        }
        val initialMonth = YearMonth.from(defaultDate)
        val savedIds = watchlistStore.loadIds()

        val base = OttUiState(
            currentMonth = initialMonth,
            selectedDate = defaultDate,
            settings = settings,
            savedMovieIds = savedIds,
            availablePlatforms = repository.availablePlatforms,
            availableLanguages = repository.availableIndianLanguages,
            catalogUpdated = repository.catalogUpdated,
            sourceNote = repository.sourceNote,
            curatedMonths = curatedMonths
        )
        if (settings.canAutoSync && settings.isSyncStale()) {
            syncLiveFeedSilently(settings)
        }
        return recompute(base)
    }

    private fun syncLiveFeedSilently(settings: AppSettings) {
        viewModelScope.launch {
            val result = RemoteFeedClient.sync(settings, YearMonth.now())
            if (result is SyncResult.Success) {
                val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"))
                val syncedSettings = settings.copy(
                    lastSyncTimestamp = stamp,
                    lastSyncEpochMillis = System.currentTimeMillis()
                )
                settingsStore.saveCachedCatalogJson(result.catalogJson)
                settingsStore.save(syncedSettings)
                repository = MovieRepository.fromJson(result.catalogJson)
                _uiState.update { state -> recompute(state.copy(settings = syncedSettings)) }
            }
        }
    }

    private fun recompute(state: OttUiState): OttUiState {
        val curatedMonths = repository.allMovies.map { it.yearMonth }.distinct().sorted()
        val byDay = repository.moviesByDayForMonth(
            month = state.currentMonth,
            region = state.regionFilter,
            platform = state.platformFilter,
            language = state.languageFilter
        )
        val monthCount = byDay.values.sumOf { it.size }
        val selectedDayMovies = byDay[state.selectedDate].orEmpty()
        val searchResults = repository.search(
            query = state.searchQuery,
            region = state.regionFilter,
            platform = state.platformFilter
        )
        val savedMovies = repository.allMovies.filter { state.savedMovieIds.contains(it.id) }

        return state.copy(
            availablePlatforms = repository.availablePlatforms,
            availableLanguages = repository.availableIndianLanguages,
            catalogUpdated = repository.catalogUpdated,
            sourceNote = repository.sourceNote,
            curatedMonths = curatedMonths,
            monthMoviesByDay = byDay,
            monthReleaseCount = monthCount,
            selectedDateMovies = selectedDayMovies,
            searchResults = searchResults,
            savedMovies = savedMovies
        )
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openQuickSearch() {
        _uiState.update { it.copy(activeTab = AppTab.SEARCH) }
    }

    fun previousMonth() {
        _uiState.update { state ->
            val prev = state.currentMonth.minusMonths(1)
            recompute(state.copy(currentMonth = prev, selectedDate = prev.atDay(1)))
        }
    }

    fun nextMonth() {
        _uiState.update { state ->
            val next = state.currentMonth.plusMonths(1)
            recompute(state.copy(currentMonth = next, selectedDate = next.atDay(1)))
        }
    }

    fun jumpToMonth(month: YearMonth) {
        _uiState.update { state ->
            val firstWithMovie = repository.moviesForMonth(month).firstOrNull()?.releaseDate
                ?: month.atDay(1)
            recompute(state.copy(currentMonth = month, selectedDate = firstWithMovie))
        }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update { state ->
            recompute(state.copy(currentMonth = YearMonth.from(date), selectedDate = date))
        }
    }

    fun jumpToMovieOnCalendar(movie: MovieRelease) {
        _uiState.update { state ->
            recompute(
                state.copy(
                    activeTab = AppTab.CALENDAR,
                    currentMonth = movie.yearMonth,
                    selectedDate = movie.releaseDate,
                    regionFilter = RegionFilter.ALL,
                    platformFilter = null,
                    languageFilter = null,
                    selectedMovie = null
                )
            )
        }
    }

    fun setRegionFilter(region: RegionFilter) {
        _uiState.update { state ->
            val nextLang = if (region == RegionFilter.HOLLYWOOD) null else state.languageFilter
            recompute(state.copy(regionFilter = region, languageFilter = nextLang))
        }
    }

    fun setPlatformFilter(platform: String?) {
        _uiState.update { state ->
            val toggled = if (state.platformFilter == platform) null else platform
            recompute(state.copy(platformFilter = toggled))
        }
    }

    fun setLanguageFilter(language: String?) {
        _uiState.update { state ->
            val toggled = if (state.languageFilter == language) null else language
            recompute(state.copy(languageFilter = toggled))
        }
    }

    fun clearFilters() {
        _uiState.update { state ->
            recompute(
                state.copy(
                    regionFilter = RegionFilter.ALL,
                    platformFilter = null,
                    languageFilter = null
                )
            )
        }
    }

    fun toggleShowEmptyDays() {
        _uiState.update { it.copy(showEmptyDays = !it.showEmptyDays) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state -> recompute(state.copy(searchQuery = query)) }
    }

    fun openMovieDetails(movie: MovieRelease) {
        _uiState.update { it.copy(selectedMovie = movie) }
    }

    fun dismissMovieDetails() {
        _uiState.update { it.copy(selectedMovie = null) }
    }

    fun toggleCatalogInfo(show: Boolean) {
        _uiState.update { it.copy(showCatalogInfo = show) }
    }

    fun toggleSettingsSheet(show: Boolean) {
        _uiState.update {
            it.copy(
                showSettingsSheet = show,
                syncMessage = if (show) it.syncMessage else null
            )
        }
    }

    fun saveSettings(updated: AppSettings) {
        settingsStore.save(updated)
        if (updated.remindersEnabled) {
            ReminderScheduler.scheduleDaily(appContext, updated.reminderHour)
        } else {
            ReminderScheduler.cancel(appContext)
        }
        AutoSyncScheduler.syncForSettings(appContext, updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun syncLiveFeed(settingsOverride: AppSettings? = null) {
        val targetSettings = settingsOverride ?: _uiState.value.settings
        saveSettings(targetSettings)

        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncMessage = null, syncIsError = false) }
            when (val result = RemoteFeedClient.sync(targetSettings, _uiState.value.currentMonth)) {
                is SyncResult.Success -> {
                    settingsStore.saveCachedCatalogJson(result.catalogJson)
                    val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"))
                    val syncedSettings = targetSettings.copy(
                        lastSyncTimestamp = stamp,
                        lastSyncEpochMillis = System.currentTimeMillis()
                    )
                    settingsStore.save(syncedSettings)
                    AutoSyncScheduler.syncForSettings(appContext, syncedSettings)
                    repository = MovieRepository.fromJson(result.catalogJson)
                    val firstDate = repository.allMovies.firstOrNull()?.releaseDate ?: _uiState.value.selectedDate
                    _uiState.update { state ->
                        recompute(
                            state.copy(
                                settings = syncedSettings,
                                currentMonth = YearMonth.from(firstDate),
                                selectedDate = firstDate,
                                isSyncing = false,
                                syncMessage = "Synced ${result.movieCount} releases from ${result.sourceLabel}." +
                                    if (syncedSettings.canAutoSync) " Auto-sync scheduled every 24h." else "",
                                syncIsError = false,
                                platformFilter = null,
                                languageFilter = null
                            )
                        )
                    }
                }

                is SyncResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            syncMessage = result.message,
                            syncIsError = true
                        )
                    }
                }
            }
        }
    }

    fun resetToBundledCatalog() {
        settingsStore.clearCachedCatalog()
        val updated = _uiState.value.settings.copy(
            activeSource = FeedSource.BUNDLED,
            lastSyncTimestamp = "",
            lastSyncEpochMillis = 0L
        )
        settingsStore.save(updated)
        AutoSyncScheduler.cancel(appContext)
        repository = MovieRepository.fromContext(appContext)
        _uiState.update { state ->
            recompute(
                state.copy(
                    settings = updated,
                    currentMonth = YearMonth.of(2026, 12),
                    selectedDate = LocalDate.of(2026, 12, 25),
                    syncMessage = "Switched back to the curated Oct 2026 – Jan 2027 catalog.",
                    syncIsError = false,
                    platformFilter = null,
                    languageFilter = null
                )
            )
        }
    }

    fun sendTestNotification(settingsOverride: AppSettings) {
        saveSettings(settingsOverride)
        val digest = NotificationHelper.buildDigest(
            today = _uiState.value.selectedDate,
            mode = settingsOverride.reminderMode,
            allMovies = repository.allMovies,
            savedIds = _uiState.value.savedMovieIds
        ) ?: ReminderDigest(
            title = "OTT Pulse reminders are active!",
            body = "You'll be alerted for upcoming Indian & Hollywood OTT drops (${settingsOverride.reminderMode.label}).",
            movieCount = 0
        )

        val shown = NotificationHelper.showDigest(appContext, digest)
        _uiState.update {
            it.copy(
                syncMessage = if (shown) {
                    "Test notification sent."
                } else {
                    "Enable notification permission in Android Settings to display alerts."
                },
                syncIsError = !shown
            )
        }
    }

    fun toggleSaved(movieId: String) {
        _uiState.update { state ->
            val next = if (state.savedMovieIds.contains(movieId)) {
                state.savedMovieIds - movieId
            } else {
                state.savedMovieIds + movieId
            }
            watchlistStore.saveIds(next)
            recompute(state.copy(savedMovieIds = next))
        }
    }
}
