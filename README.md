# BacklogTrackr

BacklogTrackr is a game library and backlog tracker for Android and iOS. Keep track of what you own, decide what to play next, and save your thoughts after the credits roll.

[Find a game](#find-a-game) · [Organize your library](#organize-your-library) · [Platforms and PC stores](#custom-platforms-and-pc-stores) · [Plan your queue](#plan-your-queue) · [Review your ratings](#review-your-ratings) · [Run locally](#run-locally)

## Find a game

Open **Add Games** and type a title. Pause for a second to see matches from [IGDB](https://www.igdb.com/), or press **Search** to skip the wait. Scroll to load more results, including remakes and remasters.

![Game Search showing Grand Theft Auto V, VI, and III with cover art and summaries](docs/screenshots/search.png)

Tap a result to see its description and estimated time to beat. Choose **Wishlist** to save it for later, or **Own it** to record your platforms, PC stores, and progress. Tap **Add Game** to save.

![Grand Theft Auto III with an 18-hour estimate, ownership choices, platform chips, and progress set to Not Started](docs/screenshots/add.png)

## Organize your library

Looking for a short game to finish this weekend? Open **Library**, tap the filter icon at the top left, and choose a platform and progress status. Select **Time to beat** and **ASC** to put shorter games first. You can also search by title or filter by PC store.

![Library filter sheet with platform, progress, sort field, and sort direction controls](docs/screenshots/filters.png)

Open a saved game to update its progress, write notes, or give it a score out of ten. Tap **Save Changes** to keep your edits. You can revisit the game's history from the same screen.

![Grand Theft Auto V in the library with In Progress selected and eight of ten stars filled](docs/screenshots/detail.png)

## Custom platforms and PC stores

Use **Platforms** for the systems you own a game on and **PC Stores** for the storefronts where you bought a PC copy. You can add your own options once and reuse them across your library.

From **Library**, tap the gear in the top right to open **Settings**.

| Add a platform | Add a PC store |
| --- | --- |
| Open **Platforms**, enter a system such as **Nintendo 3DS**, then tap **+**. | Open **PC Stores**, enter a storefront such as **itch.io**, then tap **+**. |
| ![Modify Platforms with Nintendo 3DS entered beside the plus button](docs/screenshots/custom-platforms.png) | ![Modify PC Stores with itch.io entered beside the plus button](docs/screenshots/custom-pc-stores.png) |

When adding or editing a game, choose **Own it** and select its platforms. Select **PC** to reveal the store choices. If you own the same title on Steam and itch.io, select both stores on the same game. Save the game, then use the **Library** filters to find titles by platform or store.

## Plan your queue

On a saved game's detail screen, select **Include in Up Next queue** and save. Open the center menu in the bottom bar and choose **Up Next**. Drag the handles on the right to reorder games or move a title from **Queue** to **In Progress** when you start playing.

![Up Next showing three games in progress with drag handles and an empty queue below](docs/screenshots/queue.png)

## Review your ratings

Open the center menu and choose **Ratings**. Use the sort icon to browse by most recently rated, highest score, lowest score, or title. Tap a game to revisit your notes or change your rating.

![Ratings list showing Grand Theft Auto V at 8 out of 10 and Grand Theft Auto VI at 10 out of 10](docs/screenshots/ratings.png)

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
