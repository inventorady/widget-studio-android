package com.m3widgetstudio.app.ui.screens.studio

import android.content.Intent
import android.os.Build
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.data.backup.M3BackupCodec
import com.m3widgetstudio.app.data.system.AdaptiveRoutineEngine
import com.m3widgetstudio.app.domain.model.BackgroundStyle
import com.m3widgetstudio.app.domain.model.ColorPalettePreset
import com.m3widgetstudio.app.domain.model.CompassSnapshot
import com.m3widgetstudio.app.domain.model.CuratedWallpaperPalettes
import com.m3widgetstudio.app.domain.model.CustomColorTheme
import com.m3widgetstudio.app.domain.model.PremiumColorPalettes
import com.m3widgetstudio.app.domain.model.TemplateCategory
import com.m3widgetstudio.app.domain.model.WidgetAlignment
import com.m3widgetstudio.app.domain.model.WidgetAnimationDirection
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetAnimationTrigger
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetDateFormat
import com.m3widgetstudio.app.domain.model.WidgetDesignStyle
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetFontWeightOption
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.domain.model.WidgetLayoutMode
import com.m3widgetstudio.app.domain.model.WidgetShapeStyle
import com.m3widgetstudio.app.domain.model.WidgetSourceKind
import com.m3widgetstudio.app.domain.model.WidgetThemeOverride
import com.m3widgetstudio.app.domain.model.WorldClockCatalog
import com.m3widgetstudio.app.domain.model.customizationSpec
import com.m3widgetstudio.app.domain.model.defaultAnimationStyle
import com.m3widgetstudio.app.domain.model.defaultShapeStyle
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.ColorPickerModal
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox
import com.m3widgetstudio.app.ui.theme.parseHexColor
import com.m3widgetstudio.app.ui.theme.resolveWidgetColors
import com.m3widgetstudio.app.utils.WidgetFormattingUtils
import androidx.compose.foundation.isSystemInDarkTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.util.Locale
import kotlin.math.roundToInt

private enum class ColorSlot(val title: String) {
    BACKGROUND("Background Color"),
    PRIMARY("Primary Color"),
    SECONDARY("Secondary Color"),
    ACCENT("Accent Color"),
    TEXT("Text Color"),
    ICON("Icon Color"),
    BORDER("Border Color"),
    GLOW("Glow Color"),
    GRAD_START("Gradient Start Color"),
    GRAD_MID("Gradient Middle Color"),
    GRAD_END("Gradient End Color")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizationStudioScreen(
    uiState: M3UiState,
    widgetId: String?,
    categoryName: String?,
    initialWidthCells: Int? = null,
    initialHeightCells: Int? = null,
    targetAppWidgetId: Int? = null,
    compassFlow: Flow<CompassSnapshot> = emptyFlow(),
    onSave: (WidgetConfig, Boolean, (WidgetConfig) -> Unit) -> Unit,
    onPin: (WidgetConfig) -> Unit,
    onMediaAction: (String) -> Unit,
    onNextQuote: () -> Unit,
    onTicTacToeCell: (Int) -> Unit,
    onTicTacToeReset: () -> Unit,
    onRefreshWeather: (String, Boolean) -> Unit,
    onShiftStack: (Int, Int) -> Unit = { _, _ -> },
    onToggleHabit: (String) -> Unit = {},
    onAddHabit: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteHabit: (String) -> Unit = {},
    onAddTodoList: (String) -> Unit = {},
    onAddTodoTask: (String, String) -> Unit = { _, _ -> },
    onToggleTodoTask: (String) -> Unit = {},
    onDeleteTodoTask: (String) -> Unit = {},
    onDeleteTodoList: (String) -> Unit = {},
    onAddWater: (Int) -> Unit = {},
    onUpdateWaterGoal: (Int, String) -> Unit = { _, _ -> },
    onResetWaterToday: () -> Unit = {},
    onFocusAction: (String) -> Unit = {},
    onConfigureFocus: (Int, Int) -> Unit = { _, _ -> },
    onSaveCountdown: (String, Long, String) -> Unit = { _, _, _ -> },
    onDeleteCountdown: (String) -> Unit = {},
    onNextCountdown: () -> Unit = {},
    onSaveAsTemplate: (String, String, TemplateCategory, WidgetConfig) -> Unit = { _, _, _, _ -> },
    onSaveColorTheme: (String, WidgetConfig) -> Unit = { _, _ -> },
    onDeleteColorTheme: (String) -> Unit = {},
    onApplyColorThemeToWidgets: (CustomColorTheme, Set<String>) -> Unit = { _, _ -> },
    onOpenSearchStudio: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    fun makeInitialDraft(): WidgetConfig {
        val fromSaved = widgetId?.let { id -> uiState.allWidgets.firstOrNull { it.id == id } }
        if (fromSaved != null) return fromSaved
        val fromBindingSnapshot = targetAppWidgetId?.takeIf { it > 0 }?.let { awId ->
            uiState.bindings.firstOrNull { it.appWidgetId == awId }
                ?.configSnapshotJson
                ?.let { M3BackupCodec.decodeSnapshot(it) }
        }
        if (fromBindingSnapshot != null) return fromBindingSnapshot
        val cat = categoryName?.let { WidgetCategory.fromName(it) } ?: WidgetCategory.DIGITAL_EXPRESSIVE
        val spec = cat.customizationSpec()
        val requestedSize = if (initialWidthCells != null && initialHeightCells != null &&
            (initialWidthCells to initialHeightCells) in spec.supportedSizes
        ) {
            initialWidthCells to initialHeightCells
        } else {
            cat.defaultWidthCells to cat.defaultHeightCells
        }
        return WidgetConfig(
            name = cat.displayName,
            category = cat,
            wallpaperPaletteId = uiState.settings.selectedWallpaperPaletteId,
            useMaterialYouDynamic = uiState.settings.dynamicColorEnabled,
            shapeStyle = cat.defaultShapeStyle(),
            use24Hour = uiState.settings.defaultUse24Hour,
            weatherUseCelsius = uiState.settings.defaultUseCelsius,
            weatherCity = uiState.settings.weatherCity,
            weatherUseGps = uiState.settings.weatherUseGps,
            widthCells = requestedSize.first,
            heightCells = requestedSize.second,
            animationStyle = cat.defaultAnimationStyle()
        )
    }

    var baseline by remember(widgetId, categoryName, initialWidthCells, initialHeightCells, targetAppWidgetId) { mutableStateOf(makeInitialDraft()) }
    var draft by remember(widgetId, categoryName, initialWidthCells, initialHeightCells, targetAppWidgetId) { mutableStateOf(makeInitialDraft()) }
    var colorSlot by remember { mutableStateOf<ColorSlot?>(null) }
    var showSaveTemplateDialog by remember { mutableStateOf(false) }
    var showSaveColorThemeDialog by remember { mutableStateOf(false) }
    var batchApplyTheme by remember { mutableStateOf<CustomColorTheme?>(null) }
    var previewFlipToggled by remember { mutableStateOf(false) }
    val sysDark = isSystemInDarkTheme()
    val triggerSave: (Boolean) -> Unit = { andPin ->
        onSave(draft, andPin) { saved ->
            baseline = saved
            draft = saved
            if (andPin) onPin(saved)
        }
    }

    val spec = remember(draft.category) { draft.category.customizationSpec() }
    val activeCompassFlow = remember(draft.category, compassFlow) {
        if (draft.category == WidgetCategory.COMPASS) compassFlow else emptyFlow()
    }
    val liveCompass by activeCompassFlow.collectAsState(initial = uiState.live.compass)
    val studioLive = remember(uiState.live, liveCompass, draft.category) {
        if (draft.category == WidgetCategory.COMPASS) uiState.live.copy(compass = liveCompass) else uiState.live
    }

    var hydratedKey by remember(widgetId, targetAppWidgetId) { mutableStateOf<String?>(null) }
    LaunchedEffect(widgetId, targetAppWidgetId, uiState.allWidgets, uiState.bindings) {
        val key = widgetId ?: targetAppWidgetId?.takeIf { it > 0 }?.let { "aw_$it" }
        if (key != null && hydratedKey != key) {
            val found = widgetId?.let { id -> uiState.allWidgets.firstOrNull { it.id == id } }
                ?: targetAppWidgetId?.takeIf { it > 0 }?.let { awId ->
                    uiState.bindings.firstOrNull { it.appWidgetId == awId }
                        ?.configSnapshotJson
                        ?.let { M3BackupCodec.decodeSnapshot(it) }
                }
            if (found != null) {
                baseline = found
                draft = found
                hydratedKey = key
            }
        }
    }

    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            draft = draft.copy(photoUri = uri.toString())
        }
    }

    fun recommendedDefaultsFor(cat: WidgetCategory): WidgetConfig = WidgetConfig(
        id = draft.id,
        name = cat.displayName,
        category = cat,
        wallpaperPaletteId = uiState.settings.selectedWallpaperPaletteId,
        useMaterialYouDynamic = uiState.settings.dynamicColorEnabled,
        shapeStyle = cat.defaultShapeStyle(),
        use24Hour = uiState.settings.defaultUse24Hour,
        weatherUseCelsius = uiState.settings.defaultUseCelsius,
        weatherCity = uiState.settings.weatherCity,
        weatherUseGps = uiState.settings.weatherUseGps,
        widthCells = cat.defaultWidthCells,
        heightCells = cat.defaultHeightCells,
        animationStyle = cat.defaultAnimationStyle(),
        isFavorite = draft.isFavorite,
        isPreset = false
    )

    val contactLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            var displayName = "Contact"
            var phone = ""
            runCatching {
                context.contentResolver.query(
                    uri,
                    arrayOf(
                        ContactsContract.Contacts._ID,
                        ContactsContract.Contacts.DISPLAY_NAME,
                        ContactsContract.Contacts.HAS_PHONE_NUMBER
                    ),
                    null,
                    null,
                    null
                )?.use { c ->
                    if (c.moveToFirst()) {
                        val contactId = c.getString(0)
                        displayName = c.getString(1) ?: "Contact"
                        val hasPhone = c.getInt(2) > 0
                        if (hasPhone && !contactId.isNullOrBlank()) {
                            runCatching {
                                context.contentResolver.query(
                                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                    arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                                    arrayOf(contactId),
                                    null
                                )?.use { pc ->
                                    if (pc.moveToFirst()) phone = pc.getString(0).orEmpty()
                                }
                            }
                        }
                    }
                }
            }
            draft = draft.copy(contactUri = uri.toString(), contactName = displayName, contactPhone = phone)
        }
    }

    colorSlot?.let { slot ->
        val curHex = when (slot) {
            ColorSlot.BACKGROUND -> draft.backgroundColorHex
            ColorSlot.PRIMARY -> draft.primaryColorHex.ifBlank { draft.accentColorHex }
            ColorSlot.SECONDARY -> draft.secondaryColorHex.ifBlank { draft.backgroundColorHex }
            ColorSlot.ACCENT -> draft.accentColorHex
            ColorSlot.TEXT -> draft.textColorHex
            ColorSlot.ICON -> draft.iconColorHex.ifBlank { draft.accentColorHex }
            ColorSlot.BORDER -> draft.borderColorHex.ifBlank { draft.accentColorHex }
            ColorSlot.GLOW -> draft.glowColorHex.ifBlank { draft.accentColorHex }
            ColorSlot.GRAD_START -> draft.gradientStartHex.ifBlank { draft.backgroundColorHex }
            ColorSlot.GRAD_MID -> draft.gradientMidHex.ifBlank { draft.backgroundColorHex }
            ColorSlot.GRAD_END -> draft.gradientEndHex.ifBlank { draft.accentColorHex }
        }
        ColorPickerModal(
            title = slot.title,
            initialHex = curHex,
            onDismiss = { colorSlot = null },
            onColorSelected = { hex ->
                draft = when (slot) {
                    ColorSlot.BACKGROUND -> draft.copy(backgroundColorHex = hex, useMaterialYouDynamic = false)
                    ColorSlot.PRIMARY -> draft.copy(primaryColorHex = hex, useMaterialYouDynamic = false)
                    ColorSlot.SECONDARY -> draft.copy(secondaryColorHex = hex, useMaterialYouDynamic = false)
                    ColorSlot.ACCENT -> draft.copy(accentColorHex = hex, useMaterialYouDynamic = false)
                    ColorSlot.TEXT -> draft.copy(textColorHex = hex, useMaterialYouDynamic = false)
                    ColorSlot.ICON -> draft.copy(iconColorHex = hex, useMaterialYouDynamic = false)
                    ColorSlot.BORDER -> draft.copy(borderColorHex = hex)
                    ColorSlot.GLOW -> draft.copy(glowColorHex = hex, useMaterialYouDynamic = false)
                    ColorSlot.GRAD_START -> draft.copy(gradientStartHex = hex, backgroundStyle = BackgroundStyle.GRADIENT, useMaterialYouDynamic = false)
                    ColorSlot.GRAD_MID -> draft.copy(gradientMidHex = hex, backgroundStyle = BackgroundStyle.GRADIENT, useMaterialYouDynamic = false)
                    ColorSlot.GRAD_END -> draft.copy(gradientEndHex = hex, backgroundStyle = BackgroundStyle.GRADIENT, useMaterialYouDynamic = false)
                }
                colorSlot = null
            }
        )
    }

    if (showSaveColorThemeDialog) {
        var themeName by remember(draft.name) { mutableStateOf("${draft.name} Palette") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showSaveColorThemeDialog = false },
            title = { Text("Save Custom Color Theme") },
            text = {
                OutlinedTextField(
                    value = themeName,
                    onValueChange = { if (it.length <= 40) themeName = it },
                    label = { Text("Theme Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (themeName.isNotBlank()) {
                        onSaveColorTheme(themeName, draft)
                        showSaveColorThemeDialog = false
                    }
                }) { Text("Save Theme") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showSaveColorThemeDialog = false }) { Text("Cancel") }
            }
        )
    }

    batchApplyTheme?.let { theme ->
        var selectedWidgetIds by remember(theme.id) { mutableStateOf(uiState.allWidgets.map { it.id }.toSet()) }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { batchApplyTheme = null },
            title = { Text("Apply \"${theme.name}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Select saved widgets to update with this color theme:", style = MaterialTheme.typography.bodySmall)
                    uiState.allWidgets.take(10).forEach { w ->
                        val checked = w.id in selectedWidgetIds
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                selectedWidgetIds = if (checked) selectedWidgetIds - w.id else selectedWidgetIds + w.id
                            }.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(w.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Switch(checked = checked, onCheckedChange = { on ->
                                selectedWidgetIds = if (on) selectedWidgetIds + w.id else selectedWidgetIds - w.id
                            })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onApplyColorThemeToWidgets(theme, selectedWidgetIds)
                    batchApplyTheme = null
                }) { Text("Apply (${selectedWidgetIds.size})") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { batchApplyTheme = null }) { Text("Cancel") }
            }
        )
    }

    if (showSaveTemplateDialog) {
        var tplName by remember(draft.name) { mutableStateOf(draft.name) }
        var tplDesc by remember { mutableStateOf("Saved custom ${draft.category.displayName} style") }
        var tplCat by remember { mutableStateOf(TemplateCategory.MATERIAL_YOU) }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showSaveTemplateDialog = false },
            title = { Text("Save as Template") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tplName,
                        onValueChange = { if (it.length <= 40) tplName = it },
                        label = { Text("Template Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tplDesc,
                        onValueChange = { if (it.length <= 90) tplDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TemplateCategory.entries.forEach { tc ->
                            FilterChip(selected = tplCat == tc, onClick = { tplCat = tc }, label = { Text(tc.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (tplName.isNotBlank()) {
                        onSaveAsTemplate(tplName, tplDesc, tplCat, draft)
                        showSaveTemplateDialog = false
                    }
                }) { Text("Save Preset") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showSaveTemplateDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                },
                title = { Text("Customization Studio") },
                actions = {
                    IconButton(onClick = { draft = baseline }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset")
                    }
                    IconButton(onClick = { triggerSave(false) }) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save")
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
            // Template Context Chip
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(draft.category.group.title.uppercase(Locale.US), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(draft.category.displayName, style = MaterialTheme.typography.titleMedium)
                            if (targetAppWidgetId != null && targetAppWidgetId > 0) {
                                Text(
                                    "Home Screen Instance #$targetAppWidgetId (Independent)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text("${draft.widthCells}×${draft.heightCells}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }

            // Live Realistic Home-Screen Preview
            item {
                val previewHeight = when {
                    draft.heightCells >= 4 -> 220.dp
                    draft.heightCells <= 1 -> 95.dp
                    else -> 148.dp
                }
                WallpaperBackdropBox(
                    paletteId = draft.wallpaperPaletteId,
                    modifier = Modifier.fillMaxWidth().height(previewHeight + 36.dp).clip(RoundedCornerShape(26.dp))
                ) {
                    Box(Modifier.fillMaxSize().padding(18.dp), contentAlignment = Alignment.Center) {
                        M3WidgetPreviewCard(
                            config = draft,
                            live = studioLive,
                            onMediaAction = onMediaAction,
                            onNextQuote = onNextQuote,
                            onTicTacToeCell = onTicTacToeCell,
                            onResetTicTacToe = onTicTacToeReset,
                            onRefreshWeather = { onRefreshWeather(draft.weatherCity, draft.weatherUseGps) },
                            onShiftStack = onShiftStack,
                            onToggleHabit = onToggleHabit,
                            onToggleTodoTask = onToggleTodoTask,
                            onAddWater = onAddWater,
                            onFocusAction = onFocusAction,
                            onNextCountdown = onNextCountdown,
                            forceFlipped = previewFlipToggled,
                            reducedMotion = uiState.settings.reducedMotion,
                            modifier = Modifier
                                .fillMaxWidth(if (draft.widthCells <= 2) 0.56f else 0.96f)
                                .height(previewHeight)
                        )
                    }
                }
            }

            // Save & Pin Actions
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { draft = recommendedDefaultsFor(draft.category) }, modifier = Modifier.weight(0.9f)) {
                        Text("Defaults", maxLines = 1)
                    }
                    OutlinedButton(onClick = { draft = baseline }, modifier = Modifier.weight(0.8f)) {
                        Text("Reset", maxLines = 1)
                    }
                    Button(onClick = { triggerSave(false) }, modifier = Modifier.weight(1.0f)) {
                        Text("Save", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = { triggerSave(true) },
                        modifier = Modifier.weight(0.95f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pin", maxLines = 1)
                    }
                }
            }

            // Name & Dimensions (filtered to widget's real supported grid sizes)
            if (draft.category == WidgetCategory.SEARCH_BAR && onOpenSearchStudio != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Ultimate Search Bar Editor", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                Text("20 Search designs, shape studio, 10 palettes, motion & real shortcuts", style = MaterialTheme.typography.bodySmall)
                            }
                            Button(onClick = onOpenSearchStudio) { Text("Open") }
                        }
                    }
                }
            }
            item {
                StudioSectionCard("Identity & Supported Sizes") {
                    OutlinedTextField(
                        value = draft.name,
                        onValueChange = { if (it.length <= 50) draft = draft.copy(name = it) },
                        label = { Text("Widget Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        spec.supportedSizes.forEach { (w, h) ->
                            FilterChip(
                                selected = draft.widthCells == w && draft.heightCells == h,
                                onClick = { draft = draft.copy(widthCells = w, heightCells = h) },
                                label = { Text("${w}×${h}") }
                            )
                        }
                    }
                }
            }

            // Design Styles (All 14 Visual Themes)
            item {
                StudioSectionCard("Design Style (14 Looks)") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetDesignStyle.entries.forEach { ds ->
                            FilterChip(
                                selected = draft.designStyle == ds,
                                onClick = {
                                    draft = draft.copy(
                                        designStyle = ds,
                                        backgroundStyle = when (ds) {
                                            WidgetDesignStyle.GLASSMORPHISM -> BackgroundStyle.FROSTED_TONAL
                                            WidgetDesignStyle.GRADIENT, WidgetDesignStyle.HOLOGRAPHIC -> BackgroundStyle.GRADIENT
                                            else -> draft.backgroundStyle
                                        }
                                    )
                                },
                                label = { Text(ds.label) }
                            )
                        }
                    }
                    Text(draft.designStyle.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Colors, 14 Premium Palettes, Multi-Slot Picker & Custom Color Themes
            item {
                StudioSectionCard("Color Studio (${PremiumColorPalettes.all.size} Palettes & Custom Themes)") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Dynamic Material You Colors", style = MaterialTheme.typography.bodyLarge)
                            Text("Syncs automatically with wallpaper tones", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = draft.useMaterialYouDynamic,
                            onCheckedChange = { draft = draft.copy(useMaterialYouDynamic = it) }
                        )
                    }
                    Text("Wallpaper Dynamic Palettes", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            FilterChip(
                                selected = draft.wallpaperPaletteId == "system_dynamic" && draft.useMaterialYouDynamic,
                                onClick = { draft = draft.copy(wallpaperPaletteId = "system_dynamic", useMaterialYouDynamic = true) },
                                label = { Text("OS Wallpaper") }
                            )
                        }
                        CuratedWallpaperPalettes.all.forEach { pal ->
                            FilterChip(
                                selected = draft.wallpaperPaletteId == pal.id && draft.useMaterialYouDynamic,
                                onClick = { draft = draft.copy(wallpaperPaletteId = pal.id, useMaterialYouDynamic = true) },
                                label = { Text(pal.name) }
                            )
                        }
                    }
                    Text("14 Premium Studio Palettes", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PremiumColorPalettes.all.forEach { preset ->
                            FilterChip(
                                selected = !draft.useMaterialYouDynamic && draft.backgroundColorHex == preset.bgHex && draft.primaryColorHex == preset.primaryHex,
                                onClick = {
                                    draft = draft.copy(
                                        useMaterialYouDynamic = false,
                                        backgroundColorHex = preset.bgHex,
                                        primaryColorHex = preset.primaryHex,
                                        secondaryColorHex = preset.secondaryHex,
                                        accentColorHex = preset.accentHex,
                                        textColorHex = preset.textHex,
                                        iconColorHex = preset.iconHex,
                                        borderColorHex = preset.borderHex,
                                        glowColorHex = preset.glowHex,
                                        gradientStartHex = preset.gradStartHex,
                                        gradientMidHex = preset.gradMidHex,
                                        gradientEndHex = preset.gradEndHex
                                    )
                                },
                                label = { Text(preset.name) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetThemeOverride.entries.forEach { t ->
                            FilterChip(
                                selected = draft.themeOverride == t,
                                onClick = { draft = draft.copy(themeOverride = t) },
                                label = { Text(t.label) }
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorChipButton("Bg", draft.backgroundColorHex, Modifier.weight(1f)) { colorSlot = ColorSlot.BACKGROUND }
                        ColorChipButton("Primary", draft.primaryColorHex.ifBlank { draft.accentColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.PRIMARY }
                        ColorChipButton("Secondary", draft.secondaryColorHex.ifBlank { draft.backgroundColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.SECONDARY }
                        ColorChipButton("Accent", draft.accentColorHex, Modifier.weight(1f)) { colorSlot = ColorSlot.ACCENT }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorChipButton("Text", draft.textColorHex, Modifier.weight(1f)) { colorSlot = ColorSlot.TEXT }
                        ColorChipButton("Icon", draft.iconColorHex.ifBlank { draft.accentColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.ICON }
                        ColorChipButton("Border", draft.borderColorHex.ifBlank { draft.accentColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.BORDER }
                        ColorChipButton("Glow", draft.glowColorHex.ifBlank { draft.accentColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.GLOW }
                    }
                    Text("Custom 3-Stop Gradient Editor", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorChipButton("Start", draft.gradientStartHex.ifBlank { draft.backgroundColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.GRAD_START }
                        ColorChipButton("Mid", draft.gradientMidHex.ifBlank { draft.backgroundColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.GRAD_MID }
                        ColorChipButton("End", draft.gradientEndHex.ifBlank { draft.accentColorHex }, Modifier.weight(1f)) { colorSlot = ColorSlot.GRAD_END }
                    }
                    Text("Shadow Intensity: ${(draft.shadowIntensity * 100).roundToInt()}%")
                    Slider(value = draft.shadowIntensity, onValueChange = { draft = draft.copy(shadowIntensity = it) }, valueRange = 0f..1f)

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { showSaveColorThemeDialog = true }, modifier = Modifier.weight(1f)) {
                            Text("Save Color Theme")
                        }
                        if (draft.borderColorHex.isNotBlank() || draft.gradientStartHex.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    draft = draft.copy(borderColorHex = "", borderWidthDp = 1f, gradientStartHex = "", gradientMidHex = "", gradientEndHex = "")
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Clear Border/Grad") }
                        }
                    }

                    if (uiState.colorThemes.isNotEmpty()) {
                        Text("Saved Custom Color Themes (${uiState.colorThemes.size})", style = MaterialTheme.typography.labelLarge)
                        uiState.colorThemes.forEach { savedTheme ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(savedTheme.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                androidx.compose.material3.TextButton(onClick = { draft = savedTheme.applyTo(draft) }) { Text("Use") }
                                androidx.compose.material3.TextButton(onClick = { batchApplyTheme = savedTheme }) { Text("Multi-Apply") }
                                androidx.compose.material3.TextButton(onClick = { onDeleteColorTheme(savedTheme.id) }) { Text("Del") }
                            }
                        }
                    }

                    val resolvedCols = remember(draft, sysDark) { resolveWidgetColors(context, draft, sysDark) }
                    val ratio = remember(resolvedCols) { WidgetFormattingUtils.contrastRatio(resolvedCols.bgHex, resolvedCols.textHex) }
                    if (ratio < 3.0) {
                        Text(
                            String.format(Locale.US, "Low text contrast (%.1f:1) — consider higher contrast between background & text.", ratio),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Shape, Radius, Padding, Opacity
            item {
                StudioSectionCard("Shape, Spacing & Opacity") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        spec.allowedShapes.forEach { s ->
                            FilterChip(selected = draft.shapeStyle == s, onClick = { draft = draft.copy(shapeStyle = s) }, label = { Text(s.label) })
                        }
                    }
                    if (spec.supportsCornerRadius && (draft.shapeStyle == WidgetShapeStyle.ROUNDED || draft.shapeStyle == WidgetShapeStyle.SQUIRCLE)) {
                        Text("Corner Radius: ${draft.cornerRadiusDp.roundToInt()}dp")
                        Slider(value = draft.cornerRadiusDp, onValueChange = { draft = draft.copy(cornerRadiusDp = it) }, valueRange = 0f..36f)
                    }
                    Text("Internal Padding: ${draft.internalPaddingDp.roundToInt()}dp")
                    Slider(value = draft.internalPaddingDp, onValueChange = { draft = draft.copy(internalPaddingDp = it) }, valueRange = 8f..28f)
                    Text("Widget Opacity: ${(draft.opacity * 100).roundToInt()}%")
                    Slider(value = draft.opacity, onValueChange = { draft = draft.copy(opacity = it) }, valueRange = 0.15f..1.0f)
                    Text("Border Width: ${String.format(Locale.US, "%.1fdp", draft.borderWidthDp)}")
                    Slider(value = draft.borderWidthDp, onValueChange = { draft = draft.copy(borderWidthDp = it) }, valueRange = 0f..6f)
                    Text("Background Mode", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BackgroundStyle.entries.forEach { bgMode ->
                            FilterChip(
                                selected = draft.backgroundStyle == bgMode,
                                onClick = {
                                    draft = draft.copy(
                                        backgroundStyle = bgMode,
                                        useTonalGradient = bgMode == BackgroundStyle.GRADIENT
                                    )
                                },
                                label = { Text(bgMode.label) }
                            )
                        }
                    }
                    OutlinedButton(onClick = { showSaveTemplateDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Save Styling as Gallery Template")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Material You Tonal Gradient")
                            Text("Blends wallpaper primary & tertiary tonal surfaces", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = draft.useTonalGradient, onCheckedChange = { draft = draft.copy(useTonalGradient = it) })
                    }
                }
            }

            // Typography, Layout, Alignment, Icon Style (only when applicable to this widget)
            if (spec.supportsTypography || spec.supportsLayoutMode || spec.supportsAlignment || spec.supportsIconStyle) {
                item {
                    StudioSectionCard("Typography, Layout & Icons") {
                        if (spec.supportsTypography) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WidgetFontFamilyOption.entries.forEach { f ->
                                    FilterChip(selected = draft.fontFamily == f, onClick = { draft = draft.copy(fontFamily = f) }, label = { Text(f.label) })
                                }
                            }
                            Text("Font Size Scale: ${String.format(Locale.US, "%.2fx", draft.fontSizeScale)}")
                            Slider(value = draft.fontSizeScale, onValueChange = { draft = draft.copy(fontSizeScale = it) }, valueRange = 0.75f..1.45f)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WidgetFontWeightOption.entries.forEach { w ->
                                    FilterChip(selected = draft.fontWeight == w, onClick = { draft = draft.copy(fontWeight = w) }, label = { Text(w.label) })
                                }
                            }
                        }
                        if (spec.supportsLayoutMode) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                spec.allowedLayoutModes.forEach { l ->
                                    FilterChip(selected = draft.layoutMode == l, onClick = { draft = draft.copy(layoutMode = l) }, label = { Text(l.label) })
                                }
                            }
                        }
                        if (spec.supportsAlignment) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WidgetAlignment.entries.forEach { a ->
                                    FilterChip(selected = draft.alignment == a, onClick = { draft = draft.copy(alignment = a) }, label = { Text("Align: ${a.label}") })
                                }
                            }
                        }
                        if (spec.supportsIconStyle) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WidgetIconStyle.entries.forEach { ic ->
                                    FilterChip(selected = draft.iconStyle == ic, onClick = { draft = draft.copy(iconStyle = ic) }, label = { Text("Icon: ${ic.label}") })
                                }
                            }
                        }
                    }
                }
            }

            // Time, Date & Widget-Specific Source (only when relevant to this widget)
            if (spec.supportsDateFormat || spec.supports24Hour || spec.supportsShowSeconds || spec.sourceKind != WidgetSourceKind.NONE) {
                item {
                    StudioSectionCard("Date, Time & Widget Source") {
                        if (spec.supportsDateFormat) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WidgetDateFormat.entries.forEach { df ->
                                    FilterChip(selected = draft.dateFormat == df, onClick = { draft = draft.copy(dateFormat = df) }, label = { Text(df.label) })
                                }
                            }
                        }
                        if (spec.supports24Hour) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("24-Hour Clock Format")
                                Switch(checked = draft.use24Hour, onCheckedChange = { draft = draft.copy(use24Hour = it) })
                            }
                        }
                        if (spec.supportsShowSeconds) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (draft.category.name.startsWith("ANALOG_")) "Show Second Hand" else "Show Seconds (Digital Clock)")
                                Switch(checked = draft.showSeconds, onCheckedChange = { draft = draft.copy(showSeconds = it) })
                            }
                        }

                        when (spec.sourceKind) {
                            WidgetSourceKind.PHOTO -> {
                                OutlinedButton(onClick = { photoLauncher.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (draft.photoUri.isNotBlank()) "Change Selected Photo" else "Choose Photo from Device")
                                }
                            }
                            WidgetSourceKind.CONTACT -> {
                                OutlinedButton(onClick = { contactLauncher.launch(null) }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.PersonSearch, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (draft.contactName.isNotBlank()) "Contact: ${draft.contactName}" else "Pick Android Contact")
                                }
                            }
                            WidgetSourceKind.WEATHER -> {
                                OutlinedTextField(
                                    value = draft.weatherCity,
                                    onValueChange = { if (it.length <= 80) draft = draft.copy(weatherCity = it) },
                                    label = { Text("City Name (leave empty for GPS)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Use Device GPS Location")
                                    Switch(checked = draft.weatherUseGps, onCheckedChange = { draft = draft.copy(weatherUseGps = it) })
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Celsius (°C)")
                                    Switch(checked = draft.weatherUseCelsius, onCheckedChange = { draft = draft.copy(weatherUseCelsius = it) })
                                }
                                FilledTonalButton(onClick = { onRefreshWeather(draft.weatherCity, draft.weatherUseGps) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Fetch Live Weather Now")
                                }
                            }
                            WidgetSourceKind.CALENDAR -> Text("Events sync automatically from Android Calendar when READ_CALENDAR permission is granted in Settings.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            WidgetSourceKind.USAGE_ACCESS -> Text("Daily screen time requires optional Usage Access enabled in Settings.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            WidgetSourceKind.MEDIA_ACCESS -> Text("Track metadata uses Notification Listener access (Settings); transport controls always work cleanly.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            WidgetSourceKind.STEP_COUNTER -> Text("Reads device hardware step sensor (TYPE_STEP_COUNTER) with optional Activity Recognition permission.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            WidgetSourceKind.LOCATION -> Text("Shows reverse-geocoded city/locality when optional Location permission is granted.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            WidgetSourceKind.COMPASS -> Text(
                                if (liveCompass.sensorAvailable) "Live magnetometer heading active (${liveCompass.azimuthDegrees.roundToInt()}° ${liveCompass.cardinal})."
                                else "Compass magnetometer sensor unavailable on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            WidgetSourceKind.ADAPTIVE_RULES -> {
                                Text("Low Battery Alert Threshold: ${draft.adaptiveLowBatteryThreshold}%")
                                Slider(
                                    value = draft.adaptiveLowBatteryThreshold.toFloat(),
                                    onValueChange = { draft = draft.copy(adaptiveLowBatteryThreshold = it.roundToInt()) },
                                    valueRange = 5f..40f
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Surface Upcoming Calendar Event")
                                    Switch(checked = draft.adaptiveShowCalendarEvent, onCheckedChange = { draft = draft.copy(adaptiveShowCalendarEvent = it) })
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Surface Rain / Weather Alerts")
                                    Switch(checked = draft.adaptiveShowWeatherAlert, onCheckedChange = { draft = draft.copy(adaptiveShowWeatherAlert = it) })
                                }
                            }
                            WidgetSourceKind.SMART_STACK -> {
                                val selectedCats = remember(draft.stackCategoriesCsv) {
                                    AdaptiveRoutineEngine.parseStackCategories(draft.stackCategoriesCsv).toSet()
                                }
                                Text("Stack Cards (${selectedCats.size} active — tap ‹ / › on widget to cycle)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val candidates = listOf(
                                    WidgetCategory.DIGITAL_MINIMAL,
                                    WidgetCategory.WEATHER_COMPACT,
                                    WidgetCategory.BATTERY_PILL,
                                    WidgetCategory.CALENDAR_AGENDA,
                                    WidgetCategory.MUSIC_PLAYER,
                                    WidgetCategory.NETWORK_DASHBOARD,
                                    WidgetCategory.ADAPTIVE_ROUTINE,
                                    WidgetCategory.HABIT_NOTE,
                                    WidgetCategory.QUOTES_FACTS
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    candidates.forEach { catOption ->
                                        val isOn = catOption in selectedCats
                                        FilterChip(
                                            selected = isOn,
                                            onClick = {
                                                val mutable = selectedCats.toMutableSet()
                                                if (isOn && mutable.size > 1) mutable.remove(catOption) else mutable.add(catOption)
                                                draft = draft.copy(stackCategoriesCsv = mutable.joinToString(",") { it.name })
                                            },
                                            label = { Text(catOption.displayName) }
                                        )
                                    }
                                }
                            }
                            WidgetSourceKind.HABIT_NOTE -> {
                                OutlinedTextField(
                                    value = draft.noteBody,
                                    onValueChange = { if (it.length <= 160) draft = draft.copy(noteBody = it) },
                                    label = { Text("Pinned Note Fallback Text") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                var newHabitTitle by remember { mutableStateOf("") }
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newHabitTitle,
                                        onValueChange = { if (it.length <= 60) newHabitTitle = it },
                                        label = { Text("Add Daily Habit / Task") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalButton(onClick = {
                                        if (newHabitTitle.isNotBlank()) {
                                            onAddHabit(newHabitTitle, true)
                                            newHabitTitle = ""
                                        }
                                    }) { Text("Add") }
                                }
                                uiState.live.habitNotes.forEach { h ->
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${if (h.completedToday) "☑" else "☐"} ${h.title} (${h.streakCount}d)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        androidx.compose.material3.TextButton(onClick = { onDeleteHabit(h.id) }) { Text("Remove") }
                                    }
                                }
                            }
                            WidgetSourceKind.TODO_LIST -> {
                                val lists = uiState.live.todoLists
                                val activeList = lists.firstOrNull { it.id == draft.activeTodoListId } ?: lists.firstOrNull()
                                var newListName by remember { mutableStateOf("") }
                                var newTaskTitle by remember { mutableStateOf("") }
                                if (lists.isNotEmpty()) {
                                    Text("Select List for Widget", style = MaterialTheme.typography.labelLarge)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        lists.forEach { lst ->
                                            FilterChip(
                                                selected = activeList?.id == lst.id,
                                                onClick = { draft = draft.copy(activeTodoListId = lst.id) },
                                                label = { Text(lst.name) }
                                            )
                                        }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newListName,
                                        onValueChange = { if (it.length <= 28) newListName = it },
                                        label = { Text("New To-Do List") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(onClick = {
                                        if (newListName.isNotBlank()) {
                                            onAddTodoList(newListName)
                                            newListName = ""
                                        }
                                    }) { Text("Create") }
                                }
                                if (activeList != null) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = newTaskTitle,
                                            onValueChange = { if (it.length <= 80) newTaskTitle = it },
                                            label = { Text("Add task to ${activeList.name}") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilledTonalButton(onClick = {
                                            if (newTaskTitle.isNotBlank()) {
                                                onAddTodoTask(activeList.id, newTaskTitle)
                                                newTaskTitle = ""
                                            }
                                        }) { Text("Add") }
                                    }
                                    uiState.live.todoTasks.filter { it.listId == activeList.id }.forEach { t ->
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                "${if (t.isCompleted) "☑" else "☐"} ${t.title}",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f).clickable { onToggleTodoTask(t.id) }
                                            )
                                            androidx.compose.material3.TextButton(onClick = { onDeleteTodoTask(t.id) }) { Text("Delete") }
                                        }
                                    }
                                    if (lists.size > 1) {
                                        androidx.compose.material3.TextButton(onClick = { onDeleteTodoList(activeList.id) }) {
                                            Text("Delete List \"${activeList.name}\"")
                                        }
                                    }
                                }
                            }
                            WidgetSourceKind.WATER_TRACKER -> {
                                val water = uiState.live.waterIntake
                                Text("Today: ${water.totalMl} / ${water.goalMl} ml (${water.unit.uppercase()})")
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(onClick = { onAddWater(250) }, modifier = Modifier.weight(1f)) { Text("+250ml") }
                                    FilledTonalButton(onClick = { onAddWater(500) }, modifier = Modifier.weight(1f)) { Text("+500ml") }
                                    OutlinedButton(onClick = onResetWaterToday) { Text("Reset") }
                                }
                                Text("Daily Goal: ${water.goalMl} ml")
                                Slider(
                                    value = water.goalMl.toFloat(),
                                    onValueChange = { onUpdateWaterGoal(it.roundToInt(), water.unit) },
                                    valueRange = 1000f..4000f
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("ml", "oz").forEach { u ->
                                        FilterChip(
                                            selected = water.unit.equals(u, ignoreCase = true),
                                            onClick = { onUpdateWaterGoal(water.goalMl, u) },
                                            label = { Text("Unit: $u") }
                                        )
                                    }
                                }
                            }
                            WidgetSourceKind.BLUETOOTH_BATTERY -> {
                                val bt = uiState.live.bluetoothBattery
                                Text(
                                    when {
                                        !bt.hasPermission -> "Bluetooth permission missing — grant BLUETOOTH_CONNECT in Settings or Troubleshooting Wizard."
                                        !bt.bluetoothEnabled -> "Bluetooth radio is turned off."
                                        bt.devices.isEmpty() -> "No connected audio/watch devices found."
                                        else -> bt.devices.joinToString("\n") { d ->
                                            "${d.name} (${d.deviceTypeLabel}): ${d.batteryPercent?.let { "$it%" } ?: "Battery unavailable"}"
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            WidgetSourceKind.FOCUS_TIMER -> {
                                val focus = uiState.live.focusSession
                                var focusMins by remember(focus.durationMinutes) { mutableStateOf(focus.durationMinutes.toFloat()) }
                                var breakMins by remember(focus.breakMinutes) { mutableStateOf(focus.breakMinutes.toFloat()) }
                                Text("Focus Duration: ${focusMins.roundToInt()} min")
                                Slider(value = focusMins, onValueChange = { focusMins = it }, valueRange = 5f..60f)
                                Text("Break Duration: ${breakMins.roundToInt()} min")
                                Slider(value = breakMins, onValueChange = { breakMins = it }, valueRange = 1f..20f)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(onClick = { onFocusAction("toggle") }, modifier = Modifier.weight(1f)) {
                                        Text(if (focus.isRunning) "Pause" else "Start")
                                    }
                                    OutlinedButton(onClick = { onConfigureFocus(focusMins.roundToInt(), breakMins.roundToInt()) }, modifier = Modifier.weight(1f)) {
                                        Text("Apply Durations")
                                    }
                                }
                            }
                            WidgetSourceKind.COUNTDOWN -> {
                                var cdTitle by remember { mutableStateOf("") }
                                var cdDays by remember { mutableStateOf(14f) }
                                OutlinedTextField(
                                    value = cdTitle,
                                    onValueChange = { if (it.length <= 40) cdTitle = it },
                                    label = { Text("Event Title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Days from Today: ${cdDays.roundToInt()} days")
                                Slider(value = cdDays, onValueChange = { cdDays = it }, valueRange = 1f..365f)
                                FilledTonalButton(
                                    onClick = {
                                        if (cdTitle.isNotBlank()) {
                                            val target = System.currentTimeMillis() + cdDays.roundToInt() * 86_400_000L
                                            onSaveCountdown(cdTitle, target, draft.accentColorHex)
                                            cdTitle = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Add Countdown Event") }
                                uiState.live.countdowns.forEach { cd ->
                                    val dLeft = ((cd.targetMillis - System.currentTimeMillis()) / 86_400_000L).toInt()
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${cd.title} (${dLeft}d)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        androidx.compose.material3.TextButton(onClick = { onDeleteCountdown(cd.id) }) { Text("Delete") }
                                    }
                                }
                            }
                            WidgetSourceKind.WORLD_CLOCK -> {
                                val selectedZones = remember(draft.worldClockZonesCsv) {
                                    WorldClockCatalog.parseZones(draft.worldClockZonesCsv).toSet()
                                }
                                Text("Select up to 4 World Cities (${selectedZones.size}/4)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    WorldClockCatalog.presets.forEach { (zId, city) ->
                                        val isOn = zId in selectedZones
                                        FilterChip(
                                            selected = isOn,
                                            onClick = {
                                                val mut = selectedZones.toMutableSet()
                                                if (isOn && mut.size > 1) mut.remove(zId)
                                                else if (!isOn && mut.size < 4) mut.add(zId)
                                                draft = draft.copy(worldClockZonesCsv = mut.joinToString(","))
                                            },
                                            label = { Text(city) }
                                        )
                                    }
                                }
                            }
                            WidgetSourceKind.CUSTOM_TEXT -> {
                                OutlinedTextField(
                                    value = draft.customTextHeadline,
                                    onValueChange = { if (it.length <= 60) draft = draft.copy(customTextHeadline = it) },
                                    label = { Text("Headline Text") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.noteBody,
                                    onValueChange = { if (it.length <= 160) draft = draft.copy(noteBody = it) },
                                    label = { Text("Card Message") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.customTextBackNote,
                                    onValueChange = { if (it.length <= 160) draft = draft.copy(customTextBackNote = it) },
                                    label = { Text("Flip Back-Side Note") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            WidgetSourceKind.APP_SHORTCUTS -> {
                                val selectedPkgs = remember(draft.shortcutPackagesCsv) {
                                    draft.shortcutPackagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                                }
                                Text("Select up to 4 Launcher App Shortcuts (${selectedPkgs.size}/4)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    uiState.installedApps.take(18).forEach { appInfo ->
                                        val isOn = appInfo.packageName in selectedPkgs
                                        FilterChip(
                                            selected = isOn,
                                            onClick = {
                                                val mut = selectedPkgs.toMutableSet()
                                                if (isOn) mut.remove(appInfo.packageName)
                                                else if (mut.size < 4) mut.add(appInfo.packageName)
                                                draft = draft.copy(shortcutPackagesCsv = mut.joinToString(","))
                                            },
                                            label = { Text(appInfo.label) }
                                        )
                                    }
                                }
                            }
                            WidgetSourceKind.NONE -> Unit
                        }
                    }
                }
            }

            // Phase 9D Rotation & Animation Engine Settings
            item {
                StudioSectionCard("Rotation & Animation Engine") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Enable Widget Animations", style = MaterialTheme.typography.bodyLarge)
                            Text("Runs in live preview & 3D tap overlay; home tiles stay battery-safe", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = draft.animationsEnabled, onCheckedChange = { draft = draft.copy(animationsEnabled = it) })
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetAnimationStyle.entries.forEach { anim ->
                            FilterChip(
                                selected = draft.animationStyle == anim,
                                onClick = { draft = draft.copy(animationStyle = anim) },
                                label = { Text(anim.label) }
                            )
                        }
                    }
                    if (draft.animationsEnabled && draft.animationStyle != WidgetAnimationStyle.NONE) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WidgetAnimationDirection.entries.forEach { dir ->
                                FilterChip(
                                    selected = draft.animationDirection == dir,
                                    onClick = { draft = draft.copy(animationDirection = dir) },
                                    label = { Text(dir.label) }
                                )
                            }
                        }
                        Text("Animation Speed: ${String.format(Locale.US, "%.2fx", draft.animationSpeed)}")
                        Slider(value = draft.animationSpeed, onValueChange = { draft = draft.copy(animationSpeed = it) }, valueRange = 0.5f..2.0f)
                        Text("Animation Intensity: ${(draft.animationIntensity * 100).roundToInt()}%")
                        Slider(value = draft.animationIntensity, onValueChange = { draft = draft.copy(animationIntensity = it) }, valueRange = 0.1f..1.0f)
                        Text("Rotation Offset Angle: ${draft.animationRotationAngleDeg.roundToInt()}°")
                        Slider(value = draft.animationRotationAngleDeg, onValueChange = { draft = draft.copy(animationRotationAngleDeg = it) }, valueRange = -180f..180f)
                        Text("Duration: ${draft.animationDurationMs} ms")
                        Slider(value = draft.animationDurationMs.toFloat(), onValueChange = { draft = draft.copy(animationDurationMs = it.roundToInt()) }, valueRange = 400f..8000f)
                        Text("Start Delay: ${draft.animationDelayMs} ms")
                        Slider(value = draft.animationDelayMs.toFloat(), onValueChange = { draft = draft.copy(animationDelayMs = it.roundToInt()) }, valueRange = 0f..2000f)
                        Text("Trigger Mode", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WidgetAnimationTrigger.entries.forEach { trig ->
                                FilterChip(selected = draft.animationTriggerMode == trig, onClick = { draft = draft.copy(animationTriggerMode = trig) }, label = { Text(trig.label) })
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Battery-Friendly Animation Mode")
                                Text("Extends loop intervals and honors reduced-motion automatically", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = draft.batteryFriendlyAnimation, onCheckedChange = { draft = draft.copy(batteryFriendlyAnimation = it) })
                        }
                        if (draft.animationStyle == WidgetAnimationStyle.CARD_FLIP_3D ||
                            draft.animationStyle == WidgetAnimationStyle.HORIZONTAL_SPIN ||
                            draft.animationStyle == WidgetAnimationStyle.VERTICAL_FLIP ||
                            draft.animationStyle == WidgetAnimationStyle.EXPAND_COLLAPSE ||
                            draft.animationStyle == WidgetAnimationStyle.SLIDE_TRANSITION
                        ) {
                            FilledTonalButton(onClick = { previewFlipToggled = !previewFlipToggled }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (previewFlipToggled) "Show Front Face" else "Test 3D Flip / Transition")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSectionCard(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun ColorChipButton(label: String, hex: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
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
