# FOLDER ANIMATION REPORT — M3 Widget Studio (Phase 9A)

Details the actual Compose animation pipeline implemented inside [`FolderOverlayActivity.kt`](file:///C:/Users/Admin/.gemini/antigravity/scratch/M3WidgetStudio/app/src/main/java/com/m3widgetstudio/app/widget/FolderOverlayActivity.kt) when tapping a home-screen Folder widget.

---

## 1. Animation Pipeline (`Animatable` Progress `0f <-> 1f`)
1. **Zero System Activity Transition Interference:** `FolderOverlayActivity` disables Android's default slide/fade (`overrideActivityTransition` / `overridePendingTransition(0, 0)`) and launches with `FLAG_ACTIVITY_NO_ANIMATION` so the transparent backdrop scrim fade and 3D folder expansion render smoothly over the wallpaper.
2. **Widget Origin Anchor (`intent.sourceBounds`):**
   - Reads the home-screen widget center (`originCenterXPx`, `originCenterYPx`) from `intent.sourceBounds`.
   - Applies continuous translation `((originCenterX - screenCenterX) * (1f - t), (originCenterY - screenCenterY) * (1f - t))` and scale `0.36f + 0.64f * t` so the folder opens visually connected to the widget position on screen and returns cleanly when closed.
3. **3D Rotation & Perspective (`graphicsLayer`):**
   - Sets `cameraDistance = 14f * density.density` for realistic 3D depth without clipping.
   - `FLIP_3D`: `rotationY = (1f - t) * (180f * intensity)`
   - `SPIN_ROTATE`: `rotationZ = (1f - t) * -(360f * intensity)`
   - `TILT_PERSPECTIVE`: combined `rotationX` + `rotationY` tilt easing into flat view
   - `EXPAND_CLEAN`: pure geometric & scale expansion
4. **Live Shape Morph (`interpolatedFolderShape`):**
   - Interpolates continuously between `folder.closedShape` (`Circle`, `Rounded Square`, `Square`, `Pill`, `Dynamic Rounded Rectangle`) at `t = 0f` and `folder.openedShape` at `t = 1f` using a custom `GenericShape` corner radius morph.
5. **Staggered Icon Reveal & Reversible Closing:**
   - Grid app icons scale from `0.72f -> 1.0f` and fade in sequentially (`(t * 1.4f - idx * 0.04f)`).
   - Tapping outside scrim, tapping the close icon, or pressing Android's system **Back** (`BackHandler`) animates `progress.animateTo(0f)` over `72%` of the open duration before calling `finishNoAnim()`.
   - Automatically honors user's Reduced Motion accessibility setting and Android `ANIMATOR_DURATION_SCALE == 0f` (`80ms` minimal motion).
