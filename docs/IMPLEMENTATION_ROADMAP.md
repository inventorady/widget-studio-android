# IMPLEMENTATION ROADMAP — M3 Widget Studio (Phases 1–10)

| Phase | Objective | Key Deliverables & Verification Gate | Status |
| :--- | :--- | :--- | :--- |
| **Phase 1** | **Reference App Analysis & Verified Feature Inventory** | Inspect `com.appslab.materialyou.widgetspro`; deliver `COMPLETE_FEATURE_INVENTORY.md`, `SCREEN_BREAKDOWN.md`, `WIDGET_CATALOG.md`, `USER_INPUTS_AND_SETTINGS.md`, `TECHNICAL_REQUIREMENTS.md`, `IMPLEMENTATION_ROADMAP.md`. Explicitly separate Verified vs Partially Verified vs Unknown features. | **Complete (Awaiting User Approval)** |
| **Phase 2** | **Android Project Architecture** | Scaffold Gradle Kotlin DSL project, `M3WidgetStudioApp`, `M3AppContainer`, Domain `WidgetModels`, Room DB + DAOs, DataStore `StudioPreferences`, real System Providers (`Battery`, `WeatherApiService`, `Calendar`, `Device`, `Media`, `Compass`, `Pedometer`, `ScreenTime`, `Location`), initial `testDebugUnitTest`. | Pending Phase 1 Approval *(baseline workspace review upon resume)* |
| **Phase 3** | **Complete 8-Section Application UI** | Implement Material 3 `NavGraph` + screens: `Home`, `Widget Gallery`, `Categories`, `Favorites`, `My Widgets`, `Customization Studio`, `Settings` (+ Privacy & Feedback), `About`. Verify build & Compose compilation. | Pending |
| **Phase 4** | **Widget Rendering & Live Preview Engine** | Implement `M3ShapesAndBrand`, `ColorPickerModal`, and `M3WidgetPreviewCard` covering all 25 functional widget templates + instant reactive updates across all 16 configuration controls. | Pending |
| **Phase 5** | **Android Home Screen Integration** | Implement `M3GlanceWidget`, `WidgetBitmapFactory`, `WidgetActions`, 4 Glance receivers, `WidgetConfigureActivity`, `SearchOverlayActivity`, `WidgetRefreshWorker`, `M3SystemEventReceiver`, Manifest registration. | Pending |
| **Phase 6** | **Customization & Persistence** | Wire Room/DataStore per-instance `appWidgetId` bindings, deletion snapshots, favorite/recent tracking, `M3StudioViewModel`, and `Theme`/Dynamic Color resolution. Verify persistence & tests. | Pending |
| **Phase 7** | **Advanced Features** | Search & category filtering, duplicate/edit, JSON backup import/export with validation, wallpaper palettes, Material You dynamic color extraction, multi-language strings (`en`, `es`, `fr`, `ar` RTL), honest Feedback form. | Pending |
| **Phase 8** | **Comprehensive Automated & Compatibility Testing** | Expand unit tests (`WidgetModels`, `BackupCodec`, `TicTacToe`, `Compass`, `Weather`), check responsive layouts, dark/light themes, lint check, zero compiler warnings. Clearly log what requires real physical device verification. | Pending |
| **Phase 9** | **Optimization, Security & Release Build** | R8 shrinking (`isMinifyEnabled = true`), lifecycle-gated sensor polling, HTTPS/backup security configs, build clean Debug APK (`app-debug.apk`) + minified Release AAB (`app-release.aab`). | Pending |
| **Phase 10** | **GitHub Repository & Play Store Release Prep** | Prepare `README.md`, `.gitignore`, `PLAY_STORE_RELEASE_GUIDE.md`, Play listing copy, Data Safety accuracy checklist, and asset specs. *(Never commit keystores or auto-publish.)* | Pending |

---

## Unknowns / Additional Info Needed Before Claiming Exact Visual Parity
Before starting visual polish in later phases, the following details from `com.appslab.materialyou.widgetspro` remain **unverified** because live Chrome inspection of Play Store screenshots and raw app screens was not available here:
1. Exact Play Store carousel screenshots showing exact card layouts and spacing of individual widgets inside the Explore & Categories tabs.
2. Complete itemized list of all "300–400+" widget permutations (and any mini-games beyond Tic-Tac-Toe).
3. Whether the reference provides per-widget font-family/padding/opacity sliders vs global/preset styling.
4. Which exact Android Bluetooth APIs or companion UI the reference uses for third-party earbuds battery readouts.
