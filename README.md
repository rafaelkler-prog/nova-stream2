# NOVA STREAM — Android project (development build)

NOVA STREAM is a Kotlin + Jetpack Compose Android streaming hub starter with a glassmorphism UI.

## Included in this iteration
- Dark glass-style Compose UI with Home, Discover, Search, Library, Add-ons and Settings.
- Live TMDB multi-search integration (requires your own TMDB API Read Access Token).
- TMDB image URL construction and attribution notice.
- Room database schema/DAO for saved titles, watch status and playback position.
- Media3 ExoPlayer screen for user-authorized HTTPS streams.
- Add-on manifest fetch/validation foundation (declarative JSON only; no downloaded code execution).
- Magnet URI parser and an interface boundary for a separately integrated, reviewed torrent engine.
- HTTPS-only stream source model and validation.
- Coil image loading.

## Requirements
- Android Studio with Android SDK 35
- JDK 17
- Internet connection for Gradle dependency resolution
- Android device/emulator running Android 8.0 or newer

## Configure TMDB
1. Create a TMDB account and request an API key / API Read Access Token from the API settings.
2. Open the project in Android Studio once so that `local.properties` exists.
3. Add this line to the root `local.properties` file:

```properties
TMDB_READ_ACCESS_TOKEN=YOUR_TMDB_API_READ_ACCESS_TOKEN
```

4. Sync Gradle and run the app.

Do not commit `local.properties` or publish your token. TMDB requires attribution. The app's About/Credits area should show:

> This product uses the TMDB API but is not endorsed or certified by TMDB.

TMDB website: https://www.themoviedb.org

## Build a debug APK
In Android Studio:
1. Open this project directory.
2. Wait for Gradle Sync.
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. The output is normally at `app/build/outputs/apk/debug/app-debug.apk`.

Or, with Gradle installed:

```bash
gradle assembleDebug
```

## Important scope and safety notes
This repository is a development foundation, not a finished commercial streaming product.
The live search is connected to TMDB when a token is configured. Other home rows still contain demo/sample catalog content until a trending/discover repository is connected to the UI.

The Room schema and DAO are provided; the Library UI still needs to be wired to the database and tested on device. The add-on manifest installer is a foundation; the current Add-ons screen is not yet wired to persist installed add-ons. The content-details screen now accepts a direct HTTPS URL from a provider the user trusts and launches the Media3 player. A provider-backed source picker and persistence of add-on installations are still next integration tasks.

Torrent support currently includes magnet URI parsing and a resolver interface only. A real torrent engine has not been bundled or integrated. Before doing that, select and audit a maintained Android-compatible engine, verify licensing and distribution terms, and ensure content access is authorized. No pirated catalogs, trackers, or copyrighted content are bundled.

## Technical references
- Android Media3 / ExoPlayer: https://developer.android.com/media/media3
- ExoPlayer getting started: https://developer.android.com/media/media3/exoplayer/hello-world
- TMDB API getting started: https://developer.themoviedb.org/docs/getting-started
- TMDB authentication: https://developer.themoviedb.org/docs/authentication-application
- TMDB image basics: https://developer.themoviedb.org/docs/image-basics


## Stremio add-on protocol compatibility (new)
The project now includes a read-only Stremio protocol client:
- Parses `/manifest.json` with `catalog`, `meta`, `stream` and `subtitles` capabilities.
- Requests `/stream/{type}/{id}.json`.
- Parses direct HTTPS URLs and BitTorrent info-hash references.
- Filters out malformed stream entries and non-HTTPS direct URLs.
- Provides a transparent quality-label ranker (4K/1080p/720p/480p).
- Does not execute remote JavaScript or downloaded add-on code.

The protocol shape follows the official Stremio add-on protocol:
https://stremio.github.io/stremio-addon-sdk/protocol.html

Torrentio and other third-party add-ons are not preconfigured or endorsed in this project. Add only providers you have independently verified and are authorized to use. A torrent info-hash is not itself a playable stream: an actual Android torrent engine and a lawful content check are still required before playback. The current source ranker infers quality from labels; it does not claim to measure live speed.


## Phase 1 (v1.2.0): architecture foundation
- Hilt DI (`NovaApplication`, `di/AppModule`, `AppViewModel`).
- Navigation Compose with 6 destinations and an animated bottom bar (`ui/navigation`, `ui/NovaBottomBar`).
- Theme split into `ui/theme` (dark default, optional light scheme).
- Existing screens moved to `ui/screens/Screens.kt` (unchanged behaviour).
- GitHub Actions workflow `.github/workflows/android.yml` builds `app-debug.apk` on every push (optional secret: `TMDB_READ_ACCESS_TOKEN`).
- Not yet done: split into Gradle modules (planned after features stabilise), details/player as nav routes.

## Phase 2+3 (v1.3.0): real Home + TMDB metadata
- Home now loads live TMDB data: auto-advancing hero carousel, trending, popular TV, now playing, top rated, popular movies, and genre rows (Action / Sci-Fi / Comedy).
- Shimmer skeleton loading, error state with Retry, and a "token needed" empty state.
- Reusable components in `ui/components/Common.kt` (PosterCard, PosterRow, SkeletonRow, MessageState).
- Demo catalog content removed from Home.
