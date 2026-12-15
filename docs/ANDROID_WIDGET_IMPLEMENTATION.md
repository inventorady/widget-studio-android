# ANDROID WIDGET IMPLEMENTATION — Per-Widget Home Screen Breakdown

All **25 functional widget categories** from `WIDGET_CATALOG.md` are implemented inside `widget/M3GlanceWidget.kt`, `widget/WidgetBitmapFactory.kt`, and `widget/WidgetActions.kt`.

## 1. Implemented Android Home-Screen Widgets (`25 / 25`)

| Category | Widget Key | Home-Screen Rendering Engine | Connected Phase 3 Settings | Real Android Interactions & Data |
| :--- | :--- | :--- | :--- | :--- |
| **Clocks** | `DIGITAL_MINIMAL` | `AndroidRemoteViews` (`TextClock`) + Glance `Text` | Bg/Text/Accent, Dynamic Color, Font Family/Scale/Weight, Shape/Radius/Padding/Opacity, `COMPACT`/`BALANCED`/`EXPRESSIVE` layout, Alignment, `DateFormat`, `24h`, Seconds | OS live ticking (`TextClock`) + Tap opens Studio instance |
| **Clocks** | `DIGITAL_EXPRESSIVE` | Dual synchronized `TextClock` (`HH` & `mm`) | All Clock controls + `SPLIT` two-tone styling + `fontSizeScale` | OS live ticking + Tap opens Studio instance |
| **Clocks** | `DIGITAL_STACKED` | Stacked vertical `TextClock` | Colors, Dynamic Color, Font Family/Scale, Shape/Spacing, Alignment, `24h` | OS live ticking + Tap opens Studio instance |
| **Clocks** | `ANALOG_PIXEL` | Native `<AnalogClock>` (API 31+) with transparent/tinted second hand, Canvas dial fallback (API 26–30) | Colors, Dynamic Color, Shape/Radius/Padding/Opacity, `showSeconds` hand toggle | Native launcher second/minute/hour ticking (API 31+) |
| **Clocks** | `ANALOG_PETAL` | `WidgetBitmapFactory.createAnalogDial(..., isPetal=true)` 10-lobe Canvas bitmap | Colors, Dynamic Color, Shape/Padding/Opacity, `showSeconds` hand toggle | Refreshes on system ticks, events & WorkManager |
| **Clocks** | `ANALOG_DOT_MATRIX` | `WidgetBitmapFactory.createAnalogDial(..., isDotMatrix=true)` 24-dot bitmap | Colors, Dynamic Color, Shape/Padding/Opacity, `showSeconds` hand toggle | Refreshes on system ticks, events & WorkManager |
| **Weather & Date** | `DATE_PILL` | Glance Row/Column + day badge | Colors, Shape, Typography, Alignment, `DateFormat`, `COMPACT` layout omits day badge | Auto-updates on `DATE_CHANGED` / `TIME_SET` / `TIMEZONE_CHANGED` |
| **Weather & Date** | `WEATHER_COMPACT` | Glance Weather + Open-Meteo cache | Colors, Shape, Typography, Alignment, City/GPS, `°C`/`°F` | `↻` tap triggers `WeatherRefreshAction` (instance-aware); root opens Studio |
| **Weather & Date** | `WEATHER_FORECAST` | Glance Weather + 4-day daily high strip | Same as Compact + `COMPACT` hides forecast row, `BALANCED`/`EXPRESSIVE` shows 4-day strip | `↻` tap syncs instance city/GPS via HTTPS Open-Meteo |
| **Weather & Date** | `LOCATION_STATUS` | Glance Location readout | Colors, Shape, Typography, Alignment, Padding/Opacity | Reverse-geocoded city/coords via `LocationSystemProvider` |
| **Battery & System** | `BATTERY_RING` | `WidgetBitmapFactory.createBatteryRing` + Glance text overlay | Colors, Shape, Typography Scale/Weight/Font, Padding/Opacity | Sticky `ACTION_BATTERY_CHANGED` %, charging state & °C |
| **Battery & System** | `BATTERY_PILL` | Glance wide battery bar/details | Colors, Shape, Typography, Alignment | Real `BatteryManager` source (`AC/USB/Wireless/Discharging`), °C, health |
| **Battery & System** | `SYSTEM_STORAGE_RAM` | Glance System Telemetry | Colors, Shape, Typography | Real `ActivityManager` RAM MB & `StatFs` storage GB |
| **Battery & System** | `SYSTEM_SCREEN_TIME` | Glance Usage summary | Colors, Shape, Typography, Alignment | Real `UsageStatsManager` daily total + prompt when Usage Access unset |
| **Calendar** | `CALENDAR_AGENDA` | Glance upcoming events list | Colors, Shape, Typography, Alignment, `DateFormat`, `24h` event time formatting | Real `CalendarContract.Instances` query (next 7 days when permitted) |
| **Calendar** | `CALENDAR_MONTH` | Responsive 7-col month calendar grid | Colors, Shape, Typography | Auto-collapses to `GlanceCalendarAgenda` when resized `< 175dp` height |
| **Media & Search** | `SEARCH_BAR` | Glance Expressive search bar | Colors, Shape, Typography | Main bar opens `SearchOverlayActivity`; `🎙` icon starts voice recognition |
| **Media & Search** | `MUSIC_PLAYER` | Glance track info & 3 transport controls | Colors, Shape, Typography | Real `MediaControlAction` (`prev`, `toggle`, `next`) via `MediaSessionManager` / key events |
| **Tools & Extras** | `QUICK_SETTINGS` | Glance 4 pill toggle tiles | Colors, Shape, Typography | Interactive `QuickToggleAction` (`Settings.Panel` Wi-Fi/Vol, BT, Display) |
| **Tools & Extras** | `CONTACT_SHORTCUT` | Glance monogram avatar & contact card | Colors, Shape, Typography, Picked contact URI/name | Calls/opens contact when configured; opens Studio contact picker when empty |
| **Tools & Extras** | `PHOTO_FRAME` | `WidgetBitmapFactory.loadShapedPhoto` (`inSampleSize` + `SRC_IN` shape mask) | All 6 shapes, Corner Radius, Opacity, persisted `content://` URI | Tapping opens Studio / photo selector |
| **Tools & Extras** | `PEDOMETER` | Glance hardware step counter | Colors, Shape, Typography, Alignment | Hardware `TYPE_STEP_COUNTER` (handles permission/missing sensor cleanly) |
| **Tools & Extras** | `COMPASS` | `WidgetBitmapFactory.createCompassBitmap` rotating needle | Colors, Shape, Typography, `COMPACT` layout hides cardinal subtitle | Tapping triggers `RefreshCompassWidgetAction` sensor sample |
| **Tools & Extras** | `QUOTES_FACTS` | Glance curated quote/fact card | Colors, Shape, Typography, Alignment | Tapping triggers `NextQuoteAction` cycling quote index persistently |
| **Tools & Extras** | `MINI_GAME_TTT` | Interactive 3×3 Glance Tic-Tac-Toe grid | Colors (X accent vs O text), Shape, Corners | Every cell triggers `TicTacToeMoveAction`; `↺` triggers `TicTacToeResetAction` |

## 2. Explicit Scope Notes
- **Bluetooth Earbuds / Peripheral Battery:** Listed in Phase 1 reference metadata but intentionally **not** implemented as a standalone home-screen widget because OEM BLE/headset battery APIs are restricted/inconsistent across Android devices.
- **Unverified Proprietary Presets (300–400+ variations / 500+ wallpapers):** Not guessed or fabricated; users can create unlimited customized designs and presets from all 25 functional widgets.
