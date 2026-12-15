# WIDGET SETTINGS MAPPING — Per-Widget Customization Matrix

Implements Phase 3 Requirement 3: each widget category exposes **only its applicable customization controls** via `WidgetCategory.customizationSpec()` (`domain/model/WidgetCustomizationSpec.kt`), and every shown control updates `M3WidgetPreviewCard` immediately.

## 1. Per-Widget Applicability Matrix

| Widget Category | Supported Sizes | Shapes Allowed | Corner Radius | Typography (Font/Scale/Wt) | Layout Mode | Alignment | Icon Style | Date Fmt | 24h | Seconds | Widget Source Section |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `DIGITAL_MINIMAL` | `2×1, 4×1, 4×2` | Rounded, Squircle, Pill | Yes | Yes | Compact, Balanced, Expressive | Yes | No | Yes | Yes | Yes | None |
| `DIGITAL_EXPRESSIVE` | `4×2, 4×4` | Rounded, Squircle, Pill, Clover | Yes | Yes | Compact, Balanced, Split, Expressive | Yes | No | Yes | Yes | Yes | None |
| `DIGITAL_STACKED` | `2×2, 2×1` | Rounded, Circle, Squircle, Petal, Clover | Yes | Yes | No | Yes | No | No | Yes | No | None |
| `ANALOG_PIXEL` | `2×2, 4×4` | Rounded, Circle, Squircle, Petal, Clover | Yes (Rounded/Squircle) | No | No | No | No | No | No | Yes (Hand) | None |
| `ANALOG_PETAL` | `2×2, 4×4` | Rounded, Circle, Squircle, Petal, Clover | Yes (Rounded/Squircle) | No | No | No | No | No | No | Yes (Hand) | None |
| `ANALOG_DOT_MATRIX` | `2×2, 4×4` | Rounded, Circle, Squircle, Petal, Clover | Yes (Rounded/Squircle) | No | No | No | No | No | No | Yes (Hand) | None |
| `DATE_PILL` | `4×1, 4×2` | Rounded, Squircle, Pill | Yes | Yes | Compact, Balanced, Expressive | Yes | No | Yes | No | No | None |
| `CALENDAR_AGENDA` | `4×2, 4×4` | Rounded, Squircle | Yes | Yes | No | Yes | No | Yes | Yes | No | Calendar permission info |
| `CALENDAR_MONTH` | `4×4` | Rounded, Squircle | Yes | Yes | No | No | No | No | No | No | Calendar permission info |
| `WEATHER_COMPACT` | `2×2, 4×1, 4×2` | All 6 Shapes | Yes | Yes | Compact, Balanced, Expressive | Yes | Yes | No | No | No | City, GPS switch, °C switch, Sync |
| `WEATHER_FORECAST` | `4×2, 4×4` | Rounded, Squircle | Yes | Yes | Balanced, Expressive | Yes | Yes | No | No | No | City, GPS switch, °C switch, Sync |
| `BATTERY_RING` | `2×2, 4×4` | Rounded, Circle, Squircle, Petal, Clover | Yes | Yes | No | No | No | No | No | No | None |
| `BATTERY_PILL` | `4×1, 4×2` | Rounded, Squircle, Pill | Yes | Yes | No | Yes | Yes | No | No | No | None |
| `SYSTEM_STORAGE_RAM` | `4×1, 4×2` | Rounded, Squircle | Yes | Yes | Compact, Balanced | No | Yes | No | No | No | None |
| `SYSTEM_SCREEN_TIME` | `2×2, 4×2` | Rounded, Circle, Squircle, Petal, Clover | Yes | Yes | No | Yes | Yes | No | No | No | Usage Access guidance |
| `SEARCH_BAR` | `4×1, 4×2` | Rounded, Squircle, Pill | Yes | Yes | No | No | Yes | No | No | No | None |
| `MUSIC_PLAYER` | `4×2, 4×4` | Rounded, Squircle, Pill | Yes | Yes | Compact, Balanced, Expressive | No | Yes | No | No | No | Notification Listener info |
| `QUICK_SETTINGS` | `4×1, 4×2` | Rounded, Squircle, Pill | Yes | Yes | No | No | Yes | No | No | No | None |
| `CONTACT_SHORTCUT` | `2×2, 4×1` | All 6 Shapes | Yes | Yes | No | No | Yes | No | No | No | Android `PickContact` button |
| `PHOTO_FRAME` | `2×2, 4×2, 4×4` | All 6 Shapes | Yes (Rounded/Squircle) | No | No | No | No | No | No | No | Device Photo Picker (`OpenDocument`) |
| `PEDOMETER` | `2×2, 4×2` | Rounded, Circle, Squircle, Petal, Clover | Yes | Yes | No | Yes | Yes | No | No | No | Activity Recognition / sensor info |
| `COMPASS` | `2×2, 4×2` | Rounded, Circle, Squircle, Petal, Clover | Yes | Yes | Compact, Balanced | No | No | No | No | No | Live magnetometer azimuth status |
| `LOCATION_STATUS` | `2×2, 4×1, 4×2` | All 6 Shapes | Yes | Yes | No | Yes | Yes | No | No | No | Location permission guidance |
| `QUOTES_FACTS` | `4×2, 4×4` | Rounded, Squircle | Yes | Yes | No | Yes | Yes | No | No | No | None |
| `MINI_GAME_TTT` | `4×4, 2×2` | Rounded, Squircle | Yes | Yes | No | No | No | No | No | No | None |

## 2. Global App Settings Comparison (`USER_INPUTS_AND_SETTINGS.md`)
| Setting / Control | Verified Source (`SettingsScreen.kt` / `PrivacyPolicyScreen.kt` / `FeedbackScreen.kt`) | Real Persistence / Action |
| :--- | :--- | :--- |
| Theme Mode (`System`, `Light`, `Dark`) | `FilterChip` row -> `setThemeMode()` | `StudioPreferences.setThemeMode()` + live Compose recomposition |
| Material You Dynamic Colors | `SwitchRow` -> `setDynamicColorEnabled()` | `StudioPreferences.setDynamicColorEnabled()` + Android 12+ `dynamicColorScheme` |
| Reduced Motion | `SwitchRow` -> `setReducedMotion()` | `StudioPreferences.setReducedMotion()` + `M3NavGraph` transition duration |
| App Language (`System`, `en`, `es`, `fr`, `ar` RTL) | `FilterChip` row -> `setLanguageOption()` | `LocaleManager` (API 33+) / `Locale.setDefault` + DataStore + Glance update |
| Default 24-Hour Clock & Celsius (°C) | Two `SwitchRow` toggles | Persisted in DataStore + triggers `WidgetUpdateCoordinator.updateAll()` |
| Manual City + GPS Weather + Sync All | `OutlinedTextField`, `SwitchRow`, `Button`s | Open-Meteo HTTPS fetch + DataStore weather cache + Home widget update |
| Optional Permissions (Location, Calendar, Steps, Media, Usage) | Runtime permission launchers & Settings redirects | Real Android permission dialogs & System Settings screens |
| JSON Backup Export / Import / Paste | SAF `CreateDocument`, `OpenDocument`, `AlertDialog` | Validated `M3BackupCodec` (<= 1 MB, `#RRGGBB` & numeric bounds sanitization) |
| Privacy Policy & Clear Local Data | `PrivacyPolicyScreen` with confirmation `AlertDialog` | Clears Room tables + DataStore + resets live UI state |
| Feedback & Bug Report | `FeedbackScreen` with validation + Email / Share / File / Clipboard | Honest local logging + native share/file intents |
