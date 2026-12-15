# Contributing to Widget Studio

Thank you for checking out **Widget Studio**! Contributions, bug reports, and ideas that respect real Android functionality and battery efficiency are welcome.

## Development Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/inventorady/widget-studio-android.git
   ```
2. Open the project in **Android Studio** (JDK 17, Android SDK 35).
3. Build and run all checks locally before submitting changes:
   ```powershell
   gradle testDebugUnitTest lintDebug assembleDebug
   ```

## Engineering Guidelines

- **Real Functionality Only:** Never introduce fake telemetry, simulated sensor readings, or placeholder buttons. Probe hardware/app availability (via `PackageManager`, `SensorManager`, or permission APIs) and handle unavailability gracefully.
- **Keep Multi-Instance Support Intact:** Changes to `WidgetConfig`, `SearchWidgetConfig`, or `FolderConfig` must update Room migrations cleanly, preserve `M3BackupCodec` round-trips, and render accurately in both Jetpack Compose previews and `M3GlanceWidget`.
- **Localization Hygiene:** Keep `values/strings.xml`, `values-ar/strings.xml`, `values-es/strings.xml`, and `values-fr/strings.xml` synchronized to keep Android Lint at `0` errors.
- **Security & Privacy:** Never commit `local.properties`, keystores, tokens, or hardcoded API keys. Do not add analytics trackers or force unnecessary permissions.

## Pull Request Process

1. Fork the repository and create a feature branch from `main`.
2. Add or update JVM unit tests (`app/src/test/`) for domain logic, codecs, and repositories.
3. Verify `testDebugUnitTest` and `lintDebug` report zero failures/errors.
4. Submit a clear pull request describing the motivation, tested scenarios, and any Android API/device limitations.
