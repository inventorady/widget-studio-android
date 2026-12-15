package com.m3widgetstudio.app.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import com.m3widgetstudio.app.domain.model.BackgroundStyle
import com.m3widgetstudio.app.domain.model.BatterySnapshot
import com.m3widgetstudio.app.domain.model.CompassSnapshot
import com.m3widgetstudio.app.domain.model.SearchConfigCodec
import com.m3widgetstudio.app.domain.model.SearchDesignPreset
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.SearchShortcutType
import com.m3widgetstudio.app.domain.model.SearchWidgetConfig
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDesignStyle
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.ui.theme.ResolvedWidgetColors
import com.m3widgetstudio.app.ui.theme.parseHexColorInt
import com.m3widgetstudio.app.ui.theme.resolveWidgetColors
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class GlanceBadgeIcon {
    WEATHER_SUN,
    WEATHER_CLOUD,
    BATTERY,
    MEMORY,
    SCREEN_TIME,
    SEARCH,
    MIC,
    MUSIC,
    STEPS,
    LOCATION,
    QUOTE,
    WIFI_NET,
    ADAPTIVE,
    STACK,
    HABIT,
    TODO,
    WATER,
    BLUETOOTH,
    TIMER,
    COUNTDOWN,
    WORLD,
    APPS,
    CUSTOM_TEXT
}

object WidgetBitmapFactory {

    fun isSystemDark(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    fun resolveColors(context: Context, config: WidgetConfig): ResolvedWidgetColors =
        resolveWidgetColors(context, config, isSystemDark(context))

    fun createBackground(
        config: WidgetConfig,
        colors: ResolvedWidgetColors,
        widthPx: Int,
        heightPx: Int
    ): Bitmap {
        if (config.category == WidgetCategory.SEARCH_BAR) {
            return createSearchBackground(SearchConfigCodec.decode(config.searchConfigJson, config), widthPx, heightPx)
        }
        val w = widthPx.coerceIn(160, 560)
        val h = heightPx.coerceIn(140, 560)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rect = RectF(3f, 3f, w - 3f, h - 3f)
        val path = buildShapePath(config, rect)

        val alpha = when {
            config.designStyle == WidgetDesignStyle.GLASSMORPHISM -> (config.opacity.coerceIn(0.35f, 0.78f) * 255f).toInt()
            config.designStyle == WidgetDesignStyle.AMOLED -> 255
            config.backgroundStyle == BackgroundStyle.TRANSPARENT -> (config.opacity.coerceIn(0.05f, 0.35f) * 255f).toInt()
            config.backgroundStyle == BackgroundStyle.FROSTED_TONAL -> (config.opacity.coerceIn(0.45f, 0.85f) * 255f).toInt()
            else -> (config.opacity.coerceIn(0.15f, 1f) * 255f).toInt()
        }
        val bgInt = applyAlpha(parseHexColorInt(if (config.designStyle == WidgetDesignStyle.AMOLED) "#000000" else colors.gradientStartHex, Color.DKGRAY), alpha)
        val midInt = applyAlpha(parseHexColorInt(colors.gradientMidHex, Color.DKGRAY), alpha)
        val endBgInt = applyAlpha(parseHexColorInt(colors.gradientEndHex, Color.DKGRAY), alpha)
        val borderColor = when {
            config.borderColorHex.isNotBlank() -> applyAlpha(parseHexColorInt(config.borderColorHex, Color.CYAN), 220)
            config.designStyle == WidgetDesignStyle.NEON || config.designStyle == WidgetDesignStyle.CYBERPUNK ->
                applyAlpha(parseHexColorInt(colors.glowHex, Color.CYAN), 210)
            config.designStyle == WidgetDesignStyle.LUXURY -> Color.argb(215, 245, 158, 11)
            config.designStyle == WidgetDesignStyle.GLASSMORPHISM || config.backgroundStyle == BackgroundStyle.FROSTED_TONAL ->
                applyAlpha(Color.WHITE, 140)
            else -> applyAlpha(parseHexColorInt(colors.accentHex, Color.CYAN), 64)
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            when {
                config.designStyle == WidgetDesignStyle.HOLOGRAPHIC -> {
                    shader = LinearGradient(
                        0f, 0f, w.toFloat(), h.toFloat(),
                        intArrayOf(
                            applyAlpha(Color.rgb(244, 114, 182), alpha),
                            applyAlpha(Color.rgb(168, 85, 247), alpha),
                            applyAlpha(Color.rgb(56, 189, 248), alpha)
                        ),
                        null, Shader.TileMode.CLAMP
                    )
                }
                config.designStyle == WidgetDesignStyle.GRADIENT ||
                    config.backgroundStyle == BackgroundStyle.GRADIENT ||
                    (config.backgroundStyle == BackgroundStyle.SOLID && config.useTonalGradient) ||
                    config.gradientStartHex.isNotBlank() -> {
                    shader = LinearGradient(
                        0f, 0f, w.toFloat(), h.toFloat(),
                        intArrayOf(bgInt, midInt, endBgInt), null, Shader.TileMode.CLAMP
                    )
                }
                config.designStyle == WidgetDesignStyle.GLASSMORPHISM || config.backgroundStyle == BackgroundStyle.FROSTED_TONAL -> {
                    shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), bgInt, applyAlpha(Color.WHITE, (alpha * 0.45f).toInt()), Shader.TileMode.CLAMP)
                }
                config.designStyle == WidgetDesignStyle.THREE_D -> {
                    shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), applyAlpha(parseHexColorInt(colors.accentHex, Color.GRAY), (alpha * 0.25f).toInt()), bgInt, Shader.TileMode.CLAMP)
                }
                else -> color = bgInt
            }
        }
        canvas.drawPath(path, fillPaint)

        // Subtle style accent overlays inside the clipped card
        if (config.designStyle == WidgetDesignStyle.LIQUID) {
            val waveRect = RectF(-w * 0.1f, h * 0.55f, w * 1.1f, h * 1.3f)
            canvas.save()
            canvas.clipPath(path)
            canvas.drawOval(waveRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(parseHexColorInt(colors.primaryHex, Color.CYAN), 36) })
            canvas.restore()
        } else if (config.designStyle == WidgetDesignStyle.RETRO) {
            val innerRect = RectF(9f, 9f, w - 9f, h - 9f)
            canvas.drawPath(buildShapePath(config, innerRect), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 1.5f; color = applyAlpha(parseHexColorInt(colors.accentHex, Color.YELLOW), 90)
            })
        }

        val strokePx = if (config.borderWidthDp > 0f) {
            (config.borderWidthDp * 2.2f).coerceIn(1f, 14f)
        } else if (config.designStyle == WidgetDesignStyle.NEON || config.designStyle == WidgetDesignStyle.CYBERPUNK || config.designStyle == WidgetDesignStyle.LUXURY) {
            3.6f
        } else {
            2.4f
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            color = borderColor
        })
        return bitmap
    }

    fun createAnalogDial(
        config: WidgetConfig,
        colors: ResolvedWidgetColors,
        isPetal: Boolean,
        isDotMatrix: Boolean,
        sizePx: Int = 320
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = sizePx * 0.44f

        val textInt = parseHexColorInt(colors.textHex, Color.WHITE)
        val accInt = parseHexColorInt(colors.accentHex, Color.CYAN)

        if (isPetal) {
            val rect = RectF(cx - r, cy - r, cx + r, cy + r)
            val petal = buildScallopedPath(rect, lobes = 10, depth = 0.09f)
            canvas.drawPath(petal, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(accInt, 60) })
            canvas.drawPath(petal, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f; color = accInt })
        } else if (isDotMatrix) {
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            for (i in 0 until 24) {
                val a = (i * 15.0 - 90.0) * PI / 180.0
                val quarter = i % 6 == 0
                dotPaint.color = if (quarter) accInt else applyAlpha(textInt, 120)
                canvas.drawCircle(
                    cx + (cos(a) * r * 0.85f).toFloat(),
                    cy + (sin(a) * r * 0.85f).toFloat(),
                    if (quarter) 7f else 3.5f,
                    dotPaint
                )
            }
        } else {
            canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f; color = applyAlpha(accInt, 110) })
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
            for (i in 0 until 12) {
                val a = (i * 30.0 - 90.0) * PI / 180.0
                val major = i % 3 == 0
                tickPaint.color = if (major) accInt else applyAlpha(textInt, 150)
                tickPaint.strokeWidth = if (major) 6f else 3f
                canvas.drawLine(
                    cx + (cos(a) * r * 0.78f).toFloat(),
                    cy + (sin(a) * r * 0.78f).toFloat(),
                    cx + (cos(a) * r * 0.92f).toFloat(),
                    cy + (sin(a) * r * 0.92f).toFloat(),
                    tickPaint
                )
            }
        }

        val cal = Calendar.getInstance()
        val hAng = (((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) * 30f) - 90f) * PI / 180.0
        val mAng = ((cal.get(Calendar.MINUTE) * 6f) - 90f) * PI / 180.0
        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; color = textInt; strokeWidth = 10f }
        canvas.drawLine(cx, cy, cx + (cos(hAng) * r * 0.48f).toFloat(), cy + (sin(hAng) * r * 0.48f).toFloat(), handPaint)
        handPaint.color = accInt
        handPaint.strokeWidth = 6f
        canvas.drawLine(cx, cy, cx + (cos(mAng) * r * 0.72f).toFloat(), cy + (sin(mAng) * r * 0.72f).toFloat(), handPaint)
        if (config.showSeconds) {
            val sAng = ((cal.get(Calendar.SECOND) * 6f) - 90f) * PI / 180.0
            handPaint.color = applyAlpha(accInt, 210)
            handPaint.strokeWidth = 3f
            canvas.drawLine(cx, cy, cx + (cos(sAng) * r * 0.78f).toFloat(), cy + (sin(sAng) * r * 0.78f).toFloat(), handPaint)
        }
        canvas.drawCircle(cx, cy, 9f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accInt })
        return bitmap
    }

    fun createAnalogDial3D(
        config: WidgetConfig,
        colors: ResolvedWidgetColors,
        sizePx: Int = 320
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = sizePx * 0.43f
        val textInt = parseHexColorInt(colors.textHex, Color.WHITE)
        val accInt = parseHexColorInt(colors.accentHex, Color.CYAN)
        val bgInt = parseHexColorInt(colors.bgHex, Color.DKGRAY)

        // Subtle 3D bevel ring & shadow
        canvas.drawCircle(cx + 4f, cy + 7f, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 0, 0, 0)
        })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, applyAlpha(accInt, 75), bgInt, Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = applyAlpha(accInt, 210)
        })
        for (i in 0 until 12) {
            val a = (i * 30.0 - 90.0) * PI / 180.0
            val major = i % 3 == 0
            canvas.drawCircle(
                cx + (cos(a) * r * 0.84f).toFloat(),
                cy + (sin(a) * r * 0.84f).toFloat(),
                if (major) 6f else 3f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (major) accInt else applyAlpha(textInt, 165) }
            )
        }
        val cal = Calendar.getInstance()
        val hAng = (((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) * 30f) - 90f) * PI / 180.0
        val mAng = ((cal.get(Calendar.MINUTE) * 6f) - 90f) * PI / 180.0
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; color = Color.argb(100, 0, 0, 0); strokeWidth = 10f }
        canvas.drawLine(cx + 3f, cy + 5f, cx + 3f + (cos(hAng) * r * 0.48f).toFloat(), cy + 5f + (sin(hAng) * r * 0.48f).toFloat(), shadow)
        canvas.drawLine(cx + 3f, cy + 5f, cx + 3f + (cos(mAng) * r * 0.72f).toFloat(), cy + 5f + (sin(mAng) * r * 0.72f).toFloat(), shadow)

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; color = textInt; strokeWidth = 10f }
        canvas.drawLine(cx, cy, cx + (cos(hAng) * r * 0.48f).toFloat(), cy + (sin(hAng) * r * 0.48f).toFloat(), handPaint)
        handPaint.color = accInt
        handPaint.strokeWidth = 6f
        canvas.drawLine(cx, cy, cx + (cos(mAng) * r * 0.72f).toFloat(), cy + (sin(mAng) * r * 0.72f).toFloat(), handPaint)
        if (config.showSeconds) {
            val sAng = ((cal.get(Calendar.SECOND) * 6f) - 90f) * PI / 180.0
            handPaint.color = Color.WHITE
            handPaint.strokeWidth = 2.6f
            canvas.drawLine(cx, cy, cx + (cos(sAng) * r * 0.78f).toFloat(), cy + (sin(sAng) * r * 0.78f).toFloat(), handPaint)
        }
        canvas.drawCircle(cx, cy, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accInt })
        return bitmap
    }

    fun createFlipClockBitmap(
        config: WidgetConfig,
        colors: ResolvedWidgetColors,
        widthPx: Int = 440,
        heightPx: Int = 200
    ): Bitmap {
        val w = widthPx.coerceIn(220, 560)
        val h = heightPx.coerceIn(130, 340)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accInt = parseHexColorInt(colors.iconHex.ifBlank { colors.accentHex }, Color.CYAN)
        val txtInt = parseHexColorInt(colors.textHex, Color.WHITE)
        val bgInt = parseHexColorInt(colors.surfaceVariantHex, Color.DKGRAY)

        val cal = Calendar.getInstance()
        val hourVal = if (config.use24Hour) cal.get(Calendar.HOUR_OF_DAY) else cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
        val minVal = cal.get(Calendar.MINUTE)
        val hourStr = String.format(java.util.Locale.US, "%02d", hourVal)
        val minStr = String.format(java.util.Locale.US, "%02d", minVal)

        val pad = w * 0.05f
        val gap = w * 0.04f
        val cardW = (w - pad * 2 - gap) / 2f
        val cardH = h * 0.76f
        val top = (h - cardH) / 2f

        val cardPaintTop = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(bgInt, 240) }
        val cardPaintBot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(bgInt, 195) }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f; color = applyAlpha(accInt, 140) }
        val digitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = txtInt
            textAlign = Paint.Align.CENTER
            textSize = cardH * 0.62f * config.fontSizeScale.coerceIn(0.8f, 1.15f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        val hingePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(Color.BLACK, 130); strokeWidth = 3.5f }

        listOf(0f to hourStr, (cardW + gap) to minStr).forEachIndexed { idx, (dx, text) ->
            val rect = RectF(pad + dx, top, pad + dx + cardW, top + cardH)
            canvas.drawRoundRect(rect, 24f, 24f, cardPaintTop)
            canvas.drawRoundRect(RectF(rect.left, rect.centerY(), rect.right, rect.bottom), 18f, 18f, cardPaintBot)
            canvas.drawRoundRect(rect, 24f, 24f, rimPaint)
            val fm = digitPaint.fontMetrics
            val ty = rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(text, rect.centerX(), ty, digitPaint.apply { color = if (idx == 0) txtInt else accInt })
            canvas.drawLine(rect.left + 8f, rect.centerY(), rect.right - 8f, rect.centerY(), hingePaint)
        }
        return bitmap
    }

    fun createWeatherDialBitmap(colors: ResolvedWidgetColors, weather: WeatherSnapshot, sizePx: Int = 280): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = sizePx * 0.42f
        val accInt = parseHexColorInt(colors.iconHex.ifBlank { colors.accentHex }, Color.CYAN)
        val txtInt = parseHexColorInt(colors.textHex, Color.WHITE)

        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 10f; color = applyAlpha(accInt, 55) })
        val progress = when (weather) {
            is WeatherSnapshot.Ready -> (weather.humidityPercent.coerceIn(0, 100) / 100f) * 280f
            else -> 120f
        }
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawArc(rect, 130f, progress, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 10f; strokeCap = Paint.Cap.ROUND; color = accInt
        })
        // Rotating wind/temp indicator tick on outer rim
        val angleRad = ((130f + progress) * PI / 180.0)
        canvas.drawCircle(
            cx + (cos(angleRad) * r).toFloat(),
            cy + (sin(angleRad) * r).toFloat(),
            8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = txtInt }
        )
        return bitmap
    }

    fun createRotatingBatteryDial(colors: ResolvedWidgetColors, battery: BatterySnapshot, sizePx: Int = 280): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = sizePx * 0.42f
        val accInt = parseHexColorInt(colors.accentHex, Color.GREEN)
        val txtInt = parseHexColorInt(colors.textHex, Color.WHITE)
        val totalSegs = 24
        val litSegs = ((battery.percentage.coerceIn(0, 100) / 100f) * totalSegs).toInt()
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeWidth = 8f }
        for (i in 0 until totalSegs) {
            val a = ((i * (360f / totalSegs)) - 90f) * PI / 180.0
            p.color = when {
                i < litSegs -> accInt
                battery.isCharging -> applyAlpha(txtInt, 110)
                else -> applyAlpha(accInt, 42)
            }
            canvas.drawLine(
                cx + (cos(a) * r * 0.78f).toFloat(),
                cy + (sin(a) * r * 0.78f).toFloat(),
                cx + (cos(a) * r * 0.96f).toFloat(),
                cy + (sin(a) * r * 0.96f).toFloat(),
                p
            )
        }
        return bitmap
    }

    fun createBatteryRing(colors: ResolvedWidgetColors, battery: BatterySnapshot, sizePx: Int = 280): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val stroke = 20f
        val rect = RectF(stroke, stroke, sizePx - stroke, sizePx - stroke)
        val accInt = parseHexColorInt(colors.accentHex, Color.GREEN)
        canvas.drawArc(rect, -90f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = stroke; strokeCap = Paint.Cap.ROUND; color = applyAlpha(accInt, 55)
        })
        canvas.drawArc(rect, -90f, (battery.percentage.coerceIn(0, 100) / 100f) * 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = stroke; strokeCap = Paint.Cap.ROUND; color = accInt
        })
        return bitmap
    }

    fun createCompassBitmap(colors: ResolvedWidgetColors, reading: CompassSnapshot, sizePx: Int = 260): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = sizePx * 0.42f
        val acc = parseHexColorInt(colors.accentHex, Color.CYAN)
        val txt = parseHexColorInt(colors.textHex, Color.WHITE)
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f; color = applyAlpha(txt, 100) })
        canvas.save()
        canvas.rotate(-reading.azimuthDegrees, cx, cy)
        val north = Path().apply { moveTo(cx, cy - r * 0.65f); lineTo(cx - 12f, cy); lineTo(cx + 12f, cy); close() }
        canvas.drawPath(north, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = acc })
        val south = Path().apply { moveTo(cx, cy + r * 0.55f); lineTo(cx - 10f, cy); lineTo(cx + 10f, cy); close() }
        canvas.drawPath(south, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(txt, 110) })
        canvas.restore()
        return bitmap
    }

    fun loadShapedPhoto(context: Context, config: WidgetConfig, sizePx: Int = 380): Bitmap? {
        if (config.photoUri.isBlank()) return null
        val decoded = runCatching {
            val uri = Uri.parse(config.photoUri)
            val scheme = uri.scheme?.lowercase()
            if (scheme != "content" && scheme != "android.resource") return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / sample > sizePx * 2 || bounds.outHeight / sample > sizePx * 2) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull() ?: return null

        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val path = buildShapePath(config, RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawPath(path, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        val scale = maxOf(sizePx.toFloat() / decoded.width, sizePx.toFloat() / decoded.height)
        val sw = decoded.width * scale
        val sh = decoded.height * scale
        canvas.drawBitmap(decoded, null, RectF((sizePx - sw) / 2f, (sizePx - sh) / 2f, (sizePx + sw) / 2f, (sizePx + sh) / 2f), paint)
        decoded.recycle()
        return out
    }

    private fun buildShapePath(config: WidgetConfig, rect: RectF): Path {
        val minDim = min(rect.width(), rect.height())
        val radPx = (config.cornerRadiusDp * 2.2f).coerceAtMost(minDim / 2f)
        return when (config.shapeStyle) {
            WidgetShapeStyle.CIRCLE -> Path().apply { addCircle(rect.centerX(), rect.centerY(), minDim / 2f, Path.Direction.CW) }
            WidgetShapeStyle.PILL -> Path().apply { addRoundRect(rect, minDim / 2f, minDim / 2f, Path.Direction.CW) }
            WidgetShapeStyle.SQUIRCLE -> Path().apply {
                val r = (radPx * 1.35f).coerceAtMost(minDim / 2f)
                addRoundRect(rect, r, r, Path.Direction.CW)
            }
            WidgetShapeStyle.ROUNDED -> Path().apply { addRoundRect(rect, radPx, radPx, Path.Direction.CW) }
            WidgetShapeStyle.PETAL -> buildScallopedPath(rect, 10, 0.09f)
            WidgetShapeStyle.CLOVER -> buildScallopedPath(rect, 4, 0.14f)
        }
    }

    private fun buildScallopedPath(rect: RectF, lobes: Int, depth: Float): Path {
        val path = Path()
        val cx = rect.centerX()
        val cy = rect.centerY()
        val half = min(rect.width(), rect.height()) / 2f
        val rBase = half * (1f - depth)
        val amp = half * depth
        val steps = lobes * 18
        for (i in 0..steps) {
            val theta = (i.toDouble() / steps.toDouble()) * 2.0 * PI
            val r = rBase + amp * cos(lobes * theta).toFloat()
            val x = cx + (r * cos(theta)).toFloat()
            val y = cy + (r * sin(theta)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    fun createStyledIconBitmap(
        colors: ResolvedWidgetColors,
        icon: GlanceBadgeIcon,
        iconStyle: WidgetIconStyle,
        sizePx: Int = 64
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accInt = parseHexColorInt(colors.iconHex.ifBlank { colors.accentHex }, Color.CYAN)
        val txtInt = parseHexColorInt(colors.textHex, Color.WHITE)
        val pad = 3f
        val rect = RectF(pad, pad, sizePx - pad, sizePx - pad)
        val corner = sizePx * 0.28f

        when (iconStyle) {
            WidgetIconStyle.FILLED -> {
                canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f - pad, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = accInt
                })
            }
            WidgetIconStyle.TONAL_BADGE -> {
                canvas.drawRoundRect(rect, corner, corner, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = applyAlpha(accInt, 56)
                })
            }
            WidgetIconStyle.OUTLINED -> {
                canvas.drawRoundRect(rect, corner, corner, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                    color = accInt
                })
            }
        }

        val glyphColor = when (iconStyle) {
            WidgetIconStyle.FILLED -> Color.argb(220, 18, 18, 22)
            WidgetIconStyle.TONAL_BADGE -> accInt
            WidgetIconStyle.OUTLINED -> txtInt
        }
        val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.2f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = glyphColor
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = glyphColor
        }

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val u = sizePx * 0.22f
        when (icon) {
            GlanceBadgeIcon.WEATHER_SUN -> {
                canvas.drawCircle(cx, cy, u * 0.55f, fillPaint)
                for (i in 0 until 8) {
                    val a = (i * 45.0) * PI / 180.0
                    canvas.drawLine(
                        cx + (cos(a) * u * 0.85f).toFloat(),
                        cy + (sin(a) * u * 0.85f).toFloat(),
                        cx + (cos(a) * u * 1.15f).toFloat(),
                        cy + (sin(a) * u * 1.15f).toFloat(),
                        gp
                    )
                }
            }
            GlanceBadgeIcon.WEATHER_CLOUD -> {
                val p = Path().apply {
                    addCircle(cx - u * 0.42f, cy + u * 0.1f, u * 0.42f, Path.Direction.CW)
                    addCircle(cx + u * 0.06f, cy - u * 0.14f, u * 0.52f, Path.Direction.CW)
                    addCircle(cx + u * 0.54f, cy + u * 0.14f, u * 0.36f, Path.Direction.CW)
                    addRect(cx - u * 0.42f, cy + u * 0.1f, cx + u * 0.54f, cy + u * 0.50f, Path.Direction.CW)
                }
                canvas.drawPath(p, fillPaint)
            }
            GlanceBadgeIcon.BATTERY -> {
                val bolt = Path().apply {
                    moveTo(cx + u * 0.2f, cy - u)
                    lineTo(cx - u * 0.45f, cy + u * 0.08f)
                    lineTo(cx, cy + u * 0.08f)
                    lineTo(cx - u * 0.2f, cy + u)
                    lineTo(cx + u * 0.45f, cy - u * 0.08f)
                    lineTo(cx, cy - u * 0.08f)
                    close()
                }
                canvas.drawPath(bolt, fillPaint)
            }
            GlanceBadgeIcon.MEMORY -> {
                canvas.drawRoundRect(RectF(cx - u * 0.7f, cy - u * 0.7f, cx + u * 0.7f, cy + u * 0.7f), 5f, 5f, gp)
                canvas.drawRect(cx - u * 0.28f, cy - u * 0.28f, cx + u * 0.28f, cy + u * 0.28f, fillPaint)
            }
            GlanceBadgeIcon.SCREEN_TIME -> {
                canvas.drawCircle(cx, cy, u * 0.85f, gp)
                canvas.drawLine(cx, cy, cx, cy - u * 0.48f, gp)
                canvas.drawLine(cx, cy, cx + u * 0.38f, cy + u * 0.16f, gp)
            }
            GlanceBadgeIcon.SEARCH -> {
                canvas.drawCircle(cx - u * 0.18f, cy - u * 0.18f, u * 0.58f, gp)
                canvas.drawLine(cx + u * 0.26f, cy + u * 0.26f, cx + u * 0.85f, cy + u * 0.85f, gp)
            }
            GlanceBadgeIcon.MIC -> {
                canvas.drawRoundRect(RectF(cx - u * 0.30f, cy - u * 0.85f, cx + u * 0.30f, cy + u * 0.20f), u * 0.30f, u * 0.30f, fillPaint)
                canvas.drawArc(RectF(cx - u * 0.62f, cy - u * 0.35f, cx + u * 0.62f, cy + u * 0.55f), 0f, 180f, false, gp)
                canvas.drawLine(cx, cy + u * 0.55f, cx, cy + u * 0.92f, gp)
            }
            GlanceBadgeIcon.MUSIC -> {
                canvas.drawLine(cx - u * 0.2f, cy + u * 0.45f, cx - u * 0.2f, cy - u * 0.75f, gp)
                canvas.drawLine(cx - u * 0.2f, cy - u * 0.75f, cx + u * 0.55f, cy - u * 0.9f, gp)
                canvas.drawLine(cx + u * 0.55f, cy - u * 0.9f, cx + u * 0.55f, cy + u * 0.25f, gp)
                canvas.drawCircle(cx - u * 0.4f, cy + u * 0.5f, u * 0.28f, fillPaint)
                canvas.drawCircle(cx + u * 0.35f, cy + u * 0.32f, u * 0.28f, fillPaint)
            }
            GlanceBadgeIcon.STEPS -> {
                canvas.drawCircle(cx - u * 0.35f, cy - u * 0.2f, u * 0.28f, fillPaint)
                canvas.drawCircle(cx + u * 0.35f, cy + u * 0.25f, u * 0.28f, fillPaint)
            }
            GlanceBadgeIcon.LOCATION -> {
                canvas.drawCircle(cx, cy - u * 0.22f, u * 0.58f, gp)
                canvas.drawCircle(cx, cy - u * 0.22f, u * 0.20f, fillPaint)
                canvas.drawLine(cx, cy + u * 0.38f, cx, cy + u * 0.92f, gp)
            }
            GlanceBadgeIcon.QUOTE -> {
                canvas.drawCircle(cx - u * 0.40f, cy - u * 0.1f, u * 0.26f, fillPaint)
                canvas.drawCircle(cx + u * 0.40f, cy - u * 0.1f, u * 0.26f, fillPaint)
                canvas.drawLine(cx - u * 0.22f, cy, cx - u * 0.45f, cy + u * 0.55f, gp)
                canvas.drawLine(cx + u * 0.58f, cy, cx + u * 0.35f, cy + u * 0.55f, gp)
            }
            GlanceBadgeIcon.WIFI_NET -> {
                canvas.drawArc(RectF(cx - u * 0.9f, cy - u * 0.5f, cx + u * 0.9f, cy + u * 1.1f), -135f, 90f, false, gp)
                canvas.drawArc(RectF(cx - u * 0.52f, cy - u * 0.12f, cx + u * 0.52f, cy + u * 0.85f), -135f, 90f, false, gp)
                canvas.drawCircle(cx, cy + u * 0.55f, u * 0.18f, fillPaint)
            }
            GlanceBadgeIcon.ADAPTIVE -> {
                val star = Path().apply {
                    moveTo(cx, cy - u)
                    lineTo(cx + u * 0.28f, cy - u * 0.28f)
                    lineTo(cx + u, cy)
                    lineTo(cx + u * 0.28f, cy + u * 0.28f)
                    lineTo(cx, cy + u)
                    lineTo(cx - u * 0.28f, cy + u * 0.28f)
                    lineTo(cx - u, cy)
                    lineTo(cx - u * 0.28f, cy - u * 0.28f)
                    close()
                }
                canvas.drawPath(star, fillPaint)
            }
            GlanceBadgeIcon.STACK -> {
                canvas.drawRoundRect(RectF(cx - u * 0.7f, cy - u * 0.7f, cx + u * 0.45f, cy + u * 0.45f), 4f, 4f, gp)
                canvas.drawRoundRect(RectF(cx - u * 0.35f, cy - u * 0.35f, cx + u * 0.8f, cy + u * 0.8f), 4f, 4f, gp)
            }
            GlanceBadgeIcon.HABIT -> {
                canvas.drawCircle(cx, cy, u * 0.85f, gp)
                canvas.drawLine(cx - u * 0.35f, cy, cx - u * 0.05f, cy + u * 0.3f, gp)
                canvas.drawLine(cx - u * 0.05f, cy + u * 0.3f, cx + u * 0.45f, cy - u * 0.3f, gp)
            }
            GlanceBadgeIcon.TODO -> {
                canvas.drawRoundRect(RectF(cx - u * 0.78f, cy - u * 0.78f, cx + u * 0.78f, cy + u * 0.78f), 5f, 5f, gp)
                canvas.drawLine(cx - u * 0.35f, cy - u * 0.25f, cx + u * 0.42f, cy - u * 0.25f, gp)
                canvas.drawLine(cx - u * 0.35f, cy + u * 0.25f, cx + u * 0.42f, cy + u * 0.25f, gp)
            }
            GlanceBadgeIcon.WATER -> {
                val drop = Path().apply {
                    moveTo(cx, cy - u * 0.95f)
                    cubicTo(cx + u * 0.8f, cy - u * 0.1f, cx + u * 0.75f, cy + u * 0.85f, cx, cy + u * 0.85f)
                    cubicTo(cx - u * 0.75f, cy + u * 0.85f, cx - u * 0.8f, cy - u * 0.1f, cx, cy - u * 0.95f)
                    close()
                }
                canvas.drawPath(drop, fillPaint)
            }
            GlanceBadgeIcon.BLUETOOTH -> {
                canvas.drawLine(cx, cy - u * 0.9f, cx, cy + u * 0.9f, gp)
                canvas.drawLine(cx, cy - u * 0.9f, cx + u * 0.55f, cy - u * 0.38f, gp)
                canvas.drawLine(cx + u * 0.55f, cy - u * 0.38f, cx - u * 0.50f, cy + u * 0.38f, gp)
                canvas.drawLine(cx, cy + u * 0.9f, cx + u * 0.55f, cy + u * 0.38f, gp)
                canvas.drawLine(cx + u * 0.55f, cy + u * 0.38f, cx - u * 0.50f, cy - u * 0.38f, gp)
            }
            GlanceBadgeIcon.TIMER -> {
                canvas.drawCircle(cx, cy + u * 0.12f, u * 0.72f, gp)
                canvas.drawLine(cx - u * 0.32f, cy - u * 0.82f, cx + u * 0.32f, cy - u * 0.82f, gp)
                canvas.drawLine(cx, cy + u * 0.12f, cx + u * 0.38f, cy - u * 0.24f, gp)
            }
            GlanceBadgeIcon.COUNTDOWN -> {
                canvas.drawRoundRect(RectF(cx - u * 0.78f, cy - u * 0.72f, cx + u * 0.78f, cy + u * 0.78f), 5f, 5f, gp)
                canvas.drawLine(cx - u * 0.78f, cy - u * 0.22f, cx + u * 0.78f, cy - u * 0.22f, gp)
                canvas.drawCircle(cx, cy + u * 0.28f, u * 0.22f, fillPaint)
            }
            GlanceBadgeIcon.WORLD -> {
                canvas.drawCircle(cx, cy, u * 0.85f, gp)
                canvas.drawLine(cx - u * 0.85f, cy, cx + u * 0.85f, cy, gp)
                canvas.drawOval(RectF(cx - u * 0.42f, cy - u * 0.85f, cx + u * 0.42f, cy + u * 0.85f), gp)
            }
            GlanceBadgeIcon.APPS -> {
                val r = u * 0.28f
                canvas.drawRoundRect(RectF(cx - u * 0.75f, cy - u * 0.75f, cx - u * 0.1f, cy - u * 0.1f), 4f, 4f, fillPaint)
                canvas.drawRoundRect(RectF(cx + u * 0.1f, cy - u * 0.75f, cx + u * 0.75f, cy - u * 0.1f), 4f, 4f, fillPaint)
                canvas.drawRoundRect(RectF(cx - u * 0.75f, cy + u * 0.1f, cx - u * 0.1f, cy + u * 0.75f), 4f, 4f, fillPaint)
                canvas.drawRoundRect(RectF(cx + u * 0.1f, cy + u * 0.1f, cx + u * 0.75f, cy + u * 0.75f), 4f, 4f, gp)
            }
            GlanceBadgeIcon.CUSTOM_TEXT -> {
                canvas.drawLine(cx - u * 0.75f, cy - u * 0.65f, cx + u * 0.75f, cy - u * 0.65f, gp)
                canvas.drawLine(cx, cy - u * 0.65f, cx, cy + u * 0.75f, gp)
            }
        }
        return bitmap
    }

    private fun applyAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    fun createSearchBackground(
        sc: SearchWidgetConfig,
        widthPx: Int,
        heightPx: Int
    ): Bitmap {
        val w = widthPx.coerceIn(220, 680)
        val h = heightPx.coerceIn(90, 320)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val preset = sc.designPreset
        val padRight = if (preset == SearchDesignPreset.RETRO_SEARCH) 10f else 4f
        val padBottom = if (preset == SearchDesignPreset.RETRO_SEARCH || preset.hasElevatedShadowLip) 10f else 4f
        val mainRect = RectF(4f, 4f, w - padRight, h - padBottom)
        val rPx = (sc.effectiveCornerRadiusDp() * 2.2f).coerceIn(0f, min(mainRect.width(), mainRect.height()) / 2f)
        val alpha = (sc.transparency.coerceIn(0.05f, 1.0f) * 255f).toInt()
        val bgInt = applyAlpha(parseHexColorInt(sc.bgColorHex, Color.DKGRAY), alpha)
        val borderInt = parseHexColorInt(sc.borderColorHex, parseHexColorInt(sc.searchIconColorHex, Color.WHITE))
        val glowInt = parseHexColorInt(sc.glowColorHex, borderInt)

        if (preset == SearchDesignPreset.RETRO_SEARCH) {
            val shadowRect = RectF(mainRect.left + 6f, mainRect.top + 6f, mainRect.right + 6f, mainRect.bottom + 6f)
            canvas.drawRoundRect(shadowRect, rPx, rPx, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL; color = applyAlpha(borderInt, 215)
            })
        } else if (preset.hasElevatedShadowLip) {
            val lipRect = RectF(mainRect.left, mainRect.top + 6f, mainRect.right, mainRect.bottom + 6f)
            canvas.drawRoundRect(lipRect, rPx, rPx, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL; color = applyAlpha(glowInt, 95)
            })
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            when {
                preset.isHolographicEffect -> {
                    shader = LinearGradient(
                        0f, 0f, w.toFloat(), h.toFloat(),
                        intArrayOf(
                            applyAlpha(Color.rgb(236, 72, 153), alpha),
                            applyAlpha(Color.rgb(139, 92, 246), alpha),
                            applyAlpha(Color.rgb(6, 182, 212), alpha),
                            applyAlpha(Color.rgb(245, 158, 11), alpha)
                        ),
                        null, Shader.TileMode.CLAMP
                    )
                }
                sc.gradientStartHex.isNotBlank() && sc.gradientEndHex.isNotBlank() -> {
                    shader = LinearGradient(
                        0f, 0f, w.toFloat(), h.toFloat(),
                        applyAlpha(parseHexColorInt(sc.gradientStartHex, bgInt), alpha),
                        applyAlpha(parseHexColorInt(sc.gradientEndHex, bgInt), alpha),
                        Shader.TileMode.CLAMP
                    )
                }
                else -> color = bgInt
            }
        }
        canvas.drawRoundRect(mainRect, rPx, rPx, fillPaint)

        if (preset.isGlassEffect) {
            val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                shader = LinearGradient(
                    0f, 0f, w * 0.6f, h.toFloat(),
                    applyAlpha(Color.WHITE, 46),
                    applyAlpha(Color.WHITE, 0),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(mainRect, rPx, rPx, glassPaint)
        }

        val strokePx = (sc.borderThicknessDp * 2.2f).coerceIn(0f, 12f)
        if (strokePx > 0f) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokePx
                if (preset.isMultiColorRing) {
                    shader = android.graphics.SweepGradient(
                        mainRect.centerX(), mainRect.centerY(),
                        intArrayOf(
                            Color.rgb(66, 133, 244),
                            Color.rgb(234, 67, 53),
                            Color.rgb(251, 188, 5),
                            Color.rgb(52, 168, 83),
                            Color.rgb(66, 133, 244)
                        ),
                        null
                    )
                } else {
                    color = borderInt
                }
            }
            canvas.drawRoundRect(mainRect, rPx, rPx, borderPaint)
        }

        if (preset == SearchDesignPreset.NEON_CYBER) {
            val innerRect = RectF(mainRect.left + 6f, mainRect.top + 6f, mainRect.right - 6f, mainRect.bottom - 6f)
            canvas.drawRoundRect(innerRect, (rPx - 6f).coerceAtLeast(2f), (rPx - 6f).coerceAtLeast(2f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 1.5f; color = applyAlpha(parseHexColorInt(sc.searchIconColorHex, Color.CYAN), 115)
            })
        }
        return bmp
    }

    fun createSearchGlyphBitmap(
        kind: String,
        tintHex: String,
        provider: SearchProvider = SearchProvider.GOOGLE,
        chromaticG: Boolean = false,
        sizePx: Int = 64
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val tint = parseHexColorInt(tintHex, Color.WHITE)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val u = sizePx * 0.25f
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = tint
        }
        val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = tint
        }

        when (kind) {
            "BRAND" -> {
                if (chromaticG && provider == SearchProvider.GOOGLE) {
                    val ringRect = RectF(cx - u * 1.15f, cy - u * 1.15f, cx + u * 1.15f, cy + u * 1.15f)
                    val arcP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f; strokeCap = Paint.Cap.ROUND }
                    arcP.color = Color.rgb(66, 133, 244); canvas.drawArc(ringRect, -35f, 105f, false, arcP)
                    arcP.color = Color.rgb(52, 168, 83); canvas.drawArc(ringRect, 70f, 95f, false, arcP)
                    arcP.color = Color.rgb(251, 188, 5); canvas.drawArc(ringRect, 165f, 90f, false, arcP)
                    arcP.color = Color.rgb(234, 67, 53); canvas.drawArc(ringRect, 255f, 70f, false, arcP)
                } else {
                    canvas.drawCircle(cx, cy, u * 1.25f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL; color = applyAlpha(tint, 52)
                    })
                    canvas.drawCircle(cx, cy, u * 1.25f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE; strokeWidth = 2.4f; color = applyAlpha(tint, 150)
                    })
                }
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (chromaticG && provider == SearchProvider.GOOGLE) Color.rgb(66, 133, 244) else tint
                    textAlign = Paint.Align.CENTER
                    textSize = sizePx * 0.44f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
                val baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(provider.badgeChar, cx, baseline, textPaint)
            }
            "SEARCH" -> {
                canvas.drawCircle(cx - u * 0.2f, cy - u * 0.2f, u * 0.68f, sp)
                canvas.drawLine(cx + u * 0.30f, cy + u * 0.30f, cx + u * 0.95f, cy + u * 0.95f, sp)
            }
            "MIC" -> {
                canvas.drawRoundRect(RectF(cx - u * 0.34f, cy - u * 0.9f, cx + u * 0.34f, cy + u * 0.24f), u * 0.34f, u * 0.34f, fp)
                canvas.drawArc(RectF(cx - u * 0.7f, cy - u * 0.36f, cx + u * 0.7f, cy + u * 0.62f), 0f, 180f, false, sp)
                canvas.drawLine(cx, cy + u * 0.62f, cx, cy + u * 1.0f, sp)
            }
            "LENS" -> {
                // Rounded camera lens frame with center focus dot
                val f = u * 0.85f
                canvas.drawLine(cx - f, cy - f * 0.4f, cx - f, cy - f, sp)
                canvas.drawLine(cx - f, cy - f, cx - f * 0.4f, cy - f, sp)
                canvas.drawLine(cx + f * 0.4f, cy - f, cx + f, cy - f, sp)
                canvas.drawLine(cx + f, cy - f, cx + f, cy - f * 0.4f, sp)
                canvas.drawLine(cx - f, cy + f * 0.4f, cx - f, cy + f, sp)
                canvas.drawLine(cx - f, cy + f, cx - f * 0.4f, cy + f, sp)
                canvas.drawLine(cx + f * 0.4f, cy + f, cx + f, cy + f, sp)
                canvas.drawLine(cx + f, cy + f, cx + f, cy + f * 0.4f, sp)
                canvas.drawCircle(cx, cy, u * 0.32f, fp)
            }
            "AI" -> {
                val star = Path().apply {
                    moveTo(cx, cy - u * 1.05f)
                    lineTo(cx + u * 0.3f, cy - u * 0.3f)
                    lineTo(cx + u * 1.05f, cy)
                    lineTo(cx + u * 0.3f, cy + u * 0.3f)
                    lineTo(cx, cy + u * 1.05f)
                    lineTo(cx - u * 0.3f, cy + u * 0.3f)
                    lineTo(cx - u * 1.05f, cy)
                    lineTo(cx - u * 0.3f, cy - u * 0.3f)
                    close()
                }
                canvas.drawPath(star, fp)
            }
            else -> {
                canvas.drawCircle(cx, cy, u * 0.7f, sp)
                canvas.drawCircle(cx, cy, u * 0.25f, fp)
            }
        }
        return bmp
    }
}
