package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.data.local.db.WidgetBindingEntity
import com.m3widgetstudio.app.data.system.CompassSystemProvider
import com.m3widgetstudio.app.data.system.QuotesAndGameEngine
import com.m3widgetstudio.app.data.system.WeatherApiService
import com.m3widgetstudio.app.domain.model.AppLanguageOption
import com.m3widgetstudio.app.domain.model.AppThemeMode
import com.m3widgetstudio.app.domain.model.CuratedWallpaperPalettes
import com.m3widgetstudio.app.domain.model.FeedbackCategory
import com.m3widgetstudio.app.domain.model.TicTacToeState
import com.m3widgetstudio.app.domain.model.WidgetAlignment
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetCategoryGroup
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDateFormat
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetFontWeightOption
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.domain.model.WidgetLayoutMode
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.domain.model.WidgetThemeOverride
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class M3WidgetModelsAndBackupTest {

    @Test
    fun allCategoriesGroupsLanguagesAndPalettesExist() {
        assertEquals(43, WidgetCategory.entries.size)
        assertEquals(6, WidgetCategoryGroup.entries.size)
        assertEquals(5, CuratedWallpaperPalettes.all.size)
        assertEquals(4, FeedbackCategory.entries.size)
        assertTrue(AppLanguageOption.entries.map { it.tag }.containsAll(listOf("system", "en", "es", "fr", "ar")))
    }

    @Test
    fun allSixteenControlsAndRoomEntityRoundTrip() {
        val sample = WidgetCategory.entries.mapIndexed { idx, cat ->
            val pal = CuratedWallpaperPalettes.all[idx % CuratedWallpaperPalettes.all.size]
            WidgetConfig(
                name = "M3 ${cat.displayName}",
                category = cat,
                backgroundColorHex = pal.darkBgHex,
                textColorHex = pal.darkTextHex,
                accentColorHex = pal.darkAccentHex,
                useMaterialYouDynamic = idx % 2 == 0,
                wallpaperPaletteId = pal.id,
                themeOverride = WidgetThemeOverride.entries[idx % WidgetThemeOverride.entries.size],
                fontFamily = WidgetFontFamilyOption.entries[idx % WidgetFontFamilyOption.entries.size],
                fontSizeScale = 1.15f,
                fontWeight = WidgetFontWeightOption.entries[idx % WidgetFontWeightOption.entries.size],
                shapeStyle = WidgetShapeStyle.entries[idx % WidgetShapeStyle.entries.size],
                cornerRadiusDp = 24f,
                internalPaddingDp = 18f,
                opacity = 0.85f,
                layoutMode = WidgetLayoutMode.entries[idx % WidgetLayoutMode.entries.size],
                alignment = WidgetAlignment.entries[idx % WidgetAlignment.entries.size],
                iconStyle = WidgetIconStyle.entries[idx % WidgetIconStyle.entries.size],
                dateFormat = WidgetDateFormat.entries[idx % WidgetDateFormat.entries.size],
                use24Hour = idx % 2 == 1,
                showSeconds = idx % 3 == 0,
                widthCells = cat.defaultWidthCells,
                heightCells = cat.defaultHeightCells,
                isFavorite = idx % 2 == 0
            )
        }
        sample.forEach { cfg ->
            assertEquals(cfg, SavedWidgetEntity.fromDomain(cfg).toDomain())
        }
        val json = M3BackupCodec.exportBackup(sample, StudioSettings(themeMode = AppThemeMode.DARK, reducedMotion = true))
        val parsed = M3BackupCodec.importAny(json) as M3ImportResult.Success
        assertEquals(sample.size, parsed.value.widgets.size)
        assertEquals(AppThemeMode.DARK, parsed.value.settings?.themeMode)
        assertEquals(true, parsed.value.settings?.reducedMotion)
    }

    @Test
    fun backupCodecSanitizesBadHexOutOfBoundsAndRejectsOversizedOrCorrupt() {
        val tricky = """
            {
              "schema": "m3widgetstudio.widget.v1",
              "version": 1,
              "widget": {
                "name": "Clean\u0000Clock",
                "category": "DIGITAL_EXPRESSIVE",
                "backgroundColorHex": "BAD_HEX",
                "accentColorHex": "7dd3fc",
                "opacity": 4.2,
                "cornerRadiusDp": 99.0,
                "internalPaddingDp": 2.0,
                "fontSizeScale": 0.2
              }
            }
        """.trimIndent()
        val parsed = M3BackupCodec.importAny(tricky) as M3ImportResult.Success
        val w = parsed.value.widgets.first()
        assertEquals("CleanClock", w.name)
        assertEquals("#2B2440", w.backgroundColorHex)
        assertEquals("#7DD3FC", w.accentColorHex)
        assertEquals(1.0f, w.opacity)
        assertEquals(36f, w.cornerRadiusDp)
        assertEquals(8f, w.internalPaddingDp)
        assertEquals(0.75f, w.fontSizeScale)

        val oversized = "{ \"schema\": \"m3widgetstudio.backup.v1\", \"pad\": \"" + "x".repeat(M3BackupCodec.MAX_CHARS + 5) + "\" }"
        assertTrue(M3BackupCodec.importAny(oversized) is M3ImportResult.Error)
        assertTrue(M3BackupCodec.importAny("{invalid") is M3ImportResult.Error)
    }

    @Test
    fun instanceSnapshotsTicTacToeCompassAndWeatherWork() {
        val cfg = WidgetConfig(name = "Petal Dial", category = WidgetCategory.ANALOG_PETAL, shapeStyle = WidgetShapeStyle.PETAL)
        val snap = M3BackupCodec.encodeSnapshot(cfg)
        val decoded = M3BackupCodec.decodeSnapshot(snap)
        assertNotNull(decoded)
        assertEquals(WidgetShapeStyle.PETAL, decoded?.shapeStyle)

        val binding = WidgetBindingEntity(appWidgetId = 42, savedWidgetId = cfg.id, providerKey = "M3CompactWidgetReceiver", configSnapshotJson = snap)
        assertEquals(42, binding.appWidgetId)

        var game = TicTacToeState()
        game = QuotesAndGameEngine.makeMove(game, 0) // X
        game = QuotesAndGameEngine.makeMove(game, 3) // O
        game = QuotesAndGameEngine.makeMove(game, 1) // X
        game = QuotesAndGameEngine.makeMove(game, 4) // O
        game = QuotesAndGameEngine.makeMove(game, 2) // X wins
        assertEquals("X", game.winner)

        assertEquals("N", CompassSystemProvider.toCardinal(-1f))
        assertEquals("N", CompassSystemProvider.toCardinal(360f))
        assertEquals("Rain", WeatherApiService.wmoToLabel(61))
    }
}
