# WIDGET UI MAPPING — Reference Catalog vs. M3 Widget Studio

Every implemented widget in `M3WidgetPreviewCard.kt` is mapped below against `WIDGET_CATALOG.md`.

| Category Group | Widget Enum (`WidgetCategory`) | Compose Preview Renderer | Verification Status | Supported Sizes | Reference Parity Notes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Clocks** | `DIGITAL_MINIMAL` | `DigitalClockPreview(..., split=false)` | **Verified** | `2×1`, `4×1`, `4×2` | Matches minimalist M3 digital time + date across Compact/Balanced/Expressive layouts |
| **Clocks** | `DIGITAL_EXPRESSIVE` | `DigitalClockPreview(..., split=true)` | **Verified** | `4×2`, `4×4` | Two-tone hour/minute typography with dynamic font scale, weight, and seconds |
| **Clocks** | `DIGITAL_STACKED` | `StackedClockPreview` | **Verified** | `2×2`, `2×1` | Vertical stacked HH over mm for compact cells |
| **Clocks** | `ANALOG_PIXEL` | `AnalogClockPreview(isPetal=false, isDotMatrix=false)` | **Verified** | `2×2`, `4×4` | 12-tick circular dial with live hour, minute & optional second hand |
| **Clocks** | `ANALOG_PETAL` | `AnalogClockPreview(isPetal=true)` | **Verified** | `2×2`, `4×4` | 10-lobe scalloped Petal dial named in reference description |
| **Clocks** | `ANALOG_DOT_MATRIX` | `AnalogClockPreview(isDotMatrix=true)` | **Verified** | `2×2`, `4×4` | 24-dot perimeter ring highlighting cardinal hours |
| **Weather & Date** | `DATE_PILL` | `DatePillPreview` | **Verified** | `4×1`, `4×2` | Weekday header, formatted date, optional circular day-number badge |
| **Weather & Date** | `WEATHER_COMPACT` | `WeatherPreview(..., wide=false)` | **Verified** | `2×2`, `4×1`, `4×2` | Live Open-Meteo icon (`StyledBadgeIcon`), temp (°C/°F), city, condition, tap refresh |
| **Weather & Date** | `WEATHER_FORECAST` | `WeatherPreview(..., wide=true)` | **Verified** | `4×2`, `4×4` | Current weather + 4-day high strip when layout mode is Balanced/Expressive |
| **Weather & Date** | `LOCATION_STATUS` | `LocationPreview` | **Verified** | `2×2`, `4×1`, `4×2` | Reverse-geocoded locality + coordinates when location permission is granted |
| **Battery & System** | `BATTERY_RING` | `BatteryPreview(..., pill=false)` | **Verified** | `2×2`, `4×4` | Circular battery arc + % + charging/health status |
| **Battery & System** | `BATTERY_PILL` | `BatteryPreview(..., pill=true)` | **Partially Verified** *(phone battery confirmed; Bluetooth earbuds telemetry device-dependent)* | `4×1`, `4×2` | Linear charge gauge, AC/USB/Wireless source & °C battery temperature |
| **Battery & System** | `SYSTEM_STORAGE_RAM` | `SystemTelemetryPreview` | **Partially Verified** *(companion RAM/storage stats added per catalog)* | `4×1`, `4×2` | Live RAM used/total MB and internal free GB |
| **Battery & System** | `SYSTEM_SCREEN_TIME` | `ScreenTimePreview` | **Verified** | `2×2`, `4×2` | Daily screen time total & top app via Usage Access (honest settings prompt when disabled) |
| **Calendar & Notes** | `CALENDAR_AGENDA` | `CalendarAgendaPreview` | **Verified** | `4×2`, `4×4` | Custom formatted date header + next upcoming local calendar events (`READ_CALENDAR`) |
| **Calendar & Notes** | `CALENDAR_MONTH` | `CalendarMonthPreview` | **Verified** | `4×4` | Full month calendar grid with today highlight & next-event caption |
| **Media & Search** | `SEARCH_BAR` | `SearchBarPreview` | **Verified** | `4×1`, `4×2` | Expressive M3 pill with `StyledBadgeIcon` search icon & voice mic indicator |
| **Media & Search** | `MUSIC_PLAYER` | `MusicPlayerPreview` | **Verified** | `4×2`, `4×4` | Now Playing track/artist + interactive Prev, Play/Pause & Next controls |
| **Tools & Expressive** | `QUICK_SETTINGS` | `QuickTogglesPreview` | **Verified** | `4×1`, `4×2` | Expressive Wi-Fi, Bluetooth & Display shortcut tiles (`StyledBadgeIcon`) |
| **Tools & Expressive** | `CONTACT_SHORTCUT` | `ContactShortcutPreview` | **Verified** | `2×2`, `4×1` | Monogram avatar circle, contact name & phone/quick-dial subtitle |
| **Tools & Expressive** | `PHOTO_FRAME` | `PhotoFramePreview` | **Verified** | `2×2`, `4×2`, `4×4` | Content URI photo decoded safely with dynamic M3 shape clipping |
| **Tools & Expressive** | `PEDOMETER` | `PedometerPreview` | **Verified** | `2×2`, `4×2` | Live hardware step counter vs `8,000` daily step goal |
| **Tools & Expressive** | `COMPASS` | `CompassPreview` | **Verified** | `2×2`, `4×2` | Live rotating azimuth needle, degree readout & cardinal heading |
| **Tools & Expressive** | `QUOTES_FACTS` | `QuotesPreview` | **Verified** | `4×2`, `4×4` | Tap-to-cycle quote/fact badge, quote body & author attribution |
| **Tools & Expressive** | `MINI_GAME_TTT` | `TicTacToePreview` | **Verified** | `4×4`, `2×2` | Interactive 3×3 M3 grid with live X/O turn status, win/draw banner & reset |

### Missing / Unverified Items From Reference App
- **Visual Comparison Gap:** Raw screenshots of the 300–400+ preset variations marketed in `com.appslab.materialyou.widgetspro` were not inspectable due to unavailable Chrome DevTools during Phase 1; thus our 25 functional templates cover every **verified category and named design** without fabricating unverified layouts.
- **Bluetooth Earbuds Battery:** Not implemented as a separate widget in Phase 3 because cross-OEM BLE/A2DP headset battery API telemetry varies significantly by Android hardware and OS version.
- **500+ Wallpaper Bundle:** Companion downloadable wallpaper packs are represented via 5 curated M3 wallpaper tonal palettes + real Android 12+ `OS Wallpaper` (`system_dynamic`) color extraction rather than bundling heavy copyrighted wallpaper binaries.
