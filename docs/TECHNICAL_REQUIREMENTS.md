# TECHNICAL REQUIREMENTS — M3 Widget Studio

## 1. Core Technology Stack
- **Language:** Kotlin `2.0.21` (JVM 17 target)
- **Build System:** Gradle Kotlin DSL (`AGP 8.13.0`, Version Catalog `gradle/libs.versions.toml`, KSP `2.0.21-1.0.28`)
- **UI Framework:** Jetpack Compose (BOM `2024.12.01`) + Material 3 (`material3`, `material-icons-extended`) + Navigation Compose (`2.8.5`) + Core Splashscreen (`1.0.1`)
- **Home Screen Widgets:** Jetpack Glance (`androidx.glance:glance-appwidget:1.1.1`) paired with native Android `RemoteViews` (`TextClock`, Android 12+ `<AnalogClock>`) for zero-battery live clock ticking
- **Local Persistence:** Room (`2.6.1`) for structured widget configs and `appWidgetId` bindings/snapshots + Preferences DataStore (`1.1.1`) for global preferences, cached weather, and game/quote state
- **Background Sync:** WorkManager (`2.10.0`) periodic 30-minute refresh + Manifest broadcast receiver (`M3SystemEventReceiver`) for time/timezone/date changes

---

## 2. SDK Compatibility & Device Support
- **Target Range:** `minSdk = 26` (Android 8.0 Oreo) through `compileSdk = 35` / `targetSdk = 35` (Android 15)
- **ABIs:** Universal APK (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) compatible with physical phones (e.g., Motorola Moto G45 5G, Pixel, Samsung One UI, Xiaomi/OEM Android)
- **Dynamic Color Fallback Strategy:**
  - Android 12+ (`API 31+`): Native `dynamicDarkColorScheme(context)` / `dynamicLightColorScheme(context)`
  - Android 8–11 (`API 26–30`): Curated Material 3 tonal dark/light schemes + custom wallpaper tonal palettes

---

## 3. Architecture & Data Reliability Rules
- **Pattern:** Clean MVVM with single `M3AppContainer` dependency holder (`M3WidgetStudioApp`) + `M3StudioViewModel` consuming reactive Room/DataStore Kotlin `Flow`s via `WhileSubscribed(5000)`.
- **Battery Optimization:**
  - Lifecycle-gated telemetry refresh (`ON_START`/`ON_STOP`) pauses in-app sensor loops immediately when backgrounded.
  - Step Counter (`PedometerSystemProvider`) preserves last valid reading on stationary sensor timeout instead of overwriting with `0`.
  - No `USE_EXACT_ALARM` or persistent foreground services — clocks tick natively in launcher `RemoteViews`, and periodic weather updates rely safely on `WorkManager`.
- **Responsive Widget Sizing:**
  - `SizeMode.Responsive` buckets (`110×110`, `180×110`, `250×110`, `250×180`, `250×250 dp`) adapt Calendar (switching monthly grid to compact agenda below `175dp` height), Weather forecast rows, and Battery styles cleanly.
- **Security & Privacy Controls:**
  - Explicit HTTPS-only networking (`network_security_config.xml`, `usesCleartextTraffic="false"`).
  - Unencrypted cloud backup & device-transfer exclusions for database & DataStore (`backup_rules.xml`, `data_extraction_rules.xml`).
  - URI scheme restriction (`content://`, `android.resource://`) on photo decoding; 1 MB size cap & control-character sanitization in `M3BackupCodec`.
  - Non-exported internal overlays (`SearchOverlayActivity`, `PinWidgetReceiver`).
- **Release Optimization:** R8 shrinking (`isMinifyEnabled = true`) & `isShrinkResources = true` configured via `app/proguard-rules.pro`.
