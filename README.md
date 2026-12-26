# CrickHero_smp

Cricket Match Dashboard app built in Kotlin (MVVM) with two independent UI variants sharing one `:core` module:

- **`:app_compose`** — Jetpack Compose, Material 3, Navigation Compose
- **`:app-xml`** — XML layouts, ViewBinding, Fragments/Activities, RecyclerView
- **`:core`** — Models, `MatchRepository`, ViewModels (`StateFlow`), `CenterCropVideoView`, JSON fixtures, drawables, and splash video

## SDK & Build Versions

- `minSdk` 26 | `compileSdk` 37 | `targetSdk` 37 | Java 11
- AGP 9.3.3 | Kotlin 2.1.20 | Gradle 9.5.0

## Build & Run

Select **`app_compose`** or **`app-xml`** in Android Studio, or run:

```bash
./gradlew :app_compose:assembleDebug
./gradlew :app-xml:assembleDebug
```

Prebuilt APKs: `apks/CrickHero_smp-compose-debug.apk` and `apks/CrickHero_smp-xml-debug.apk` (generated at `app_compose/build/outputs/apk/debug/` and `app-xml/build/outputs/apk/debug/`).

## Architecture & Key Notes

- **Splash, Video & Branding (`CenterCropVideoView`)**:
  - Uses default `VideoView` with a custom `onMeasure()` override in `CenterCropVideoView` for center-crop scaling instead of adding a heavy media player dependency.
  - On Android 12+, the system launch screen stays until the first screen draws; the `splash_screen` poster stays visible until the first video frame renders (`MEDIA_INFO_VIDEO_RENDERING_START` / `isVideoReady`) and acts as a 1s fallback on error.
  - Custom app logo (`ic_launcher`) and splash poster image are shared cleanly across both apps, with `SplashVideo` Logcat logs to verify prepare/complete/error status.
- **Bottom Navigation & Back Behavior**:
  - `Matches` uses `batsman.png`; `Color.Unspecified` in Compose and cleared `itemIconTintList` (while keeping tint on `Scoring`) in XML prevent solid color fill.
  - Back from `Matches` returns to `Scoring`; back on `Scoring` exits normally.
- **Scoring Keypad & Quick Options Sheet (UI-only)**:
  - `LazyVerticalGrid` does not fit asymmetric rows cleanly, so the keypad uses weighted splits: upper section (`2f`) → left (`3f`, 2 rows: `0, 1, 2` / `3, 4 FOUR, 6 SIX`) + right (`1f`, 3 rows: `UNDO` / `5, 7` / `OUT`), and bottom extras (`1f`, 4 columns: `WD`, `NB`, `BYE`, `LB`).
  - Explicit `#E5E7EB` dividers + white cells avoid dark-mode border washout, paired with teal (`#009688`) ripple feedback.
  - Quick Options uses `ModalBottomSheet` (`skipPartiallyExpanded = true` so it opens directly to full content height instead of stopping at 50% half-state) in Compose and `BottomSheetDialogFragment` (`STATE_EXPANDED`, `skipCollapsed = true`) in XML.
- **Repository & Mock API Behavior (`:core`)**:
  - `MatchRepository` reads `match_list.json` and `match_detail.json` from `assets` on `Dispatchers.IO` via `bufferedReader().use { it.readText() }` (auto-closes stream) and parses manually with `Json { ignoreUnknownKeys = true }`.
  - `MatchListViewModel` simulates a `500ms` delay so Loading/Success/Empty/Error UI states behave like a real API.
  - `getMatchDetail(matchId)` returns `null` when `matchId != 1` so Match `2` shows an unavailable state instead of reusing Match `1`.
- **Cricket Overs & Scorecard Calculations (`MatchDetailViewModel`)**:
  - `oversToBalls()` treats `3.4` overs as `3 * 6 + 4 = 22` balls (not decimal). Strike rate (`%.1f`) and economy (`%.2f`) guard against zero denominators.
  - Since fixtures are partial scorecards, Match Detail displays the supplied `totalScore` and `overs` (`145/7 in 20.0 overs`) directly below the title and uses the JSON `wickets` field for bowling figures.

## Triggering UI States (Matches Tab)

- **Loading / Success**: Auto-loads on open, or 3-dot menu (`⋮`) → **Load Matches**
- **Empty**: 3-dot menu (`⋮`) → **Preview Empty State** (`"No matches found"`)
- **Error & Retry**: 3-dot menu (`⋮`) → **Preview Error State** → tap **Retry**
- **Match Detail**: Tap Match `1` (`Warriors vs Titans`) for scorecard, or Match `2` (`Strikers vs Blasters`) for **Details unavailable**
