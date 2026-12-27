# LexiDaily — Daily Dictionary Word App & Home-Screen Widget

An Android app built with **Kotlin**, **Jetpack Compose (Material 3)**, and **Jetpack Glance** that delivers a new English dictionary word every day — both inside the app and directly on your home-screen widget with one-tap refresh.

## Features

- **Home-Screen Widget (Jetpack Glance)**
  - Responsive layouts for **Compact (2×2)**, **Medium (4×2)**, and **Large (4×3+)** sizes.
  - Shows a **new word automatically every day** via `WorkManager` periodic sync (~8:00 AM local time) and date rollover checks.
  - **One-tap Refresh button** right on the widget fetches a fresh verified English word immediately from free APIs (with a subtle loading indicator).
  - **Bookmark toggle** directly on the widget (syncs immediately with the app's Favorites).
  - Tap the widget card to open the word's full details inside the app.
  - Three selectable widget themes: **Warm Paper**, **Midnight Ink**, and **System Theme (Dynamic Material You)**.
  - Includes a native XML `previewLayout` for Android's widget picker and an in-app **Pin Widget to Home Screen** button.
- **Full Editorial Dictionary App (Jetpack Compose)**
  - **Today**: Large serif headword, IPA phonetics, part of speech, source badge (`Live API` / `Offline Bank` / `Lookup`), **New Word** button with animated refresh icon, full meanings & italicized example sentences, tappable **synonyms & antonyms**, share button, and live widget preview card.
  - **History**: Searchable Room database archive of every discovered word with `DAILY` badges, word detail bottom sheet, and clear non-favorite history action.
  - **Favorites**: Dedicated bookmarked word collection with search and instant sync with the home-screen widget.
  - **Manual Word Lookup**: Search any English word directly from the top bar or by tapping any synonym/antonym chip.

## Free APIs Integrated (No API Key Required)

1. **Random Word API**: `https://random-word-api.herokuapp.com/word` (requests accessible batches with `diff=1` and retries without `diff` if needed).
2. **Free Dictionary API**: `https://api.dictionaryapi.dev/api/v2/entries/en/{word}` (parses all homonym entries, groups meanings by part of speech, and merges/deduplicates synonyms & antonyms across both `meanings[]` and `definitions[]` levels).
3. **Offline Fallback Bank**: Built-in curated 24-word dictionary (`OfflineWordBank.kt`) with definitions, IPA phonetics, examples, synonyms, and antonyms so the app and widget never break offline or during API rate limits.

## Project Structure

```
LexiDaily/
├── app/src/main/java/com/lexidaily/app/
│   ├── data/
│   │   ├── local/         # Room DB, DAO, Entity, DataStore Preferences, OfflineWordBank
│   │   ├── remote/        # DTOs, DictionaryJsonParser, OkHttp RemoteDataSource
│   │   └── repository/    # WordRepository orchestrating daily rollover & fallback
│   ├── di/                # Manual AppContainer DI
│   ├── domain/model/      # DictionaryWord, WordMeaning, WordSource, WidgetTheme
│   ├── ui/
│   │   ├── components/    # Reusable word cards, FlowRow chips, sheets, dialogs
│   │   ├── screens/       # TodayScreen, HistoryScreen, FavoritesScreen
│   │   ├── theme/         # Editorial Ink & Parchment / Midnight Folio theme
│   │   └── LexiDailyViewModel.kt
│   ├── widget/            # Jetpack Glance WordWidget, Receiver, ActionCallbacks
│   ├── worker/            # WordRefreshWorker & DailyWordScheduler (WorkManager)
│   ├── LexiDailyApp.kt
│   └── MainActivity.kt
└── app/src/test/          # Unit tests (Parser, Repository, MockWebServer API client)
```

## Build & Install

### Open in Android Studio
1. Open the `/home/antigravity/LexiDaily` folder in Android Studio.
2. Sync Gradle and run on an emulator or Android device (Android 8.0 / API 26+).

### Command Line
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Install onto a connected device via adb
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

After installing, open **LexiDaily** and tap **Pin Widget to Home Screen** (or long-press your home screen → **Widgets** → **LexiDaily Word Widget**).
