# PERFORMANCE AUDIT — M3 Widget Studio (Phase 7)

**Package:** `com.m3widgetstudio.app`  
**Target SDK / Min SDK:** `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`  
**Audit Scope:** Cold startup, UI/Main thread I/O, Compose recomposition, Jetpack Glance widget updates, bitmap memory, battery usage, and Android Lint warnings.

---

## 1. Performance & Stability Issues Identified During Audit

1. **Synchronous Main-Thread I/O During `M3StudioViewModel` Initialization & Refresh (`M3StudioViewModel.kt`):**
   - `batteryFlow`, `calendarFlow`, `mediaFlow`, `deviceFlow`, and `screenTimeFlow` invoked `CalendarContract.Instances`, `StatFs`, `ActivityManager`, `MediaSessionManager`, and `UsageStatsManager` synchronously in Kotlin field initializers on the UI thread during first frame creation.
   - `refreshSignals()` also executed those 5 provider reads on the `Main` dispatcher every 15 seconds while foregrounded and on `ON_RESUME`.

2. **Synchronous Main-Thread I/O During Widget Configuration Composition (`WidgetConfigureActivity.kt`):**
   - Computing `LiveSystemSnapshot` inside `remember(weather, ttt)` executed `calendarProvider.getUpcomingEvents`, `deviceProvider.getTelemetry`, and `screenTimeProvider.getToday` directly during composition when launching the widget picker configuration screen.

3. **Unnecessary Cross-Category Fetching in `BaseM3GlanceWidget.provideGlance` (`M3GlanceWidget.kt`):**
   - `provideGlance` previously queried `battery`, `weather`, `calendar`, `media`, `device`, and `ticTacToe` unconditionally on every widget update — even when rendering a standalone Digital Clock, Photo Frame, Search Bar, or Quick Settings widget.

4. **Redundant Glance Updates for Unplaced Receivers (`WidgetUpdateCoordinator.kt`):**
   - `WidgetUpdateCoordinator.updateAll(context)` sequentially called `updateAll` across all 4 Glance classes (`Compact`, `Wide`, `Large`, `Universal`) regardless of whether any instances were actually pinned/placed for a receiver size class.

5. **Repeated SQLite `SELECT COUNT(*)` Checks in `M3WidgetRepository.ensureSeeded()`:**
   - Every Glance render and cold VM start executed `savedWidgetDao.count()` against Room SQLite even after starter widgets were already seeded in the process.

6. **Unconditional Compose Preview Clock Ticker & Shape Reallocation (`M3WidgetPreviewCard.kt`, `M3ShapesAndBrand.kt`):**
   - `M3WidgetPreviewCard` ran a `LaunchedEffect` `while (true)` loop every 15 seconds for **all 25 widget categories**, waking up recomposition even on static/event cards (Battery, Search, Photo, Quick Toggles, Quotes, Tic-Tac-Toe).
   - `config.toComposeShape()` (`GenericShape` trigonometry on Petal/Clover) and `WallpaperBackdropBox` `Brush.linearGradient(...)` were reconstructed on every recomposition instead of `remember(...)`.
   - `PhotoFramePreview` decoded user URIs with a hardcoded `inSampleSize = 4` instead of adaptive bounds calculation (`inJustDecodeBounds`).

7. **Studio Draft Overwrite Hazard on Background List Updates (`CustomizationStudioScreen.kt`):**
   - `LaunchedEffect(widgetId, uiState.allWidgets)` re-triggered whenever `uiState.allWidgets` emitted updates, risking resetting active `draft` edits while a user was customizing a widget.

8. **Lint & Compose Best-Practice Warnings (`lint-results-debug.html`):**
   - Before Phase 7: `67` warnings (`0` errors), including `ModifierParameter` in `M3BrandEmblem`, 2 obsolete `Build.VERSION_CODES.O` checks, unused `ic_m3_petal_dial.xml`, and missing `LazyColumn`/`LazyRow` keys on `WidgetCategoryGroup.entries`.
