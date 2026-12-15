# FOLDER SYSTEM ARCHITECTURE â€” M3 Widget Studio (Phase 9A)

**Module:** Interactive Folder Widget Ecosystem (`M3FolderGlanceWidget`, `FolderOverlayActivity`, `FolderConfigureActivity`, `FolderStudioScreen`, `FolderRepository`, `InstalledAppsProvider`)

---

## 1. End-to-End Architecture

```
  [Home Screen Closed Folder Widget]  (M3FolderGlanceWidget + M3FolderWidgetReceiver)
         â”‚  (PendingIntent via actionStartActivity â€” isolated action/URI per appWidgetId)
         â”‚  âš ï¸ NEVER targets MainActivity
         â–¼
  [FolderOverlayActivity]  (taskAffinity="com.m3widgetstudio.folderoverlay", singleInstance,
         â”‚                  excludeFromRecents="true", noHistory="true",
         â”‚                  Theme.M3WidgetStudio.Overlay translucent window)
         â”œâ”€â”€ Reads FolderConfig for appWidgetId / folderId from Room (FolderRepository)
         â”œâ”€â”€ Reads intent.sourceBounds to expand/rotate from home-screen widget position
         â”œâ”€â”€ Opens app via PackageManager.getLaunchIntentForPackage() & finishes cleanly
         â”œâ”€â”€ Handles uninstalled apps safely with inline one-tap cleanup
         â””â”€â”€ Closes via reverse animation on outside tap or Android Back button
```

---

## 2. Core Components

1. **Domain Models ([`FolderModels.kt`](../app/src/main/java/com/m3widgetstudio/app/domain/model/FolderModels.kt)):**
   - `FolderConfig` holds `id`, `name`, ordered `packageNames`, `closedShape`, `openedShape`, color properties (`backgroundColorHex`, `textColorHex`, `accentColorHex`, `useMaterialYouDynamic`, `wallpaperPaletteId`, `transparency`), spacing (`iconSizeDp`, `iconSpacingDp`, `folderPaddingDp`, `cornerRadiusDp`), animation (`animationStyle`, `rotationIntensity`, `animationSpeed`), titles (`showTitleClosed`, `showTitleOpened`), and layout (`layoutStyle`, `columns`).
   - Enums: `FolderShapeStyle` (5), `FolderRotationStyle` (4), `FolderLayoutStyle` (4).

2. **Installed App Loader & Package Visibility ([`InstalledAppsProvider.kt`](../app/src/main/java/com/m3widgetstudio/app/data/system/InstalledAppsProvider.kt), [`AndroidManifest.xml`](../app/src/main/AndroidManifest.xml)):**
   - `<queries>` declares `ACTION_MAIN` + `CATEGORY_LAUNCHER`, exposing launchable apps on Android 11â€“15 cleanly without `QUERY_ALL_PACKAGES`.
   - `InstalledAppsProvider` caches decoded app bitmaps in an `LruCache<String, Bitmap>(64)`, detects uninstalled packages safely via `resolvePackageInfo`, and launches apps with `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_RESET_TASK_IF_NEEDED`.

3. **Room Schema v2 Persistence ([`M3Database.kt`](../app/src/main/java/com/m3widgetstudio/app/data/local/db/M3Database.kt), [`FolderRepository.kt`](../app/src/main/java/com/m3widgetstudio/app/data/repository/FolderRepository.kt)):**
   - Added `FolderEntity` (`app_folders` table) and `WidgetBindingEntity.folderId` via non-destructive `MIGRATION_1_2`.
   - Multi-instance isolation: Each `appWidgetId` binds to its assigned `folderId` + preserved `configSnapshotJson` fallback.

4. **Home-Screen Receiver, Picker & Overlay ([`M3FolderGlanceWidget.kt`](../app/src/main/java/com/m3widgetstudio/app/widget/M3FolderGlanceWidget.kt), [`FolderConfigureActivity.kt`](../app/src/main/java/com/m3widgetstudio/app/widget/FolderConfigureActivity.kt), [`FolderOverlayActivity.kt`](../app/src/main/java/com/m3widgetstudio/app/widget/FolderOverlayActivity.kt)):**
   - Registered `M3FolderWidgetReceiver` (`"M3 Studio â€¢ Interactive Folder"`) in `AndroidManifest.xml` with `widget_info_folder.xml` & `widget_folder_preview.xml`.
   - Direct pin supported from `FolderStudioScreen` via `WidgetUpdateCoordinator.requestPinFolder()` + `PinWidgetReceiver`.
