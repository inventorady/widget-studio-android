# ANDROID COMPATIBILITY REPORT — M3 Widget Studio (Phase 7)

**Target Device Focus:** Motorola Moto G45 5G (Android 14 / Android 15 launcher & dynamic color compatibility)  
**Verified SDK Range:** `minSdk = 26` (Android 8.0), `compileSdk = 35`, `targetSdk = 35` (Android 15)

---

## 1. `AndroidManifest.xml` & Package Visibility Audit
- **`<queries>` Hygiene:** Explicitly declares only `WEB_SEARCH`, `RECOGNIZE_SPEECH`, `SENDTO` (`mailto`), `VIEW` (`https`), `DIAL` (`tel`), and `MAIN`/`CATEGORY_APP_CALENDAR` — compliant with Android 11–15 package visibility restrictions without broad `QUERY_ALL_PACKAGES`.
- **Component Exposure:**
  - `MainActivity` (`exported=true`, `singleTask` launcher + `WidgetConfigureActivity` (`exported=true`, `APPWIDGET_CONFIGURE`)).
  - `SearchOverlayActivity` (`exported=false`), `NetworkSecurityConfig` (`cleartextTrafficPermitted=false` manifest setting `usesCleartextTraffic="false"`).
  - 4 Glance receivers (`M3CompactWidgetReceiver`, `M3WideWidgetReceiver`, `M3LargeWidgetReceiver`, `M3UniversalWidgetReceiver`) properly exported for system launcher `APPWIDGET_UPDATE`.
  - `M3SystemEventReceiver` handles `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_CHANGED`, `TIMEZONE_CHANGED`, and `DATE_CHANGED` using `goAsync()`.

---

## 2. Permissions Review (Minimal Principle)
- `INTERNET` / `ACCESS_NETWORK_STATE`: Open-Meteo HTTPS weather queries & geocoding.
- `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION`: Optional GPS weather & Location widget (never silently required; manual city search works without permission).
- `READ_CALENDAR`: Calendar Agenda & Monthly Calendar widgets (graceful fallback UI when denied).
- `READ_CONTACTS`: Contact Shortcut picker (`CommonDataKinds.Phone` + Contact URI).
- `ACTIVITY_RECOGNITION` (API 29+ runtime): Hardware `TYPE_STEP_COUNTER` Pedometer widget.
- `PACKAGE_USAGE_STATS` (`protected`, optional Settings toggle): Daily Screen Time readout with direct `OpenUsageAccessAction` prompt on the widget.
- `RECEIVE_BOOT_COMPLETED`: Restores periodic `WorkManager` refresh (`30 min`) and re-renders active widgets after reboot.

---

## 3. Resource & SDK Findings
- **`mipmap-anydpi-v26` Retained Intentionally:** Attempting to strip `-v26` caused `processDebugResources` (`AAPT2`) to reject adaptive-icon resolution; keeping `mipmap-anydpi-v26` guarantees clean APK linking on Android 8.0–15 (`1` benign Lint `ObsoleteSdkInt` informational note remains).
- **`widget_initial_loading.xml` Root Background Retained Intentionally:** Launchers render placeholder XML outside the app window theme, so keeping explicit `#1D1B20` surface color prevents transparent/unreadable initial frames even though static Lint flags `Overdraw` (`1` warning).
- **Physical Device Verification Status:** `adb devices -l` reported `0` attached devices; live launcher resize, Moto G45 5G display density, and Android 14/15 adaptive-icon rendering require physical device confirmation.
