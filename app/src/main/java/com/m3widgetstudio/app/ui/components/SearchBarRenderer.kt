package com.m3widgetstudio.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.GTranslate
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3widgetstudio.app.domain.model.SearchAnimationEffect
import com.m3widgetstudio.app.domain.model.SearchDesignPreset
import com.m3widgetstudio.app.domain.model.SearchIconPosition
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.SearchShapeOption
import com.m3widgetstudio.app.domain.model.SearchShortcutType
import com.m3widgetstudio.app.domain.model.SearchTextAlignment
import com.m3widgetstudio.app.domain.model.SearchWidgetConfig
import com.m3widgetstudio.app.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.sin

fun SearchShortcutType.iconVector(): ImageVector = when (this) {
    SearchShortcutType.VOICE -> Icons.Rounded.Mic
    SearchShortcutType.LENS -> Icons.Rounded.CenterFocusStrong
    SearchShortcutType.IMAGES -> Icons.Rounded.ImageSearch
    SearchShortcutType.TRANSLATE -> Icons.Rounded.GTranslate
    SearchShortcutType.MAPS -> Icons.Rounded.Map
    SearchShortcutType.YOUTUBE -> Icons.Rounded.PlayCircle
    SearchShortcutType.WEATHER -> Icons.Rounded.WbSunny
    SearchShortcutType.AI_ASSISTANT -> Icons.Rounded.AutoAwesome
    SearchShortcutType.QR_SCANNER -> Icons.Rounded.QrCodeScanner
}

@Composable
fun SearchBarPreviewCard(
    searchConfig: SearchWidgetConfig,
    fontFamily: FontFamily = FontFamily.SansSerif,
    fontScale: Float = 1f,
    reducedMotion: Boolean = false,
    previewAnimateInStudio: Boolean = false,
    onBarClick: (() -> Unit)? = null,
    onShortcutClick: ((SearchShortcutType) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var tapActive by remember { mutableStateOf(false) }

    val animEnabled = searchConfig.animsEnabled &&
        !reducedMotion &&
        searchConfig.animEffect != SearchAnimationEffect.NONE &&
        (!searchConfig.batteryFriendlyAnim || previewAnimateInStudio)

    val dur = (searchConfig.animDurationMs / searchConfig.animSpeed.coerceIn(0.4f, 2.2f))
        .toInt().coerceIn(500, 7000)

    val phase = if (animEnabled) {
        val inf = rememberInfiniteTransition(label = "search_bar_anim")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = dur, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        v
    } else 0f

    val intensity = searchConfig.animIntensity.coerceIn(0.1f, 1.0f)
    val signedPhase = if (searchConfig.animClockwise) phase else (1f - phase)

    val tapScale by animateFloatAsState(
        targetValue = if (tapActive && searchConfig.animEffect == SearchAnimationEffect.EXPAND_ON_TAP) 1.035f else 1f,
        animationSpec = tween(220),
        label = "expand_tap"
    )
    val tapFlip by animateFloatAsState(
        targetValue = if (tapActive && searchConfig.animEffect == SearchAnimationEffect.FLIP_3D) 180f else 0f,
        animationSpec = tween(420),
        label = "flip_3d"
    )

    val floatOffsetY = if (animEnabled && searchConfig.animEffect == SearchAnimationEffect.SUBTLE_FLOAT) {
        (sin(signedPhase * 2f * PI.toFloat()) * 4f * intensity)
    } else 0f

    val pulseScale = if (animEnabled && searchConfig.animEffect == SearchAnimationEffect.PULSE) {
        1f + (sin(signedPhase * 2f * PI.toFloat()) * 0.025f * intensity)
    } else 1f

    val bgBase = parseHexColor(searchConfig.bgColorHex, Color(0xFF2B2440))
    val gradStart = parseHexColor(searchConfig.gradientStartHex, bgBase)
    val gradEnd = parseHexColor(searchConfig.gradientEndHex, bgBase)
    val placeholderCol = parseHexColor(searchConfig.placeholderColorHex, Color(0xFFE6E0E9))
    val searchIconCol = parseHexColor(searchConfig.searchIconColorHex, Color(0xFFD0BCFF))
    val brandBadgeCol = parseHexColor(searchConfig.brandBadgeColorHex, searchIconCol)
    val micCol = parseHexColor(searchConfig.micColorHex, searchIconCol)
    val lensCol = parseHexColor(searchConfig.lensColorHex, searchIconCol)
    val borderBase = parseHexColor(searchConfig.borderColorHex, searchIconCol.copy(alpha = 0.45f))
    val glowCol = parseHexColor(searchConfig.glowColorHex, searchIconCol)

    val morphColor by animateColorAsState(
        targetValue = if (animEnabled && searchConfig.animEffect == SearchAnimationEffect.COLOR_MORPH && phase > 0.5f) {
            glowCol.copy(alpha = searchConfig.transparency)
        } else bgBase.copy(alpha = searchConfig.transparency),
        animationSpec = tween(600),
        label = "color_morph"
    )

    val preset = searchConfig.designPreset
    val cornerDp = searchConfig.effectiveCornerRadiusDp().dp
    val shape = RoundedCornerShape(cornerDp)
    val camDist = LocalDensity.current.density * 14f

    val isFloating3D = preset.hasElevatedShadowLip || preset == SearchDesignPreset.FLOATING_3D
    val isRetro = preset == SearchDesignPreset.RETRO_SEARCH
    val isShortcutsDeck = preset == SearchDesignPreset.LARGE_SHORTCUTS_DECK
    val isCompactOrb = searchConfig.shapeOption == SearchShapeOption.CIRCULAR_COMPACT ||
        preset == SearchDesignPreset.COMPACT_MINI

    val widthFrac = if (isCompactOrb) 0.72f * searchConfig.widthPercent else searchConfig.widthPercent
    val boxHeight = searchConfig.heightDp.dp

    val effectiveBorderWidth = if (searchConfig.borderThicknessDp > 0f) searchConfig.borderThicknessDp.dp else 0.dp
    val effectiveBorderColor = when {
        animEnabled && searchConfig.animEffect == SearchAnimationEffect.GLOWING_BORDER ->
            glowCol.copy(alpha = (0.45f + 0.55f * (0.5f + 0.5f * sin(signedPhase * 2f * PI.toFloat()))).coerceIn(0f, 1f))
        animEnabled && searchConfig.animEffect == SearchAnimationEffect.FOCUS_TRANSITION && tapActive ->
            glowCol
        else -> borderBase
    }

    val backgroundBrush: Brush? = when {
        preset.isHolographicEffect -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFEC4899).copy(alpha = searchConfig.transparency),
                Color(0xFF8B5CF6).copy(alpha = searchConfig.transparency),
                Color(0xFF06B6D4).copy(alpha = searchConfig.transparency),
                Color(0xFFF59E0B).copy(alpha = searchConfig.transparency)
            ),
            start = Offset(x = signedPhase * 220f, y = 0f),
            end = Offset(x = 380f + signedPhase * 220f, y = 180f)
        )
        searchConfig.gradientStartHex.isNotBlank() && searchConfig.gradientEndHex.isNotBlank() -> {
            val shift = if (animEnabled && (searchConfig.animEffect == SearchAnimationEffect.GRADIENT_FLOW ||
                    searchConfig.animEffect == SearchAnimationEffect.LIQUID_WAVE)) signedPhase * 240f else 0f
            Brush.linearGradient(
                colors = listOf(
                    gradStart.copy(alpha = searchConfig.transparency),
                    gradEnd.copy(alpha = searchConfig.transparency)
                ),
                start = Offset(x = shift, y = 0f),
                end = Offset(x = 400f + shift, y = 160f)
            )
        }
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxWidth(widthFrac.coerceIn(0.55f, 1.0f))
            .height(boxHeight)
            .graphicsLayer {
                translationY = floatOffsetY
                rotationY = tapFlip
                cameraDistance = camDist
            }
            .scale(tapScale * pulseScale)
            .semantics {
                contentDescription = "${preset.displayName}, ${searchConfig.searchProvider.displayName} search bar"
            }
    ) {
        // Retro offset drop shadow or 3D floating bottom lip
        if (isRetro) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 4.dp, y = 4.dp)
                    .clip(shape)
                    .background(borderBase.copy(alpha = 0.85f))
            )
        } else if (isFloating3D) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 5.dp)
                    .clip(shape)
                    .background(glowCol.copy(alpha = 0.35f))
            )
        }

        val shellModifier = Modifier
            .matchParentSize()
            .then(
                if (searchConfig.shadowElevationDp > 0f && !isRetro) {
                    Modifier.shadow(
                        elevation = searchConfig.shadowElevationDp.dp,
                        shape = shape,
                        ambientColor = glowCol,
                        spotColor = glowCol
                    )
                } else Modifier
            )
            .clip(shape)
            .then(
                if (backgroundBrush != null) Modifier.background(backgroundBrush)
                else Modifier.background(morphColor)
            )
            .then(
                if (effectiveBorderWidth > 0.dp && !preset.isMultiColorRing) {
                    Modifier.border(effectiveBorderWidth, effectiveBorderColor, shape)
                } else Modifier
            )
            .clickable {
                tapActive = !tapActive
                onBarClick?.invoke()
            }

        Box(modifier = shellModifier) {
            // Optional multi-color spectrum halo border
            if (preset.isMultiColorRing || preset == SearchDesignPreset.SPECTRUM_SEARCH) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokePx = searchConfig.borderThicknessDp.coerceAtLeast(1.5f).dp.toPx()
                    drawRoundRect(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFF4285F4),
                                Color(0xFFEA4335),
                                Color(0xFFFBBC05),
                                Color(0xFF34A853),
                                Color(0xFF4285F4)
                            )
                        ),
                        cornerRadius = CornerRadius(cornerDp.toPx(), cornerDp.toPx()),
                        style = Stroke(width = strokePx)
                    )
                }
            }

            // Glass / Shimmer / Liquid wave specular sheen overlay
            if (preset.isGlassEffect ||
                (animEnabled && (searchConfig.animEffect == SearchAnimationEffect.SHIMMER ||
                    searchConfig.animEffect == SearchAnimationEffect.LIQUID_WAVE))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val sheenStart = if (animEnabled && searchConfig.animEffect == SearchAnimationEffect.SHIMMER) {
                        size.width * (signedPhase * 1.4f - 0.3f)
                    } else 0f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.0f),
                                Color.White.copy(alpha = if (preset.isGlassEffect) 0.16f else 0.22f * intensity),
                                Color.White.copy(alpha = 0.0f)
                            ),
                            start = Offset(sheenStart, 0f),
                            end = Offset(sheenStart + size.width * 0.45f, size.height)
                        )
                    )
                }
            }

            // Neon double inner rim
            if (preset == SearchDesignPreset.NEON_CYBER) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(3.dp)
                        .border(0.7.dp, searchIconCol.copy(alpha = 0.45f), RoundedCornerShape((searchConfig.effectiveCornerRadiusDp() - 3f).coerceAtLeast(2f).dp))
                )
            }

            // Inner layout: single-tier bar or 2-tier shortcuts deck
            val padDp = searchConfig.internalPaddingDp.dp
            if (tapActive && searchConfig.animEffect == SearchAnimationEffect.FLIP_3D) {
                // Reverse face for 3D Flip effect preview
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .padding(horizontal = padDp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = searchIconCol, modifier = Modifier.size(18.dp))
                        Text(
                            "${searchConfig.searchProvider.displayName} Ready • Tap to search",
                            color = placeholderCol,
                            fontSize = (12.5f * fontScale).sp,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else if (isShortcutsDeck) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = padDp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    SearchPrimaryRow(
                        searchConfig = searchConfig,
                        fontFamily = fontFamily,
                        fontScale = fontScale,
                        placeholderCol = placeholderCol,
                        searchIconCol = searchIconCol,
                        brandBadgeCol = brandBadgeCol,
                        micCol = micCol,
                        lensCol = lensCol,
                        animEnabled = animEnabled,
                        signedPhase = signedPhase,
                        onBarClick = onBarClick,
                        onShortcutClick = onShortcutClick
                    )
                    // Horizontal divider rule + Shortcut tray
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(borderBase.copy(alpha = 0.35f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val chips = searchConfig.enabledShortcuts.ifEmpty {
                            listOf(SearchShortcutType.VOICE, SearchShortcutType.LENS, SearchShortcutType.IMAGES, SearchShortcutType.TRANSLATE)
                        }.take(4)
                        chips.forEach { shortcut ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = searchIconCol.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onShortcutClick?.invoke(shortcut) ?: onBarClick?.invoke()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        shortcut.iconVector(),
                                        contentDescription = shortcut.label,
                                        tint = searchIconCol,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        shortcut.shortLabel,
                                        color = placeholderCol,
                                        fontSize = (10.5f * fontScale).sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = padDp),
                    verticalArrangement = Arrangement.Center
                ) {
                    SearchPrimaryRow(
                        searchConfig = searchConfig,
                        fontFamily = fontFamily,
                        fontScale = fontScale,
                        placeholderCol = placeholderCol,
                        searchIconCol = searchIconCol,
                        brandBadgeCol = brandBadgeCol,
                        micCol = micCol,
                        lensCol = lensCol,
                        animEnabled = animEnabled,
                        signedPhase = signedPhase,
                        onBarClick = onBarClick,
                        onShortcutClick = onShortcutClick
                    )
                    if (preset == SearchDesignPreset.SPECTRUM_SEARCH) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            listOf(
                                Color(0xFF4285F4),
                                Color(0xFFEA4335),
                                Color(0xFFFBBC05),
                                Color(0xFF34A853)
                            ).forEach { dotCol ->
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(dotCol)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPrimaryRow(
    searchConfig: SearchWidgetConfig,
    fontFamily: FontFamily,
    fontScale: Float,
    placeholderCol: Color,
    searchIconCol: Color,
    brandBadgeCol: Color,
    micCol: Color,
    lensCol: Color,
    animEnabled: Boolean,
    signedPhase: Float,
    onBarClick: (() -> Unit)?,
    onShortcutClick: ((SearchShortcutType) -> Unit)?
) {
    val preset = searchConfig.designPreset
    val isCyber = preset == SearchDesignPreset.NEON_CYBER
    val isRetro = preset == SearchDesignPreset.RETRO_SEARCH
    val isMaterial = preset == SearchDesignPreset.MATERIAL_YOU || preset == SearchDesignPreset.SQUIRCLE_SEARCH
    val isAi = preset == SearchDesignPreset.FUTURISTIC_AI

    val searchIconSpin = if (animEnabled && searchConfig.animEffect == SearchAnimationEffect.SEARCH_ICON_ROTATION) {
        signedPhase * 360f
    } else 0f

    val micScale = if (animEnabled && searchConfig.animEffect == SearchAnimationEffect.MIC_PULSE) {
        1f + 0.18f * (0.5f + 0.5f * sin(signedPhase * 2f * PI.toFloat()))
    } else 1f

    val lensAlpha = if (animEnabled && searchConfig.animEffect == SearchAnimationEffect.LENS_HIGHLIGHT) {
        0.55f + 0.45f * (0.5f + 0.5f * sin(signedPhase * 2f * PI.toFloat()))
    } else 1f

    val effectiveFont = when {
        isCyber || isRetro -> FontFamily.Monospace
        preset == SearchDesignPreset.LUXURY_GOLD -> FontFamily.Serif
        else -> fontFamily
    }

    val textAlign = when (searchConfig.textAlignment) {
        SearchTextAlignment.START -> TextAlign.Start
        SearchTextAlignment.CENTER -> TextAlign.Center
        SearchTextAlignment.END -> TextAlign.End
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (searchConfig.showBrandBadge) {
            SearchProviderEmblem(
                provider = searchConfig.searchProvider,
                preset = preset,
                tint = brandBadgeCol,
                textOnBadge = if (preset == SearchDesignPreset.CLASSIC_G) Color.White else placeholderCol
            )
        }

        if (searchConfig.searchIconPosition == SearchIconPosition.START) {
            Box(
                modifier = if (isMaterial) {
                    Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(searchIconCol.copy(alpha = 0.18f))
                } else Modifier,
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isAi) Icons.Rounded.AutoAwesome else Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = searchIconCol,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(searchIconSpin)
                )
            }
        }

        Text(
            text = searchConfig.placeholderText,
            color = placeholderCol.copy(alpha = 0.88f),
            fontFamily = effectiveFont,
            fontWeight = if (isRetro || isCyber) FontWeight.Bold else FontWeight.Medium,
            fontSize = (if (preset == SearchDesignPreset.COMPACT_MINI) 12.5f else 13.5f * fontScale).sp,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (searchConfig.searchIconPosition == SearchIconPosition.END) {
            Icon(
                imageVector = if (isAi) Icons.Rounded.AutoAwesome else Icons.Rounded.Search,
                contentDescription = "Search",
                tint = searchIconCol,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(searchIconSpin)
            )
        }

        if (preset.hasInnerDivider && (searchConfig.showMic || searchConfig.showLens)) {
            Box(
                Modifier
                    .width(1.dp)
                    .height(20.dp)
                    .background(placeholderCol.copy(alpha = 0.28f))
            )
        }

        if (searchConfig.showMic) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .then(
                        if (isMaterial || isAi) Modifier.background(micCol.copy(alpha = 0.16f))
                        else Modifier
                    )
                    .clickable {
                        onShortcutClick?.invoke(SearchShortcutType.VOICE) ?: onBarClick?.invoke()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice Search",
                    tint = micCol,
                    modifier = Modifier
                        .size(19.dp)
                        .scale(micScale)
                )
            }
        }

        if (searchConfig.showLens) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .then(
                        if (isMaterial || isAi) Modifier.background(lensCol.copy(alpha = 0.16f))
                        else Modifier
                    )
                    .clickable {
                        onShortcutClick?.invoke(SearchShortcutType.LENS) ?: onBarClick?.invoke()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = "Visual Lens Search",
                    tint = lensCol.copy(alpha = lensAlpha),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchProviderEmblem(
    provider: SearchProvider,
    preset: SearchDesignPreset,
    tint: Color,
    textOnBadge: Color
) {
    if (provider == SearchProvider.GOOGLE && (preset == SearchDesignPreset.CLASSIC_G || preset == SearchDesignPreset.SPECTRUM_SEARCH)) {
        // Clean original multi-color chromatic ring badge representing web search without proprietary vector trademarks
        Box(
            modifier = Modifier.size(26.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 2.6.dp.toPx()
                val pad = stroke / 2f
                val sz = Size(size.width - stroke, size.height - stroke)
                drawArc(Color(0xFF4285F4), -35f, 105f, false, Offset(pad, pad), sz, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(Color(0xFF34A853), 70f, 95f, false, Offset(pad, pad), sz, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(Color(0xFFFBBC05), 165f, 90f, false, Offset(pad, pad), sz, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(Color(0xFFEA4335), 255f, 70f, false, Offset(pad, pad), sz, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            Text(
                text = "G",
                color = if (preset == SearchDesignPreset.CLASSIC_G) Color(0xFF4285F4) else textOnBadge,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(if (preset == SearchDesignPreset.SQUIRCLE_SEARCH || preset == SearchDesignPreset.RETRO_SEARCH) RoundedCornerShape(7.dp) else CircleShape)
                .background(tint.copy(alpha = 0.22f))
                .border(1.dp, tint.copy(alpha = 0.55f), if (preset == SearchDesignPreset.SQUIRCLE_SEARCH || preset == SearchDesignPreset.RETRO_SEARCH) RoundedCornerShape(7.dp) else CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = provider.badgeChar,
                color = tint,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
