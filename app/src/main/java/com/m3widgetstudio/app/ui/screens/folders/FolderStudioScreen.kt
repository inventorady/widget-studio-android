package com.m3widgetstudio.app.ui.screens.folders

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.domain.model.CuratedWallpaperPalettes
import com.m3widgetstudio.app.domain.model.FolderConfig
import com.m3widgetstudio.app.domain.model.FolderLayoutStyle
import com.m3widgetstudio.app.domain.model.FolderRotationStyle
import com.m3widgetstudio.app.domain.model.FolderShapeStyle
import com.m3widgetstudio.app.domain.model.InstalledAppInfo
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.ColorPickerModal
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox
import com.m3widgetstudio.app.ui.theme.parseHexColor
import com.m3widgetstudio.app.ui.theme.resolveFolderColors
import com.m3widgetstudio.app.widget.FolderOverlayActivity
import com.m3widgetstudio.app.widget.interpolatedFolderShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private enum class FolderColorSlot(val title: String) {
    BACKGROUND("Folder Background Color"),
    TEXT("Folder Text Color"),
    ACCENT("Folder Accent Color")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FolderStudioScreen(
    uiState: M3UiState,
    initialFolderId: String? = null,
    onLoadInstalledApps: () -> Unit,
    onSaveFolder: (FolderConfig, (FolderConfig) -> Unit) -> Unit,
    onDuplicateFolder: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onPinFolder: (FolderConfig) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as? M3WidgetStudioApp
    val appsProvider = app?.container?.installedAppsProvider

    LaunchedEffect(Unit) { onLoadInstalledApps() }

    val initialTarget = remember(initialFolderId, uiState.folders) {
        uiState.folders.firstOrNull { it.id == initialFolderId }
            ?: uiState.folders.firstOrNull()
            ?: FolderConfig(
                name = "Quick Apps",
                packageNames = uiState.installedApps.take(6).map { it.packageName }
            )
    }

    var baseline by remember { mutableStateOf(initialTarget) }
    var draft by remember { mutableStateOf(initialTarget) }
    var hydratedFolderId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialFolderId, uiState.folders) {
        val target = uiState.folders.firstOrNull { it.id == (initialFolderId ?: draft.id) }
            ?: uiState.folders.firstOrNull()
        if (target != null && hydratedFolderId != target.id) {
            baseline = target
            draft = target
            hydratedFolderId = target.id
        }
    }

    var showAppPicker by remember { mutableStateOf(false) }
    var colorSlot by remember { mutableStateOf<FolderColorSlot?>(null) }
    var iconCache by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }
    var appLabels by remember { mutableStateOf<Map<String, InstalledAppInfo>>(emptyMap()) }

    LaunchedEffect(draft.packageNames, uiState.installedApps, showAppPicker) {
        if (appsProvider == null) return@LaunchedEffect
        val keys = (draft.packageNames + if (showAppPicker) uiState.installedApps.map { it.packageName } else emptyList()).distinct()
        withContext(Dispatchers.IO) {
            val infos = HashMap<String, InstalledAppInfo>()
            val bmps = HashMap<String, Bitmap>(iconCache)
            keys.forEach { pkg ->
                val resolved = appsProvider.resolvePackageInfo(pkg)
                infos[pkg] = resolved
                if (!bmps.containsKey(pkg) && resolved.isAvailable) {
                    appsProvider.loadAppIconBitmap(pkg, 96)?.let { bmps[pkg] = it }
                }
            }
            appLabels = infos
            iconCache = bmps
        }
    }

    colorSlot?.let { slot ->
        val initHex = when (slot) {
            FolderColorSlot.BACKGROUND -> draft.backgroundColorHex
            FolderColorSlot.TEXT -> draft.textColorHex
            FolderColorSlot.ACCENT -> draft.accentColorHex
        }
        ColorPickerModal(
            title = slot.title,
            initialHex = initHex,
            onDismiss = { colorSlot = null },
            onColorSelected = { hex ->
                draft = when (slot) {
                    FolderColorSlot.BACKGROUND -> draft.copy(backgroundColorHex = hex, useMaterialYouDynamic = false)
                    FolderColorSlot.TEXT -> draft.copy(textColorHex = hex, useMaterialYouDynamic = false)
                    FolderColorSlot.ACCENT -> draft.copy(accentColorHex = hex, useMaterialYouDynamic = false)
                }
                colorSlot = null
            }
        )
    }

    if (showAppPicker) {
        AppPickerBottomSheet(
            allApps = uiState.installedApps,
            selectedPackages = draft.packageNames.toSet(),
            iconCache = iconCache,
            onTogglePackage = { pkg ->
                val list = draft.packageNames.toMutableList()
                if (pkg in list) list.remove(pkg) else list.add(pkg)
                draft = draft.copy(packageNames = list)
            },
            onDismiss = { showAppPicker = false }
        )
    }

    fun launchFolderOverlayTest(ctx: Context, saved: FolderConfig) {
        val intent = Intent(ctx, FolderOverlayActivity::class.java).apply {
            action = "com.m3widgetstudio.OPEN_FOLDER_PREVIEW_${saved.id}"
            putExtra(FolderOverlayActivity.EXTRA_FOLDER_ID, saved.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION
        }
        ctx.startActivity(intent)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Folder Studio") },
                actions = {
                    IconButton(onClick = { draft = baseline }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset")
                    }
                    IconButton(onClick = {
                        onSaveFolder(draft) { saved ->
                            baseline = saved
                            draft = saved
                            hydratedFolderId = saved.id
                        }
                    }) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save Folder")
                    }
                }
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Folder Switcher & Creation Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Your App Folders (${uiState.folders.size})", style = MaterialTheme.typography.titleMedium)
                        FilledTonalButton(onClick = {
                            val fresh = FolderConfig(
                                id = UUID.randomUUID().toString(),
                                name = "Folder ${uiState.folders.size + 1}",
                                packageNames = uiState.installedApps.take(4).map { it.packageName },
                                wallpaperPaletteId = uiState.settings.selectedWallpaperPaletteId
                            )
                            onSaveFolder(fresh) { saved ->
                                baseline = saved
                                draft = saved
                                hydratedFolderId = saved.id
                            }
                        }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Folder")
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.folders, key = { it.id }) { f ->
                            FilterChip(
                                selected = draft.id == f.id,
                                onClick = {
                                    baseline = f
                                    draft = f
                                    hydratedFolderId = f.id
                                },
                                label = { Text("${f.name} (${f.packageNames.size})") }
                            )
                        }
                    }
                }
            }

            // Live Closed Folder Preview + Test Opening Animation Action
            item {
                WallpaperBackdropBox(
                    paletteId = draft.wallpaperPaletteId,
                    modifier = Modifier.fillMaxWidth().height(204.dp).clip(RoundedCornerShape(26.dp))
                ) {
                    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        ClosedFolderPreviewCard(
                            folder = draft,
                            iconCache = iconCache,
                            onClick = {
                                onSaveFolder(draft) { saved ->
                                    baseline = saved
                                    draft = saved
                                    launchFolderOverlayTest(context, saved)
                                }
                            }
                        )
                    }
                }
            }

            // Primary Actions Row (Test Animation, Save, Pin, Duplicate, Delete)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSaveFolder(draft) { saved ->
                                    baseline = saved
                                    draft = saved
                                    launchFolderOverlayTest(context, saved)
                                }
                            },
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Test Open", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = {
                                onSaveFolder(draft) { saved ->
                                    baseline = saved
                                    draft = saved
                                    onPinFolder(saved)
                                }
                            },
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Widget", maxLines = 1)
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onDuplicateFolder(draft.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Duplicate")
                        }
                        OutlinedButton(
                            enabled = uiState.folders.size > 1,
                            onClick = {
                                val nextTarget = uiState.folders.firstOrNull { it.id != draft.id }
                                onDeleteFolder(draft.id)
                                if (nextTarget != null) {
                                    baseline = nextTarget
                                    draft = nextTarget
                                    hydratedFolderId = nextTarget.id
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }

            // Apps Management Section (Add / Remove / Reorder — never launches app during editing!)
            item {
                FolderSectionCard("Apps in \"${draft.name}\" (${draft.packageNames.size})") {
                    Button(onClick = { onLoadInstalledApps(); showAppPicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Apps, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add / Remove Installed Apps")
                    }

                    if (draft.packageNames.isEmpty()) {
                        Text(
                            "No apps selected yet. Tap above to add installed apps.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            draft.packageNames.forEachIndexed { idx, pkg ->
                                val info = appLabels[pkg]
                                val bmp = iconCache[pkg]
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (bmp != null) {
                                            Image(bmp.asImageBitmap(), null, modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)))
                                        } else {
                                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(28.dp))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(info?.label ?: pkg, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            if (info?.isAvailable == false) {
                                                Text("App uninstalled / unavailable", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        IconButton(
                                            enabled = idx > 0,
                                            onClick = {
                                                val list = draft.packageNames.toMutableList()
                                                val moved = list.removeAt(idx)
                                                list.add(idx - 1, moved)
                                                draft = draft.copy(packageNames = list)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Up", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            enabled = idx < draft.packageNames.lastIndex,
                                            onClick = {
                                                val list = draft.packageNames.toMutableList()
                                                val moved = list.removeAt(idx)
                                                list.add(idx + 1, moved)
                                                draft = draft.copy(packageNames = list)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Down", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                draft = draft.copy(packageNames = draft.packageNames.filterNot { it == pkg })
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Remove App", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Folder Identity & Title Visibility
            item {
                FolderSectionCard("Identity & Title Visibility") {
                    OutlinedTextField(
                        value = draft.name,
                        onValueChange = { if (it.length <= 40) draft = draft.copy(name = it) },
                        label = { Text("Folder Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show Title on Closed Widget")
                        Switch(checked = draft.showTitleClosed, onCheckedChange = { draft = draft.copy(showTitleClosed = it) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show Title Inside Opened Folder")
                        Switch(checked = draft.showTitleOpened, onCheckedChange = { draft = draft.copy(showTitleOpened = it) })
                    }
                }
            }

            // Closed & Opened Shape Transformations
            item {
                FolderSectionCard("Shape System & Corner Radius") {
                    Text("Closed Home-Screen Shape", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderShapeStyle.entries.forEach { s ->
                            FilterChip(selected = draft.closedShape == s, onClick = { draft = draft.copy(closedShape = s) }, label = { Text(s.label) })
                        }
                    }
                    Text("Opened Overlay Shape", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderShapeStyle.entries.forEach { s ->
                            FilterChip(selected = draft.openedShape == s, onClick = { draft = draft.copy(openedShape = s) }, label = { Text(s.label) })
                        }
                    }
                    Text("Corner Radius: ${draft.cornerRadiusDp.roundToInt()}dp")
                    Slider(value = draft.cornerRadiusDp, onValueChange = { draft = draft.copy(cornerRadiusDp = it) }, valueRange = 0f..40f)
                }
            }

            // Rotation & Opening Animation Settings
            item {
                FolderSectionCard("Opening & 3D Rotation Animation") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderRotationStyle.entries.forEach { a ->
                            FilterChip(selected = draft.animationStyle == a, onClick = { draft = draft.copy(animationStyle = a) }, label = { Text(a.label) })
                        }
                    }
                    Text("Rotation Intensity: ${String.format(Locale.US, "%.2fx", draft.rotationIntensity)}")
                    Slider(value = draft.rotationIntensity, onValueChange = { draft = draft.copy(rotationIntensity = it) }, valueRange = 0f..1.5f)
                    Text("Animation Speed: ${String.format(Locale.US, "%.2fx", draft.animationSpeed)}")
                    Slider(value = draft.animationSpeed, onValueChange = { draft = draft.copy(animationSpeed = it) }, valueRange = 0.5f..2.0f)
                }
            }

            // Colors & Transparency
            item {
                FolderSectionCard("Colors & Background Transparency") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Dynamic Material You Colors")
                        Switch(checked = draft.useMaterialYouDynamic, onCheckedChange = { draft = draft.copy(useMaterialYouDynamic = it) })
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CuratedWallpaperPalettes.all.forEach { p ->
                            FilterChip(
                                selected = draft.wallpaperPaletteId == p.id && draft.useMaterialYouDynamic,
                                onClick = { draft = draft.copy(wallpaperPaletteId = p.id, useMaterialYouDynamic = true) },
                                label = { Text(p.name) }
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderColorButton("Bg", draft.backgroundColorHex, Modifier.weight(1f)) { colorSlot = FolderColorSlot.BACKGROUND }
                        FolderColorButton("Text", draft.textColorHex, Modifier.weight(1f)) { colorSlot = FolderColorSlot.TEXT }
                        FolderColorButton("Accent", draft.accentColorHex, Modifier.weight(1f)) { colorSlot = FolderColorSlot.ACCENT }
                    }
                    Text("Transparency: ${(draft.transparency * 100).roundToInt()}%")
                    Slider(value = draft.transparency, onValueChange = { draft = draft.copy(transparency = it) }, valueRange = 0.15f..1.0f)
                }
            }

            // Layout, Columns, Icon Size, Spacing & Padding
            item {
                FolderSectionCard("Layout, Columns & Icon Spacing") {
                    Text("Closed Folder Preview Layout", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderLayoutStyle.entries.forEach { l ->
                            FilterChip(selected = draft.layoutStyle == l, onClick = { draft = draft.copy(layoutStyle = l) }, label = { Text(l.label) })
                        }
                    }
                    Text("Opened Columns: ${draft.columns}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (2..5).forEach { cols ->
                            FilterChip(selected = draft.columns == cols, onClick = { draft = draft.copy(columns = cols) }, label = { Text("$cols Cols") })
                        }
                    }
                    Text("App Icon Size: ${draft.iconSizeDp}dp")
                    Slider(value = draft.iconSizeDp.toFloat(), onValueChange = { draft = draft.copy(iconSizeDp = it.roundToInt()) }, valueRange = 38f..72f)
                    Text("App Icon Spacing: ${draft.iconSpacingDp}dp")
                    Slider(value = draft.iconSpacingDp.toFloat(), onValueChange = { draft = draft.copy(iconSpacingDp = it.roundToInt()) }, valueRange = 6f..24f)
                    Text("Folder Padding: ${draft.folderPaddingDp}dp")
                    Slider(value = draft.folderPaddingDp.toFloat(), onValueChange = { draft = draft.copy(folderPaddingDp = it.roundToInt()) }, valueRange = 8f..28f)
                }
            }
        }
    }
}

@Composable
private fun ClosedFolderPreviewCard(
    folder: FolderConfig,
    iconCache: Map<String, Bitmap>,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val sysDark = isSystemInDarkTheme()
    val cols = remember(folder, sysDark) { resolveFolderColors(context, folder, sysDark) }
    val bg = parseHexColor(cols.bgHex).copy(alpha = folder.transparency.coerceIn(0.15f, 1f))
    val txt = parseHexColor(cols.textHex)
    val acc = parseHexColor(cols.accentHex)
    val shape = remember(folder.closedShape, folder.cornerRadiusDp) {
        interpolatedFolderShape(folder.closedShape, folder.closedShape, folder.cornerRadiusDp, 0f)
    }

    val widthMod = if (folder.layoutStyle == FolderLayoutStyle.ROW_CAPSULE || folder.closedShape == FolderShapeStyle.PILL) {
        Modifier.fillMaxWidth(0.92f).height(92.dp)
    } else {
        Modifier.size(152.dp)
    }

    Box(
        modifier = widthMod
            .clip(shape)
            .background(bg)
            .border(1.4.dp, acc.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick)
            .padding(folder.folderPaddingDp.coerceIn(8, 28).dp),
        contentAlignment = Alignment.Center
    ) {
        val valid = folder.packageNames.mapNotNull { iconCache[it] }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (valid.isEmpty()) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = acc, modifier = Modifier.size(34.dp))
            } else {
                when (folder.layoutStyle) {
                    FolderLayoutStyle.ROW_CAPSULE -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        valid.take(4).forEach { Image(it.asImageBitmap(), null, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp))) }
                    }
                    FolderLayoutStyle.GRID_3X3 -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (r in 0..2) {
                            val row = valid.drop(r * 3).take(3)
                            if (row.isEmpty()) break
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                row.forEach { Image(it.asImageBitmap(), null, modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))) }
                            }
                        }
                    }
                    FolderLayoutStyle.HERO_BADGES -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(valid.first().asImageBitmap(), null, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)))
                        if (valid.size > 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    valid.drop(1).take(2).forEach { Image(it.asImageBitmap(), null, modifier = Modifier.size(20.dp).clip(RoundedCornerShape(6.dp))) }
                                }
                                if (valid.size > 3) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        valid.drop(3).take(2).forEach { Image(it.asImageBitmap(), null, modifier = Modifier.size(20.dp).clip(RoundedCornerShape(6.dp))) }
                                    }
                                }
                            }
                        }
                    }
                    FolderLayoutStyle.GRID_2X2 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0..1) {
                            val row = valid.drop(r * 2).take(2)
                            if (row.isEmpty()) break
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { Image(it.asImageBitmap(), null, modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))) }
                            }
                        }
                    }
                }
            }
            if (folder.showTitleClosed) {
                Spacer(Modifier.height(5.dp))
                Text(folder.name, color = txt, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppPickerBottomSheet(
    allApps: List<InstalledAppInfo>,
    selectedPackages: Set<String>,
    iconCache: Map<String, Bitmap>,
    onTogglePackage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(allApps, search) {
        val q = search.trim()
        if (q.isEmpty()) allApps else allApps.filter { it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 24.dp)) {
            Text("Select Apps (${selectedPackages.size} chosen)", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("Search installed apps…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    val chosen = app.packageName in selectedPackages
                    val bmp = iconCache[app.packageName]
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth().clickable { onTogglePackage(app.packageName) }
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (bmp != null) {
                                Image(bmp.asImageBitmap(), null, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)))
                            } else {
                                Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(app.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(
                                if (chosen) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderSectionCard(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun FolderColorButton(label: String, hex: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(20.dp).clip(CircleShape).background(parseHexColor(hex)).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}
