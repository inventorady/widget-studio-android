package com.m3widgetstudio.app.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.m3widgetstudio.app.domain.model.CuratedWallpaperPalettes
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDesignStyle
import com.m3widgetstudio.app.domain.model.WidgetThemeOverride

val M3SeedPurple = Color(0xFF6750A4)
val M3LightPrimary = Color(0xFF6750A4)
val M3LightBackground = Color(0xFFFBF8FF)
val M3LightSurface = Color(0xFFF5F0FB)

val M3DarkPrimary = Color(0xFFD0BCFF)
val M3DarkBackground = Color(0xFF121318)
val M3DarkSurface = Color(0xFF1D1B22)

fun parseHexColor(hex: String, fallback: Color = Color.White): Color {
    return runCatching {
        val normalized = if (hex.startsWith("#")) hex else "#$hex"
        Color(android.graphics.Color.parseColor(normalized))
    }.getOrDefault(fallback)
}

fun parseHexColorInt(hex: String, fallback: Int = android.graphics.Color.WHITE): Int {
    return runCatching {
        val normalized = if (hex.startsWith("#")) hex else "#$hex"
        android.graphics.Color.parseColor(normalized)
    }.getOrDefault(fallback)
}

data class ResolvedWidgetColors(
    val bgHex: String,
    val textHex: String,
    val accentHex: String,
    val isDark: Boolean,
    val surfaceVariantHex: String = bgHex,
    val secondaryTextHex: String = textHex,
    val outlineHex: String = accentHex,
    val primaryHex: String = accentHex,
    val secondaryHex: String = surfaceVariantHex,
    val iconHex: String = accentHex,
    val glowHex: String = accentHex,
    val gradientStartHex: String = bgHex,
    val gradientMidHex: String = surfaceVariantHex,
    val gradientEndHex: String = bgHex,
    val shadowIntensity: Float = 0.35f
)

/**
 * Resolves final background/text/accent + extended multi-color tokens for a widget using either:
 * 1) Android 12+ real OS wallpaper Material You dynamic palette (when [WidgetConfig.useMaterialYouDynamic] is true),
 * 2) Curated wallpaper tonal palette fallback for pre-Android 12 or manual wallpaper backdrop selection, or
 * 3) Explicit custom user HEX colors when dynamic Material You is turned off, shaped by [WidgetConfig.designStyle].
 */
fun resolveWidgetColors(
    context: Context,
    config: WidgetConfig,
    systemIsDark: Boolean
): ResolvedWidgetColors {
    val isDark = when (config.themeOverride) {
        WidgetThemeOverride.DARK -> true
        WidgetThemeOverride.LIGHT -> false
        WidgetThemeOverride.AUTO -> systemIsDark
    }

    val base = if (!config.useMaterialYouDynamic) {
        ResolvedWidgetColors(
            bgHex = config.backgroundColorHex,
            textHex = config.textColorHex,
            accentHex = config.accentColorHex,
            isDark = isDark,
            surfaceVariantHex = blendHex(config.backgroundColorHex, config.accentColorHex, 0.18f),
            secondaryTextHex = blendHex(config.textColorHex, config.backgroundColorHex, 0.26f),
            outlineHex = config.accentColorHex
        )
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && config.wallpaperPaletteId == "system_dynamic") {
        val scheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        ResolvedWidgetColors(
            bgHex = scheme.secondaryContainer.toHex(),
            textHex = scheme.onSecondaryContainer.toHex(),
            accentHex = scheme.primary.toHex(),
            isDark = isDark,
            surfaceVariantHex = scheme.tertiaryContainer.toHex(),
            secondaryTextHex = scheme.onSurfaceVariant.toHex(),
            outlineHex = scheme.outlineVariant.toHex()
        )
    } else {
        val pal = CuratedWallpaperPalettes.byId(config.wallpaperPaletteId)
        if (isDark) {
            ResolvedWidgetColors(
                bgHex = pal.darkBgHex,
                textHex = pal.darkTextHex,
                accentHex = pal.darkAccentHex,
                isDark = true,
                surfaceVariantHex = blendHex(pal.darkBgHex, pal.wallpaperEndHex, 0.35f),
                secondaryTextHex = blendHex(pal.darkTextHex, pal.darkBgHex, 0.25f),
                outlineHex = pal.darkAccentHex
            )
        } else {
            ResolvedWidgetColors(
                bgHex = pal.lightBgHex,
                textHex = pal.lightTextHex,
                accentHex = pal.lightAccentHex,
                isDark = false,
                surfaceVariantHex = blendHex(pal.lightBgHex, pal.lightAccentHex, 0.14f),
                secondaryTextHex = blendHex(pal.lightTextHex, pal.lightBgHex, 0.28f),
                outlineHex = pal.lightAccentHex
            )
        }
    }

    val finalBg = when (config.designStyle) {
        WidgetDesignStyle.AMOLED -> if (config.useMaterialYouDynamic) "#000000" else base.bgHex
        WidgetDesignStyle.LUXURY -> if (config.useMaterialYouDynamic) "#14110B" else base.bgHex
        WidgetDesignStyle.CYBERPUNK -> if (config.useMaterialYouDynamic) "#090A10" else base.bgHex
        else -> base.bgHex
    }
    val finalAcc = when (config.designStyle) {
        WidgetDesignStyle.LUXURY -> if (config.useMaterialYouDynamic) "#F59E0B" else base.accentHex
        WidgetDesignStyle.CYBERPUNK -> if (config.useMaterialYouDynamic) "#00F5D4" else base.accentHex
        WidgetDesignStyle.NEON -> if (config.useMaterialYouDynamic) "#38BDF8" else base.accentHex
        else -> base.accentHex
    }
    val finalTxt = when (config.designStyle) {
        WidgetDesignStyle.AMOLED -> if (config.useMaterialYouDynamic) "#FFFFFF" else base.textHex
        WidgetDesignStyle.LUXURY -> if (config.useMaterialYouDynamic) "#FEFCE8" else base.textHex
        else -> base.textHex
    }
    val resolvedPrimary = config.primaryColorHex.ifBlank { finalAcc }
    val resolvedSecondary = config.secondaryColorHex.ifBlank {
        if (config.designStyle == WidgetDesignStyle.CYBERPUNK) "#F72585" else base.surfaceVariantHex
    }
    val resolvedIcon = config.iconColorHex.ifBlank { resolvedPrimary }
    val resolvedGlow = config.glowColorHex.ifBlank { resolvedPrimary }
    val gradStart = config.gradientStartHex.ifBlank { finalBg }
    val gradEnd = config.gradientEndHex.ifBlank { resolvedSecondary }
    val gradMid = config.gradientMidHex.ifBlank { blendHex(gradStart, gradEnd, 0.5f) }

    return base.copy(
        bgHex = finalBg,
        textHex = finalTxt,
        accentHex = finalAcc,
        surfaceVariantHex = resolvedSecondary,
        primaryHex = resolvedPrimary,
        secondaryHex = resolvedSecondary,
        iconHex = resolvedIcon,
        glowHex = resolvedGlow,
        gradientStartHex = gradStart,
        gradientMidHex = gradMid,
        gradientEndHex = gradEnd,
        shadowIntensity = config.shadowIntensity.coerceIn(0f, 1f)
    )
}

private fun blendHex(baseHex: String, targetHex: String, ratio: Float): String {
    val c1 = parseHexColorInt(baseHex, android.graphics.Color.DKGRAY)
    val c2 = parseHexColorInt(targetHex, android.graphics.Color.LTGRAY)
    val r = (android.graphics.Color.red(c1) * (1f - ratio) + android.graphics.Color.red(c2) * ratio).toInt().coerceIn(0, 255)
    val g = (android.graphics.Color.green(c1) * (1f - ratio) + android.graphics.Color.green(c2) * ratio).toInt().coerceIn(0, 255)
    val b = (android.graphics.Color.blue(c1) * (1f - ratio) + android.graphics.Color.blue(c2) * ratio).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

fun resolveFolderColors(
    context: Context,
    folder: FolderConfig,
    systemIsDark: Boolean
): ResolvedWidgetColors {
    if (!folder.useMaterialYouDynamic) {
        return ResolvedWidgetColors(
            bgHex = folder.backgroundColorHex,
            textHex = folder.textColorHex,
            accentHex = folder.accentColorHex,
            isDark = systemIsDark,
            surfaceVariantHex = blendHex(folder.backgroundColorHex, folder.accentColorHex, 0.18f),
            secondaryTextHex = blendHex(folder.textColorHex, folder.backgroundColorHex, 0.26f),
            outlineHex = folder.accentColorHex
        )
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && folder.wallpaperPaletteId == "system_dynamic") {
        val scheme = if (systemIsDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        return ResolvedWidgetColors(
            bgHex = scheme.secondaryContainer.toHex(),
            textHex = scheme.onSecondaryContainer.toHex(),
            accentHex = scheme.primary.toHex(),
            isDark = systemIsDark,
            surfaceVariantHex = scheme.tertiaryContainer.toHex(),
            secondaryTextHex = scheme.onSurfaceVariant.toHex(),
            outlineHex = scheme.outlineVariant.toHex()
        )
    }
    val pal = CuratedWallpaperPalettes.byId(folder.wallpaperPaletteId)
    return if (systemIsDark) {
        ResolvedWidgetColors(pal.darkBgHex, pal.darkTextHex, pal.darkAccentHex, isDark = true, blendHex(pal.darkBgHex, pal.wallpaperEndHex, 0.35f))
    } else {
        ResolvedWidgetColors(pal.lightBgHex, pal.lightTextHex, pal.lightAccentHex, isDark = false, blendHex(pal.lightBgHex, pal.lightAccentHex, 0.14f))
    }
}

fun Color.toHex(): String = String.format("#%06X", 0xFFFFFF and this.toArgb())
