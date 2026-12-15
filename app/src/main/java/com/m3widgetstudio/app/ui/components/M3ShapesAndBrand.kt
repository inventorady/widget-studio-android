package com.m3widgetstudio.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.CuratedWallpaperPalettes
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun WidgetConfig.toComposeShape(): Shape = when (shapeStyle) {
    WidgetShapeStyle.CIRCLE -> CircleShape
    WidgetShapeStyle.PILL -> RoundedCornerShape(percent = 50)
    WidgetShapeStyle.SQUIRCLE -> RoundedCornerShape((cornerRadiusDp * 1.35f).coerceIn(18f, 44f).dp)
    WidgetShapeStyle.ROUNDED -> RoundedCornerShape(cornerRadiusDp.coerceIn(0f, 36f).dp)
    WidgetShapeStyle.PETAL -> scallopedShape(lobes = 10, depth = 0.09f)
    WidgetShapeStyle.CLOVER -> scallopedShape(lobes = 4, depth = 0.14f)
}

fun scallopedShape(lobes: Int, depth: Float): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rBase = min(cx, cy) * (1f - depth)
    val amp = min(cx, cy) * depth
    val steps = lobes * 18
    for (i in 0..steps) {
        val theta = (i.toDouble() / steps.toDouble()) * 2.0 * PI
        val r = rBase + amp * cos(lobes * theta).toFloat()
        val x = cx + (r * cos(theta)).toFloat()
        val y = cy + (r * sin(theta)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
fun M3BrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = Color(0xFF1A1826),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
        )
        drawRoundRect(
            color = Color(0xFFD0BCFF),
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.34f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        drawCircle(
            color = Color(0xFF7DD3FC),
            radius = w * 0.16f,
            center = Offset(w * 0.70f, h * 0.28f)
        )
        drawCircle(
            color = Color(0xFF1A1826),
            radius = w * 0.07f,
            center = Offset(w * 0.70f, h * 0.28f)
        )
        drawRoundRect(
            color = Color(0xFFA7F3D0),
            topLeft = Offset(w * 0.14f, h * 0.52f),
            size = Size(w * 0.34f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        drawRoundRect(
            color = Color(0xFFF9A8D4),
            topLeft = Offset(w * 0.56f, h * 0.52f),
            size = Size(w * 0.28f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )
    }
}

@Composable
fun WallpaperBackdropBox(
    paletteId: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val primaryC = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
    val tertiaryC = androidx.compose.material3.MaterialTheme.colorScheme.tertiaryContainer
    val brush = remember(paletteId, primaryC, tertiaryC) {
        if (paletteId == "system_dynamic") {
            Brush.linearGradient(listOf(primaryC, tertiaryC))
        } else {
            val pal = CuratedWallpaperPalettes.byId(paletteId)
            val c1 = parseHexColor(pal.wallpaperStartHex, Color(0xFF1E1A2E))
            val c2 = parseHexColor(pal.wallpaperEndHex, Color(0xFF4A3A7A))
            Brush.linearGradient(listOf(c1, c2))
        }
    }
    Box(
        modifier = modifier.background(brush),
        content = content
    )
}
