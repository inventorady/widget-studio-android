package com.m3widgetstudio.app.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3widgetstudio.app.data.system.AdaptiveRoutineEngine
import com.m3widgetstudio.app.domain.model.BackgroundStyle
import com.m3widgetstudio.app.domain.model.LiveSystemSnapshot
import com.m3widgetstudio.app.domain.model.SearchConfigCodec
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetAlignment
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDesignStyle
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetFontWeightOption
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.domain.model.WidgetLayoutMode
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.domain.model.WorldClockCatalog
import com.m3widgetstudio.app.ui.theme.parseHexColor
import com.m3widgetstudio.app.ui.theme.resolveWidgetColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun WidgetFontFamilyOption.toComposeFont(): FontFamily = when (this) {
    WidgetFontFamilyOption.SANS -> FontFamily.SansSerif
    WidgetFontFamilyOption.SERIF -> FontFamily.Serif
    WidgetFontFamilyOption.MONO -> FontFamily.Monospace
    WidgetFontFamilyOption.ROUNDED_DISPLAY -> FontFamily.SansSerif
}

fun WidgetFontWeightOption.toComposeWeight(): FontWeight = when (this) {
    WidgetFontWeightOption.LIGHT -> FontWeight.Light
    WidgetFontWeightOption.REGULAR -> FontWeight.Normal
    WidgetFontWeightOption.MEDIUM -> FontWeight.Medium
    WidgetFontWeightOption.BOLD -> FontWeight.Bold
}

@Composable
fun M3WidgetPreviewCard(
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onMediaAction: ((String) -> Unit)? = null,
    onNextQuote: (() -> Unit)? = null,
    onTicTacToeCell: ((Int) -> Unit)? = null,
    onResetTicTacToe: (() -> Unit)? = null,
    onRefreshWeather: (() -> Unit)? = null,
    onShiftStack: ((Int, Int) -> Unit)? = null,
    onToggleHabit: ((String) -> Unit)? = null,
    onToggleTodoTask: ((String) -> Unit)? = null,
    onAddWater: ((Int) -> Unit)? = null,
    onFocusAction: ((String) -> Unit)? = null,
    onNextCountdown: (() -> Unit)? = null,
    forceFlipped: Boolean? = null,
    reducedMotion: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    if (config.category == WidgetCategory.SEARCH_BAR) {
        val searchCfg = remember(config.searchConfigJson, config) {
            SearchConfigCodec.decode(config.searchConfigJson, config)
        }
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            SearchBarPreviewCard(
                searchConfig = searchCfg,
                fontFamily = config.fontFamily.toComposeFont(),
                fontScale = config.fontSizeScale * (if (compact) 0.88f else 1f),
                reducedMotion = reducedMotion,
                onBarClick = onClick
            )
        }
        return
    }
    val context = LocalContext.current
    val sysDark = isSystemInDarkTheme()
    val resolvedColors = remember(config, sysDark) {
        resolveWidgetColors(context, config, sysDark)
    }

    val alphaVal = when {
        config.designStyle == WidgetDesignStyle.GLASSMORPHISM -> config.opacity.coerceIn(0.32f, 0.76f)
        config.designStyle == WidgetDesignStyle.AMOLED -> 1.0f
        config.backgroundStyle == BackgroundStyle.TRANSPARENT -> config.opacity.coerceIn(0.05f, 0.35f)
        config.backgroundStyle == BackgroundStyle.FROSTED_TONAL -> config.opacity.coerceIn(0.45f, 0.85f)
        else -> config.opacity.coerceIn(0.15f, 1f)
    }
    val bg by animateColorAsState(
        parseHexColor(if (config.designStyle == WidgetDesignStyle.AMOLED) "#000000" else resolvedColors.gradientStartHex).copy(alpha = alphaVal),
        tween(200),
        label = "m3Bg"
    )
    val bgMid by animateColorAsState(
        parseHexColor(resolvedColors.gradientMidHex).copy(alpha = alphaVal),
        tween(200),
        label = "m3BgMid"
    )
    val bgEnd by animateColorAsState(
        parseHexColor(resolvedColors.gradientEndHex).copy(alpha = alphaVal),
        tween(200),
        label = "m3BgEnd"
    )
    val textColor by animateColorAsState(parseHexColor(resolvedColors.textHex), tween(200), label = "m3Txt")
    val accentColor by animateColorAsState(parseHexColor(resolvedColors.accentHex), tween(200), label = "m3Acc")
    val iconColor by animateColorAsState(parseHexColor(resolvedColors.iconHex), tween(200), label = "m3Icon")
    val glowColor by animateColorAsState(parseHexColor(resolvedColors.glowHex), tween(200), label = "m3Glow")
    val subColor = textColor.copy(alpha = 0.72f)

    val isTimeDependent = config.category.name.startsWith("DIGITAL_") ||
        config.category.name.startsWith("ANALOG_") ||
        config.category == WidgetCategory.DATE_PILL ||
        config.category == WidgetCategory.CALENDAR_AGENDA ||
        config.category == WidgetCategory.CALENDAR_MONTH ||
        config.category == WidgetCategory.ADAPTIVE_ROUTINE ||
        config.category == WidgetCategory.SMART_STACK ||
        config.category == WidgetCategory.FOCUS_TIMER ||
        config.category == WidgetCategory.COUNTDOWN ||
        config.category == WidgetCategory.WORLD_CLOCK

    var localToggled by remember(config.id) { mutableStateOf(false) }
    val animFrame = rememberM3AnimationFrame(
        config = config,
        isToggled = forceFlipped ?: localToggled,
        reducedMotion = reducedMotion,
        isBatteryCharging = live.battery.isCharging
    )

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(config.category, config.showSeconds, isTimeDependent, live.focusSession.isRunning) {
        if (!isTimeDependent) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            val delayMs = if (config.showSeconds || config.category.name.startsWith("ANALOG_") ||
                config.category == WidgetCategory.DIGITAL_FLIP ||
                (config.category == WidgetCategory.FOCUS_TIMER && live.focusSession.isRunning)
            ) 1000L else 15_000L
            delay(delayMs)
        }
    }

    val shape = remember(config.shapeStyle, config.cornerRadiusDp, animFrame.morphCornerFactor) {
        if (config.animationStyle == WidgetAnimationStyle.SHAPE_MORPH && config.shapeStyle == WidgetShapeStyle.ROUNDED) {
            config.copy(cornerRadiusDp = (config.cornerRadiusDp * animFrame.morphCornerFactor).coerceIn(4f, 38f)).toComposeShape()
        } else {
            config.toComposeShape()
        }
    }
    val gradDelta = animFrame.gradientShift * 0.28f
    val shiftedBg = bg.copy(alpha = (bg.alpha - kotlin.math.abs(gradDelta) * 0.15f).coerceIn(0.15f, 1f))
    val bgModifier = when {
        config.designStyle == WidgetDesignStyle.HOLOGRAPHIC -> {
            Modifier.background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF472B6).copy(alpha = alphaVal),
                        Color(0xFFA855F7).copy(alpha = alphaVal),
                        Color(0xFF38BDF8).copy(alpha = alphaVal),
                        Color(0xFF34D399).copy(alpha = alphaVal)
                    ),
                    start = Offset(x = animFrame.gradientShift * 140f, y = 0f),
                    end = Offset(x = 420f + animFrame.gradientShift * 140f, y = 320f)
                )
            )
        }
        (config.animationStyle == WidgetAnimationStyle.GRADIENT_SHIFT && config.animationsEnabled) ||
            config.designStyle == WidgetDesignStyle.GRADIENT ||
            config.backgroundStyle == BackgroundStyle.GRADIENT ||
            (config.backgroundStyle == BackgroundStyle.SOLID && config.useTonalGradient) ||
            config.gradientStartHex.isNotBlank() -> {
            Modifier.background(
                Brush.linearGradient(
                    colors = listOf(shiftedBg, bgMid, bgEnd),
                    start = Offset(x = animFrame.gradientShift * 140f, y = 0f),
                    end = Offset(x = 420f + animFrame.gradientShift * 140f, y = 320f)
                )
            )
        }
        config.designStyle == WidgetDesignStyle.GLASSMORPHISM || config.backgroundStyle == BackgroundStyle.FROSTED_TONAL -> {
            Modifier.background(Brush.linearGradient(listOf(bg, Color.White.copy(alpha = (alphaVal * 0.42f)))))
        }
        config.designStyle == WidgetDesignStyle.THREE_D -> {
            Modifier.background(Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.22f * alphaVal), bg)))
        }
        else -> Modifier.background(bg)
    }
    val borderStrokeDp = when {
        config.borderWidthDp > 0f -> config.borderWidthDp.coerceIn(0.5f, 6f).dp
        config.designStyle == WidgetDesignStyle.NEON || config.designStyle == WidgetDesignStyle.CYBERPUNK -> 1.8.dp
        config.designStyle == WidgetDesignStyle.LUXURY -> 1.6.dp
        config.designStyle == WidgetDesignStyle.MINIMAL -> 0.8.dp
        else -> 1.dp
    }
    val borderColor = when {
        config.borderColorHex.isNotBlank() -> parseHexColor(config.borderColorHex, accentColor).copy(alpha = 0.88f)
        config.designStyle == WidgetDesignStyle.NEON || config.designStyle == WidgetDesignStyle.CYBERPUNK ->
            glowColor.copy(alpha = if (animFrame.activeStyle == WidgetAnimationStyle.PULSE_GLOW) animFrame.glowAlpha else 0.85f)
        config.designStyle == WidgetDesignStyle.LUXURY -> Color(0xFFF59E0B).copy(alpha = 0.85f)
        config.designStyle == WidgetDesignStyle.GLASSMORPHISM || config.backgroundStyle == BackgroundStyle.FROSTED_TONAL -> Color.White.copy(alpha = 0.48f)
        else -> accentColor.copy(alpha = 0.24f)
    }
    val shadowElevDp = when {
        config.designStyle == WidgetDesignStyle.MINIMAL || config.designStyle == WidgetDesignStyle.AMOLED -> 0.dp
        config.designStyle == WidgetDesignStyle.THREE_D || config.designStyle == WidgetDesignStyle.NEUMORPHISM ->
            (10f * config.shadowIntensity.coerceIn(0.1f, 1f)).dp
        else -> (6f * config.shadowIntensity.coerceIn(0f, 1f)).dp
    }
    val glowSpot = if (config.designStyle == WidgetDesignStyle.NEON || config.designStyle == WidgetDesignStyle.CYBERPUNK || config.designStyle == WidgetDesignStyle.HOLOGRAPHIC || animFrame.activeStyle == WidgetAnimationStyle.PULSE_GLOW) {
        glowColor
    } else Color.Black
    val fontFamily = config.fontFamily.toComposeFont()
    val fontWeight = config.fontWeight.toComposeWeight()
    val scale = config.fontSizeScale * (if (compact) 0.84f else 1f)
    val horizAlign = when (config.alignment) {
        WidgetAlignment.START -> Alignment.Start
        WidgetAlignment.CENTER -> Alignment.CenterHorizontally
        WidgetAlignment.END -> Alignment.End
    }
    val textAlign = when (config.alignment) {
        WidgetAlignment.START -> TextAlign.Start
        WidgetAlignment.CENTER -> TextAlign.Center
        WidgetAlignment.END -> TextAlign.End
    }

    val needSquareAspect = config.shapeStyle == WidgetShapeStyle.CIRCLE ||
        config.shapeStyle == WidgetShapeStyle.PETAL ||
        config.shapeStyle == WidgetShapeStyle.CLOVER

    val canTapFlip = config.animationsEnabled && (
        config.animationStyle == WidgetAnimationStyle.CARD_FLIP_3D ||
            config.animationStyle == WidgetAnimationStyle.HORIZONTAL_SPIN ||
            config.animationStyle == WidgetAnimationStyle.VERTICAL_FLIP ||
            config.animationStyle == WidgetAnimationStyle.EXPAND_COLLAPSE
        )

    Box(
        modifier = modifier
            .semantics { contentDescription = "${config.name}, ${config.category.displayName}" }
            .then(if (needSquareAspect) Modifier.aspectRatio(1f) else Modifier)
            .applyM3WidgetMotion(animFrame)
            .then(if (shadowElevDp > 0.dp) Modifier.shadow(shadowElevDp, shape, ambientColor = glowSpot, spotColor = glowSpot) else Modifier)
            .clip(shape)
            .then(bgModifier)
            .border(borderStrokeDp, borderColor, shape)
            .then(
                when {
                    onClick != null -> Modifier.clickable(onClick = onClick)
                    canTapFlip && forceFlipped == null -> Modifier.clickable { localToggled = !localToggled }
                    else -> Modifier
                }
            )
    ) {
        // Optional Design Style & Ambient Widget-Specific Animation Underlays (Liquid Wave, Weather Particles, Retro Rim, Particle Spark)
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (config.designStyle == WidgetDesignStyle.LIQUID || animFrame.activeStyle == WidgetAnimationStyle.LIQUID_WAVE) {
                val waveY = size.height * (0.62f + 0.08f * kotlin.math.sin(animFrame.wavePhase * 6.283f).toFloat())
                drawOval(
                    color = accentColor.copy(alpha = 0.14f),
                    topLeft = Offset(-size.width * 0.12f, waveY),
                    size = Size(size.width * 1.24f, size.height * 0.8f)
                )
            }
            if (config.designStyle == WidgetDesignStyle.RETRO) {
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.30f),
                    topLeft = Offset(6.dp.toPx(), 6.dp.toPx()),
                    size = Size(size.width - 12.dp.toPx(), size.height - 12.dp.toPx()),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            if (config.category == WidgetCategory.WATER_TRACKER) {
                val frac = live.waterIntake.progressFraction()
                val fillTop = size.height * (1f - frac.coerceIn(0.05f, 1f))
                drawRect(
                    color = accentColor.copy(alpha = 0.13f),
                    topLeft = Offset(0f, fillTop),
                    size = Size(size.width, size.height - fillTop)
                )
            }
            if ((config.category == WidgetCategory.WEATHER_COMPACT || config.category == WidgetCategory.WEATHER_FORECAST || config.category == WidgetCategory.WEATHER_DIAL) &&
                config.animationsEnabled && !reducedMotion && live.weather is WeatherSnapshot.Ready
            ) {
                val wCode = live.weather.weatherCode
                if (wCode in 51..82) { // Animated rain/drizzle streaks
                    val drift = (animFrame.particlePhase * size.height * 0.6f)
                    for (i in 0..5) {
                        val rx = size.width * (0.14f + i * 0.15f)
                        val ry = (drift + i * 19f) % size.height
                        drawLine(accentColor.copy(alpha = 0.32f), Offset(rx, ry), Offset(rx - 4f, ry + 12f), strokeWidth = 2f, cap = StrokeCap.Round)
                    }
                } else if (wCode <= 1) { // Sun glow shimmer
                    drawCircle(accentColor.copy(alpha = 0.12f * animFrame.glowAlpha), radius = size.minDimension * 0.32f, center = Offset(size.width * 0.84f, size.height * 0.22f))
                }
            }
            if (animFrame.activeStyle == WidgetAnimationStyle.PARTICLE_SPARK && config.animationsEnabled && !reducedMotion) {
                for (i in 0..4) {
                    val ang = (animFrame.particlePhase * 360f + i * 72f) * PI / 180.0
                    val px = center.x + (cos(ang) * size.width * 0.38f).toFloat()
                    val py = center.y + (sin(ang) * size.height * 0.36f).toFloat()
                    drawCircle(glowColor.copy(alpha = 0.48f), radius = 3.2f, center = Offset(px, py))
                }
            }
        }
        Box(
            modifier = Modifier.fillMaxSize().padding(config.internalPaddingDp.coerceIn(8f, 28f).dp),
            contentAlignment = Alignment.Center
        ) {
        if (animFrame.showBackFace) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (config.animationStyle == WidgetAnimationStyle.VERTICAL_FLIP) rotationX = 180f else rotationY = 180f
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(config.name, color = accentColor, fontWeight = FontWeight.Bold, fontSize = (12 * scale).sp, maxLines = 1)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        config.customTextBackNote.ifBlank { "Battery ${live.battery.percentage}% • ${config.category.displayName}" },
                        color = textColor,
                        fontFamily = fontFamily,
                        fontSize = (11.5 * scale).sp,
                        textAlign = TextAlign.Center,
                        maxLines = 3
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Tap to flip back", color = subColor, fontSize = 9.5.sp)
                }
            }
            return@Box
        }
        when (config.category) {
            WidgetCategory.DIGITAL_MINIMAL -> DigitalClockPreview(nowMs, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, split = false)
            WidgetCategory.DIGITAL_EXPRESSIVE -> DigitalClockPreview(nowMs, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, split = true)
            WidgetCategory.DIGITAL_STACKED -> StackedClockPreview(nowMs, config, textColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.ANALOG_PIXEL -> AnalogClockPreview(nowMs, config.showSeconds, textColor, accentColor, subColor, isPetal = false, isDotMatrix = false)
            WidgetCategory.ANALOG_PETAL -> AnalogClockPreview(nowMs, config.showSeconds, textColor, accentColor, subColor, isPetal = true, isDotMatrix = false)
            WidgetCategory.ANALOG_DOT_MATRIX -> AnalogClockPreview(nowMs, config.showSeconds, textColor, accentColor, subColor, isPetal = false, isDotMatrix = true)
            WidgetCategory.ANALOG_3D -> Analog3DClockPreview(nowMs, config, animFrame, textColor, accentColor, subColor)
            WidgetCategory.DIGITAL_FLIP -> FlipClockPreview(nowMs, config, textColor, subColor, accentColor, fontFamily, scale)
            WidgetCategory.WORLD_CLOCK -> WorldClockPreview(nowMs, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale)
            WidgetCategory.WEATHER_DIAL -> WeatherDialPreview(live.weather, config, animFrame, textColor, subColor, accentColor, fontFamily, fontWeight, scale)
            WidgetCategory.COMPASS_MINIMAL -> CompassMinimalPreview(live, animFrame, textColor, accentColor, subColor, fontFamily, fontWeight, scale)
            WidgetCategory.COMPASS_DIGITAL -> CompassDigitalPreview(live, config, animFrame, textColor, accentColor, subColor, fontFamily, fontWeight, scale)
            WidgetCategory.BATTERY_ROTATING_DIAL -> BatteryRotatingDialPreview(live, animFrame, textColor, accentColor, subColor, fontFamily, fontWeight, scale)
            WidgetCategory.CUSTOM_TEXT -> CustomTextPreview(config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.APP_SHORTCUTS -> AppShortcutsPreview(config, textColor, subColor, accentColor, fontFamily, scale)
            WidgetCategory.DATE_PILL -> DatePillPreview(nowMs, config, textColor, accentColor, fontFamily, fontWeight, scale, textAlign)
            WidgetCategory.CALENDAR_AGENDA -> CalendarAgendaPreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.CALENDAR_MONTH -> CalendarMonthPreview(nowMs, live, textColor, subColor, accentColor, fontFamily)
            WidgetCategory.WEATHER_COMPACT -> WeatherPreview(live.weather, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, wide = false, onRefresh = onRefreshWeather)
            WidgetCategory.WEATHER_FORECAST -> WeatherPreview(live.weather, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, wide = true, onRefresh = onRefreshWeather)
            WidgetCategory.BATTERY_RING -> BatteryPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, pill = false)
            WidgetCategory.BATTERY_PILL -> BatteryPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, pill = true)
            WidgetCategory.SYSTEM_STORAGE_RAM -> SystemTelemetryPreview(live, config.iconStyle, config.layoutMode, textColor, subColor, accentColor, fontFamily, fontWeight, scale)
            WidgetCategory.SYSTEM_SCREEN_TIME -> ScreenTimePreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.SEARCH_BAR -> SearchBarPreview(config.iconStyle, textColor, subColor, accentColor, fontFamily, scale)
            WidgetCategory.MUSIC_PLAYER -> MusicPlayerPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, onMediaAction)
            WidgetCategory.QUICK_SETTINGS -> QuickTogglesPreview(config.iconStyle, textColor, accentColor, fontFamily, scale)
            WidgetCategory.CONTACT_SHORTCUT -> ContactShortcutPreview(config, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale)
            WidgetCategory.PHOTO_FRAME -> PhotoFramePreview(config, textColor, subColor, accentColor)
            WidgetCategory.PEDOMETER -> PedometerPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.COMPASS -> CompassPreview(live, config.layoutMode, textColor, accentColor, subColor, fontFamily, fontWeight, scale)
            WidgetCategory.LOCATION_STATUS -> LocationPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.QUOTES_FACTS -> QuotesPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, onNextQuote)
            WidgetCategory.MINI_GAME_TTT -> TicTacToePreview(live, textColor, subColor, accentColor, onTicTacToeCell, onResetTicTacToe)
            WidgetCategory.ADAPTIVE_ROUTINE -> AdaptiveRoutinePreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.SMART_STACK -> SmartStackPreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, onShiftStack)
            WidgetCategory.NETWORK_DASHBOARD -> NetworkDashboardPreview(live, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
            WidgetCategory.HABIT_NOTE -> HabitNotePreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, onToggleHabit)
            WidgetCategory.TODO_LIST -> TodoListPreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, onToggleTodoTask)
            WidgetCategory.WATER_TRACKER -> WaterTrackerPreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, onAddWater)
            WidgetCategory.BLUETOOTH_BATTERY -> BluetoothBatteryPreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale)
            WidgetCategory.FOCUS_TIMER -> FocusTimerPreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, onFocusAction)
            WidgetCategory.COUNTDOWN -> CountdownPreview(nowMs, config, live, textColor, subColor, iconColor, fontFamily, fontWeight, scale, horizAlign, onNextCountdown)
        }
        }
    }
}

@Composable
private fun StyledBadgeIcon(
    icon: ImageVector,
    iconStyle: WidgetIconStyle,
    accent: Color,
    textColor: Color,
    sizeDp: Int = 18
) {
    when (iconStyle) {
        WidgetIconStyle.FILLED -> Box(
            modifier = Modifier.size((sizeDp + 10).dp).clip(CircleShape).background(accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.Black.copy(alpha = 0.85f), modifier = Modifier.size(sizeDp.dp))
        }
        WidgetIconStyle.TONAL_BADGE -> Box(
            modifier = Modifier.size((sizeDp + 10).dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(sizeDp.dp))
        }
        WidgetIconStyle.OUTLINED -> Box(
            modifier = Modifier.size((sizeDp + 10).dp).clip(RoundedCornerShape(10.dp)).border(1.2.dp, accent, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(sizeDp.dp))
        }
    }
}

@Composable
private fun DigitalClockPreview(
    nowMs: Long,
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal,
    split: Boolean
) {
    val pattern = when {
        config.use24Hour && config.showSeconds -> "HH:mm:ss"
        config.use24Hour -> "HH:mm"
        config.showSeconds -> "hh:mm:ss a"
        else -> "hh:mm"
    }
    val now = Date(nowMs)
    val timeStr = SimpleDateFormat(pattern, Locale.getDefault()).format(now)
    val dateStr = SimpleDateFormat(config.dateFormat.pattern, Locale.getDefault()).format(now)

    if (split || config.layoutMode == WidgetLayoutMode.SPLIT) {
        val parts = SimpleDateFormat(if (config.use24Hour) "HH:mm" else "hh:mm", Locale.getDefault()).format(now).split(":")
        val secStr = if (config.showSeconds) SimpleDateFormat(":ss", Locale.getDefault()).format(now) else ""
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(parts.getOrElse(0) { "12" }, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (36 * scale).sp)
                Text(":", color = accentColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (34 * scale).sp)
                Text(parts.getOrElse(1) { "00" }, color = accentColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (36 * scale).sp)
                if (secStr.isNotEmpty()) {
                    Text(secStr, color = subColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (18 * scale).sp)
                }
            }
            Text(dateStr, color = subColor, fontFamily = fontFamily, fontSize = (12 * scale).sp, maxLines = 1)
        }
    } else if (config.layoutMode == WidgetLayoutMode.COMPACT) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(timeStr, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (26 * scale).sp, maxLines = 1)
            Spacer(Modifier.width(8.dp))
            Text(dateStr, color = accentColor, fontFamily = fontFamily, fontSize = (11.5 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        val sizeSp = if (config.layoutMode == WidgetLayoutMode.EXPRESSIVE) 36 * scale else 30 * scale
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
            Text(timeStr, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = sizeSp.sp, maxLines = 1)
            Text(dateStr, color = accentColor, fontFamily = fontFamily, fontSize = (12.5 * scale).sp, maxLines = 1)
        }
    }
}

@Composable
private fun StackedClockPreview(
    nowMs: Long,
    config: WidgetConfig,
    textColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    val d = Date(nowMs)
    val hh = SimpleDateFormat(if (config.use24Hour) "HH" else "hh", Locale.getDefault()).format(d)
    val mm = SimpleDateFormat("mm", Locale.getDefault()).format(d)
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
        Text(hh, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (32 * scale).sp, lineHeight = (33 * scale).sp)
        Text(mm, color = accentColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (32 * scale).sp, lineHeight = (33 * scale).sp)
    }
}

@Composable
private fun AnalogClockPreview(
    nowMs: Long,
    showSeconds: Boolean,
    textColor: Color,
    accentColor: Color,
    subColor: Color,
    isPetal: Boolean,
    isDotMatrix: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize().aspectRatio(1f)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f - 4f

        if (isPetal) {
            val path = Path()
            val lobes = 10
            val steps = 120
            for (i in 0..steps) {
                val theta = (i.toDouble() / steps.toDouble()) * 2.0 * PI
                val rad = r * 0.90f + r * 0.08f * cos(lobes * theta).toFloat()
                val x = cx + (rad * cos(theta)).toFloat()
                val y = cy + (rad * sin(theta)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = accentColor.copy(alpha = 0.25f))
            drawPath(path, color = accentColor, style = Stroke(width = 3f))
        } else if (isDotMatrix) {
            for (i in 0 until 24) {
                val a = (i * 15.0 - 90.0) * PI / 180.0
                val isQuarter = i % 6 == 0
                drawCircle(
                    color = if (isQuarter) accentColor else subColor.copy(alpha = 0.5f),
                    radius = if (isQuarter) 4.5f else 2.4f,
                    center = Offset(cx + (cos(a) * r * 0.85f).toFloat(), cy + (sin(a) * r * 0.85f).toFloat())
                )
            }
        } else {
            drawCircle(color = accentColor.copy(alpha = 0.35f), radius = r, style = Stroke(width = 3f))
            for (i in 0 until 12) {
                val a = (i * 30.0 - 90.0) * PI / 180.0
                val major = i % 3 == 0
                drawLine(
                    color = if (major) accentColor else subColor,
                    start = Offset(cx + (cos(a) * r * 0.78f).toFloat(), cy + (sin(a) * r * 0.78f).toFloat()),
                    end = Offset(cx + (cos(a) * r * 0.92f).toFloat(), cy + (sin(a) * r * 0.92f).toFloat()),
                    strokeWidth = if (major) 4f else 2f,
                    cap = StrokeCap.Round
                )
            }
        }

        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val hAngle = (((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) * 30f) - 90f) * PI / 180.0
        val mAngle = ((cal.get(Calendar.MINUTE) * 6f) - 90f) * PI / 180.0
        drawLine(textColor, Offset(cx, cy), Offset(cx + (cos(hAngle) * r * 0.48f).toFloat(), cy + (sin(hAngle) * r * 0.48f).toFloat()), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(accentColor, Offset(cx, cy), Offset(cx + (cos(mAngle) * r * 0.72f).toFloat(), cy + (sin(mAngle) * r * 0.72f).toFloat()), strokeWidth = 4f, cap = StrokeCap.Round)
        if (showSeconds) {
            val sAngle = ((cal.get(Calendar.SECOND) * 6f) - 90f) * PI / 180.0
            drawLine(accentColor.copy(alpha = 0.85f), Offset(cx, cy), Offset(cx + (cos(sAngle) * r * 0.78f).toFloat(), cy + (sin(sAngle) * r * 0.78f).toFloat()), strokeWidth = 2f, cap = StrokeCap.Round)
        }
        drawCircle(accentColor, radius = 5.5f, center = Offset(cx, cy))
    }
}

@Composable
private fun DatePillPreview(
    nowMs: Long,
    config: WidgetConfig,
    textColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    textAlign: TextAlign
) {
    val d = Date(nowMs)
    val day = SimpleDateFormat("EEEE", Locale.getDefault()).format(d).uppercase()
    val dateStr = SimpleDateFormat(config.dateFormat.pattern, Locale.getDefault()).format(d)
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
            Text(day, color = accentColor, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (11 * scale).sp, textAlign = textAlign, modifier = Modifier.fillMaxWidth())
            Text(dateStr, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (18 * scale).sp, textAlign = textAlign, maxLines = 1, modifier = Modifier.fillMaxWidth())
        }
        if (config.layoutMode != WidgetLayoutMode.COMPACT) {
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.clip(CircleShape).background(accentColor.copy(alpha = 0.2f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(SimpleDateFormat("dd", Locale.getDefault()).format(d), color = accentColor, fontWeight = FontWeight.Bold, fontSize = (17 * scale).sp)
            }
        }
    }
}

@Composable
private fun CalendarAgendaPreview(
    nowMs: Long,
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    val header = SimpleDateFormat(config.dateFormat.pattern, Locale.getDefault()).format(Date(nowMs))
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
        Text(header, color = accentColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (13 * scale).sp)
        Spacer(Modifier.height(4.dp))
        when {
            !live.calendar.hasPermission -> Text("Grant Calendar access to view events", color = subColor, fontFamily = fontFamily, fontSize = (11.5 * scale).sp, maxLines = 2)
            live.calendar.events.isEmpty() -> Text("No upcoming events in 7 days", color = subColor, fontFamily = fontFamily, fontSize = (12 * scale).sp)
            else -> live.calendar.events.take(2).forEach { ev ->
                val timeStr = if (ev.isAllDay) {
                    ev.timeLabel
                } else {
                    val fmt = if (config.use24Hour) "EEE HH:mm" else "EEE h:mm a"
                    SimpleDateFormat(fmt, Locale.getDefault()).format(Date(ev.beginMillis))
                }
                Text("• ${ev.title} ($timeStr)", color = textColor, fontFamily = fontFamily, fontSize = (12 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CalendarMonthPreview(
    nowMs: Long,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily
) {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
    val today = cal.get(Calendar.DAY_OF_MONTH)
    val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val first = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    val lead = (first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Text(SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time), color = textColor, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                Text(it, color = subColor, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        val rows = ((lead + days + 6) / 7).coerceAtMost(6)
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val dNum = r * 7 + c - lead + 1
                    val valid = dNum in 1..days
                    val isToday = valid && dNum == today
                    Box(
                        modifier = Modifier.weight(1f).clip(CircleShape).background(if (isToday) accentColor.copy(alpha = 0.25f) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (valid) "$dNum" else "", color = if (isToday) accentColor else textColor, fontSize = 10.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        if (live.calendar.hasPermission && live.calendar.events.isNotEmpty()) {
            Text("Next: ${live.calendar.events.first().title}", color = accentColor, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WeatherPreview(
    weather: WeatherSnapshot,
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal,
    wide: Boolean,
    onRefresh: (() -> Unit)?
) {
    when (weather) {
        is WeatherSnapshot.Ready -> {
            val unit = if (config.weatherUseCelsius) "°C" else "°F"
            val tVal = if (config.weatherUseCelsius) weather.tempCelsius.roundToInt() else ((weather.tempCelsius * 9 / 5) + 32).roundToInt()
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    StyledBadgeIcon(
                        icon = if (weather.weatherCode <= 1) Icons.Rounded.WbSunny else Icons.Rounded.Cloud,
                        iconStyle = config.iconStyle,
                        accent = accentColor,
                        textColor = textColor,
                        sizeDp = 18
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(weather.locationName, color = subColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1)
                        Text("$tVal$unit", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (24 * scale).sp)
                        val aqiPart = if (weather.aqiUs != null) " • AQI ${weather.aqiUs}" else ""
                        Text("${weather.conditionLabel} • ${weather.humidityPercent}%$aqiPart", color = accentColor, fontFamily = fontFamily, fontSize = (10.5 * scale).sp, maxLines = 1)
                    }
                    if (onRefresh != null) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = accentColor, modifier = Modifier.size(20.dp).clickable(onClick = onRefresh))
                    }
                }
                if (wide && config.layoutMode != WidgetLayoutMode.COMPACT) {
                    if (weather.hourlyForecast.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            weather.hourlyForecast.take(4).forEach { hr ->
                                val ht = if (config.weatherUseCelsius) hr.tempCelsius.roundToInt() else ((hr.tempCelsius * 9 / 5) + 32).roundToInt()
                                Text("${hr.hourLabel} $ht°", color = subColor, fontSize = (9.5 * scale).sp)
                            }
                        }
                    }
                    if (weather.dailyForecast.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            weather.dailyForecast.take(4).forEach { day ->
                                val hi = if (config.weatherUseCelsius) day.highCelsius.roundToInt() else ((day.highCelsius * 9 / 5) + 32).roundToInt()
                                Text("${day.dayLabel} $hi°", color = textColor, fontSize = (10 * scale).sp)
                            }
                        }
                    }
                    if (weather.sunriseLabel.isNotBlank() && weather.sunsetLabel.isNotBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text("☀ ${weather.sunriseLabel}  •  ☾ ${weather.sunsetLabel}", color = subColor, fontSize = (9.5 * scale).sp)
                    }
                }
            }
        }
        WeatherSnapshot.Loading -> Text("Fetching Open-Meteo weather…", color = accentColor, fontFamily = fontFamily, fontSize = (12 * scale).sp)
        is WeatherSnapshot.Error -> Text(weather.message, color = subColor, fontFamily = fontFamily, fontSize = (11.5 * scale).sp, maxLines = 2)
        WeatherSnapshot.Unconfigured -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
            Text("Set Weather City / GPS", color = textColor, fontWeight = FontWeight.Bold, fontSize = (13.5 * scale).sp)
            Text("Powered by HTTPS Open-Meteo", color = subColor, fontSize = (11 * scale).sp)
        }
    }
}

@Composable
private fun BatteryPreview(
    live: LiveSystemSnapshot,
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal,
    pill: Boolean
) {
    val b = live.battery
    if (pill) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StyledBadgeIcon(
                    icon = if (b.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    iconStyle = iconStyle,
                    accent = accentColor,
                    textColor = textColor,
                    sizeDp = 16
                )
                Spacer(Modifier.width(8.dp))
                Text("${b.percentage}% • ${b.chargingSource}", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (15 * scale).sp, modifier = Modifier.weight(1f))
                Text("${b.temperatureC}°C", color = subColor, fontSize = (11.5 * scale).sp)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (b.percentage.coerceIn(0, 100) / 100f) },
                color = accentColor,
                trackColor = accentColor.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize(0.88f).aspectRatio(1f)) {
                drawArc(accentColor.copy(alpha = 0.2f), -90f, 360f, false, style = Stroke(12f, cap = StrokeCap.Round))
                drawArc(accentColor, -90f, (b.percentage.coerceIn(0, 100) / 100f) * 360f, false, style = Stroke(12f, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${b.percentage}%", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (19 * scale).sp)
                Text(if (b.isCharging) "Charging" else "${b.temperatureC}°C", color = accentColor, fontSize = (10 * scale).sp)
            }
        }
    }
}

@Composable
private fun SystemTelemetryPreview(
    live: LiveSystemSnapshot,
    iconStyle: WidgetIconStyle,
    layoutMode: WidgetLayoutMode,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    val d = live.device
    if (layoutMode == WidgetLayoutMode.COMPACT) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            StyledBadgeIcon(Icons.Rounded.Memory, iconStyle, accentColor, textColor, 16)
            Spacer(Modifier.width(8.dp))
            Text(
                "${d.usedRamMb}/${d.totalRamMb}MB • ${String.format(Locale.US, "%.1fGB free", d.freeStorageGb)}",
                color = textColor,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = (11.5 * scale).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            StyledBadgeIcon(Icons.Rounded.Memory, iconStyle, accentColor, textColor, 18)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(d.deviceModel, color = accentColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (13 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("RAM: ${d.usedRamMb} / ${d.totalRamMb} MB", color = textColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1)
                Text(String.format(Locale.US, "Storage Free: %.1f / %.1f GB", d.freeStorageGb, d.totalStorageGb), color = subColor, fontFamily = fontFamily, fontSize = (10.5 * scale).sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ScreenTimePreview(
    live: LiveSystemSnapshot,
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
        StyledBadgeIcon(Icons.Rounded.ScreenLockPortrait, iconStyle, accentColor, textColor, 16)
        Spacer(Modifier.height(4.dp))
        if (!live.screenTime.hasPermission) {
            Text("Usage Access", color = textColor, fontWeight = fontWeight, fontSize = (12.5 * scale).sp)
            Text("Enable in Settings", color = subColor, fontSize = (10 * scale).sp)
        } else {
            val h = live.screenTime.totalMinutesToday / 60
            val m = live.screenTime.totalMinutesToday % 60
            Text("${h}h ${m}m", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (20 * scale).sp)
            if (live.screenTime.topAppName.isNotBlank()) {
                Text(live.screenTime.topAppName, color = accentColor, fontSize = (10.5 * scale).sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SearchBarPreview(
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    scale: Float
) {
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        StyledBadgeIcon(Icons.Rounded.Search, iconStyle, accentColor, textColor, 18)
        Spacer(Modifier.width(10.dp))
        Text("Search Google / Web…", color = subColor, fontFamily = fontFamily, fontSize = (13.5 * scale).sp, modifier = Modifier.weight(1f), maxLines = 1)
        Icon(Icons.Rounded.Mic, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun MusicPlayerPreview(
    live: LiveSystemSnapshot,
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    onMediaAction: ((String) -> Unit)?
) {
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        StyledBadgeIcon(Icons.Rounded.MusicNote, iconStyle, accentColor, textColor, 20)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(live.media.title, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (13.5 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(live.media.artist, color = subColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = textColor, modifier = Modifier.size(24.dp).clickable { onMediaAction?.invoke("prev") })
        Spacer(Modifier.width(6.dp))
        Icon(if (live.media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = accentColor, modifier = Modifier.size(28.dp).clickable { onMediaAction?.invoke("toggle") })
        Spacer(Modifier.width(6.dp))
        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = textColor, modifier = Modifier.size(24.dp).clickable { onMediaAction?.invoke("next") })
    }
}

@Composable
private fun QuickTogglesPreview(
    iconStyle: WidgetIconStyle,
    textColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    scale: Float
) {
    val items = listOf(
        Icons.Rounded.Wifi to "Wi-Fi",
        Icons.Rounded.Bluetooth to "Bluetooth",
        Icons.Rounded.Tune to "Sound",
        Icons.Rounded.Brightness6 to "Display"
    )
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (ic, lbl) ->
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(accentColor.copy(alpha = 0.14f)).padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StyledBadgeIcon(ic, iconStyle, accentColor, textColor, 15)
                Spacer(Modifier.height(4.dp))
                Text(lbl, color = textColor, fontFamily = fontFamily, fontSize = (9.5 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ContactShortcutPreview(
    config: WidgetConfig,
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        StyledBadgeIcon(Icons.Rounded.Person, iconStyle, accentColor, textColor, 20)
        Spacer(Modifier.height(6.dp))
        Text(config.contactName.ifBlank { "Pick Contact" }, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (12.5 * scale).sp, maxLines = 1)
        Text(if (config.contactPhone.isNotBlank()) config.contactPhone else "Quick Dial", color = subColor, fontSize = (10 * scale).sp, maxLines = 1)
    }
}

@Composable
private fun PhotoFramePreview(
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color
) {
    val context = LocalContext.current
    var bmp by remember(config.photoUri) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(config.photoUri) {
        bmp = withContext(Dispatchers.IO) {
            if (config.photoUri.isBlank()) return@withContext null
            runCatching {
                val u = Uri.parse(config.photoUri)
                if (u.scheme != "content" && u.scheme != "android.resource") return@runCatching null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (bounds.outWidth / sample > 400 || bounds.outHeight / sample > 400) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it, null, opts) }
            }.getOrNull()
        }
    }
    if (bmp != null) {
        Image(bitmap = bmp!!.asImageBitmap(), contentDescription = config.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    } else {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Photo, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
            Text("Choose Photo", color = textColor, fontSize = 12.sp)
            Text(config.shapeStyle.label, color = subColor, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PedometerPreview(
    live: LiveSystemSnapshot,
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    val p = live.pedometer
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
        StyledBadgeIcon(Icons.AutoMirrored.Rounded.DirectionsWalk, iconStyle, accentColor, textColor, 16)
        Spacer(Modifier.height(4.dp))
        when {
            !p.sensorAvailable -> Text("No Step Sensor", color = subColor, fontSize = (11.5 * scale).sp)
            !p.hasPermission -> Text("Grant Activity", color = textColor, fontWeight = fontWeight, fontSize = (12.5 * scale).sp)
            else -> {
                Text("${p.steps}", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (20 * scale).sp)
                Text("/ ${p.goalSteps} steps", color = subColor, fontSize = (10 * scale).sp)
            }
        }
    }
}

@Composable
private fun CompassPreview(
    live: LiveSystemSnapshot,
    layoutMode: WidgetLayoutMode,
    textColor: Color,
    accentColor: Color,
    subColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    val c = live.compass
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Canvas(modifier = Modifier.size(if (layoutMode == WidgetLayoutMode.COMPACT) 34.dp else 44.dp)) {
            drawCircle(subColor.copy(alpha = 0.35f), style = Stroke(3f))
            rotate(-c.azimuthDegrees) {
                val ptr = Path().apply {
                    moveTo(center.x, 4f)
                    lineTo(center.x - 6f, center.y)
                    lineTo(center.x + 6f, center.y)
                    close()
                }
                drawPath(ptr, accentColor)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(if (c.sensorAvailable) "${c.azimuthDegrees.roundToInt()}° ${c.cardinal}" else "N/A", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (16 * scale).sp)
            if (layoutMode != WidgetLayoutMode.COMPACT) {
                Text(c.accuracyLabel, color = accentColor, fontSize = (10.5 * scale).sp)
            }
        }
    }
}

@Composable
private fun LocationPreview(
    live: LiveSystemSnapshot,
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
        StyledBadgeIcon(Icons.Rounded.LocationOn, iconStyle, accentColor, textColor, 18)
        Spacer(Modifier.height(4.dp))
        Text(live.location.locality, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (13 * scale).sp, maxLines = 1, textAlign = TextAlign.Center)
        if (live.location.coordinatesLabel.isNotBlank()) {
            Text(live.location.coordinatesLabel, color = subColor, fontSize = (10 * scale).sp)
        }
    }
}

@Composable
private fun QuotesPreview(
    live: LiveSystemSnapshot,
    iconStyle: WidgetIconStyle,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal,
    onNextQuote: (() -> Unit)?
) {
    Column(
        modifier = Modifier.fillMaxSize().then(if (onNextQuote != null) Modifier.clickable(onClick = onNextQuote) else Modifier),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = horizAlign
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StyledBadgeIcon(Icons.Rounded.FormatQuote, iconStyle, accentColor, textColor, 14)
            Text(live.quote.kind.uppercase(), color = accentColor, fontWeight = FontWeight.Bold, fontSize = (10 * scale).sp)
        }
        Spacer(Modifier.height(4.dp))
        Text("“${live.quote.text}”", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (12.5 * scale).sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(3.dp))
        Text("— ${live.quote.author}", color = subColor, fontSize = (10.5 * scale).sp)
    }
}

@Composable
private fun TicTacToePreview(
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    onCellClick: ((Int) -> Unit)?,
    onReset: (() -> Unit)?
) {
    val g = live.ticTacToe
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when (g.winner) {
                    "" -> "Turn: ${g.nextTurn}"
                    "DRAW" -> "Draw!"
                    else -> "${g.winner} Wins!"
                },
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            if (onReset != null) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset game", tint = subColor, modifier = Modifier.size(18.dp).clickable(onClick = onReset))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val ch = g.cellAt(idx)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(accentColor.copy(alpha = 0.14f))
                                .clickable { onCellClick?.invoke(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ch.toString().trim(), color = if (ch == 'X') accentColor else textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptiveRoutinePreview(
    nowMs: Long,
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    val state = AdaptiveRoutineEngine.evaluate(config, live, nowMs)
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        StyledBadgeIcon(Icons.Rounded.AutoAwesome, config.iconStyle, accentColor, textColor, 18)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), horizontalAlignment = horizAlign, verticalArrangement = Arrangement.Center) {
            Text(state.routineBadge, color = accentColor, fontWeight = FontWeight.Bold, fontSize = (10.5 * scale).sp, maxLines = 1)
            Text(state.headline, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (16 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (config.layoutMode != WidgetLayoutMode.COMPACT) {
                Text(state.detail, color = subColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun NetworkDashboardPreview(
    live: LiveSystemSnapshot,
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    val net = live.network
    val statusText = when {
        !net.isConnected -> "Offline • Check Wi-Fi or SIM"
        net.isValidated -> "${net.transportLabel} • Online"
        else -> "${net.transportLabel} • Connected"
    }
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        StyledBadgeIcon(Icons.Rounded.Wifi, config.iconStyle, accentColor, textColor, 18)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), horizontalAlignment = horizAlign, verticalArrangement = Arrangement.Center) {
            Text(statusText, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (14 * scale).sp, maxLines = 1)
            if (config.layoutMode != WidgetLayoutMode.COMPACT) {
                val speed = if (net.downstreamKbps > 0) "${net.downstreamKbps / 1000} Mbps" else if (net.isMetered) "Metered" else "Unmetered"
                Text("$speed • Bat ${live.battery.percentage}% • ${String.format(Locale.US, "%.1fGB", live.device.freeStorageGb)} free", color = subColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HabitNotePreview(
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    onToggleHabit: ((String) -> Unit)?
) {
    val items = live.habitNotes
    val completedFrac = if (items.isEmpty()) 0f else items.count { it.completedToday }.toFloat() / items.size.toFloat()
    val animatedHabitFrac by animateFloatAsState(targetValue = completedFrac, animationSpec = tween(420), label = "habitRing")
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(accentColor.copy(alpha = 0.22f), -90f, 360f, false, style = Stroke(3.2f, cap = StrokeCap.Round))
                    drawArc(accentColor, -90f, animatedHabitFrac * 360f, false, style = Stroke(3.2f, cap = StrokeCap.Round))
                }
            }
            Spacer(Modifier.width(7.dp))
            Text(config.name, color = accentColor, fontWeight = FontWeight.Bold, fontSize = (11.5 * scale).sp, modifier = Modifier.weight(1f), maxLines = 1)
            Text("${items.count { it.completedToday }}/${items.size}", color = subColor, fontSize = (10.5 * scale).sp)
        }
        Spacer(Modifier.height(4.dp))
        if (items.isEmpty()) {
            Text(config.noteBody, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (12 * scale).sp, maxLines = 2)
        } else {
            items.take(3).forEach { h ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable(enabled = onToggleHabit != null) { onToggleHabit?.invoke(h.id) }.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (h.completedToday) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = null,
                        tint = if (h.completedToday) accentColor else subColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${h.title}${if (h.streakCount > 0) " (${h.streakCount}d)" else ""}",
                        color = if (h.completedToday) accentColor else textColor,
                        fontFamily = fontFamily,
                        fontSize = (11.5 * scale).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartStackPreview(
    nowMs: Long,
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal,
    onShiftStack: ((Int, Int) -> Unit)?
) {
    val pages = remember(config.stackCategoriesCsv) { AdaptiveRoutineEngine.parseStackCategories(config.stackCategoriesCsv) }
    val idx = Math.floorMod(live.stackPageIndex, pages.size)
    val activeCat = pages[idx]

    Column(modifier = Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Previous Stack Card",
                tint = accentColor,
                modifier = Modifier.size(20.dp).clickable(enabled = onShiftStack != null) { onShiftStack?.invoke(-1, pages.size) }
            )
            Text(
                "${activeCat.displayName} (${idx + 1}/${pages.size})",
                color = subColor,
                fontFamily = fontFamily,
                fontSize = (10 * scale).sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next Stack Card",
                tint = accentColor,
                modifier = Modifier.size(20.dp).clickable(enabled = onShiftStack != null) { onShiftStack?.invoke(1, pages.size) }
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = activeCat,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                label = "stackCard"
            ) { cat ->
                when (cat) {
                    WidgetCategory.DIGITAL_MINIMAL -> DigitalClockPreview(nowMs, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, split = false)
                    WidgetCategory.DIGITAL_EXPRESSIVE -> DigitalClockPreview(nowMs, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, split = true)
                    WidgetCategory.WEATHER_COMPACT -> WeatherPreview(live.weather, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, wide = false, onRefresh = null)
                    WidgetCategory.WEATHER_FORECAST -> WeatherPreview(live.weather, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, wide = true, onRefresh = null)
                    WidgetCategory.BATTERY_RING -> BatteryPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, pill = false)
                    WidgetCategory.BATTERY_PILL -> BatteryPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, pill = true)
                    WidgetCategory.CALENDAR_AGENDA -> CalendarAgendaPreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
                    WidgetCategory.MUSIC_PLAYER -> MusicPlayerPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, null)
                    WidgetCategory.NETWORK_DASHBOARD -> NetworkDashboardPreview(live, config, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
                    WidgetCategory.ADAPTIVE_ROUTINE -> AdaptiveRoutinePreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign)
                    WidgetCategory.HABIT_NOTE -> HabitNotePreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, null)
                    WidgetCategory.TODO_LIST -> TodoListPreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, null)
                    WidgetCategory.WATER_TRACKER -> WaterTrackerPreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, null)
                    WidgetCategory.BLUETOOTH_BATTERY -> BluetoothBatteryPreview(config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale)
                    WidgetCategory.FOCUS_TIMER -> FocusTimerPreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, null)
                    WidgetCategory.COUNTDOWN -> CountdownPreview(nowMs, config, live, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, null)
                    else -> QuotesPreview(live, config.iconStyle, textColor, subColor, accentColor, fontFamily, fontWeight, scale, horizAlign, null)
                }
            }
        }
    }
}

@Composable
private fun TodoListPreview(
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    onToggleTask: ((String) -> Unit)?
) {
    val activeList = live.todoLists.firstOrNull { it.id == config.activeTodoListId } ?: live.todoLists.firstOrNull()
    val tasks = if (activeList != null) live.todoTasks.filter { it.listId == activeList.id } else live.todoTasks
    val done = tasks.count { it.isCompleted }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StyledBadgeIcon(Icons.Rounded.Checklist, config.iconStyle, accentColor, textColor, 14)
            Spacer(Modifier.width(6.dp))
            Text(activeList?.name ?: "Tasks", color = accentColor, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (11.5 * scale).sp, modifier = Modifier.weight(1f), maxLines = 1)
            Text("$done/${tasks.size}", color = subColor, fontSize = (10.5 * scale).sp)
        }
        Spacer(Modifier.height(4.dp))
        if (tasks.isEmpty()) {
            Text("Add tasks in Studio", color = subColor, fontFamily = fontFamily, fontSize = (11.5 * scale).sp)
        } else {
            tasks.sortedBy { it.isCompleted }.take(3).forEach { t ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable(enabled = onToggleTask != null) { onToggleTask?.invoke(t.id) }.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (t.isCompleted) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = null,
                        tint = if (t.isCompleted) accentColor else subColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(t.title, color = if (t.isCompleted) subColor else textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (11.5 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun WaterTrackerPreview(
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    onAddWater: ((Int) -> Unit)?
) {
    val w = live.waterIntake
    val pct = ((w.totalMl.toFloat() / w.goalMl.coerceAtLeast(250).toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    val animatedWaterProg by animateFloatAsState(
        targetValue = (w.totalMl.toFloat() / w.goalMl.coerceAtLeast(250).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "waterProg"
    )
    val label = if (w.unit.equals("oz", ignoreCase = true)) {
        "${(w.totalMl / 29.5735).roundToInt()} / ${(w.goalMl / 29.5735).roundToInt()} oz"
    } else {
        "${w.totalMl} / ${w.goalMl} ml"
    }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StyledBadgeIcon(Icons.Rounded.WaterDrop, config.iconStyle, accentColor, textColor, 16)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("Hydration ($pct%)", color = accentColor, fontWeight = FontWeight.Bold, fontSize = (10.5 * scale).sp)
                Text(label, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (14 * scale).sp, maxLines = 1)
            }
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { animatedWaterProg },
            color = accentColor,
            trackColor = accentColor.copy(alpha = 0.2f),
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
        )
        if (onAddWater != null) {
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(accentColor.copy(alpha = 0.18f)).clickable { onAddWater(250) }.padding(vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+250ml", color = accentColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(accentColor.copy(alpha = 0.14f)).clickable { onAddWater(500) }.padding(vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+500ml", color = textColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun BluetoothBatteryPreview(
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    val bt = live.bluetoothBattery
    val phone = live.battery
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StyledBadgeIcon(Icons.Rounded.Bluetooth, config.iconStyle, accentColor, textColor, 15)
            Spacer(Modifier.width(6.dp))
            Text("Phone ${phone.percentage}%${if (phone.isCharging) " ⚡" else ""}", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (13 * scale).sp, maxLines = 1)
        }
        Spacer(Modifier.height(4.dp))
        when {
            !bt.hasPermission -> Text("Bluetooth permission required in Troubleshooting", color = subColor, fontSize = (10.5 * scale).sp, maxLines = 2)
            !bt.bluetoothEnabled -> Text("Bluetooth is Off", color = subColor, fontSize = (10.5 * scale).sp)
            bt.devices.isEmpty() -> Text("No connected Bluetooth audio or watch", color = subColor, fontSize = (10.5 * scale).sp, maxLines = 2)
            else -> bt.devices.take(2).forEach { dev ->
                val pctStr = dev.batteryPercent?.let { "$it%" } ?: "Battery unavailable"
                Text("${dev.name} • $pctStr", color = accentColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun FocusTimerPreview(
    nowMs: Long,
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    onFocusAction: ((String) -> Unit)?
) {
    val f = live.focusSession
    val rem = f.currentRemainingSeconds(nowMs)
    val mins = rem / 60
    val secs = rem % 60
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StyledBadgeIcon(Icons.Rounded.Timer, config.iconStyle, accentColor, textColor, 14)
            Text("${if (f.isBreakMode) "Break" else "Focus"} • ${f.completedSessionsToday} done", color = subColor, fontSize = (10.5 * scale).sp)
        }
        Spacer(Modifier.height(2.dp))
        Text(String.format(Locale.US, "%02d:%02d", mins, secs), color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (24 * scale).sp)
        if (onFocusAction != null) {
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    if (f.isRunning) "Pause" else "Start",
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(accentColor.copy(alpha = 0.16f)).clickable { onFocusAction("toggle") }.padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Text(
                    if (f.isBreakMode) "Work" else "Break",
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(accentColor.copy(alpha = 0.12f)).clickable { onFocusAction("switch") }.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun CountdownPreview(
    nowMs: Long,
    config: WidgetConfig,
    live: LiveSystemSnapshot,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal,
    onNextCountdown: (() -> Unit)?
) {
    val items = live.countdowns
    Row(
        modifier = Modifier.fillMaxSize().then(if (onNextCountdown != null) Modifier.clickable(onClick = onNextCountdown) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StyledBadgeIcon(Icons.Rounded.Today, config.iconStyle, accentColor, textColor, 18)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), horizontalAlignment = horizAlign) {
            if (items.isEmpty()) {
                Text("Countdown", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (14 * scale).sp)
                Text("Add events in Studio", color = subColor, fontSize = (11 * scale).sp)
            } else {
                val safeIdx = Math.floorMod(live.countdownIndex, items.size)
                val item = items[safeIdx]
                val daysLeft = ((item.targetMillis - nowMs) / 86_400_000L).toInt()
                val label = when {
                    daysLeft > 0 -> "$daysLeft days left"
                    daysLeft == 0 -> "Today!"
                    else -> "${-daysLeft}d ago"
                }
                Text(item.title, color = subColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1)
                AnimatedContent(
                    targetState = label,
                    transitionSpec = {
                        (slideInVertically { -it / 2 } + fadeIn(tween(220))) togetherWith
                            (slideOutVertically { it / 2 } + fadeOut(tween(180)))
                    },
                    label = "countdownFlip"
                ) { animatedLabel ->
                    Text(animatedLabel, color = accentColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (18 * scale).sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun Analog3DClockPreview(
    nowMs: Long,
    config: WidgetConfig,
    frame: M3AnimationFrameState,
    textColor: Color,
    accentColor: Color,
    subColor: Color
) {
    val cal = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val density = androidx.compose.ui.platform.LocalDensity.current.density
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                cameraDistance = 10f * density
                rotationY = if (config.animationsEnabled) frame.flipYDeg + 10f else 0f
                rotationX = if (config.animationsEnabled) -6f else 0f
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.9f).aspectRatio(1f)) {
            val r = size.minDimension / 2f
            drawCircle(Color.Black.copy(alpha = 0.25f), radius = r, center = Offset(center.x + 3f, center.y + 5f))
            drawCircle(accentColor.copy(alpha = 0.16f), radius = r)
            drawCircle(accentColor, radius = r, style = Stroke(width = 4f))
            for (i in 0 until 12) {
                val ang = (i * 30.0 - 90.0) * PI / 180.0
                drawCircle(
                    color = if (i % 3 == 0) accentColor else subColor.copy(alpha = 0.65f),
                    radius = if (i % 3 == 0) 4f else 2f,
                    center = Offset(center.x + (cos(ang) * r * 0.84f).toFloat(), center.y + (sin(ang) * r * 0.84f).toFloat())
                )
            }
            val hrAng = (((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) * 30f) - 90f) * PI / 180.0
            val minAng = ((cal.get(Calendar.MINUTE) * 6f) - 90f) * PI / 180.0
            drawLine(textColor, center, Offset(center.x + (cos(hrAng) * r * 0.48f).toFloat(), center.y + (sin(hrAng) * r * 0.48f).toFloat()), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(accentColor, center, Offset(center.x + (cos(minAng) * r * 0.72f).toFloat(), center.y + (sin(minAng) * r * 0.72f).toFloat()), strokeWidth = 4f, cap = StrokeCap.Round)
            if (config.showSeconds) {
                val secAng = ((cal.get(Calendar.SECOND) * 6f) - 90f) * PI / 180.0
                drawLine(Color.White, center, Offset(center.x + (cos(secAng) * r * 0.80f).toFloat(), center.y + (sin(secAng) * r * 0.80f).toFloat()), strokeWidth = 2f, cap = StrokeCap.Round)
            }
            drawCircle(accentColor, radius = 5.5f)
        }
    }
}

@Composable
private fun FlipClockPreview(
    nowMs: Long,
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    scale: Float
) {
    val cal = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val hrVal = if (config.use24Hour) cal.get(Calendar.HOUR_OF_DAY) else cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
    val minVal = cal.get(Calendar.MINUTE)
    val hrStr = String.format(Locale.US, "%02d", hrVal)
    val minStr = String.format(Locale.US, "%02d", minVal)
    val secStr = String.format(Locale.US, "%02d", cal.get(Calendar.SECOND))

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(hrStr to textColor, minStr to accentColor).forEach { (numStr, fgCol) ->
                Box(
                    modifier = Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(14.dp)).background(accentColor.copy(alpha = 0.14f)).border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = numStr,
                        transitionSpec = {
                            (slideInVertically { -it } + fadeIn(tween(260))) togetherWith (slideOutVertically { it } + fadeOut(tween(200)))
                        },
                        label = "flipNum"
                    ) { target ->
                        Text(target, color = fgCol, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (28 * scale).sp)
                    }
                    Box(Modifier.fillMaxWidth().height(1.5.dp).background(Color.Black.copy(alpha = 0.25f)))
                }
            }
        }
        if (config.showSeconds || config.layoutMode != WidgetLayoutMode.COMPACT) {
            Spacer(Modifier.height(4.dp))
            Text(
                if (config.showSeconds) ":$secStr  •  ${SimpleDateFormat(config.dateFormat.pattern, Locale.getDefault()).format(Date(nowMs))}"
                else SimpleDateFormat(config.dateFormat.pattern, Locale.getDefault()).format(Date(nowMs)),
                color = subColor,
                fontFamily = fontFamily,
                fontSize = (10.5 * scale).sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WorldClockPreview(
    nowMs: Long,
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    val entries = remember(nowMs, config.worldClockZonesCsv, config.use24Hour) {
        WorldClockCatalog.evaluateZones(config.worldClockZonesCsv, config.use24Hour, nowMs)
    }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StyledBadgeIcon(Icons.Rounded.Public, config.iconStyle, accentColor, textColor, 14)
            Spacer(Modifier.width(6.dp))
            Text("World Time", color = accentColor, fontWeight = FontWeight.Bold, fontSize = (11 * scale).sp)
        }
        Spacer(Modifier.height(4.dp))
        entries.take(3).forEach { e ->
            Row(Modifier.fillMaxWidth().padding(vertical = 1.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${e.cityLabel} (${e.dayOffsetLabel})", color = subColor, fontFamily = fontFamily, fontSize = (11 * scale).sp, maxLines = 1, modifier = Modifier.weight(1f))
                Text(e.formattedTime, color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (12.5 * scale).sp)
            }
        }
    }
}

@Composable
private fun WeatherDialPreview(
    weather: WeatherSnapshot,
    config: WidgetConfig,
    frame: M3AnimationFrameState,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize(0.9f).aspectRatio(1f)) {
            drawCircle(accentColor.copy(alpha = 0.2f), style = Stroke(10f))
            val sweep = if (weather is WeatherSnapshot.Ready) (weather.humidityPercent.coerceIn(0, 100) / 100f) * 280f else 120f
            drawArc(accentColor, startAngle = 130f, sweepAngle = sweep, useCenter = false, style = Stroke(10f, cap = StrokeCap.Round))
            rotate(frame.dialRotationDeg) {
                drawCircle(textColor, radius = 5f, center = Offset(center.x, 8f))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (weather is WeatherSnapshot.Ready) {
                val unit = if (config.weatherUseCelsius) "°C" else "°F"
                val temp = if (config.weatherUseCelsius) weather.tempCelsius.roundToInt() else ((weather.tempCelsius * 9 / 5) + 32).roundToInt()
                Text("$temp$unit", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (18 * scale).sp)
                val subTxt = if (weather.sunriseLabel.isNotBlank()) "☀ ${weather.sunriseLabel}" else weather.conditionLabel
                Text(subTxt, color = accentColor, fontSize = (9.5 * scale).sp, maxLines = 1)
            } else {
                Text("Weather", color = textColor, fontWeight = FontWeight.Bold, fontSize = (12 * scale).sp)
                Text("Set City/GPS", color = subColor, fontSize = (9.5 * scale).sp)
            }
        }
    }
}

@Composable
private fun CompassMinimalPreview(
    live: LiveSystemSnapshot,
    frame: M3AnimationFrameState,
    textColor: Color,
    accentColor: Color,
    subColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    val c = live.compass
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize(0.88f).aspectRatio(1f)) {
            drawCircle(subColor.copy(alpha = 0.28f), style = Stroke(2.5f))
            rotate(-(c.azimuthDegrees + frame.dialRotationDeg * 0.08f)) {
                drawCircle(accentColor, radius = 5f, center = Offset(center.x, 6f))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (c.sensorAvailable) "${c.azimuthDegrees.roundToInt()}°" else "N/A", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (20 * scale).sp)
            Text(if (c.sensorAvailable) c.cardinal else "No Sensor", color = accentColor, fontWeight = FontWeight.Bold, fontSize = (12 * scale).sp)
        }
    }
}

@Composable
private fun CompassDigitalPreview(
    live: LiveSystemSnapshot,
    config: WidgetConfig,
    frame: M3AnimationFrameState,
    textColor: Color,
    accentColor: Color,
    subColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    val c = live.compass
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(44.dp)) {
            drawCircle(subColor.copy(alpha = 0.35f), style = Stroke(3f))
            rotate(-(c.azimuthDegrees + frame.dialRotationDeg * 0.05f)) {
                val ptr = Path().apply { moveTo(center.x, 4f); lineTo(center.x - 6f, center.y); lineTo(center.x + 6f, center.y); close() }
                drawPath(ptr, accentColor)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(if (c.sensorAvailable) "${c.azimuthDegrees.roundToInt()}° ${c.cardinal}" else "Sensor Unavailable", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (16 * scale).sp, maxLines = 1)
            Text(if (c.sensorAvailable) "${c.accuracyLabel} • Live Sensor" else "Magnetometer missing", color = accentColor, fontSize = (10.5 * scale).sp, maxLines = 1)
        }
    }
}

@Composable
private fun BatteryRotatingDialPreview(
    live: LiveSystemSnapshot,
    frame: M3AnimationFrameState,
    textColor: Color,
    accentColor: Color,
    subColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float
) {
    val b = live.battery
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize(0.9f).aspectRatio(1f)) {
            val r = size.minDimension / 2f
            val totalSegs = 24
            val litSegs = ((b.percentage.coerceIn(0, 100) / 100f) * totalSegs).roundToInt()
            rotate(if (b.isCharging) frame.dialRotationDeg else 0f) {
                for (i in 0 until totalSegs) {
                    val a = ((i * (360f / totalSegs)) - 90f) * PI / 180.0
                    drawLine(
                        color = if (i < litSegs) accentColor else subColor.copy(alpha = 0.25f),
                        start = Offset(center.x + (cos(a) * r * 0.78f).toFloat(), center.y + (sin(a) * r * 0.78f).toFloat()),
                        end = Offset(center.x + (cos(a) * r * 0.96f).toFloat(), center.y + (sin(a) * r * 0.96f).toFloat()),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${b.percentage}%", color = textColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (18 * scale).sp)
            Text(if (b.isCharging) "⚡ Charging" else "${b.temperatureC}°C", color = accentColor, fontSize = (10 * scale).sp)
        }
    }
}

@Composable
private fun CustomTextPreview(
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    scale: Float,
    horizAlign: Alignment.Horizontal
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = horizAlign) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StyledBadgeIcon(Icons.Rounded.TextFields, config.iconStyle, accentColor, textColor, 14)
            Text(config.customTextHeadline.ifBlank { config.name }, color = accentColor, fontFamily = fontFamily, fontWeight = fontWeight, fontSize = (14.5 * scale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(4.dp))
        Text(config.noteBody, color = textColor, fontFamily = fontFamily, fontSize = (12 * scale).sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppShortcutsPreview(
    config: WidgetConfig,
    textColor: Color,
    subColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    scale: Float
) {
    val pkgs = remember(config.shortcutPackagesCsv) {
        config.shortcutPackagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(4)
    }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            val slots = if (pkgs.isEmpty()) listOf("App 1", "App 2", "App 3", "App 4") else pkgs.map { it.substringAfterLast('.').replaceFirstChar { ch -> ch.uppercase() }.take(8) }
            slots.forEach { label ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StyledBadgeIcon(Icons.Rounded.Apps, config.iconStyle, accentColor, textColor, 16)
                    if (config.layoutMode != WidgetLayoutMode.COMPACT) {
                        Spacer(Modifier.height(3.dp))
                        Text(label, color = textColor, fontFamily = fontFamily, fontSize = (9.5 * scale).sp, maxLines = 1)
                    }
                }
            }
        }
    }
}
