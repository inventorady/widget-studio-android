# Phase 10 — GitHub Repository & Google Play Store Release Guide

## 1. Release Configuration Verified
- **Application ID:** `com.m3widgetstudio.app`
- **Version:** `versionCode = 1`, `versionName = "1.0.0"`
- **SDK Support:** `minSdk = 26` (Android 8.0) to `compileSdk = 35` / `targetSdk = 35` (Android 15)
- **Release Optimization:** `isMinifyEnabled = true` and `isShrinkResources = true` enabled with ProGuard rules in [app/proguard-rules.pro](../app/proguard-rules.pro).
- **Security Hardening:** Cleartext HTTP blocked (`network_security_config.xml`), sensitive Room/DataStore excluded from unencrypted cloud backups (`backup_rules.xml`, `data_extraction_rules.xml`), zero hardcoded keys/secrets.

## 2. Signing Setup (Do Not Commit Keystores)
1. Generate or point to an upload keystore outside the repo and store credentials in an untracked `keystore.properties` file or CI environment variables.
2. Add a `signingConfigs.release` block in `app/build.gradle.kts` reading `keystore.properties` (ignored via `.gitignore`).
3. Upload the signed `app-release.aab` via Google Play Console with **Play App Signing** enabled.

## 3. Store Listing Assets & Disclosures
- **Store Title:** M3 Widget Studio: Material You
- **Short Description (<=80 chars):** Design Material You clocks, weather, battery, photo & tool widgets cleanly.
- **Screenshot Plan (`1080×1920`+):**
  1. Home Dashboard + Featured Dynamic Canvas + Wallpaper Palette switcher.
  2. Real Android Home Screen showing Compact (`2×2`), Wide (`4×2`), Petal Dial, Search, and Battery widgets.
  3. Customization Studio with Shape/Petal selector, Color Picker, and live preview.
  4. Widget Gallery & Categories (`25` templates across `6` collections).
  5. Favorites, My Widgets & Settings (Light/Dark + Dynamic Color + Arabic RTL).
- **Feature Graphic:** `1024×500` PNG derived from original vectors in `res/drawable/ic_launcher_background.xml` & `ic_launcher_foreground.xml`.
- **Data Safety Disclosure:** Local Room/DataStore persistence; optional HTTPS weather requests to Open-Meteo (`api.open-meteo.com`, `geocoding-api.open-meteo.com`) only when configured; zero third-party ad or analytics SDKs.
