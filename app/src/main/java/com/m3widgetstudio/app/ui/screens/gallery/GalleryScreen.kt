package com.m3widgetstudio.app.ui.screens.gallery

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetCategoryGroup
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.customizationSpec
import com.m3widgetstudio.app.domain.model.defaultShapeStyle
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GalleryScreen(
    uiState: M3UiState,
    initialGroupFilter: WidgetCategoryGroup? = null,
    onCustomizeCategory: (WidgetCategory, Int, Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember(initialGroupFilter) { mutableStateOf(initialGroupFilter) }
    val chosenSizes = remember { mutableStateMapOf<WidgetCategory, Pair<Int, Int>>() }

    val filtered = remember(query, selectedGroup) {
        WidgetCategory.entries.filter { cat ->
            val groupMatch = selectedGroup == null || cat.group == selectedGroup
            val q = query.trim()
            val textMatch = q.isEmpty() ||
                cat.displayName.contains(q, ignoreCase = true) ||
                cat.description.contains(q, ignoreCase = true) ||
                cat.group.title.contains(q, ignoreCase = true)
            groupMatch && textMatch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Widget Gallery", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Browse all ${WidgetCategory.entries.size} Material You expressive widget templates with live previews.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search clock, petal, weather, game, search…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        label = { Text("All (${WidgetCategory.entries.size})") }
                    )
                }
                items(WidgetCategoryGroup.entries, key = { it.name }) { grp ->
                    FilterChip(
                        selected = selectedGroup == grp,
                        onClick = { selectedGroup = grp },
                        label = { Text(grp.title) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No widgets match \"$query\"", style = MaterialTheme.typography.titleMedium)
                        Text("Try clearing the search query or selecting All categories.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(filtered, key = { it.name }) { cat ->
                val spec = remember(cat) { cat.customizationSpec() }
                val activeSize = chosenSizes[cat] ?: (cat.defaultWidthCells to cat.defaultHeightCells)
                val sampleConfig = remember(cat, activeSize, uiState.settings.selectedWallpaperPaletteId, uiState.settings.dynamicColorEnabled) {
                    WidgetConfig(
                        name = cat.displayName,
                        category = cat,
                        wallpaperPaletteId = uiState.settings.selectedWallpaperPaletteId,
                        useMaterialYouDynamic = uiState.settings.dynamicColorEnabled,
                        shapeStyle = cat.defaultShapeStyle(),
                        use24Hour = uiState.settings.defaultUse24Hour,
                        weatherUseCelsius = uiState.settings.defaultUseCelsius,
                        widthCells = activeSize.first,
                        heightCells = activeSize.second
                    )
                }
                val previewBoxH = when {
                    activeSize.second >= 4 -> 195.dp
                    activeSize.second <= 1 -> 108.dp
                    else -> 138.dp
                }
                val cardH = when {
                    activeSize.second >= 4 -> 165.dp
                    activeSize.second <= 1 -> 78.dp
                    else -> 108.dp
                }
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        WallpaperBackdropBox(
                            paletteId = uiState.settings.selectedWallpaperPaletteId,
                            modifier = Modifier.fillMaxWidth().height(previewBoxH).clip(RoundedCornerShape(18.dp))
                        ) {
                            Box(Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
                                M3WidgetPreviewCard(
                                    config = sampleConfig,
                                    live = uiState.live,
                                    compact = true,
                                    modifier = Modifier
                                        .fillMaxWidth(if (activeSize.first <= 2) 0.56f else 0.96f)
                                        .height(cardH)
                                )
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            spec.supportedSizes.forEach { (w, h) ->
                                FilterChip(
                                    selected = activeSize.first == w && activeSize.second == h,
                                    onClick = { chosenSizes[cat] = w to h },
                                    label = { Text("${w}×${h}") }
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(cat.displayName, style = MaterialTheme.typography.titleMedium)
                                Text("${cat.group.title} • ${cat.description}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(onClick = { onCustomizeCategory(cat, activeSize.first, activeSize.second) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Studio")
                            }
                        }
                    }
                }
            }
        }
    }
}
