package com.m3widgetstudio.app.ui.screens.search

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.data.system.SearchCapabilityHelper
import com.m3widgetstudio.app.domain.model.SearchAnimationEffect
import com.m3widgetstudio.app.domain.model.SearchColorPalettes
import com.m3widgetstudio.app.domain.model.SearchConfigCodec
import com.m3widgetstudio.app.domain.model.SearchDesignPreset
import com.m3widgetstudio.app.domain.model.SearchIconPosition
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.SearchShapeOption
import com.m3widgetstudio.app.domain.model.SearchTextAlignment
import com.m3widgetstudio.app.domain.model.SearchWidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.ColorPickerModal
import com.m3widgetstudio.app.ui.components.SearchBarPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox
import com.m3widgetstudio.app.ui.components.iconVector
import com.m3widgetstudio.app.ui.theme.parseHexColor
import java.util.UUID
import kotlin.math.roundToInt

private enum class SearchColorSlot(val label: String) {
    BG("Background"),
    SEARCH_ICON("Search Icon"),
    BRAND("Brand Badge"),
    MIC("Mic Icon"),
    LENS("Lens Icon"),
    PLACEHOLDER("Placeholder"),
    BORDER("Border"),
    GRAD_START("Grad Start"),
    GRAD_END("Grad End"),
    GLOW("Glow Color")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchWidgetStudioScreen(
    uiState: M3UiState,
    initialWidgetId: String? = null,
    targetAppWidgetId: Int? = null,
    onSaveWidget: (WidgetConfig, Boolean, (WidgetConfig) -> Unit) -> Unit,
    onDuplicateWidget: (String) -> Unit,
    onDeleteWidget: (String) -> Unit,
    onPinWidget: (WidgetConfig) -> Unit,
    onSetSearchHistoryEnabled: (Boolean) -> Unit,
    onClearSearchHistory: () -> Unit,
    onSetDefaultSearchProvider: (SearchProvider) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val savedSearchWidgets = remember(uiState.allWidgets) {
        uiState.allWidgets.filter { it.category == WidgetCategory.SEARCH_BAR }
    }

    fun buildBaseWidget(): WidgetConfig {
        val existing = initialWidgetId?.let { id -> savedSearchWidgets.firstOrNull { it.id == id } }
            ?: targetAppWidgetId?.takeIf { it > 0 }?.let { awId ->
                uiState.bindings.firstOrNull { it.appWidgetId == awId }?.savedWidgetId?.let { sId ->
                    savedSearchWidgets.firstOrNull { it.id == sId }
                }
            }
            ?: savedSearchWidgets.firstOrNull()
        return existing ?: SearchWidgetConfig(searchProvider = uiState.settings.defaultSearchProvider)
            .applyDesignPreset(SearchDesignPreset.MATERIAL_YOU)
            .syncToWidgetConfig(
                WidgetConfig(
                    category = WidgetCategory.SEARCH_BAR,
                    wallpaperPaletteId = uiState.settings.selectedWallpaperPaletteId
                )
            )
    }

    var activeWidget by remember(initialWidgetId, targetAppWidgetId) { mutableStateOf(buildBaseWidget()) }
    var searchConfig by remember(activeWidget.id) {
        mutableStateOf(SearchConfigCodec.decode(activeWidget.searchConfigJson, activeWidget))
    }
    var baselineConfig by remember(activeWidget.id) {
        mutableStateOf(SearchConfigCodec.decode(activeWidget.searchConfigJson, activeWidget))
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeColorSlot by remember { mutableStateOf<SearchColorSlot?>(null) }

    val shortcutStatuses = remember(context) { SearchCapabilityHelper.inspectShortcuts(context) }

    LaunchedEffect(uiState.allWidgets, initialWidgetId) {
        if (initialWidgetId != null && activeWidget.id != initialWidgetId) {
            uiState.allWidgets.firstOrNull { it.id == initialWidgetId }?.let { found ->
                activeWidget = found
                val dec = SearchConfigCodec.decode(found.searchConfigJson, found)
                searchConfig = dec
                baselineConfig = dec
            }
        }
    }

    fun persistSearchBar(andPin: Boolean) {
        val synced = searchConfig.syncToWidgetConfig(activeWidget)
        onSaveWidget(synced, andPin) { saved ->
            activeWidget = saved
            val dec = SearchConfigCodec.decode(saved.searchConfigJson, saved)
            searchConfig = dec
            baselineConfig = dec
            if (andPin) onPinWidget(saved)
        }
    }

    activeColorSlot?.let { slot ->
        val curHex = when (slot) {
            SearchColorSlot.BG -> searchConfig.bgColorHex
            SearchColorSlot.SEARCH_ICON -> searchConfig.searchIconColorHex
            SearchColorSlot.BRAND -> searchConfig.brandBadgeColorHex
            SearchColorSlot.MIC -> searchConfig.micColorHex
            SearchColorSlot.LENS -> searchConfig.lensColorHex
            SearchColorSlot.PLACEHOLDER -> searchConfig.placeholderColorHex
            SearchColorSlot.BORDER -> searchConfig.borderColorHex.ifBlank { "#4F378B" }
            SearchColorSlot.GRAD_START -> searchConfig.gradientStartHex.ifBlank { searchConfig.bgColorHex }
            SearchColorSlot.GRAD_END -> searchConfig.gradientEndHex.ifBlank { searchConfig.searchIconColorHex }
            SearchColorSlot.GLOW -> searchConfig.glowColorHex.ifBlank { searchConfig.searchIconColorHex }
        }
        ColorPickerModal(
            title = "Search ${slot.label}",
            initialHex = curHex,
            onDismiss = { activeColorSlot = null },
            onColorSelected = { hex ->
                searchConfig = when (slot) {
                    SearchColorSlot.BG -> searchConfig.copy(bgColorHex = hex)
                    SearchColorSlot.SEARCH_ICON -> searchConfig.copy(searchIconColorHex = hex)
                    SearchColorSlot.BRAND -> searchConfig.copy(brandBadgeColorHex = hex)
                    SearchColorSlot.MIC -> searchConfig.copy(micColorHex = hex)
                    SearchColorSlot.LENS -> searchConfig.copy(lensColorHex = hex)
                    SearchColorSlot.PLACEHOLDER -> searchConfig.copy(placeholderColorHex = hex)
                    SearchColorSlot.BORDER -> searchConfig.copy(borderColorHex = hex)
                    SearchColorSlot.GRAD_START -> searchConfig.copy(gradientStartHex = hex)
                    SearchColorSlot.GRAD_END -> searchConfig.copy(gradientEndHex = hex)
                    SearchColorSlot.GLOW -> searchConfig.copy(glowColorHex = hex)
                }
                activeColorSlot = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Search Widget Studio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${SearchDesignPreset.entries.size} Designs • ${searchConfig.designPreset.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val open = Intent(context, SearchOverlayActivity::class.java).apply {
                            putExtra(SearchOverlayActivity.EXTRA_WIDGET_ID, activeWidget.id)
                            putExtra(SearchOverlayActivity.EXTRA_APP_WIDGET_ID, targetAppWidgetId ?: -1)
                        }
                        context.startActivity(open)
                    }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Test Search Overlay")
                    }
                    if (savedSearchWidgets.any { it.id == activeWidget.id }) {
                        IconButton(onClick = { onDuplicateWidget(activeWidget.id) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate Search Bar")
                        }
                        if (savedSearchWidgets.size > 1) {
                            IconButton(onClick = {
                                val removingId = activeWidget.id
                                val fallback = savedSearchWidgets.firstOrNull { it.id != removingId }
                                onDeleteWidget(removingId)
                                if (fallback != null) {
                                    activeWidget = fallback
                                    val dec = SearchConfigCodec.decode(fallback.searchConfigJson, fallback)
                                    searchConfig = dec
                                    baselineConfig = dec
                                }
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete Search Bar")
                            }
                        }
                    }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Interactive Preview Canvas
            item {
                WallpaperBackdropBox(
                    paletteId = activeWidget.wallpaperPaletteId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((searchConfig.heightDp + 48).coerceIn(110, 175).dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SearchBarPreviewCard(
                            searchConfig = searchConfig,
                            reducedMotion = uiState.settings.reducedMotion,
                            previewAnimateInStudio = true,
                            onBarClick = {
                                val open = Intent(context, SearchOverlayActivity::class.java).apply {
                                    putExtra(SearchOverlayActivity.EXTRA_WIDGET_ID, activeWidget.id)
                                    putExtra(SearchOverlayActivity.EXTRA_APP_WIDGET_ID, targetAppWidgetId ?: -1)
                                }
                                context.startActivity(open)
                            },
                            onShortcutClick = { scType ->
                                val ok = SearchCapabilityHelper.launchShortcut(
                                    context,
                                    scType,
                                    searchConfig.searchProvider
                                )
                                if (!ok) {
                                    Toast.makeText(context, "${scType.label} unavailable on this device", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }

            // Saved Instances Strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AssistChipChip(
                            label = "New Search Bar",
                            icon = Icons.Rounded.Add,
                            onClick = {
                                val freshBase = WidgetConfig(
                                    id = UUID.randomUUID().toString(),
                                    name = "Custom Search Bar",
                                    category = WidgetCategory.SEARCH_BAR,
                                    wallpaperPaletteId = uiState.settings.selectedWallpaperPaletteId
                                )
                                val freshSearch = SearchWidgetConfig(searchProvider = uiState.settings.defaultSearchProvider)
                                    .applyDesignPreset(SearchDesignPreset.MATERIAL_YOU)
                                activeWidget = freshSearch.syncToWidgetConfig(freshBase)
                                searchConfig = freshSearch
                                baselineConfig = freshSearch
                            }
                        )
                    }
                    items(savedSearchWidgets, key = { it.id }) { item ->
                        FilterChip(
                            selected = item.id == activeWidget.id,
                            onClick = {
                                activeWidget = item
                                val dec = SearchConfigCodec.decode(item.searchConfigJson, item)
                                searchConfig = dec
                                baselineConfig = dec
                            },
                            label = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }

            // Action Buttons
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            searchConfig = SearchWidgetConfig.fromPreset(searchConfig.designPreset)
                        },
                        modifier = Modifier.weight(0.9f)
                    ) { Text("Defaults", maxLines = 1) }
                    OutlinedButton(
                        onClick = { searchConfig = baselineConfig },
                        modifier = Modifier.weight(0.8f)
                    ) { Text("Reset", maxLines = 1) }
                    Button(
                        onClick = { persistSearchBar(false) },
                        modifier = Modifier.weight(1.0f)
                    ) { Text("Save", maxLines = 1) }
                    Button(
                        onClick = { persistSearchBar(true) },
                        modifier = Modifier.weight(1.0f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pin", maxLines = 1)
                    }
                }
            }

            // Category Tabs
            item {
                val tabs = listOf("Designs (20)", "Shape", "Colors", "Motion", "Provider & Tools")
                PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }
            }

            when (selectedTab) {
                // TAB 0: 20 DISTINCT DESIGNS
                0 -> {
                    items(SearchDesignPreset.entries, key = { it.name }) { preset ->
                        val isSelected = searchConfig.designPreset == preset
                        val previewPreset = remember(preset, searchConfig.searchProvider) {
                            SearchWidgetConfig.fromPreset(preset).copy(searchProvider = searchConfig.searchProvider)
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    searchConfig = searchConfig.applyDesignPreset(preset)
                                }
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(preset.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(preset.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (isSelected) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary) {
                                            Text(
                                                "Active",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                SearchBarPreviewCard(
                                    searchConfig = previewPreset,
                                    reducedMotion = true,
                                    onBarClick = { searchConfig = searchConfig.applyDesignPreset(preset) }
                                )
                            }
                        }
                    }
                }

                // TAB 1: SHAPE & LAYOUT EDITOR
                1 -> {
                    item {
                        StudioBlockCard("Shape & Geometry") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SearchShapeOption.entries.forEach { shape ->
                                    FilterChip(
                                        selected = searchConfig.shapeOption == shape,
                                        onClick = {
                                            searchConfig = searchConfig.copy(
                                                shapeOption = shape,
                                                customCornerRadiusDp = shape.suggestedRadiusDp
                                            )
                                        },
                                        label = { Text(shape.label) }
                                    )
                                }
                            }
                            if (searchConfig.shapeOption == SearchShapeOption.ROUNDED_RECT || searchConfig.shapeOption == SearchShapeOption.SQUIRCLE) {
                                Text("Corner Radius: ${searchConfig.customCornerRadiusDp.roundToInt()} dp")
                                Slider(
                                    value = searchConfig.customCornerRadiusDp,
                                    onValueChange = { searchConfig = searchConfig.copy(customCornerRadiusDp = it) },
                                    valueRange = 0f..36f
                                )
                            }
                            Text("Bar Height: ${searchConfig.heightDp} dp")
                            Slider(
                                value = searchConfig.heightDp.toFloat(),
                                onValueChange = { searchConfig = searchConfig.copy(heightDp = it.roundToInt()) },
                                valueRange = 44f..130f
                            )
                            Text("Width Scale: ${(searchConfig.widthPercent * 100).roundToInt()}%")
                            Slider(
                                value = searchConfig.widthPercent,
                                onValueChange = { searchConfig = searchConfig.copy(widthPercent = it) },
                                valueRange = 0.65f..1.0f
                            )
                            Text("Internal Padding: ${searchConfig.internalPaddingDp.roundToInt()} dp")
                            Slider(
                                value = searchConfig.internalPaddingDp,
                                onValueChange = { searchConfig = searchConfig.copy(internalPaddingDp = it) },
                                valueRange = 6f..24f
                            )
                            Text("Border Thickness: ${"%.1f".format(searchConfig.borderThicknessDp)} dp")
                            Slider(
                                value = searchConfig.borderThicknessDp,
                                onValueChange = { searchConfig = searchConfig.copy(borderThicknessDp = it) },
                                valueRange = 0f..4.5f
                            )
                            Text("Shadow & Glow Elevation: ${searchConfig.shadowElevationDp.roundToInt()} dp")
                            Slider(
                                value = searchConfig.shadowElevationDp,
                                onValueChange = { searchConfig = searchConfig.copy(shadowElevationDp = it) },
                                valueRange = 0f..20f
                            )
                        }
                    }
                    item {
                        StudioBlockCard("Icons, Alignment & Placeholder") {
                            OutlinedTextField(
                                value = searchConfig.placeholderText,
                                onValueChange = { if (it.length <= 48) searchConfig = searchConfig.copy(placeholderText = it) },
                                label = { Text("Placeholder Text") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Search Icon Position", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchIconPosition.entries.forEach { pos ->
                                    FilterChip(
                                        selected = searchConfig.searchIconPosition == pos,
                                        onClick = { searchConfig = searchConfig.copy(searchIconPosition = pos) },
                                        label = { Text(pos.label) }
                                    )
                                }
                            }
                            Text("Placeholder Text Alignment", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchTextAlignment.entries.forEach { align ->
                                    FilterChip(
                                        selected = searchConfig.textAlignment == align,
                                        onClick = { searchConfig = searchConfig.copy(textAlignment = align) },
                                        label = { Text(align.label) }
                                    )
                                }
                            }
                            SwitchRow("Show Brand / G-Style Badge", searchConfig.showBrandBadge) {
                                searchConfig = searchConfig.copy(showBrandBadge = it)
                            }
                            SwitchRow("Show Microphone Icon", searchConfig.showMic) {
                                searchConfig = searchConfig.copy(showMic = it)
                            }
                            SwitchRow("Show Visual Lens Icon", searchConfig.showLens) {
                                searchConfig = searchConfig.copy(showLens = it)
                            }
                        }
                    }
                }

                // TAB 2: ADVANCED COLOR STUDIO
                2 -> {
                    item {
                        StudioBlockCard("10 Curated Search Color Palettes") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(SearchColorPalettes.all, key = { it.id }) { pal ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = parseHexColor(pal.bgHex, MaterialTheme.colorScheme.surfaceVariant),
                                        modifier = Modifier
                                            .border(1.5.dp, parseHexColor(pal.borderHex, Color.Gray), RoundedCornerShape(16.dp))
                                            .clickable { searchConfig = searchConfig.applyColorPalette(pal) }
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(parseHexColor(pal.searchIconHex, Color.Cyan))
                                            )
                                            Text(
                                                pal.name,
                                                color = parseHexColor(pal.placeholderHex, Color.White),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        StudioBlockCard("Per-Element Color Slots (HEX & RGB Picker)") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchColorSlot.entries.forEach { slot ->
                                    val hex = when (slot) {
                                        SearchColorSlot.BG -> searchConfig.bgColorHex
                                        SearchColorSlot.SEARCH_ICON -> searchConfig.searchIconColorHex
                                        SearchColorSlot.BRAND -> searchConfig.brandBadgeColorHex
                                        SearchColorSlot.MIC -> searchConfig.micColorHex
                                        SearchColorSlot.LENS -> searchConfig.lensColorHex
                                        SearchColorSlot.PLACEHOLDER -> searchConfig.placeholderColorHex
                                        SearchColorSlot.BORDER -> searchConfig.borderColorHex.ifBlank { "#4F378B" }
                                        SearchColorSlot.GRAD_START -> searchConfig.gradientStartHex.ifBlank { searchConfig.bgColorHex }
                                        SearchColorSlot.GRAD_END -> searchConfig.gradientEndHex.ifBlank { searchConfig.searchIconColorHex }
                                        SearchColorSlot.GLOW -> searchConfig.glowColorHex.ifBlank { searchConfig.searchIconColorHex }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.clickable { activeColorSlot = slot }
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(parseHexColor(hex))
                                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                            )
                                            Column {
                                                Text(slot.label, style = MaterialTheme.typography.labelMedium)
                                                Text(hex, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                            if (searchConfig.gradientStartHex.isNotBlank() || searchConfig.gradientEndHex.isNotBlank()) {
                                OutlinedButton(onClick = {
                                    searchConfig = searchConfig.copy(gradientStartHex = "", gradientEndHex = "")
                                }) { Text("Use Solid Background (Clear Gradient)") }
                            }
                            Text("Background Opacity: ${(searchConfig.transparency * 100).roundToInt()}%")
                            Slider(
                                value = searchConfig.transparency,
                                onValueChange = { searchConfig = searchConfig.copy(transparency = it) },
                                valueRange = 0.08f..1.0f
                            )
                        }
                    }
                }

                // TAB 3: ANIMATIONS
                3 -> {
                    item {
                        StudioBlockCard("Search Bar Motion & Battery Controls") {
                            SwitchRow("Enable Animations", searchConfig.animsEnabled) {
                                searchConfig = searchConfig.copy(animsEnabled = it)
                            }
                            SwitchRow("Battery-Friendly Mode (Home Screen Static / Tap Only)", searchConfig.batteryFriendlyAnim) {
                                searchConfig = searchConfig.copy(batteryFriendlyAnim = it)
                            }
                            Text("Animation Effect", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SearchAnimationEffect.entries.forEach { effect ->
                                    FilterChip(
                                        selected = searchConfig.animEffect == effect,
                                        onClick = { searchConfig = searchConfig.copy(animEffect = effect) },
                                        label = { Text(effect.label) }
                                    )
                                }
                            }
                            Text("Animation Speed: ${"%.1f".format(searchConfig.animSpeed)}x")
                            Slider(
                                value = searchConfig.animSpeed,
                                onValueChange = { searchConfig = searchConfig.copy(animSpeed = it) },
                                valueRange = 0.4f..2.2f
                            )
                            Text("Animation Intensity: ${(searchConfig.animIntensity * 100).roundToInt()}%")
                            Slider(
                                value = searchConfig.animIntensity,
                                onValueChange = { searchConfig = searchConfig.copy(animIntensity = it) },
                                valueRange = 0.1f..1.0f
                            )
                            Text("Cycle Duration: ${searchConfig.animDurationMs} ms")
                            Slider(
                                value = searchConfig.animDurationMs.toFloat(),
                                onValueChange = { searchConfig = searchConfig.copy(animDurationMs = it.roundToInt()) },
                                valueRange = 500f..6000f
                            )
                            SwitchRow("Clockwise Motion Direction", searchConfig.animClockwise) {
                                searchConfig = searchConfig.copy(animClockwise = it)
                            }
                        }
                    }
                }

                // TAB 4: PROVIDER, HISTORY CONSENT & REAL SHORTCUTS
                else -> {
                    item {
                        StudioBlockCard("Default Search Engine & History Privacy") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SearchProvider.entries.forEach { provider ->
                                    FilterChip(
                                        selected = searchConfig.searchProvider == provider,
                                        onClick = {
                                            searchConfig = searchConfig.copy(searchProvider = provider)
                                            onSetDefaultSearchProvider(provider)
                                        },
                                        label = { Text(provider.displayName) }
                                    )
                                }
                            }
                            SwitchRow(
                                title = "Save Recent Search History Locally (Opt-in)",
                                checked = uiState.settings.searchHistoryEnabled,
                                onChange = onSetSearchHistoryEnabled
                            )
                            OutlinedButton(onClick = onClearSearchHistory) {
                                Text("Clear Saved Search History")
                            }
                        }
                    }
                    item {
                        StudioBlockCard("Quick Shortcuts & Real Intent Status") {
                            Text(
                                "Up to 4 selected shortcuts appear on Large Search + Shortcuts bars. Unavailable device intents are reported honestly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            shortcutStatuses.forEach { st ->
                                val enabled = st.shortcut in searchConfig.enabledShortcuts
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(st.shortcut.iconVector(), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column {
                                            Text(st.shortcut.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                            Text(st.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = {
                                            val launched = SearchCapabilityHelper.launchShortcut(context, st.shortcut, searchConfig.searchProvider)
                                            if (!launched) Toast.makeText(context, "${st.shortcut.label} unavailable", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(Icons.Rounded.OpenInNew, contentDescription = "Test ${st.shortcut.label}", modifier = Modifier.size(18.dp))
                                        }
                                        Switch(
                                            checked = enabled,
                                            enabled = st.isSupported,
                                            onCheckedChange = { on ->
                                                val next = if (on) {
                                                    (searchConfig.enabledShortcuts + st.shortcut).distinct().take(4)
                                                } else {
                                                    searchConfig.enabledShortcuts - st.shortcut
                                                }
                                                searchConfig = searchConfig.copy(enabledShortcuts = next)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistChipChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
private fun StudioBlockCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
