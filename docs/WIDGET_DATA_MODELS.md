# Widget & Ecosystem Data Models

## Core Configuration (`WidgetConfig`)
Located in `domain/model/WidgetModels.kt`.
- Visual & Typography: `backgroundColorHex`, `textColorHex`, `accentColorHex`, `useMaterialYouDynamic`, `wallpaperPaletteId`, `themeOverride`, `fontFamily`, `fontSizeScale`, `fontWeight`, `shapeStyle`, `cornerRadiusDp`, `internalPaddingDp`, `opacity`, `useTonalGradient`.
- Phase 9C Styling Extensions:
  - `backgroundStyle: BackgroundStyle` (`SOLID`, `GRADIENT`, `TRANSPARENT`, `FROSTED_TONAL`)
  - `borderWidthDp: Float` (`0f..6f`)
  - `borderColorHex: String`
- Widget-Specific Bindings:
  - `activeTodoListId: String` (selects target list on `TODO_LIST` instances)
  - `weatherCity`, `weatherUseGps`, `weatherUseCelsius`
  - `adaptiveLowBatteryThreshold`, `adaptiveShowCalendarEvent`, `adaptiveShowWeatherAlert`, `stackCategoriesCsv`
  - `contactUri`, `contactName`, `contactPhone`, `photoUri`, `noteBody`

## Phase 9C Domain Models (`domain/model/Phase9CModels.kt`)
- `TemplateCategory` (`MINIMAL`, `AESTHETIC`, `PRODUCTIVITY`, `NEON`, `RETRO`, `MATERIAL_YOU`, `PROFESSIONAL`, `NATURE`)
- `CustomTemplateItem` (`id`, `name`, `description`, `category`, `baseConfig`, `isBuiltIn`, `isFavorite`)
- `TodoList` & `TodoTask`
- `WaterIntakeEntry` (`dateKey`, `consumedMl`, `goalMl`, `unit`, `updatedAt`)
- `CountdownItem` (`id`, `title`, `targetEpochMillis`, `accentHex`)
- `FocusSessionState` (`durationMinutes`, `breakMinutes`, `remainingSeconds`, `isRunning`, `isBreakMode`, `endEpochMillis`, `completedSessionsToday`, `focusMinutesToday`, `statsDateKey`) + `currentRemainingSeconds(nowEpochMillis)`
- `BluetoothDeviceBatteryInfo` & `BluetoothBatterySnapshot`
- `HourlyForecastItem` (`hourLabel`, `weatherCode`, `tempCelsius`)
