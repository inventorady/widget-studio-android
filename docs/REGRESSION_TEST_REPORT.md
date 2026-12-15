# REGRESSION TEST REPORT — M3 Widget Studio (Phase 7)

## 1. Execution & Build Summary
Final Phase 7 Gradle verification command executed after all optimizations:
`cmd /c "C:\Users\Admin\.gradle\wrapper\dists\gradle-8.14.3-all\10utluxaxniiv4wxiphsi49nj\gradle.bat -p C:\Users\Admin\.gemini\antigravity\scratch\M3WidgetStudio testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest --offline"`

- **Result:** **BUILD SUCCESSFUL** in `2m 37s` (`87 actionable tasks: 27 executed, 60 up-to-date`)
- **Debug APK:** `C:\Users\Admin\.gemini\antigravity\scratch\M3WidgetStudio\app\build\outputs\apk\debug\app-debug.apk` (`20,598,818` bytes)
- **AndroidTest APK:** `C:\Users\Admin\.gemini\antigravity\scratch\M3WidgetStudio\app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk` (`962,051` bytes)

---

## 2. JVM Unit Test Results (`testDebugUnitTest` — 21 / 21 Passed, 0 Failed, 0 Skipped)

| Test Suite | Tests | Result | Time | Scope Covered |
| :--- | :---: | :--- | :---: | :--- |
| `M3Phase7OptimizationRegressionTest` *(New)* | 3 / 3 | **Passed** | `0.085s` | `M3WidgetRepository.ensureSeeded()` in-memory fast-path (`count()` invoked only once across 5 calls), `9` time-dependent vs `16` static/event `WidgetCategory` timer gating parity, and all `4` Glance receivers + `25` `WidgetConfig` defaults intact |
| `M3Phase6AdvancedFeaturesTest` | 4 / 4 | **Passed** | `0.048s` | `CalendarEventSummary.isAllDay`, all 11 Glance `ActionCallback` no-arg constructors, `WeatherSnapshot.Ready` + `QuotesAndGameEngine` Tic-Tac-Toe, `25` categories & `5` palettes |
| `M3Phase5IntegrationTest` | 3 / 3 | **Passed** | `0.299s` | Multi-instance preset branching (`saveForInstance`), deletion snapshot survival, orphan binding cleanup, WCAG contrast, `11` `GlanceBadgeIcon` styles |
| `M3WidgetModelsAndBackupTest` | 4 / 4 | **Passed** | `0.046s` | Domain enums, Room entity round-trip, JSON codec sanitization, Compass & Weather codes |
| `M3WidgetCustomizationAndUiTest` | 3 / 3 | **Passed** | `0.127s` | Per-widget `customizationSpec()` applicability differentiation & URL route encoding |
| `M3WidgetEngineAndPersistenceTest` | 2 / 2 | **Passed** | `0.003s` | 4 Glance widgets and keyed multi-instance snapshots |
| `M3UtilsAndArchitectureTest` | 2 / 2 | **Passed** | `0.020s` | Responsive grid columns, HEX normalization, °C/°F formatting, opacity bounds |

---

## 3. Android Lint Status (`lintDebug`)
- **Result:** **0 errors**, **63 warnings** (`app/build/reports/lint-results-debug.html`, down from `67` warnings in Phase 6).
- Remaining warnings: `UseKtx` (18), `UnusedAttribute` (17), `GradleDependency` (17), `NewerVersionAvailable` (4), `UnusedResources` (2 — `app_tagline`, `nav_studio` kept in localized `strings.xml` files), `OldTargetApi` (1), `AndroidGradlePluginVersion` (1), `ObsoleteSdkInt` (1 — `mipmap-anydpi-v26`), `Overdraw` (1 — `widget_initial_loading.xml` dark surface), `UseTomlInstead` (1).

---

## 4. Runtime / Device Coverage Boundaries
- **Physical Device / Emulator Status:** `0` connected devices or emulators during Phase 7 validation.
- All JVM business logic, repository isolation, category specs, action callback contracts, and compilation/resource packaging were verified directly; interactive UI scrolling, cold-start frame timings, and Moto Launcher widget interactions await physical Moto G45 5G testing.
