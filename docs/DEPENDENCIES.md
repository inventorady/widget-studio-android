# DEPENDENCIES — M3 Widget Studio

All dependency versions are centrally managed via Gradle Version Catalog (`gradle/libs.versions.toml`) with zero duplicate declarations or unnecessary heavy third-party SDKs (no ad networks, analytics trackers, or external HTTP client bloat — weather networking uses standard `HttpsURLConnection`).

## 1. Build Toolchain & Plugins
| Component | Version / Artifact | Source |
| :--- | :--- | :--- |
| **Android Gradle Plugin (AGP)** | `8.13.0` (`com.android.application`) | `gradle/libs.versions.toml` |
| **Gradle Wrapper / Distribution** | `8.14.3` | `.gradle/wrapper/dists` |
| **Kotlin / Compose Compiler Plugin** | `2.0.21` (`org.jetbrains.kotlin.android`, `org.jetbrains.kotlin.plugin.compose`) | `gradle/libs.versions.toml` |
| **KSP** | `2.0.21-1.0.28` (`com.google.devtools.ksp`) | `gradle/libs.versions.toml` |
| **JVM Target** | Java `17` | `app/build.gradle.kts` |
| **SDK Range** | `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35` | `app/build.gradle.kts` |

---

## 2. Production Libraries (`implementation`)
| Library | Coordinate / Version | Purpose |
| :--- | :--- | :--- |
| **AndroidX Core KTX** | `androidx.core:core-ktx:1.15.0` | Kotlin extensions & backward-compatible system helpers |
| **Core Splashscreen** | `androidx.core:core-splashscreen:1.0.1` | Android 12+ & backward-compatible launch splash (`Theme.M3WidgetStudio.Splash`) |
| **Lifecycle Runtime & Compose** | `androidx.lifecycle:lifecycle-runtime-ktx:2.8.7`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose` | Lifecycle-aware telemetry gating (`ON_START`/`ON_STOP`) & `M3StudioViewModel` |
| **Activity Compose** | `androidx.activity:activity-compose:1.9.3` | Edge-to-edge `MainActivity` & `WidgetConfigureActivity` Compose hosts |
| **Jetpack Compose BOM** | `androidx.compose:compose-bom:2024.12.01` | Aligned `ui`, `ui-graphics`, `ui-tooling-preview` |
| **Material 3 & Icons Extended** | `androidx.compose.material3:material3`, `androidx.compose.material:material-icons-extended` | Material You dynamic color schemes, M3 controls & iconography |
| **Navigation Compose** | `androidx.navigation:navigation-compose:2.8.5` | Single-activity `NavHost` routing across 8 sections & sub-screens |
| **Jetpack Glance AppWidget** | `androidx.glance:glance-appwidget:1.1.1` | Native Android home-screen widgets & `RemoteViews` interop |
| **Preferences DataStore** | `androidx.datastore:datastore-preferences:1.1.1` | User settings, cached weather telemetry, Tic-Tac-Toe state & feedback history |
| **Room Database + KSP** | `androidx.room:room-runtime:2.6.1`, `room-ktx`, `ksp(room-compiler)` | Persistent `saved_widgets` presets/custom configs and per-instance `widget_bindings` |
| **WorkManager** | `androidx.work:work-runtime-ktx:2.10.0` | Battery-friendly periodic background widget & weather refresh |
| **Kotlinx Coroutines Android** | `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0` | Asynchronous `Flow` streams & off-main-thread IO |

---

## 3. Testing & Tooling Dependencies
| Library | Coordinate / Version | Scope & Purpose |
| :--- | :--- | :--- |
| **JUnit 4** | `junit:junit:4.13.2` | `testImplementation` for JVM domain, backup codec & utility unit tests |
| **org.json** | `org.json:json:20240303` | `testImplementation` providing Android-compatible `JSONObject`/`JSONArray` on JVM tests |
| **AndroidX Test Ext JUnit** | `androidx.test.ext:junit:1.2.1` | `androidTestImplementation` for AndroidJUnit4 runner |
| **Espresso Core** | `androidx.test.espresso:espresso-core:3.6.1` | `androidTestImplementation` baseline instrumented support |
| **Compose UI Test JUnit4 & Manifest** | `androidx.compose.ui:ui-test-junit4`, `debugImplementation(ui-test-manifest)` | Instrumented Compose UI & `MainActivityLaunchTest` smoke tests |
| **Compose UI Tooling** | `androidx.compose.ui:ui-tooling` | `debugImplementation` layout inspection support |
