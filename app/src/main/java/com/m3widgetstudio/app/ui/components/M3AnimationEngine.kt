package com.m3widgetstudio.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.m3widgetstudio.app.domain.model.WidgetAnimationDirection
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetAnimationTrigger
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig

@Immutable
data class M3AnimationFrameState(
    val dialRotationDeg: Float = 0f,
    val baseTiltZDeg: Float = 0f,
    val flipXDeg: Float = 0f,
    val flipYDeg: Float = 0f,
    val cardScale: Float = 1f,
    val floatOffsetDp: Float = 0f,
    val slideOffsetXDp: Float = 0f,
    val alphaMultiplier: Float = 1f,
    val glowAlpha: Float = 0.25f,
    val wavePhase: Float = 0f,
    val particlePhase: Float = 0f,
    val morphCornerFactor: Float = 1f,
    val gradientShift: Float = 0f,
    val progressPulse: Float = 1f,
    val showBackFace: Boolean = false,
    val activeStyle: WidgetAnimationStyle = WidgetAnimationStyle.NONE
)

object M3AnimationEngine {

    fun directionSign(direction: WidgetAnimationDirection): Float =
        if (direction == WidgetAnimationDirection.CLOCKWISE) 1f else -1f

    fun resolveCycleDurationMs(baseMs: Int, speed: Float, batteryFriendly: Boolean = true): Int {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        val ecoScale = if (batteryFriendly) 1.25f else 1.0f
        return ((baseMs * ecoScale) / clamped).toInt().coerceIn(400, 16_000)
    }

    fun shouldRunContinuousLoop(
        config: WidgetConfig,
        reducedMotion: Boolean,
        isBatteryCharging: Boolean
    ): Boolean {
        if (reducedMotion || !config.animationsEnabled) return false
        if (config.animationTriggerMode == WidgetAnimationTrigger.ON_TAP) return false
        if (config.animationTriggerMode == WidgetAnimationTrigger.WHILE_CHARGING && !isBatteryCharging) return false

        return when (config.animationStyle) {
            WidgetAnimationStyle.ROTATE_360,
            WidgetAnimationStyle.SHAPE_MORPH,
            WidgetAnimationStyle.GRADIENT_SHIFT,
            WidgetAnimationStyle.SUBTLE_FLOAT,
            WidgetAnimationStyle.FADE_BREATHE,
            WidgetAnimationStyle.PULSE_GLOW,
            WidgetAnimationStyle.LIQUID_WAVE,
            WidgetAnimationStyle.PARTICLE_SPARK,
            WidgetAnimationStyle.PARALLAX_TILT -> true
            WidgetAnimationStyle.CIRCULAR_PROGRESS ->
                isBatteryCharging ||
                    config.category == WidgetCategory.BATTERY_ROTATING_DIAL ||
                    config.category == WidgetCategory.WEATHER_DIAL ||
                    config.category == WidgetCategory.FOCUS_TIMER ||
                    config.category == WidgetCategory.WATER_TRACKER ||
                    config.category == WidgetCategory.HABIT_NOTE
            else -> false
        }
    }
}

@Composable
fun rememberM3AnimationFrame(
    config: WidgetConfig,
    isToggled: Boolean = false,
    reducedMotion: Boolean = false,
    isBatteryCharging: Boolean = false
): M3AnimationFrameState {
    val context = LocalContext.current
    val sysScale = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    val effectiveReduced = reducedMotion || sysScale == 0f || !config.animationsEnabled
    val style = if (effectiveReduced) WidgetAnimationStyle.NONE else config.animationStyle
    val sign = M3AnimationEngine.directionSign(config.animationDirection)
    val intensity = config.animationIntensity.coerceIn(0.1f, 1.0f)
    val speed = config.animationSpeed.coerceIn(0.5f, 2.0f)
    val baseDur = config.animationDurationMs.coerceIn(400, 8000)
    val delayMs = config.animationDelayMs.coerceIn(0, 2000)
    val baseOffsetTilt = if (effectiveReduced) 0f else config.animationRotationAngleDeg.coerceIn(-180f, 180f) * 0.08f

    val runContinuous = M3AnimationEngine.shouldRunContinuousLoop(config, effectiveReduced, isBatteryCharging)

    var rawCycle = 0f
    var rawPingPong = 0f
    if (runContinuous) {
        val inf = rememberInfiniteTransition(label = "m3WidgetAnim")
        val rotCycle by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = M3AnimationEngine.resolveCycleDurationMs(baseDur * 3, speed, config.batteryFriendlyAnimation),
                    delayMillis = delayMs,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotCycle"
        )
        val wave by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = M3AnimationEngine.resolveCycleDurationMs(baseDur, speed, config.batteryFriendlyAnimation),
                    delayMillis = delayMs,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "waveCycle"
        )
        rawCycle = rotCycle
        rawPingPong = wave
    }

    val flipTarget = if (isToggled) 180f * sign else 0f
    val animatedFlip by animateFloatAsState(
        targetValue = flipTarget,
        animationSpec = tween(
            durationMillis = M3AnimationEngine.resolveCycleDurationMs(baseDur.coerceIn(420, 1400), speed, false),
            delayMillis = delayMs,
            easing = FastOutSlowInEasing
        ),
        label = "flipState"
    )
    val animatedExpand by animateFloatAsState(
        targetValue = if (isToggled) 1f + (0.07f * intensity) else 1f,
        animationSpec = tween(durationMillis = M3AnimationEngine.resolveCycleDurationMs(360, speed, false), easing = FastOutSlowInEasing),
        label = "expandState"
    )
    val animatedSlide by animateFloatAsState(
        targetValue = if (isToggled) 10f * sign * intensity else 0f,
        animationSpec = tween(durationMillis = M3AnimationEngine.resolveCycleDurationMs(360, speed, false), easing = FastOutSlowInEasing),
        label = "slideState"
    )

    return when (style) {
        WidgetAnimationStyle.NONE -> M3AnimationFrameState(baseTiltZDeg = baseOffsetTilt, activeStyle = style)
        WidgetAnimationStyle.ROTATE_360 -> M3AnimationFrameState(
            dialRotationDeg = (rawCycle * sign) % 360f,
            baseTiltZDeg = baseOffsetTilt,
            flipYDeg = if (config.category == WidgetCategory.ANALOG_3D) (kotlin.math.sin(Math.toRadians(rawCycle.toDouble())).toFloat() * 14f * intensity) else 0f,
            activeStyle = style
        )
        WidgetAnimationStyle.CARD_FLIP_3D -> {
            val absDeg = kotlin.math.abs(animatedFlip)
            M3AnimationFrameState(baseTiltZDeg = baseOffsetTilt, flipYDeg = animatedFlip, showBackFace = absDeg > 90f, activeStyle = style)
        }
        WidgetAnimationStyle.HORIZONTAL_SPIN -> {
            val absDeg = kotlin.math.abs(animatedFlip)
            M3AnimationFrameState(baseTiltZDeg = baseOffsetTilt, flipYDeg = animatedFlip * 2f, showBackFace = (absDeg * 2f) % 360f in 90f..270f, activeStyle = style)
        }
        WidgetAnimationStyle.VERTICAL_FLIP -> {
            val absDeg = kotlin.math.abs(animatedFlip)
            M3AnimationFrameState(baseTiltZDeg = baseOffsetTilt, flipXDeg = animatedFlip, showBackFace = absDeg > 90f, activeStyle = style)
        }
        WidgetAnimationStyle.CIRCULAR_PROGRESS -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            progressPulse = 0.88f + 0.12f * rawPingPong * intensity,
            dialRotationDeg = (rawCycle * sign * 0.45f) % 360f,
            activeStyle = style
        )
        WidgetAnimationStyle.EXPAND_COLLAPSE -> M3AnimationFrameState(baseTiltZDeg = baseOffsetTilt, cardScale = animatedExpand, activeStyle = style)
        WidgetAnimationStyle.FADE_BREATHE -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            alphaMultiplier = (1f - 0.25f * rawPingPong * intensity).coerceIn(0.65f, 1f),
            activeStyle = style
        )
        WidgetAnimationStyle.SLIDE_TRANSITION -> M3AnimationFrameState(baseTiltZDeg = baseOffsetTilt, slideOffsetXDp = animatedSlide, activeStyle = style)
        WidgetAnimationStyle.PULSE_GLOW -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            glowAlpha = 0.25f + 0.65f * rawPingPong * intensity,
            cardScale = 1f + 0.018f * rawPingPong * intensity,
            activeStyle = style
        )
        WidgetAnimationStyle.SUBTLE_FLOAT -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            floatOffsetDp = (rawPingPong - 0.5f) * 8f * intensity,
            activeStyle = style
        )
        WidgetAnimationStyle.LIQUID_WAVE -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            wavePhase = rawCycle / 360f,
            gradientShift = (rawPingPong - 0.5f) * intensity,
            activeStyle = style
        )
        WidgetAnimationStyle.SHAPE_MORPH -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            morphCornerFactor = 0.55f + 0.75f * rawPingPong * intensity,
            activeStyle = style
        )
        WidgetAnimationStyle.GRADIENT_SHIFT -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            gradientShift = (rawPingPong - 0.5f) * 2f * intensity,
            activeStyle = style
        )
        WidgetAnimationStyle.PARTICLE_SPARK -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            particlePhase = rawCycle / 360f,
            glowAlpha = 0.35f + 0.4f * rawPingPong * intensity,
            activeStyle = style
        )
        WidgetAnimationStyle.PARALLAX_TILT -> M3AnimationFrameState(
            baseTiltZDeg = baseOffsetTilt,
            flipYDeg = (rawPingPong - 0.5f) * 14f * intensity * sign,
            flipXDeg = (0.5f - rawPingPong) * 8f * intensity,
            activeStyle = style
        )
        WidgetAnimationStyle.NUMBER_TICK -> M3AnimationFrameState(baseTiltZDeg = baseOffsetTilt, activeStyle = style)
    }
}

@Composable
fun Modifier.applyM3WidgetMotion(frame: M3AnimationFrameState, applyCardTilt: Boolean = true): Modifier {
    val density = LocalDensity.current.density
    return this.graphicsLayer {
        cameraDistance = 12f * density
        if (applyCardTilt) {
            rotationX = frame.flipXDeg
            rotationY = frame.flipYDeg
            rotationZ = frame.baseTiltZDeg
        }
        scaleX = frame.cardScale
        scaleY = frame.cardScale
        translationX = frame.slideOffsetXDp * density
        translationY = frame.floatOffsetDp * density
        alpha = frame.alphaMultiplier
    }
}
