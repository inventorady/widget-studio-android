# UI DESIGN SYSTEM — M3 Widget Studio

## 1. Visual Foundations & Reference Alignment
- **Reference Source:** `com.appslab.materialyou.widgetspro` (*Material You Widgets* / *M3 Expressive Widgets*, AppsLab Co.) documented in Phase 1 (`COMPLETE_FEATURE_INVENTORY.md`, `SCREEN_BREAKDOWN.md`).
- **Original Assets Policy:** All icons, shapes, launcher emblems (`M3BrandEmblem`, `ic_launcher_foreground.xml`), dials (`ic_m3_analog_dial.xml`, `ic_m3_petal_dial.xml`), and tonal palettes are original implementations; zero proprietary artwork or APK assets were copied.
- **Unverified Visual Details:** Exact spacing/pixel ratios from inside the reference app's live screenshots were unavailable (`DevToolsActivePort` not active during Phase 1 inspection) and are explicitly noted in `SCREEN_IMPLEMENTATION_STATUS.md`.

---

## 2. Color System (`ui/theme/Color.kt` & `Theme.kt`)
- **Android 12+ (`API 31+`) Dynamic Color:** `M3WidgetStudioTheme` uses `dynamicDarkColorScheme(context)` / `dynamicLightColorScheme(context)` when `dynamicColorEnabled == true`.
- **Android 8–11 (`API 26–30`) & Fallback Schemes:**
  - `FallbackLightScheme`: Primary `#6750A4`, Secondary `#0B57D0`, Background `#FBF8FF`, Surface `#F5F0FB`, Surface Variant `#E9E2F3`, OnBackground `#1C1B1F`.
  - `FallbackDarkScheme`: Primary `#D0BCFF`, Secondary `#7DD3FC`, Background `#121318`, Surface `#1D1B22`, Surface Variant `#282631`, OnBackground `#E6E1E5`.
- **Widget Color Resolution (`resolveWidgetColors`):**
  1. Manual override (`useMaterialYouDynamic == false`): uses custom HEX `backgroundColorHex`, `textColorHex`, `accentColorHex` via `ColorPickerModal`.
  2. OS Wallpaper extraction (`API 31+` and `wallpaperPaletteId == "system_dynamic"`): binds widget card colors directly to `secondaryContainer`, `onSecondaryContainer`, and `primary`.
  3. Curated Material 3 Tonal Palettes (`CuratedWallpaperPalettes`): `m3_lavender` (*Pixel Lavender*), `m3_sage` (*Eucalyptus Botanical*), `m3_ocean` (*Cobalt Sky*), `m3_terracotta` (*Expressive Terracotta*), `m3_amoled` (*Monochrome Ink*).

---

## 3. Typography (`ui/theme/Type.kt` & Preview Typography)
- **App Chrome Typography (`StudioTypography`):**
  - `headlineLarge`: 28sp Bold / 34sp line height
  - `titleLarge`: 20sp SemiBold / 26sp line height
  - `titleMedium`: 16sp SemiBold / 22sp line height
  - `bodyLarge`: 15sp Normal / 21sp line height
  - `bodyMedium`: 13.5sp Normal / 19sp line height
  - `labelLarge`: 13sp SemiBold / 18sp line height
- **Widget Preview Fonts (`WidgetFontFamilyOption` & `WidgetFontWeightOption`):**
  - Families: `SANS` (`Roboto Sans`), `SERIF` (`Editorial Serif`), `MONO` (`Tech Mono`), `ROUNDED_DISPLAY` (`Expressive Display`)
  - Weights: `LIGHT`, `REGULAR`, `MEDIUM`, `BOLD`
  - Scale range: `0.75x` – `1.45x`

---

## 4. Dynamic Shapes & Surfaces (`ui/components/M3ShapesAndBrand.kt`)
- **Widget Container Shapes (`WidgetShapeStyle`):**
  - `ROUNDED`: `RoundedCornerShape(cornerRadiusDp.coerceIn(0f, 36f).dp)`
  - `SQUIRCLE`: `RoundedCornerShape((cornerRadiusDp * 1.35f).coerceIn(18f, 44f).dp)`
  - `PILL`: `RoundedCornerShape(percent = 50)`
  - `CIRCLE`: `CircleShape` (automatically paired with `Modifier.aspectRatio(1f)`)
  - `PETAL`: 10-lobe scalloped radial `GenericShape` (`depth = 0.09f`, `aspectRatio(1f)`)
  - `CLOVER`: 4-lobe scalloped radial `GenericShape` (`depth = 0.14f`, `aspectRatio(1f)`)
- **Card Corner Language:** Top-level hero cards `28.dp`, widget gallery/library cards `24.dp`, studio/settings cards `22.dp`, wallpaper inset backdrops `18.dp`–`26.dp`, nested chips/surfaces `12.dp`–`16.dp`.

---

## 5. Responsive Layout & Motion
- **Responsive Breakpoints (`utils/ResponsiveLayoutUtils.kt`):** `COMPACT (<600dp)` 1 column / `600dp` max width, `MEDIUM (600–839dp)` 2 columns / `720dp` max width, `EXPANDED (>=840dp)` 3 columns / `960dp` max width.
- **Reduced Motion:** `M3NavGraph` reads both user setting `reducedMotion` and Android `Settings.Global.ANIMATOR_DURATION_SCALE`, switching transitions to quick `80ms` fades when reduced motion is enabled.
- **RTL & Accessibility:** `android:supportsRtl="true"`, `semantics(mergeDescendants = true)` headers, `contentDescription` on previews and icon actions.
