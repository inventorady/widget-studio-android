package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.domain.model.SearchAnimationEffect
import com.m3widgetstudio.app.domain.model.SearchColorPalettes
import com.m3widgetstudio.app.domain.model.SearchConfigCodec
import com.m3widgetstudio.app.domain.model.SearchDesignPreset
import com.m3widgetstudio.app.domain.model.SearchIconPosition
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.SearchShapeOption
import com.m3widgetstudio.app.domain.model.SearchShortcutType
import com.m3widgetstudio.app.domain.model.SearchTextAlignment
import com.m3widgetstudio.app.domain.model.SearchWidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class M3Phase9ESearchWidgetTest {

    @Test
    fun allTwentySearchDesignsArePresentDistinctAndStructurallyVaried() {
        val presets = SearchDesignPreset.entries
        assertEquals(20, presets.size)
        assertEquals(20, presets.map { it.displayName }.distinct().size)

        val hexRegex = Regex("^#[0-9A-F]{6}$")
        presets.forEach { p ->
            assertTrue("Placeholder missing for $p", p.defaultPlaceholder.isNotBlank())
            assertTrue("Invalid bg hex for $p", hexRegex.matches(p.defaultBgHex))
            assertTrue("Invalid text hex for $p", hexRegex.matches(p.defaultTextHex))
            assertTrue("Invalid accent hex for $p", hexRegex.matches(p.defaultAccentHex))
            assertTrue("Invalid border hex for $p", hexRegex.matches(p.defaultBorderHex))
            assertTrue("Invalid glow hex for $p", hexRegex.matches(p.defaultGlowHex))
        }

        // Verify genuine structural differences across designs
        assertTrue(presets.any { it.showShortcutsTrayByDefault })
        assertTrue(presets.any { it.hasInnerDivider })
        assertTrue(presets.any { it.hasElevatedShadowLip })
        assertTrue(presets.any { it.isGlassEffect })
        assertTrue(presets.any { it.isHolographicEffect })
        assertTrue(presets.any { it.isMultiColorRing })
        assertTrue(presets.map { it.defaultShape }.distinct().size >= 4)
    }

    @Test
    fun allTenSearchPalettesShapesAndAnimationsAreValid() {
        assertEquals(10, SearchColorPalettes.all.size)
        assertEquals(5, SearchShapeOption.entries.size)
        assertTrue(SearchAnimationEffect.entries.size >= 14) // NONE + 13 animations

        val hexRegex = Regex("^#[0-9A-F]{6}$")
        SearchColorPalettes.all.forEach { pal ->
            assertTrue(hexRegex.matches(pal.bgHex))
            assertTrue(hexRegex.matches(pal.searchIconHex))
            assertTrue(hexRegex.matches(pal.brandBadgeHex))
            assertTrue(hexRegex.matches(pal.micHex))
            assertTrue(hexRegex.matches(pal.lensHex))
            assertTrue(hexRegex.matches(pal.placeholderHex))
            assertTrue(hexRegex.matches(pal.borderHex))
            assertTrue(hexRegex.matches(pal.glowHex))
        }

        assertEquals(0f, SearchWidgetConfig(shapeOption = SearchShapeOption.SQUARE, customCornerRadiusDp = 24f).effectiveCornerRadiusDp(), 0.01f)
        assertEquals(36f, SearchWidgetConfig(shapeOption = SearchShapeOption.PILL, customCornerRadiusDp = 8f).effectiveCornerRadiusDp(), 0.01f)
        assertEquals(18f, SearchWidgetConfig(shapeOption = SearchShapeOption.ROUNDED_RECT, customCornerRadiusDp = 18f).effectiveCornerRadiusDp(), 0.01f)
    }

    @Test
    fun searchConfigCodecSanitizesClampsAndPreservesFullStateAcrossEntityAndBackup() {
        val custom = SearchWidgetConfig(
            designPreset = SearchDesignPreset.LARGE_SHORTCUTS_DECK,
            shapeOption = SearchShapeOption.ROUNDED_RECT,
            customCornerRadiusDp = 16f,
            heightDp = 118,
            widthPercent = 0.92f,
            internalPaddingDp = 18f,
            searchIconPosition = SearchIconPosition.END,
            showBrandBadge = false,
            showMic = true,
            showLens = true,
            placeholderText = "Explore Science & Tech",
            textAlignment = SearchTextAlignment.CENTER,
            borderThicknessDp = 2.5f,
            shadowElevationDp = 12f,
            bgColorHex = "#101828",
            searchIconColorHex = "#38BDF8",
            brandBadgeColorHex = "#60A5FA",
            micColorHex = "#34D399",
            lensColorHex = "#F472B6",
            placeholderColorHex = "#F8FAFC",
            borderColorHex = "#38BDF8",
            gradientStartHex = "#1E293B",
            gradientEndHex = "#0F172A",
            glowColorHex = "#38BDF8",
            transparency = 0.88f,
            searchProvider = SearchProvider.DUCKDUCKGO,
            enabledShortcuts = listOf(SearchShortcutType.VOICE, SearchShortcutType.MAPS, SearchShortcutType.AI_ASSISTANT),
            animEffect = SearchAnimationEffect.SHIMMER,
            animSpeed = 1.4f,
            animIntensity = 0.8f,
            animClockwise = false,
            animDurationMs = 1800,
            animsEnabled = true,
            batteryFriendlyAnim = false
        )

        val encoded = SearchConfigCodec.encode(custom)
        val decoded = SearchConfigCodec.decode(encoded)
        assertEquals(custom, decoded)

        // Entity & Backup Codec round-trip
        val widget = custom.syncToWidgetConfig(WidgetConfig(category = WidgetCategory.SEARCH_BAR))
        val restoredFromEntity = SavedWidgetEntity.fromDomain(widget).toDomain()
        assertEquals(custom, SearchConfigCodec.decode(restoredFromEntity.searchConfigJson))

        val snapshotDecoded = M3BackupCodec.decodeSnapshot(M3BackupCodec.encodeSnapshot(widget))
        assertNotNull(snapshotDecoded)
        assertEquals(custom, SearchConfigCodec.decode(snapshotDecoded!!.searchConfigJson))

        // Invalid JSON and out-of-range fields degrade safely
        val corrupted = SearchConfigCodec.decode(
            """{"bgColorHex":"not_a_color","transparency":9.5,"placeholderText":"ok\u0007","heightDp":999}"""
        )
        assertEquals("#2B2440", corrupted.bgColorHex)
        assertEquals(1.0f, corrupted.transparency, 0.01f)
        assertEquals("ok", corrupted.placeholderText)
        assertEquals(140, corrupted.heightDp)
    }

    @Test
    fun searchProviderAndShortcutUrlBuildersEncodeSafely() {
        val urlGoogle = SearchProvider.GOOGLE.buildSearchUrl("moto g45 5g widgets")
        assertTrue(urlGoogle.startsWith("https://www.google.com/search?q="))
        assertTrue(urlGoogle.contains("moto+g45+5g+widgets"))

        val urlDdg = SearchProvider.DUCKDUCKGO.buildSearchUrl("privacy & search")
        assertTrue(urlDdg.startsWith("https://duckduckgo.com/?q="))
        assertFalse(urlDdg.contains(" "))

        val imgUrl = SearchShortcutType.IMAGES.buildFallbackWebUrl("mountain")
        assertTrue(imgUrl.contains("tbm=isch"))
        assertTrue(imgUrl.contains("mountain"))
    }
}
