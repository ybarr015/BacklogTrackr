# BacklogTrackr

BacklogTrackr is a game library and backlog tracker for Android and iOS. Keep track of what you own, decide what to play next, and save your thoughts after the credits roll.

**Looking for a short game to finish this weekend?** Filter your library by the platform you have on hand and your progress, sort by **Time to beat**, then add a game to **Up Next**.

## Features

- **Game search** — Find games, remakes, and remasters using [IGDB](https://www.igdb.com/). Results appear after a one-second pause, or you can press Search immediately. Scroll to load more matches.
- **Library and wishlist** — Mark a game as owned or save it for later. Record which platforms and PC stores you own it on, and add custom platforms and stores in Settings.
- **Filters and sorting** — Search your saved games by name, filter by platform, PC store, or progress, and sort by title, estimated time to beat, or date added.
- **Up Next** — Drag games to reorder your queue or move them into **Currently Playing**.
- **Progress and history** — Update a game's progress, review its history, and keep personal notes or a written review.
- **Ratings** — Rate games on a 10-star scale. Browse recently rated games or sort by highest rating, lowest rating, or title.

## Run locally

### Configure game search

BacklogTrackr uses Twitch credentials to request access to IGDB. Create an application in the [Twitch Developer Console](https://dev.twitch.tv/console/apps), then add these entries to `local.properties` in the project root. Keep any existing Android SDK settings.

```properties
CLIENT_ID=your_twitch_client_id
CLIENT_SECRET=your_twitch_client_secret
```

Gradle reads these values when it builds the shared module. Rebuild after changing them.

> [!IMPORTANT]
> Git ignores `local.properties`, but the build embeds these credentials in the app. Use your own credentials for local development. Before distributing builds, move the secret and token exchange to a backend you control.

### Android

Open the repository root in Android Studio, install Android SDK Platform 36, and sync Gradle. Select the `androidApp` run configuration and run it on a device or emulator with Android 7.0 (API 24) or later.

To build a debug APK from the project root, run

```sh
./gradlew :androidApp:assembleDebug
```

### iOS

On macOS, open [iosApp.xcodeproj](iosApp/iosApp.xcodeproj) in Xcode, select the `iosApp` scheme, and run it on an iOS simulator. The SwiftUI entry point hosts the shared Compose UI.

## Project structure

| Directory | Contents |
| --- | --- |
| [androidApp](androidApp/) | Android application entry point and build configuration |
| [iosApp](iosApp/) | Xcode project and SwiftUI host |
| [shared/src/commonMain](shared/src/commonMain/) | Compose screens, ViewModels, game models, networking, and local storage |
| [shared/src/androidMain](shared/src/androidMain/) · [shared/src/iosMain](shared/src/iosMain/) | Platform-specific implementations |
| [shared/src/commonTest](shared/src/commonTest/) | Tests shared across platforms |

The app shares UI and business logic through **Kotlin Multiplatform** and **Compose Multiplatform**. Room stores the game library locally, DataStore holds preferences, and Koin provides dependencies.

For a tour of game search, start with the [search ViewModel](shared/src/commonMain/kotlin/com/x3vo/backlogtrackr/ui/game_search/search_games/GameSearchViewModel.kt). Kotlin Flow handles typing and manual submission. The [PagingSource](shared/src/commonMain/kotlin/com/x3vo/backlogtrackr/network/paging/GameSearchPagingSource.kt) requests pages from IGDB through [Ktor](shared/src/commonMain/kotlin/com/x3vo/backlogtrackr/network/BacklogAPI.kt), and the [search screen](shared/src/commonMain/kotlin/com/x3vo/backlogtrackr/ui/game_search/search_games/GameSearchScreen.kt) displays results with Paging 3 and Coil.

## Tests

Run the Android host tests from the project root.

```sh
./gradlew :shared:testAndroidHostTest
```

On an Apple silicon Mac, run the iOS simulator tests with

```sh
./gradlew :shared:iosSimulatorArm64Test
```
