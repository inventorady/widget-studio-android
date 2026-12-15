package com.m3widgetstudio.app.domain.model

import java.util.UUID

enum class FolderShapeStyle(val label: String) {
    CIRCLE("Circle"),
    ROUNDED_SQUARE("Rounded Square"),
    SQUARE("Square"),
    PILL("Pill"),
    DYNAMIC_ROUNDED("Dynamic Rounded Rectangle")
}

enum class FolderRotationStyle(val label: String) {
    FLIP_3D("3D Flip"),
    SPIN_ROTATE("360° Swirl"),
    TILT_PERSPECTIVE("3D Perspective Tilt"),
    EXPAND_CLEAN("Clean Morph")
}

enum class FolderLayoutStyle(val label: String) {
    GRID_2X2("2×2 Classic"),
    GRID_3X3("3×3 Compact"),
    HERO_BADGES("Hero + Strip"),
    ROW_CAPSULE("Horizontal Row")
}

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val isAvailable: Boolean = true
)

data class FolderConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Quick Folder",
    val packageNames: List<String> = emptyList(),
    val closedShape: FolderShapeStyle = FolderShapeStyle.ROUNDED_SQUARE,
    val openedShape: FolderShapeStyle = FolderShapeStyle.DYNAMIC_ROUNDED,
    val backgroundColorHex: String = "#252136",
    val textColorHex: String = "#F3EDFF",
    val accentColorHex: String = "#D0BCFF",
    val useMaterialYouDynamic: Boolean = true,
    val wallpaperPaletteId: String = "m3_lavender",
    val transparency: Float = 0.94f,
    val iconSizeDp: Int = 54,
    val iconSpacingDp: Int = 12,
    val folderPaddingDp: Int = 16,
    val cornerRadiusDp: Float = 28f,
    val animationStyle: FolderRotationStyle = FolderRotationStyle.FLIP_3D,
    val rotationIntensity: Float = 1.0f,
    val animationSpeed: Float = 1.0f,
    val showTitleClosed: Boolean = true,
    val showTitleOpened: Boolean = true,
    val layoutStyle: FolderLayoutStyle = FolderLayoutStyle.GRID_2X2,
    val columns: Int = 3,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun durationMillis(reducedMotion: Boolean = false): Int {
        if (reducedMotion) return 80
        val base = when (animationStyle) {
            FolderRotationStyle.EXPAND_CLEAN -> 240f
            FolderRotationStyle.FLIP_3D -> 380f
            FolderRotationStyle.SPIN_ROTATE -> 420f
            FolderRotationStyle.TILT_PERSPECTIVE -> 340f
        }
        return (base / animationSpeed.coerceIn(0.5f, 2.0f)).toInt().coerceIn(120, 900)
    }

    fun rotationTargetDegrees(): Float = when (animationStyle) {
        FolderRotationStyle.EXPAND_CLEAN -> 0f
        FolderRotationStyle.FLIP_3D -> 180f * rotationIntensity.coerceIn(0f, 1.5f)
        FolderRotationStyle.SPIN_ROTATE -> 360f * rotationIntensity.coerceIn(0f, 1.5f)
        FolderRotationStyle.TILT_PERSPECTIVE -> 28f * rotationIntensity.coerceIn(0f, 1.5f)
    }
}
