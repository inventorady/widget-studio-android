package com.m3widgetstudio.app.widget

import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.MainActivity
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.FolderRotationStyle
import com.m3widgetstudio.app.domain.model.FolderShapeStyle
import com.m3widgetstudio.app.domain.model.InstalledAppInfo
import com.m3widgetstudio.app.ui.theme.M3WidgetStudioTheme
import com.m3widgetstudio.app.ui.theme.parseHexColor
import com.m3widgetstudio.app.ui.theme.resolveFolderColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min

/**
 * Lightweight transparent overlay Activity launched directly when tapping a closed Folder widget
 * on the Android home screen. Never raises MainActivity's dashboard behind it.
 */
class FolderOverlayActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
        enableEdgeToEdge()
        renderIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        renderIntent(intent)
    }

    private fun renderIntent(launchIntent: Intent?) {
        val folderId = launchIntent?.getStringExtra(EXTRA_FOLDER_ID)
        val appWidgetId = launchIntent?.getIntExtra(EXTRA_APP_WIDGET_ID, -1) ?: -1
        val bounds = launchIntent?.sourceBounds
        val originCenterXPx = bounds?.centerX()?.toFloat()
        val originCenterYPx = bounds?.centerY()?.toFloat()

        val c = (application as M3WidgetStudioApp).container

        setContent {
            var folder by remember { mutableStateOf<FolderConfig?>(null) }
            var resolvedApps by remember { mutableStateOf<List<Pair<InstalledAppInfo, Bitmap?>>>(emptyList()) }
            var reducedMotion by remember { mutableStateOf(false) }
            var notice by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(folderId, appWidgetId) {
                val settings = c.preferences.settingsFlow.first()
                val sysScale = runCatching {
                    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
                }.getOrDefault(1f)
                reducedMotion = settings.reducedMotion || sysScale == 0f

                val cfg = withContext(Dispatchers.IO) {
                    c.folderRepository.resolveForInstance(appWidgetId, folderId)
                        ?: FolderConfig(id = folderId ?: "temp", name = "Folder")
                }
                folder = cfg
                resolvedApps = withContext(Dispatchers.IO) {
                    cfg.packageNames.map { pkg ->
                        val info = c.installedAppsProvider.resolvePackageInfo(pkg)
                        val icon = if (info.isAvailable) {
                            c.installedAppsProvider.loadAppIconBitmap(pkg, 128)
                        } else null
                        info to icon
                    }
                }
            }

            M3WidgetStudioTheme(dynamicColorEnabled = true) {
                val activeFolder = folder
                if (activeFolder != null) {
                    FolderOverlayContent(
                        folder = activeFolder,
                        apps = resolvedApps,
                        originCenterXPx = originCenterXPx,
                        originCenterYPx = originCenterYPx,
                        reducedMotion = reducedMotion,
                        notice = notice,
                        onAppClick = { info ->
                            if (info.isAvailable && c.installedAppsProvider.launchApp(info.packageName)) {
                                finishNoAnim()
                            } else {
                                notice = "\"${info.label}\" is unavailable or uninstalled."
                            }
                        },
                        onCleanUnavailable = {
                            val current = folder ?: return@FolderOverlayContent
                            val missing = resolvedApps.filter { !it.first.isAvailable }.map { it.first.packageName }.toSet()
                            if (missing.isNotEmpty()) {
                                kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                                    val updated = c.folderRepository.removeUnavailablePackages(current.id, missing)
                                    WidgetUpdateCoordinator.updateAll(this@FolderOverlayActivity)
                                    withContext(Dispatchers.Main) {
                                        if (updated != null) {
                                            folder = updated
                                            resolvedApps = resolvedApps.filter { it.first.isAvailable }
                                            notice = "Removed ${missing.size} unavailable app(s)."
                                        }
                                    }
                                }
                            }
                        },
                        onEditFolder = {
                            val editIntent = Intent(this@FolderOverlayActivity, MainActivity::class.java).apply {
                                action = ACTION_EDIT_FOLDER
                                putExtra(MainActivity.EXTRA_FOLDER_ID, activeFolder.id)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(editIntent)
                            finishNoAnim()
                        },
                        onCloseFinished = { finishNoAnim() }
                    )
                }
            }
        }
    }

    private fun finishNoAnim() {
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }

    companion object {
        const val EXTRA_FOLDER_ID = "extra_folder_id"
        const val EXTRA_APP_WIDGET_ID = "extra_app_widget_id"
        const val ACTION_EDIT_FOLDER = "com.m3widgetstudio.ACTION_EDIT_FOLDER"
    }
}

@Composable
private fun FolderOverlayContent(
    folder: FolderConfig,
    apps: List<Pair<InstalledAppInfo, Bitmap?>>,
    originCenterXPx: Float?,
    originCenterYPx: Float?,
    reducedMotion: Boolean,
    notice: String?,
    onAppClick: (InstalledAppInfo) -> Unit,
    onCleanUnavailable: () -> Unit,
    onEditFolder: () -> Unit,
    onCloseFinished: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val sysDark = isSystemInDarkTheme()
    val colors = remember(folder, sysDark) { resolveFolderColors(context, folder, sysDark) }
    val bgColor = parseHexColor(colors.bgHex).copy(alpha = folder.transparency.coerceIn(0.15f, 1f))
    val txtColor = parseHexColor(colors.textHex)
    val accColor = parseHexColor(colors.accentHex)

    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }

    val durationMs = folder.durationMillis(reducedMotion)

    LaunchedEffect(folder.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
        )
    }

    fun closeWithAnimation() {
        if (closing) return
        closing = true
        scope.launch {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = (durationMs * 0.72f).toInt().coerceAtLeast(80), easing = FastOutSlowInEasing)
            )
            onCloseFinished()
        }
    }

    BackHandler(enabled = !closing) { closeWithAnimation() }

    val t = progress.value
    val degTarget = if (reducedMotion) 0f else folder.rotationTargetDegrees()
    val hasUnavailable = apps.any { !it.first.isAvailable }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f * t))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { closeWithAnimation() },
        contentAlignment = Alignment.Center
    ) {
        val screenWpx = with(density) { maxWidth.toPx() }
        val screenHpx = with(density) { maxHeight.toPx() }
        val startDx = if (originCenterXPx != null) (originCenterXPx - screenWpx / 2f) * (1f - t) else 0f
        val startDy = if (originCenterYPx != null) (originCenterYPx - screenHpx / 2f) * (1f - t) else 0f

        val morphedShape = remember(folder.closedShape, folder.openedShape, folder.cornerRadiusDp, t) {
            interpolatedFolderShape(folder.closedShape, folder.openedShape, folder.cornerRadiusDp, t)
        }

        val scaleVal = 0.36f + (0.64f * t)
        val invT = 1f - t

        Box(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(0.88f)
                .graphicsLayer {
                    translationX = startDx
                    translationY = startDy
                    scaleX = scaleVal
                    scaleY = scaleVal
                    alpha = t.coerceIn(0f, 1f)
                    cameraDistance = 14f * density.density
                    when (folder.animationStyle) {
                        FolderRotationStyle.FLIP_3D -> rotationY = invT * degTarget
                        FolderRotationStyle.SPIN_ROTATE -> rotationZ = invT * -degTarget
                        FolderRotationStyle.TILT_PERSPECTIVE -> {
                            rotationX = invT * degTarget
                            rotationY = invT * (degTarget * 0.65f)
                        }
                        FolderRotationStyle.EXPAND_CLEAN -> Unit
                    }
                }
                .clip(morphedShape)
                .background(bgColor)
                .border(1.4.dp, accColor.copy(alpha = 0.35f), morphedShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* consume taps inside card so scrim does not close */ }
                .padding(folder.folderPaddingDp.coerceIn(8, 28).dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (folder.showTitleOpened) {
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = txtColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    Row {
                        IconButton(onClick = onEditFolder, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Folder", tint = accColor, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { closeWithAnimation() }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Folder", tint = txtColor.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (notice != null || hasUnavailable) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accColor.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                notice ?: "Some apps were uninstalled.",
                                style = MaterialTheme.typography.bodySmall,
                                color = txtColor,
                                modifier = Modifier.weight(1f)
                            )
                            if (hasUnavailable) {
                                TextButton(onClick = onCleanUnavailable, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp), tint = accColor)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Clean", color = accColor, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (apps.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("This folder is empty", color = txtColor, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = onEditFolder) {
                            Text("Add Apps to Folder", color = accColor)
                        }
                    }
                } else {
                    val cols = folder.columns.coerceIn(2, 5)
                    val gridMaxHeight = ((((apps.size + cols - 1) / cols).coerceAtLeast(1) * (folder.iconSizeDp + 38)) + 16)
                        .coerceIn(130, 460).dp
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(cols),
                        modifier = Modifier.fillMaxWidth().height(gridMaxHeight),
                        horizontalArrangement = Arrangement.spacedBy(folder.iconSpacingDp.coerceIn(6, 24).dp),
                        verticalArrangement = Arrangement.spacedBy(folder.iconSpacingDp.coerceIn(6, 24).dp)
                    ) {
                        itemsIndexed(apps, key = { idx, pair -> "${idx}_${pair.first.packageName}" }) { idx, (info, bmp) ->
                            val itemFactor = ((t * 1.4f) - (idx * 0.04f)).coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onAppClick(info) }
                                    .padding(vertical = 4.dp)
                                    .graphicsLayer {
                                        scaleX = 0.72f + 0.28f * itemFactor
                                        scaleY = 0.72f + 0.28f * itemFactor
                                        alpha = itemFactor
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = info.label,
                                        modifier = Modifier.size(folder.iconSizeDp.coerceIn(38, 72).dp).clip(RoundedCornerShape(14.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(folder.iconSizeDp.coerceIn(38, 72).dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(txtColor.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.BrokenImage, contentDescription = info.label, tint = txtColor.copy(alpha = 0.6f))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = info.label,
                                    color = if (info.isAvailable) txtColor else txtColor.copy(alpha = 0.5f),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun folderCornerFractionOrDp(
    shape: FolderShapeStyle,
    cornerRadiusDp: Float,
    minSidePx: Float,
    radiusPx: Float
): Float = when (shape) {
    FolderShapeStyle.CIRCLE -> minSidePx / 2f
    FolderShapeStyle.PILL -> minSidePx / 2f
    FolderShapeStyle.SQUARE -> (radiusPx * 0.14f).coerceIn(4f, 12f)
    FolderShapeStyle.ROUNDED_SQUARE -> radiusPx.coerceIn(0f, minSidePx / 2f)
    FolderShapeStyle.DYNAMIC_ROUNDED -> (minSidePx * 0.24f).coerceAtLeast(radiusPx.coerceIn(12f, minSidePx * 0.42f))
}

fun interpolatedFolderShape(
    closed: FolderShapeStyle,
    opened: FolderShapeStyle,
    cornerRadiusDp: Float,
    fraction: Float
): Shape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val minSide = min(size.width, size.height)
    val basePx = (cornerRadiusDp / 28f) * (minSide * 0.22f)
    val rStart = folderCornerFractionOrDp(closed, cornerRadiusDp, minSide, basePx)
    val rEnd = folderCornerFractionOrDp(opened, cornerRadiusDp, minSide, basePx)
    val r = rStart + (rEnd - rStart) * fraction.coerceIn(0f, 1f)
    addRoundRect(RoundRect(Rect(0f, 0f, size.width, size.height), CornerRadius(r, r)))
}
