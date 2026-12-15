# Widget Studio

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="128" height="128" alt="Widget Studio Wolf Launcher Icon" />
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.12.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
  <img alt="Jetpack Glance" src="https://img.shields.io/badge/Jetpack%20Glance-1.1.1-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img alt="Android SDK" src="https://img.shields.io/badge/Android-SDK%2026%20--%2035-006D3B?style=for-the-badge&logo=android&logoColor=white" />
  <img alt="Unit Tests" src="https://img.shields.io/badge/Unit%20Tests-53%2F53%20Passing-2EA043?style=for-the-badge" />
  <img alt="License" src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" />
</p>

**Widget Studio** (`com.m3widgetstudio.app`) is a native Android home-screen widget customization platform built with **Kotlin**, **Jetpack Compose**, **Material 3** dynamic color, and **Jetpack Glance AppWidgets**. Every widget configuration is stored independently per launcher instance using **Room** (`v7`) and **Preferences DataStore** so customizations in the in-app studio reflect directly on pinned home-screen widgets.

---

## 1. Project Vision

Most widget packs force rigid colors, fixed layouts, or disconnected preview cards. Widget Studio pairs a no-code visual customization engine with real Android `GlanceAppWidget` receivers, live device sensors, opt-in system integrations, an interactive Search Bar Studio, and animated app-folder overlays—respecting Android platform rules, battery budgets, and user privacy.

---

## 2. Approved Launcher Identity

- **App Name:** `Widget Studio`
- **Launcher Icon:** Adaptive & legacy multi-density Wolf emblem (`mdpi` through `xxxhdpi` + `mipmap-anydpi-v26` adaptive foreground/background/monochrome XMLs) stored in [app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png](app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png).

---

## 3. Actual Implemented Features

- **43 Functional Widget Categories (`WidgetCategory`)** across time, weather, search, device/battery telemetry, productivity, media, compass, interactive mini-apps, and smart stacks.
- **Per-Instance Home-Screen Binding:** Multiple pinned widgets of the same category (e.g., two clocks or two search bars) store independent `WidgetBindingEntity` snapshots keyed by `appWidgetId`.
- **14 Design Styles (`WidgetDesignStyle`):** `Material You`, `Glassmorphism`, `Neumorphism`, `Minimal`, `Neon`, `Gradient`, `3D`, `Liquid`, `Retro`, `Cyberpunk`, `AMOLED`, `Luxury`, `Nature`, and `Holographic`.
- **14 Curated Preset Palettes + 11 Color Slots:** Multi-slot HEX/RGB editor (`ColorPickerModal`) for Background, Primary, Secondary, Accent, Text, Icon, Border, Glow, and 3-stop Gradients, plus persistent saved `CustomColorTheme` reuse and multi-widget batch theming.
- **17 Animation Effects (`M3AnimationEngine`):** Rotation, 3D/vertical flip, horizontal spin, circular progress, scale/bounce, breathe fade, slide, pulse glow, subtle float, liquid wave, shape morph, gradient shift, particle spark, parallax tilt, and animated number transitions—with speed, intensity, duration, delay, direction, trigger modes (`Automatic`, `On Tap`, `While Charging`), system `ANIMATOR_DURATION_SCALE` respect, and battery-friendly mode.
- **Dedicated Search Bar Studio & Overlay (`SearchWidgetStudioScreen`, `SearchOverlayActivity`):** **20** structurally distinct Google-inspired Search Bar presets, **10** Search color palettes, custom shape geometry, **6** search engines, Voice Search, Visual/Lens/QR/Maps/Translate/Images/YouTube shortcuts probed cleanly for device availability, and opt-in local recent search history.
- **Interactive App Folders (`FolderStudioScreen`, `M3FolderGlanceWidget`, `FolderOverlayActivity`):** Unlimited custom folders with app reordering, closed/opened shapes, and animated rotation/morphing folder overlay.
- **Safe Backup & Sharing (`M3BackupCodec`):** Versioned, length-bounded, hex/URI-sanitized JSON import & export for single widgets, saved themes, folders, and full settings.
- **Template Gallery & Troubleshooting Wizard:** Searchable/filterable collections (`TemplateGalleryScreen`) and a real-time permission & OEM battery optimization diagnostic screen (`TroubleshootingWizardScreen`).
- **Accessibility & Multi-Locale Readiness:** English default with Arabic RTL (`values-ar`), Spanish (`values-es`), and French (`values-fr`) string resources, text contrast warnings, and reduced-motion adherence.

---

## 4. Widget Collection (43 Categories)

| Group | Implemented Widget Categories |
| :--- | :--- |
| **Clocks & Time** | Digital Minimal, Digital Expressive, Digital Stacked, Analog Pixel, Analog Petal, Analog Dot Matrix, 3D Rotating Analog Clock, Flip Clock, World Clock, Date Pill |
| **Weather** | Compact Weather, 5-Day & Hourly Forecast Weather, Rotating Weather Dial *(live HTTPS via Open-Meteo)* |
| **Search** | Google-Inspired Search Bar *(with 20 dedicated layouts in Search Widget Studio)* |
| **Battery & Device** | Battery Ring, Battery Capsule, Rotating Battery Dial, Bluetooth Accessory Battery, RAM & Storage Telemetry, Network Dashboard, Screen Time (`UsageStatsManager`), Location Status |
| **Compass & Navigation** | Classic Compass, Minimal Compass, Digital Heading Compass |
| **Productivity & Calendar** | Calendar Agenda, Monthly Calendar, Interactive To-Do List, Habit & Quick Note, Water Intake Tracker, Focus Pomodoro Timer, Event Countdown |
| **Media, Shortcuts & Lifestyle** | Now Playing Media Controller, Quick Settings Toggles, Direct Contact Shortcut, Dynamic Photo Frame, App Shortcuts Deck, Daily Quotes & Facts, Custom Flip Text Note, Playable Tic-Tac-Toe |
| **Adaptive & Meta** | Adaptive Routine Widget, Smart Widget Stack |

---

## 5. Google Search Bar Studio (Phase 9E)

- **20 Distinct Designs:** Classic Google-Style, Material You, Premium Glass, Transparent, AMOLED Black, Neon Cyber, Gradient Search, 3D Floating Search, Minimal Pill, Rounded Rectangle, Squircle Search, Liquid Glass, Holographic Search, Futuristic AI, Luxury Gold, Retro Search, Colorful Spectrum, Compact Search, Large Search + Shortcuts Deck, and Animated Dynamic.
- **Shape & Chrome Controls:** Pill, Rounded Rectangle, Square Corners (`0 dp`), Squircle, Circular Compact, height (`44–130 dp`), width percentage, internal padding, icon position (`Start`, `End`, `Hidden`), badge/Mic/Lens toggles, placeholder alignment, border thickness, and elevation.
- **Real Search Execution:** Opening the widget launches `SearchOverlayActivity` styled from that widget's saved `SearchWidgetConfig`, supporting Google, Bing, DuckDuckGo, Brave Search, Yahoo, and Ecosia plus speech recognition and device-verified shortcuts via `SearchCapabilityHelper`.
- **Trademark & Privacy Compliance:** Uses original vector badges and explicitly does not claim official Google endorsement; local search history is disabled by default (`searchHistoryEnabled = false`) and clearable anytime.

---

## 6. Folder System

Standard Android home-screen `AppWidget` surfaces cannot run arbitrary continuous 3D container animations directly inside launcher frames. To deliver smooth opening animations reliably on Motorola and Pixel launchers without broken hacks:

- **`M3FolderGlanceWidget`** renders the configured closed folder preview (app icons + badge + custom shape/colors) on the launcher.
- Tapping a folder launches **`FolderOverlayActivity`**, a lightweight transparent single-instance overlay displaying the interactive 3D/circular/flip/zoom/glass opening transition and launching selected apps directly without opening the main studio dashboard.

---

## 7. Application Screenshots

> Hardware device capture is pending physical device connection (`adb devices -l` currently shows zero connected Android devices; Moto G45 5G captures have not yet been taken). See [screenshots/README.md](screenshots/README.md) for the exact manual capture checklist covering all required views.

---

## 8. Technology Stack

| Layer | Libraries & Tools |
| :--- | :--- |
| **Language** | Kotlin `2.0.21` |
| **UI Framework** | Jetpack Compose (`BOM 2024.12.01`), Material 3, Material Icons Extended, Navigation Compose `2.8.5` |
| **Home Widgets** | Jetpack Glance AppWidget `1.1.1` + Canvas-rendered adaptive `Bitmap` shapes/dials (`WidgetBitmapFactory`) |
| **Persistence** | Android Room `2.6.1` (`KSP 2.0.21-1.0.28`, schema `v7`), Jetpack DataStore Preferences `1.1.1` |
| **Concurrency & Background** | Kotlin Coroutines `1.9.0`, AndroidX WorkManager `2.10.0` |
| **Build System** | Gradle Kotlin DSL (`AGP 8.13.0`, Gradle `8.14.3`), R8 minify + resource shrinking enabled on release |

---

## 9. Architecture & Project Folder Structure

Widget Studio uses clean **MVVM + Repository + AppContainer (`Manual DI`)** architecture across **72** Kotlin source files:

```text
M3WidgetStudio/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/m3widgetstudio/app/
│       │   │   ├── M3WidgetStudioApp.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/
│       │   │   │   ├── M3AppContainer.kt
│       │   │   │   ├── backup/         # M3BackupCodec (sanitized JSON import/export)
│       │   │   │   ├── local/          # DataStore preferences & Room v7 database/DAOs
│       │   │   │   ├── repository/     # Widget, Folder, Template, ColorTheme, Productivity repos
│       │   │   │   └── system/         # Battery, Weather, Compass, Media, SearchCapabilityHelper
│       │   │   ├── domain/model/       # WidgetModels, Phase9DModels, SearchWidgetModels, Specs
│       │   │   ├── ui/
│       │   │   │   ├── M3StudioViewModel.kt
│       │   │   │   ├── components/     # M3WidgetPreviewCard, SearchBarRenderer, M3AnimationEngine
│       │   │   │   ├── navigation/     # M3NavGraph routes
│       │   │   │   ├── screens/        # Home, Gallery, Categories, Favorites, MyWidgets, Studio, SearchStudio, FolderStudio, Templates, Settings
│       │   │   │   └── theme/          # Material 3 Theme & resolveWidgetColors
│       │   │   ├── utils/              # Formatting & contrast helpers
│       │   │   └── widget/             # Glance widgets, 5 AppWidgetReceivers, WidgetActions, Worker
│       │   └── res/                    # Wolf adaptive icons, localized strings (en, ar, es, fr), XML providers
│       ├── test/                       # 15 JVM unit test suites (53 tests)
│       └── androidTest/                # Compose instrumentation launch & navigation tests
├── docs/                               # Architecture, catalog, and development status documentation
├── gradle/libs.versions.toml
├── screenshots/                        # Capture checklist & future real-device captures
├── CHANGELOG.md
├── CONTRIBUTING.md
└── build.gradle.kts
```

---

## 10. Requirements & Local APK Build Instructions

- **Minimum Android SDK:** `26` (Android 8.0 Oreo)
- **Target / Compile SDK:** `35` (Android 15)
- **JDK:** Java `17`
- **Target Real Device Profile:** Motorola Moto G45 5G

Open the project root in **Android Studio** or run Gradle from a terminal (point to your local Gradle `8.14.3` or Studio-configured wrapper):

```powershell
# Run JVM unit tests, Android Lint, and build Debug + AndroidTest APKs
gradle testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

Install the generated debug APK onto a connected phone via ADB:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 11. Permissions & Transparency

All permissions are feature-gated and optional for core clock/search/design usage:

- `INTERNET` / `ACCESS_NETWORK_STATE` — Open-Meteo HTTPS weather forecasts and web search browser/engine handoff.
- `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` — GPS-based weather and Location widget (only when enabled).
- `READ_CALENDAR` — Upcoming event display on Calendar Agenda/Month widgets.
- `READ_CONTACTS` — Direct Contact shortcut widget.
- `ACTIVITY_RECOGNITION` — Hardware step counter widget.
- `BLUETOOTH_CONNECT` / legacy `BLUETOOTH` (`maxSdkVersion 30`) — Connected audio accessory battery levels when exposed by Android OS/device.
- `PACKAGE_USAGE_STATS` — Optional Screen Time dashboard (`UsageStatsManager`).
- `RECEIVE_BOOT_COMPLETED` — Reschedules widget updates and restores persisted widget bindings after device reboot.

No analytics SDKs, ad networks, hardcoded API keys, or cloud tracking are present.

---

## 12. Known Limitations & Testing Status

### Verified Checks (Observed Locally)
- **JVM Unit Tests (`testDebugUnitTest`):** **53 / 53 passed** across **15** test suites (`0` failures, `0` errors, `0` skipped).
- **Android Lint (`lintDebug`):** **0 errors** (`79` warnings, `3` hints).
- **Debug APK (`assembleDebug`) & AndroidTest APK (`assembleDebugAndroidTest`):** Both built cleanly (`21,598,664` bytes and `962,566` bytes).

### Platform Limitations & Pending Hardware Verification
- **Physical Device Execution:** Live instrumentation (`androidTest`) and physical launcher verification on Motorola Moto G45 5G are **blocked until a physical device or emulator is attached** (`adb devices -l` empty).
- **Android Widget Platform Constraints:** Continuous 60 FPS animations inside launcher RemoteViews/Glance surfaces are intentionally restricted to battery-friendly periodic/interaction updates; full live animations run in Compose preview and interactive overlays (`FolderOverlayActivity`, `WidgetCardFlipActivity`).
- **System / Vendor Constraints:** Bluetooth earbud L/R battery reporting depends on peripheral HFP/GATT metadata support; system toggles open Android Settings/Panels directly rather than spoofing protected system permissions; frosted transparency varies by third-party launcher wallpaper APIs.

---

## 13. Future Roadmap

- Physical device UI, launcher grid resize, and reboot persistence validation on Motorola Moto G45 5G.
- Capture and embed live screenshots in `screenshots/`.
- Automated GitHub Actions CI workflow for PR unit tests and Lint checks.

---

## 14. Contributing, License & Credits

- See [CONTRIBUTING.md](CONTRIBUTING.md) for development setup and code quality guidelines.
- Licensed under the [MIT License](LICENSE).
- Developed & maintained by **[@inventorady](https://github.com/inventorady)**.
