# Changelog

All notable changes and development milestones for **Widget Studio** (`com.m3widgetstudio.app`).

## [1.0.0] - 2026-12-15 (Initial GitHub Release)

### Added
- **Core Material You Widget Platform (Phases 1–9):**
  - Jetpack Compose + Material 3 navigation architecture (`Home`, `Gallery`, `Categories`, `Favorites`, `My Widgets`, `Customization Studio`, `Settings`, `About`, `Privacy Policy`, `Feedback`).
  - Independent multi-instance Home Screen rendering via Jetpack Glance (`M3CompactWidget`, `M3WideWidget`, `M3DashboardWidget`, `M3UniversalWidget`, `M3FolderGlanceWidget`) backed by Room database persistence and `WorkManager` refresh scheduling.
  - Sanitized JSON import/export (`M3BackupCodec`) with schema checks, bounds validation, and hex/URI sanitization.
  - Live Open-Meteo HTTPS weather provider with city geocoding, optional GPS support, Celsius/Fahrenheit conversion, and honest error/offline handling.
- **Interactive Rotating App Folders (Phase 9A):**
  - Unlimited user-created folders (`FolderStudioScreen`) with app sorting, closed/opened geometry (`Circle`, `Rounded Square`, `Square`, `Pill`, `Squircle`), and animated `FolderOverlayActivity` (3D Rotate, Circular Open, Flip, Zoom, Smooth Expand, Glass).
- **Smart & Ecosystem Productivity Widgets (Phases 9B–9C):**
  - Expanded to **43 widget categories** including `Smart Stack`, `Adaptive Routine`, `Network Dashboard`, `Interactive To-Do List`, `Habit & Quick Note`, `Water Intake Tracker`, `Focus Pomodoro Timer`, `Event Countdown`, and `Bluetooth Accessory Battery`.
  - Added searchable `TemplateGalleryScreen` and live `TroubleshootingWizardScreen`.
- **Official Brand Identity & 3D / Rotation Expansion (Phase 9D):**
  - Installed approved multi-density adaptive Wolf launcher icon (`Widget Studio`).
  - Added `3D Analog Clock`, `Flip Clock`, `World Clock`, `Rotating Weather Dial`, `Minimal & Digital Compasses`, `Rotating Battery Dial`, `Flip Text Card`, and `App Shortcuts Deck` plus `WidgetCardFlipActivity`.
- **Universal Design, Color & Animation Expansion:**
  - **14** distinct `WidgetDesignStyle` treatments, **14** curated palettes, **11** customizable color slots, saved `CustomColorTheme` multi-widget application, and **17** battery-aware animations in `M3AnimationEngine`.
- **Ultimate Search Bar Studio (Phase 9E):**
  - **20** structurally distinct Google-inspired Search Bar presets (`SearchDesignPreset`), custom shapes/radii/borders/shadows, **10** Search color palettes, **13** motion effects, **6** search engines, device-capability shortcut probing (`SearchCapabilityHelper`), opt-in clearable local search history, and upgraded `SearchOverlayActivity`.
- **Verification & Quality:**
  - `53 / 53` JVM unit tests passing across `15` suites; `0` Android Lint errors; clean Debug and AndroidTest APK builds.
