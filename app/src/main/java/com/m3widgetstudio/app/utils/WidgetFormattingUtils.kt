package com.m3widgetstudio.app.utils

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Shared formatting, contrast, and sanitization utilities used across customization previews,
 * widget providers, and persistence layers.
 */
object WidgetFormattingUtils {

    private val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")

    fun isValidHexColor(raw: String): Boolean {
        val candidate = if (raw.startsWith("#")) raw.trim() else "#${raw.trim()}"
        return hexRegex.matches(candidate)
    }

    fun normalizeHexColor(raw: String, fallback: String): String {
        val trimmed = raw.trim()
        val withHash = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
        return if (hexRegex.matches(withHash)) withHash.uppercase() else fallback
    }

    /**
     * Computes WCAG 2.1 contrast ratio between two `#RRGGBB` colors (range 1.0..21.0).
     */
    fun contrastRatio(hexA: String, hexB: String): Double {
        val lumA = relativeLuminance(normalizeHexColor(hexA, "#000000"))
        val lumB = relativeLuminance(normalizeHexColor(hexB, "#FFFFFF"))
        val lighter = max(lumA, lumB)
        val darker = min(lumA, lumB)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(hex: String): Double {
        val clean = hex.removePrefix("#")
        val r = linearizeChannel(clean.substring(0, 2).toInt(16) / 255.0)
        val g = linearizeChannel(clean.substring(2, 4).toInt(16) / 255.0)
        val b = linearizeChannel(clean.substring(4, 6).toInt(16) / 255.0)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearizeChannel(channel: Double): Double =
        if (channel <= 0.03928) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)

    fun formatTemperature(tempCelsius: Double, useCelsius: Boolean): String {
        return if (useCelsius) {
            "${tempCelsius.roundToInt()}°C"
        } else {
            val fahrenheit = (tempCelsius * 9.0 / 5.0) + 32.0
            "${fahrenheit.roundToInt()}°F"
        }
    }

    fun formatGridDimensions(widthCells: Int, heightCells: Int): String =
        "${widthCells.coerceIn(1, 6)}×${heightCells.coerceIn(1, 6)}"

    fun clampOpacityPercent(opacity: Float): Int =
        (opacity.coerceIn(0.15f, 1.0f) * 100f).roundToInt()
}
