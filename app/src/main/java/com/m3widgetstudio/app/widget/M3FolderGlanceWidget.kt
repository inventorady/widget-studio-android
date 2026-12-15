package com.m3widgetstudio.app.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.FolderLayoutStyle
import com.m3widgetstudio.app.domain.model.FolderShapeStyle
import com.m3widgetstudio.app.ui.theme.ResolvedWidgetColors
import com.m3widgetstudio.app.ui.theme.parseHexColor
import com.m3widgetstudio.app.ui.theme.parseHexColorInt
import com.m3widgetstudio.app.ui.theme.resolveFolderColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

object M3FolderGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(110.dp, 110.dp),
            DpSize(180.dp, 110.dp),
            DpSize(250.dp, 110.dp),
            DpSize(250.dp, 180.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as M3WidgetStudioApp
        val c = app.container

        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrDefault(-1)
        val folder = withContext(Dispatchers.IO) {
            val starterPkgs = c.installedAppsProvider.getLaunchableApps().take(6).map { it.packageName }
            c.folderRepository.ensureSeeded(starterPkgs)
            c.folderRepository.resolveForInstance(appWidgetId) ?: FolderConfig(name = "Quick Apps")
        }

        val colors = resolveFolderColors(context, folder, WidgetBitmapFactory.isSystemDark(context))
        val previewLimit = when (folder.layoutStyle) {
            FolderLayoutStyle.GRID_3X3 -> 9
            FolderLayoutStyle.HERO_BADGES -> 5
            FolderLayoutStyle.ROW_CAPSULE -> 4
            FolderLayoutStyle.GRID_2X2 -> 4
        }
        val icons: List<Bitmap?> = withContext(Dispatchers.IO) {
            folder.packageNames.take(previewLimit).map { pkg ->
                c.installedAppsProvider.loadAppIconBitmap(pkg, 96)
            }
        }

        provideContent {
            val size = LocalSize.current
            val bgW = (size.width.value * 2f).toInt().coerceIn(200, 560)
            val bgH = (size.height.value * 2f).toInt().coerceIn(160, 560)
            val bgBmp = createFolderBackground(folder, colors, bgW, bgH)

            val txtCol = ColorProvider(parseHexColor(colors.textHex))
            val accCol = ColorProvider(parseHexColor(colors.accentHex))

            // CRITICAL: Tapping closed folder ALWAYS opens transparent FolderOverlayActivity (never MainActivity).
            val openFolderIntent = Intent(context, FolderOverlayActivity::class.java).apply {
                action = "com.m3widgetstudio.OPEN_FOLDER_$appWidgetId"
                data = Uri.parse("m3folder://open/$appWidgetId/${folder.id}")
                putExtra(FolderOverlayActivity.EXTRA_FOLDER_ID, folder.id)
                putExtra(FolderOverlayActivity.EXTRA_APP_WIDGET_ID, appWidgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity(openFolderIntent)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(bgBmp),
                    contentDescription = folder.name,
                    contentScale = ContentScale.FillBounds,
                    modifier = GlanceModifier.fillMaxSize()
                )
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(folder.folderPaddingDp.coerceIn(8, 28).dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlanceClosedFolderBody(
                        folder = folder,
                        icons = icons,
                        txtCol = txtCol,
                        accCol = accCol
                    )
                }
            }
        }
    }
}

@Composable
private fun GlanceClosedFolderBody(
    folder: FolderConfig,
    icons: List<Bitmap?>,
    txtCol: ColorProvider,
    accCol: ColorProvider
) {
    val validIcons = icons.filterNotNull()
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (validIcons.isEmpty()) {
            Text(
                text = "Tap to open",
                style = TextStyle(color = accCol, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            )
        } else {
            when (folder.layoutStyle) {
                FolderLayoutStyle.ROW_CAPSULE -> {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val iconDp = (folder.iconSizeDp * 0.56f).toInt().coerceIn(22, 38).dp
                        validIcons.take(4).forEachIndexed { i, bmp ->
                            if (i > 0) Spacer(GlanceModifier.width((folder.iconSpacingDp / 2).coerceIn(3, 10).dp))
                            Image(ImageProvider(bmp), contentDescription = null, modifier = GlanceModifier.size(iconDp))
                        }
                    }
                }
                FolderLayoutStyle.HERO_BADGES -> {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val heroDp = (folder.iconSizeDp * 0.78f).toInt().coerceIn(32, 52).dp
                        Image(ImageProvider(validIcons.first()), contentDescription = null, modifier = GlanceModifier.size(heroDp))
                        if (validIcons.size > 1) {
                            Spacer(GlanceModifier.width((folder.iconSpacingDp / 2).coerceIn(4, 10).dp))
                            val smallDp = (folder.iconSizeDp * 0.34f).toInt().coerceIn(16, 26).dp
                            Column {
                                Row {
                                    validIcons.drop(1).take(2).forEachIndexed { idx, bmp ->
                                        if (idx > 0) Spacer(GlanceModifier.width(3.dp))
                                        Image(ImageProvider(bmp), contentDescription = null, modifier = GlanceModifier.size(smallDp))
                                    }
                                }
                                if (validIcons.size > 3) {
                                    Spacer(GlanceModifier.height(3.dp))
                                    Row {
                                        validIcons.drop(3).take(2).forEachIndexed { idx, bmp ->
                                            if (idx > 0) Spacer(GlanceModifier.width(3.dp))
                                            Image(ImageProvider(bmp), contentDescription = null, modifier = GlanceModifier.size(smallDp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                FolderLayoutStyle.GRID_3X3 -> {
                    val cols = 3
                    val smallDp = (folder.iconSizeDp * 0.36f).toInt().coerceIn(16, 26).dp
                    val gap = (folder.iconSpacingDp / 3).coerceIn(2, 7).dp
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        for (r in 0..2) {
                            val rowItems = validIcons.drop(r * cols).take(cols)
                            if (rowItems.isEmpty()) break
                            if (r > 0) Spacer(GlanceModifier.height(gap))
                            Row(horizontalAlignment = Alignment.CenterHorizontally) {
                                rowItems.forEachIndexed { cIdx, bmp ->
                                    if (cIdx > 0) Spacer(GlanceModifier.width(gap))
                                    Image(ImageProvider(bmp), contentDescription = null, modifier = GlanceModifier.size(smallDp))
                                }
                            }
                        }
                    }
                }
                FolderLayoutStyle.GRID_2X2 -> {
                    val smallDp = (folder.iconSizeDp * 0.50f).toInt().coerceIn(20, 34).dp
                    val gap = (folder.iconSpacingDp / 2).coerceIn(3, 9).dp
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        for (r in 0..1) {
                            val rowItems = validIcons.drop(r * 2).take(2)
                            if (rowItems.isEmpty()) break
                            if (r > 0) Spacer(GlanceModifier.height(gap))
                            Row(horizontalAlignment = Alignment.CenterHorizontally) {
                                rowItems.forEachIndexed { cIdx, bmp ->
                                    if (cIdx > 0) Spacer(GlanceModifier.width(gap))
                                    Image(ImageProvider(bmp), contentDescription = null, modifier = GlanceModifier.size(smallDp))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (folder.showTitleClosed) {
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = folder.name,
                style = TextStyle(color = txtCol, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                maxLines = 1
            )
        }
    }
}

private fun createFolderBackground(
    folder: FolderConfig,
    colors: ResolvedWidgetColors,
    widthPx: Int,
    heightPx: Int
): Bitmap {
    val w = widthPx.coerceIn(160, 560)
    val h = heightPx.coerceIn(140, 560)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val rect = RectF(3f, 3f, w - 3f, h - 3f)
    val minSide = min(rect.width(), rect.height())
    val radPx = (folder.cornerRadiusDp * 2.2f).coerceAtMost(minSide / 2f)

    val path = Path().apply {
        when (folder.closedShape) {
            FolderShapeStyle.CIRCLE -> addCircle(rect.centerX(), rect.centerY(), minSide / 2f, Path.Direction.CW)
            FolderShapeStyle.PILL -> addRoundRect(rect, minSide / 2f, minSide / 2f, Path.Direction.CW)
            FolderShapeStyle.SQUARE -> addRoundRect(rect, 10f, 10f, Path.Direction.CW)
            FolderShapeStyle.ROUNDED_SQUARE -> addRoundRect(rect, radPx, radPx, Path.Direction.CW)
            FolderShapeStyle.DYNAMIC_ROUNDED -> {
                val dynR = (minSide * 0.28f).coerceAtLeast(radPx)
                addRoundRect(rect, dynR, dynR, Path.Direction.CW)
            }
        }
    }

    val alpha = (folder.transparency.coerceIn(0.15f, 1f) * 255f).toInt()
    val rawBg = parseHexColorInt(colors.bgHex, Color.DKGRAY)
    val bgInt = Color.argb(alpha, Color.red(rawBg), Color.green(rawBg), Color.blue(rawBg))
    val rawAcc = parseHexColorInt(colors.accentHex, Color.CYAN)
    val accInt = Color.argb(72, Color.red(rawAcc), Color.green(rawAcc), Color.blue(rawAcc))

    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = bgInt })
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.6f; color = accInt })
    return bmp
}

class M3FolderWidgetReceiver : BaseM3WidgetReceiver(M3FolderGlanceWidget)
