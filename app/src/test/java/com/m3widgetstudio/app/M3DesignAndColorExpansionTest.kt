package com.m3widgetstudio.app

import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.backup.M3ImportResult
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.local.db.ColorThemeDao
import com.m3widgetstudio.app.data.local.db.ColorThemeEntity
import com.m3widgetstudio.app.data.local.db.SavedWidgetEntity
import com.m3widgetstudio.app.data.repository.ColorThemeRepository
import com.m3widgetstudio.app.domain.model.PremiumColorPalettes
import com.m3widgetstudio.app.domain.model.TemplateCategory
import com.m3widgetstudio.app.domain.model.WidgetAnimationDirection
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetAnimationTrigger
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDesignStyle
import com.m3widgetstudio.app.ui.components.M3AnimationEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class M3DesignAndColorExpansionTest {

    private class FakeColorThemeDao : ColorThemeDao {
        private val map = MutableStateFlow<Map<String, ColorThemeEntity>>(emptyMap())
        override fun observeAll(): Flow<List<ColorThemeEntity>> = map.map { it.values.toList() }
        override suspend fun getAllOnce(): List<ColorThemeEntity> = map.value.values.toList()
        override suspend fun upsert(entity: ColorThemeEntity) {
            map.value = map.value + (entity.id to entity)
        }
        override suspend fun deleteById(id: String) {
            map.value = map.value - id
        }
    }

    @Test
    fun allFourteenDesignStylesAndFourteenPremiumPalettesAreValid() {
        assertEquals(14, WidgetDesignStyle.entries.size)
        assertEquals(14, PremiumColorPalettes.all.size)
        val hexRegex = Regex("^#[0-9A-F]{6}$")
        PremiumColorPalettes.all.forEach { pal ->
            assertTrue(hexRegex.matches(pal.bgHex))
            assertTrue(hexRegex.matches(pal.primaryHex))
            assertTrue(hexRegex.matches(pal.secondaryHex))
            assertTrue(hexRegex.matches(pal.accentHex))
            assertTrue(hexRegex.matches(pal.textHex))
            assertTrue(hexRegex.matches(pal.iconHex))
            assertTrue(hexRegex.matches(pal.borderHex))
            assertTrue(hexRegex.matches(pal.glowHex))
            assertTrue(hexRegex.matches(pal.gradStartHex))
            assertTrue(hexRegex.matches(pal.gradMidHex))
            assertTrue(hexRegex.matches(pal.gradEndHex))
        }
        assertTrue(WidgetAnimationStyle.entries.size >= 15)
        assertTrue(
            TemplateCategory.entries.containsAll(
                listOf(
                    TemplateCategory.MINIMAL,
                    TemplateCategory.MATERIAL_YOU,
                    TemplateCategory.NEON,
                    TemplateCategory.GLASS,
                    TemplateCategory.THREE_D,
                    TemplateCategory.LUXURY,
                    TemplateCategory.PRODUCTIVITY,
                    TemplateCategory.NATURE,
                    TemplateCategory.AMOLED,
                    TemplateCategory.GRADIENT
                )
            )
        )
    }

    @Test
    fun animationTriggerModesAndBatteryFriendlyTimingsAreRespected() {
        val tapCfg = WidgetConfig(
            animationsEnabled = true,
            animationStyle = WidgetAnimationStyle.ROTATE_360,
            animationTriggerMode = WidgetAnimationTrigger.ON_TAP
        )
        assertFalse(M3AnimationEngine.shouldRunContinuousLoop(tapCfg, reducedMotion = false, isBatteryCharging = true))

        val chgCfg = tapCfg.copy(animationTriggerMode = WidgetAnimationTrigger.WHILE_CHARGING)
        assertFalse(M3AnimationEngine.shouldRunContinuousLoop(chgCfg, reducedMotion = false, isBatteryCharging = false))
        assertTrue(M3AnimationEngine.shouldRunContinuousLoop(chgCfg, reducedMotion = false, isBatteryCharging = true))

        val ecoMs = M3AnimationEngine.resolveCycleDurationMs(2000, 1.0f, batteryFriendly = true)
        val stdMs = M3AnimationEngine.resolveCycleDurationMs(2000, 1.0f, batteryFriendly = false)
        assertTrue(ecoMs > stdMs)
    }

    @Test
    fun customColorThemeRepositoryAppliesToMultipleWidgetsAndBackupRoundTripsV6() = runBlocking {
        val repo = ColorThemeRepository(FakeColorThemeDao())
        val neon = PremiumColorPalettes.byId("cyber_neon")!!
        val sourceCfg = WidgetConfig(
            id = "src-neon",
            name = "Cyber Clock",
            category = WidgetCategory.DIGITAL_FLIP,
            designStyle = WidgetDesignStyle.CYBERPUNK,
            useMaterialYouDynamic = false,
            backgroundColorHex = neon.bgHex,
            primaryColorHex = neon.primaryHex,
            secondaryColorHex = neon.secondaryHex,
            accentColorHex = neon.accentHex,
            textColorHex = neon.textHex,
            iconColorHex = neon.iconHex,
            borderColorHex = neon.borderHex,
            glowColorHex = neon.glowHex,
            gradientStartHex = neon.gradStartHex,
            gradientMidHex = neon.gradMidHex,
            gradientEndHex = neon.gradEndHex,
            shadowIntensity = 0.8f,
            animationStyle = WidgetAnimationStyle.LIQUID_WAVE,
            animationDirection = WidgetAnimationDirection.COUNTER_CLOCKWISE,
            animationRotationAngleDeg = 15f,
            animationDurationMs = 3200,
            animationDelayMs = 250,
            batteryFriendlyAnimation = false,
            animationTriggerMode = WidgetAnimationTrigger.AUTOMATIC
        )

        // Room v6 Entity round-trip
        assertEquals(sourceCfg, SavedWidgetEntity.fromDomain(sourceCfg).toDomain())

        // JSON Backup round-trip + sanitization
        val json = M3BackupCodec.exportBackup(listOf(sourceCfg), StudioSettings())
        val decoded = (M3BackupCodec.importAny(json) as M3ImportResult.Success).value.widgets.single()
        assertEquals(WidgetDesignStyle.CYBERPUNK, decoded.designStyle)
        assertEquals(neon.glowHex, decoded.glowColorHex)
        assertEquals(0.8f, decoded.shadowIntensity, 0.001f)
        assertEquals(15f, decoded.animationRotationAngleDeg, 0.001f)
        assertEquals(3200, decoded.animationDurationMs)
        assertEquals(250, decoded.animationDelayMs)

        // Save custom theme and apply to two independent widgets
        val savedTheme = repo.saveFromConfig("Neon Dusk", sourceCfg)
        assertEquals(1, repo.allThemesFlow.first().size)
        val wA = savedTheme.applyTo(WidgetConfig(id = "w-a", category = WidgetCategory.BATTERY_RING))
        val wB = savedTheme.applyTo(WidgetConfig(id = "w-b", category = WidgetCategory.WEATHER_DIAL))
        assertEquals(neon.glowHex, wA.glowColorHex)
        assertEquals(neon.gradStartHex, wB.gradientStartHex)
        assertFalse(wA.useMaterialYouDynamic)

        repo.deleteTheme(savedTheme.id)
        assertTrue(repo.getAllOnce().isEmpty())
    }
}
