# ADVANCED CUSTOMIZATION REPORT — M3 Widget Studio (Phase 9B)

## 1. Extended Studio Controls (`CustomizationStudioScreen.kt` + `WidgetModels.kt`)
All Phase 1–9A customization controls remain active, plus new Phase 9B controls synced between **Compose Preview**, **Room (`MIGRATION_2_3`)**, **JSON Backup (`M3BackupCodec`)**, and **Home-Screen Glance Widgets**:

1. **Material You Tonal Gradient Switch (`useTonalGradient`):**
   - Renders `LinearGradient(bgHex -> surfaceVariantHex)` in `WidgetBitmapFactory.createBackground` on the Android home screen and `Brush.linearGradient` inside `M3WidgetPreviewCard`.
2. **Smart Stack Card Selector (`stackCategoriesCsv`):**
   - Multi-select `FilterChip` picker allowing users to choose which widget types participate inside their `SMART_STACK` (minimum 1 active card enforced cleanly).
3. **Adaptive Smart Routine Rules (`adaptiveLowBatteryThreshold`, `adaptiveShowCalendarEvent`, `adaptiveShowWeatherAlert`):**
   - Threshold slider (`5%–40%`), calendar event alert switch, and precipitation alert switch directly persisted per widget instance.
4. **Habits & Pinned Note Manager (`noteBody` + `HabitNoteRepository`):**
   - Inline habit task creator (`title <= 60 chars`), daily streak display, interactive check-in toggle inside live preview (`onToggleHabit`), and remove button.
5. **Interactive Folder Studio (`13` Full Settings):**
   - Independent closed/opened shapes (5), background/text/accent HEX & Dynamic palette, transparency, icon size/spacing/padding, corner radius, 4 rotation animation styles, intensity, speed, closed/opened title visibility, 4 layouts, and 2–5 columns.
