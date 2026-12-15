package com.m3widgetstudio.app.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * Window width breakpoints aligned with Material 3 adaptive layout guidelines.
 */
enum class WindowWidthTier {
    COMPACT,
    MEDIUM,
    EXPANDED
}

object ResponsiveLayoutUtils {

    fun classifyWidthDp(widthDp: Int): WindowWidthTier = when {
        widthDp >= 840 -> WindowWidthTier.EXPANDED
        widthDp >= 600 -> WindowWidthTier.MEDIUM
        else -> WindowWidthTier.COMPACT
    }

    fun adaptiveGridColumns(tier: WindowWidthTier): Int = when (tier) {
        WindowWidthTier.COMPACT -> 1
        WindowWidthTier.MEDIUM -> 2
        WindowWidthTier.EXPANDED -> 3
    }

    fun maxReadableContentWidthDp(tier: WindowWidthTier): Int = when (tier) {
        WindowWidthTier.COMPACT -> 600
        WindowWidthTier.MEDIUM -> 720
        WindowWidthTier.EXPANDED -> 960
    }
}

@Composable
fun rememberWindowWidthTier(): WindowWidthTier {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return ResponsiveLayoutUtils.classifyWidthDp(widthDp)
}
