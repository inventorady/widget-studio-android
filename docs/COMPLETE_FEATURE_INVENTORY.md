# COMPLETE FEATURE INVENTORY — M3 Widget Studio

**Reference Application:** Material You Widgets / M3 Expressive Widgets (`com.appslab.materialyou.widgetspro`)  
**Google Play URL:** `https://play.google.com/store/apps/details?id=com.appslab.materialyou.widgetspro`  
**Developer:** AppsLab Co.  
**Reference Pricing Model:** Paid upfront app (**$1.99 USD** on Google Play; no in-app purchase lock inside Pro SKU verified in public catalog listings).

> **Verification Methodology & Constraints:**  
> All findings were collected from indexed public Google Play and Android catalog metadata via web search (`search_web`). Live Chrome browser inspection of raw Play Store screenshots and APK binary introspection were **not** available (`DevToolsActivePort` missing). Accordingly, every feature below is explicitly labeled as **Verified**, **Partially Verified (Summary-Level)**, or **Unknown / Project-Extended**.

---

## 1. Summary of Verified Reference Capabilities
1. **Standalone Home Screen Widgets:** Works directly via Android's native AppWidget picker without KWGT or custom launchers (**Verified**).
2. **Material You / Material 3 Expressive Theming:** Extracts wallpaper accent colors automatically and adapts to system Light and Dark themes (**Verified**).
3. **Large Widget Library:** Public listings market 300–400+ designs across Clocks (digital, analog, Petal, Dot-Matrix), Weather & Forecast, Calendar & Agenda, Battery & Peripheral/Earbuds info, Quick Settings toggles, Music controls, Search bars, Photos, Contacts, Compass, Pedometer, Screen Time, Location, Quotes & Facts, and Mini-Games such as Tic-Tac-Toe (**Verified at category level; exact count of 400+ sub-variants not individually enumerated publicly**).
4. **Dynamic Shapes:** Supports morphing shapes (pills, squircles, rounded rectangles, scalloped/petal styles) for photos, shortcuts, and control panels (**Verified**).
5. **Companion Wallpaper Library:** Includes 500+ theme-matching wallpapers marketed alongside the widgets (**Verified at description level; individual wallpaper assets not accessible/copied**).
6. **Scheduled Widget Updates:** Uses exact alarms (`USE_EXACT_ALARM`) alongside standard widget updates for time-sensitive refreshes (**Verified via Play permission metadata**).

---

## 2. Feature Comparison Table (Reference vs. Target M3 Widget Studio Implementation)

| Feature | Reference App Behavior | Required Implementation (M3 Widget Studio) | Technical Approach | Verification Status |
| :--- | :--- | :--- | :--- | :--- |
| **Standalone AppWidget Execution (No KWGT)** | Installs natively from Android system widget picker | 4 responsive Glance widget receivers (`2×2`, `4×2`, `4×4`, Universal) | `GlanceAppWidget` + `GlanceAppWidgetReceiver` + XML `appwidget-provider` | **Verified** |
| **Android Minimum / Target Compatibility** | `minSdk 31` (Android 12+) reported | Support Android 8.0–15 (`minSdk = 26`, `targetSdk = 35`) | Jetpack Compose + Android 12+ `dynamicColorScheme` + fallback tonal palettes | **Verified (Ref minSdk 31; Extended to 26)** |
| **Pricing & Premium Tier** | Paid app (`$1.99 USD` Pro SKU, no IAP paywalls reported) | Free/Open access with zero ads/paywalls; architecture modular for future options | Clean repository/model flags without monetization walls | **Verified (Ref Paid $1.99)** |
| **Material You Dynamic Colors** | Auto-matches active wallpaper colors & system Light/Dark | Live `dynamicDarkColorScheme`/`dynamicLightColorScheme` + 5 curated wallpaper tonal palettes | `resolveWidgetColors()` in Compose UI & Glance bitmaps | **Verified** |
| **Manual Accent / Color Overrides** | Allows tweaking accent colors beyond wallpaper tones | Full Background, Text, Accent HEX + RGB pickers + M3 dynamic toggle | `ColorPickerModal` + persisted HEX fields in Room (`SavedWidgetEntity`) | **Partially Verified** *(manual accent noted; granular Text/Bg sliders are target spec)* |
| **Dynamic Shapes & Geometry** | Morphs container shapes (pill, squircle, rounded, petal) on photos/toggles/clocks | 6 shapes (`Rounded`, `Circle`, `Pill`, `Squircle`, `Petal`, `Clover`) + `0–36dp` corner radius | Compose `GenericShape`/`CircleShape` + Android Canvas `Path` masking for Glance | **Verified** |
| **Digital Clocks** | Minimalist digital & M3 expressive clock designs | Minimal, Expressive Split two-tone, Stacked Hour/Minute clocks | Compose text preview + `RemoteViews` `TextClock` inside Glance | **Verified** |
| **Analog Clocks (Pixel / Petal / Dot-Matrix)** | Pixel analog, scalloped Petal clock, Dot-Matrix clock | Pixel Analog (`<AnalogClock>` API 31+ fallback Canvas), Petal Dial, Dot-Matrix Dial | Native tinted `<AnalogClock>` + custom vector/Canvas bitmap dials | **Verified** |
| **Weather & Forecast** | Current conditions + hourly/daily forecasts, GPS & exact alarm refresh | Real Open-Meteo HTTPS API (current conditions, temp, humidity, wind, multi-day forecast) | `WeatherApiService` (`HttpsURLConnection`) + Room/DataStore cache + `WorkManager` | **Verified (behavior; API provider chosen cleanly)** |
| **Battery & Earbuds Status** | Phone battery & connected Bluetooth earbuds battery level | Real `ACTION_BATTERY_CHANGED` ring/pill widgets (temp, health, charging source) | `BatteryManager` sticky broadcast + Canvas ring/bar (`Bluetooth` A2DP profile battery requires `BLUETOOTH_CONNECT` & OEM headset telemetry) | **Partially Verified** *(phone battery confirmed; Bluetooth peripheral telemetry flagged as device-dependent)* |
| **Calendar & Agenda** | Upcoming events & agenda schedule | Upcoming calendar events + interactive Monthly Calendar grid | `CalendarContract.Instances` with runtime `READ_CALENDAR` permission check | **Verified** |
| **Quick Settings Toggles** | One-tap controls for Wi-Fi, Bluetooth, DND, Sound | Quick toggle pills opening system Internet Panel, Bluetooth, Volume Panel, Display | `Settings.Panel` (Android 10+) & Settings intents (Android 8–9) | **Verified** |
| **Music / Media Controls** | Play, pause, next/previous media controls | Real Now Playing metadata + Play/Pause/Prev/Next | `MediaSessionManager` + `NotificationListenerService` + key event fallback | **Verified** |
| **Search Bar Widget** | Material You styled search widget | Expressive Search bar + translucent Search Overlay + Voice search intent | `SearchOverlayActivity` + `ACTION_WEB_SEARCH` / `RecognizerIntent` | **Verified** |
| **Photo Frame Widget** | Custom user photos clipped to dynamic shapes | Device photo picker with persistable `content://` URI + 6 M3 shape masks | `ActivityResultContracts.OpenDocument` + `PorterDuff.Mode.SRC_IN` bitmap mask | **Verified** |
| **Pedometer Widget** | Step-counter fitness tracker | Real hardware step counter readout with permission/sensor checks | `Sensor.TYPE_STEP_COUNTER` + `ACTIVITY_RECOGNITION` (API 29+) | **Verified** |
| **Compass & Location Widgets** | Compass orientation tool & Location display | Real magnetometer/rotation vector Compass + reverse-geocoded Location card | `SensorManager` (`TYPE_ROTATION_VECTOR` / Accel+Mag) + `LocationManager` + `Geocoder` | **Verified** |
| **Screen Time & Device System Stats** | Screen Time usage & device stats | Real `UsageStatsManager` daily Screen Time + `ActivityManager`/`StatFs` RAM & Storage | `AppOpsManager` Usage Access + `StatFs`/`ActivityManager` | **Partially Verified** *(Screen Time mentioned; exact RAM/Storage layout inferred)* |
| **Quotes & Facts / Contacts / Tic-Tac-Toe** | Quotes & Facts, Contact shortcuts, Tic-Tac-Toe mini-game | Interactive tap-to-cycle Quotes/Facts, Android `PickContact` shortcut, playable Home-Screen Tic-Tac-Toe | DataStore state + Glance `ActionCallback` interactive grid/moves | **Verified** |
| **8 App Sections (Home, Gallery, Categories, Favorites, My Widgets, Studio, Settings, About)** | Companion app has Explore/Home, Categories, Wallpapers tabs | Implement all 8 full sections cleanly per M3 Widget Studio spec | Compose `NavHost` + `NavigationBar` + dedicated Settings/Privacy/Feedback/About screens | **Unknown / Extended** *(Ref confirms Explore, Categories, Wallpapers; Favorites/My Widgets/Studio/About screens extended by project spec)* |
| **Typography, Padding & Opacity Sliders** | Bold Material 3 typography & adaptive sizing verified | Explicit Font Family, Scale, Weight, Internal Padding, Opacity, Alignment, Icon Style sliders | Full `CustomizationStudioScreen` controls bound to `WidgetConfig` | **Unknown in exact slider granularity / Extended per Spec** |
| **Import/Export JSON & Multi-Instance Persistence** | Internal configuration flow details unverified | Per-`appWidgetId` Room bindings, deletion snapshot fallback, validated 1 MB JSON backup codec | Room `WidgetBindingEntity` + `M3BackupCodec` | **Unknown in Ref / Required by Project Spec** |
