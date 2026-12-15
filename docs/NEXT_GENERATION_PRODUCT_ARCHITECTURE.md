# Next-Generation Product Architecture — Phase 9C

## Vision & Preservation Principle
Phase 9C expands **M3 Widget Studio** (`com.m3widgetstudio.app`) from its 29-category Material You + Interactive Folder platform into an All-in-One Custom Widget Ecosystem spanning **34 widget categories**, without removing or breaking Phases 1–9B functionality.

## Core Modules Integrated
1. **Interactive Widget Ecosystem (`TODO_LIST`, `WATER_TRACKER`, `HABIT_NOTE`, `FOCUS_TIMER`, `COUNTDOWN`)**
   - Direct home-screen task completion, multi-list cycling, hydration quick-add (`+250ml`, `+500ml`, reset), Focus Pomodoro Start/Pause/Break/Reset controls, and event countdown cycling via `ActionCallback` handlers in `WidgetActions.kt`.
2. **Smart Device & Peripheral Hub (`BLUETOOTH_BATTERY`, `BATTERY_RING`, `BATTERY_PILL`, `SYSTEM_STORAGE_RAM`)**
   - `BluetoothBatteryProvider` inspects connected audio/watch devices only when `BLUETOOTH_CONNECT` (API 31+) or `BLUETOOTH` (API <= 30) is granted and Bluetooth is enabled. Unsupported/hidden battery levels return `null` (`"Battery unavailable"`) — never fabricated.
3. **Live Daily Dashboard (`WEATHER_FORECAST`, `WEATHER_COMPACT`, `CALENDAR_*`, `FOCUS_TIMER`, `COUNTDOWN`)**
   - Open-Meteo HTTPS forecast expanded to fetch up to 8 hours of hourly forecasts (`hourly=temperature_2m,weather_code`) alongside 4-day daily forecasts and best-effort US Air Quality Index (`air-quality-api.open-meteo.com/v1/air-quality`).
4. **Lock Screen & AOD Evaluation**
   - Standard Android `AppWidgetProviderInfo` home-screen configurations (`widgetCategory="home_screen"`) are preserved. Monochrome AMOLED high-contrast presets (`m3_amoled` + `TEMPLATE_GALERY` Minimal/Retro monochrome cards) target always-visible clarity without making unverified AOD/lock-screen claims across third-party OEMs.
5. **Deep Customization Engine & Template Gallery**
   - Unified `BackgroundStyle` (`SOLID`, `GRADIENT`, `TRANSPARENT`, `FROSTED_TONAL`), custom `borderWidthDp`, and `borderColorHex` shared between `M3WidgetPreviewCard.kt` and `WidgetBitmapFactory.kt`.
   - `TemplateGalleryScreen.kt` + `TemplateGalleryRepository` seed 16 presets across all 8 styles (`Minimal`, `Aesthetic`, `Productivity`, `Neon`, `Retro`, `Material You`, `Professional`, `Nature`) and persist user-saved custom templates.
6. **Permission & OEM Troubleshooting Wizard**
   - `TroubleshootingWizardScreen.kt` checks live battery optimization exemption (`PowerManager.isIgnoringBatteryOptimizations`), runtime permissions, special access settings, and documents verified Moto / Samsung / Xiaomi / OnePlus steps.

## Architecture Flow
```
Compose UI (Home / Gallery / TemplateGallery / Studio / FolderStudio / Settings / Troubleshooting)
      │
      ▼
M3StudioViewModel ──► Repositories (M3Widget, Folder, HabitNote, Todo, Water, Countdown, TemplateGallery)
      │                        │
      │                        ▼
      │               Room DB v4 (m3_widget_studio.db) + StudioPreferences (DataStore)
      ▼
WidgetUpdateCoordinator ──► BaseM3GlanceWidget (4 receivers + FolderWidget) + WidgetActions
```
