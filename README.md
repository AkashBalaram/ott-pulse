# OTT Pulse — Android App

A native **Kotlin + Jetpack Compose (Material 3)** Android app that tracks daily OTT movie releases across every day of every month, with a focus on **Indian** (Hindi, Telugu, Tamil, Malayalam, Bengali, Kannada) and **Hollywood** films.

## Download APK
- **[OTT-Pulse-v1.2.0-debug.apk](https://github.com/AkashBalaram/ott-pulse/raw/main/releases/OTT-Pulse-v1.2.0-debug.apk)** (Latest, Android 8.0+) — adds **automatic 24-hour background syncing** via `WorkManager` (with Wi-Fi-only toggle and stale-cache refresh on launch & before reminders), plus real movie poster thumbnails, `developed by akashbalaram` intro splash screen, daily reminders, and TMDB/Watchmode/JSON live feeds.
- Previous builds: [v1.1.0](https://github.com/AkashBalaram/ott-pulse/raw/main/releases/OTT-Pulse-v1.1.0-debug.apk) • [v1.0.0](https://github.com/AkashBalaram/ott-pulse/raw/main/releases/OTT-Pulse-v1.0.0-debug.apk)

## Features
- **Automatic 24-Hour Background Sync (`WorkManager`)**: When **TMDB**, **Watchmode**, or a **Custom JSON URL** is configured, `DailySyncWorker` automatically refreshes OTT release dates, platforms, and posters every **24 hours** (configurable **Wi-Fi only** toggle in Settings). Also silently refreshes on app open if cached data is >24h old and before morning reminder alerts if >23h old.
- **Movie Poster Thumbnails**: Real theatrical movie posters loaded and cached with **Coil** (`52/69` curated releases preloaded with verified Wikipedia posters; TMDB/Watchmode sync automatically pulls poster URLs), shown beside every movie name across **all** screens with seamless stylized gradient monogram fallback.
- **Intro Splash Screen**: Animated dark cinema opening displaying **`developed by akashbalaram`** (auto-transitions after ~2.2s, or tap anywhere to skip).
- **Monthly Release Calendar**: Interactive month grid with color-coded release dots for **Indian** and **Hollywood** drops and per-day release counts. Tap any date to see all movies releasing that day.
- **Every Day Timeline**: Scrollable day-by-day view covering every single day (`1..31`) of any month, with a toggle to show all days or only release days and one-tap bookmarking.
- **Instant Cross-Month Search**: Search bar covering all months by movie title, cast, director, language, genre, or OTT platform. Results immediately highlight the **OTT release date** and **streaming platform badge**, with one-tap jump to that date on the calendar.
- **Smart Filters**: Filter by region (`All Films`, `Indian`, `Hollywood`), OTT platform (`Netflix`, `Prime Video`, `JioHotstar`, `ZEE5`, `SonyLIV`, `Sun NXT`, `Aha`, `Lionsgate Play`), and Indian language.
- **Daily OTT Release Reminders (`WorkManager`)**:
  - Configurable from the top-bar **Settings (gear)** icon.
  - Supports **Daily Summary (All + Watchlist)**, **Watchlist Releases Only**, and **Friday Weekend Drops**.
  - Choose your preferred reminder time (`7 AM`, `9 AM`, `12 PM`, `6 PM`, `8 PM`), Android 13+ notification permission flow, and a **Send Test Notification** button.
- **Live Feeds & Remote Sync** (on-device settings, no hardcoded keys):
  - **TMDB Live API** — Enter your TMDB v3 API key and watch region (`IN`, `US`, `GB`) to pull upcoming Indian & Hollywood releases plus streaming providers.
  - **Watchmode Live API** — Enter your Watchmode API key to sync regional OTT release dates and platforms.
  - **Custom Remote JSON URL** — Point to any hosted `ott_releases.json` feed (object or array format) to refresh schedules without updating the APK.
  - Offline cache with one-tap fallback (**Use Curated**) to the built-in Oct 2026 – Jan 2027 schedule (69 releases: 38 Indian, 31 Hollywood).
- **Movie Details & Watchlist**: Rich bottom sheet with synopsis, runtime, languages, director, cast, release type (`Premiere`, `Catalog Arrival`, `Special Edition`), and persistent local Watchlist bookmarking.

## Project Structure
- `app/src/main/java/com/ottpulse/app/data/` — `Models.kt`, `MovieRepository.kt`, `RemoteFeedClient.kt`, `SettingsStore.kt`, `WatchlistStore.kt`
- `app/src/main/java/com/ottpulse/app/reminders/` — `NotificationHelper.kt`, `DailyReleaseWorker.kt`, `ReminderScheduler.kt`
- `app/src/main/java/com/ottpulse/app/ui/theme/` — Cinematic dark Material 3 palette & platform colors
- `app/src/main/java/com/ottpulse/app/ui/state/` — `OttViewModel.kt`
- `app/src/main/java/com/ottpulse/app/ui/screens/` — `CalendarScreen.kt`, `TimelineScreen.kt`, `SearchScreen.kt`, `SavedScreen.kt`
- `app/src/main/java/com/ottpulse/app/ui/components/` — Reusable cards, badges, filters, `MovieDetailSheet.kt`, `SettingsSheet.kt`
- `app/src/test/java/com/ottpulse/app/` — `MovieRepositoryTest.kt`, `RemoteFeedAndReminderTest.kt`

## Build & Test
```bash
gradle testDebugUnitTest assembleDebug
```
Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`
