# FOLDER CUSTOMIZATION REPORT — M3 Widget Studio (Phase 9A)

Audits every required folder customization option implemented in [`FolderConfig`](file:///C:/Users/Admin/.gemini/antigravity/scratch/M3WidgetStudio/app/src/main/java/com/m3widgetstudio/app/domain/model/FolderModels.kt), [`FolderStudioScreen.kt`](file:///C:/Users/Admin/.gemini/antigravity/scratch/M3WidgetStudio/app/src/main/java/com/m3widgetstudio/app/ui/screens/folders/FolderStudioScreen.kt), [`M3FolderGlanceWidget.kt`](file:///C:/Users/Admin/.gemini/antigravity/scratch/M3WidgetStudio/app/src/main/java/com/m3widgetstudio/app/widget/M3FolderGlanceWidget.kt), and [`FolderOverlayActivity.kt`](file:///C:/Users/Admin/.gemini/antigravity/scratch/M3WidgetStudio/app/src/main/java/com/m3widgetstudio/app/widget/FolderOverlayActivity.kt).

---

## 1. End-to-End Folder Settings Matrix (All 13 Controls Active)

| # | Setting | Range / Options | Closed Home-Screen Effect | Opened Overlay Effect |
| :---: | :--- | :--- | :--- | :--- |
| 1 | **Folder Closed & Opened Shape** | `Circle`, `Rounded Square`, `Square`, `Pill`, `Dynamic Rounded Rectangle` (independent pickers) | Shapes background Canvas path (`createFolderBackground`) | Interpolated start shape (`interpolatedFolderShape`) -> end shape |
| 2 | **Folder Background Color (+ Text/Accent)** | Material You Dynamic (`wallpaperPaletteId`) + `ColorPickerModal` HEX/RGB | Renders exact resolved fill, border accent & title color | Renders exact overlay card surface, border & text contrast |
| 3 | **Background Transparency** | `15%` – `100%` | Canvas fill alpha on widget bitmap | Compose overlay card alpha |
| 4 | **App Icon Size** | `38dp` – `72dp` | Scales closed grid icons proportionally (`iconSizeDp * factor`) | Sets app tile icon `Modifier.size(iconSizeDp.dp)` |
| 5 | **App Icon Spacing** | `6dp` – `24dp` | Adjusts gap between mini icons in closed preview | `Arrangement.spacedBy(iconSpacingDp.dp)` in grid |
| 6 | **Folder Padding** | `8dp` – `28dp` | Outer Glance box padding | Overlay card content padding |
| 7 | **Corner Radius** | `0dp` – `40dp` | Canvas `addRoundRect` corner radius | Interpolated `CornerRadius` in `interpolatedFolderShape` |
| 8 | **Opening Animation Style** | `3D Flip`, `360° Swirl`, `3D Perspective Tilt`, `Clean Morph` | Tested live on tap / via **"Test Open"** | Drives `graphicsLayer` `rotationY` / `rotationZ` / `rotationX` |
| 9 | **Rotation Animation Intensity** | `0.00x` – `1.50x` | Stored & backed up per folder | Multiplies rotation degree target (`180°` flip / `360°` swirl / `28°` tilt) |
| 10 | **Animation Speed** | `0.50x` – `2.00x` | Stored & backed up per folder | Computes `durationMillis()` cleanly (`120ms–900ms`, or `80ms` when reduced motion is enabled) |
| 11 | **Title Visibility** | `showTitleClosed` & `showTitleOpened` toggles | Hides/shows folder name below closed preview icons | Hides/shows header title inside opened folder |
| 12 | **Closed Preview Layout** | `2×2 Classic`, `3×3 Compact`, `Hero + Strip`, `Horizontal Row` | Renders matching icon arrangement directly in `GlanceClosedFolderBody` | Mirrors closed folder card in Folder Studio preview |
| 13 | **Opened Columns** | `2`, `3`, `4`, `5` columns | Stored per folder | `LazyVerticalGrid(columns = GridCells.Fixed(columns))` |

- **Folder CRUD & App Ordering:** Users can create unlimited folders, rename, duplicate, delete, pick installed apps via searchable modal sheet, reorder (`⬆` / `⬇`), and remove apps without ever accidentally launching an app during editing.
