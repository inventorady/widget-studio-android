package com.m3widgetstudio.app.ui.screens.templates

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.CustomTemplateItem
import com.m3widgetstudio.app.domain.model.TemplateCategory
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TemplateGalleryScreen(
    uiState: M3UiState,
    onApplyTemplate: (CustomTemplateItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<TemplateCategory?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val filtered = remember(uiState.templates, selectedCategory, favoritesOnly, query) {
        val q = query.trim().lowercase()
        uiState.templates.filter { tpl ->
            val catOk = selectedCategory == null || tpl.templateCategory == selectedCategory
            val favOk = !favoritesOnly || tpl.isFavorite
            val searchOk = q.isEmpty() ||
                tpl.name.lowercase().contains(q) ||
                tpl.description.lowercase().contains(q) ||
                tpl.templateCategory.label.lowercase().contains(q)
            catOk && favOk && searchOk
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Template Gallery")
                        Text(
                            "${uiState.templates.size} curated & custom presets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { if (it.length <= 40) query = it },
                    label = { Text("Search presets (Minimal, Neon, Retro…)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null && !favoritesOnly,
                            onClick = { selectedCategory = null; favoritesOnly = false },
                            label = { Text("All (${uiState.templates.size})") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = favoritesOnly,
                            onClick = { favoritesOnly = !favoritesOnly },
                            label = { Text("Favorites") }
                        )
                    }
                    items(TemplateCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("No matching templates", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Try another filter or save any design as a Custom Template directly from Customization Studio.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { tpl ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                tpl.templateCategory.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (!tpl.isBuiltIn) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    "Custom",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(tpl.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    if (tpl.description.isNotBlank()) {
                                        Text(
                                            tpl.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onToggleFavorite(tpl.id) }) {
                                        Icon(
                                            if (tpl.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = "Favorite template",
                                            tint = if (tpl.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!tpl.isBuiltIn) {
                                        IconButton(onClick = { onDeleteCustom(tpl.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom template")
                                        }
                                    }
                                }
                            }

                            WallpaperBackdropBox(
                                paletteId = tpl.config.wallpaperPaletteId,
                                modifier = Modifier.fillMaxWidth().height(152.dp).clip(RoundedCornerShape(20.dp))
                            ) {
                                Box(Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
                                    M3WidgetPreviewCard(
                                        config = tpl.config,
                                        live = uiState.live,
                                        modifier = Modifier
                                            .fillMaxWidth(if (tpl.config.widthCells <= 2) 0.56f else 0.96f)
                                            .height(118.dp)
                                    )
                                }
                            }

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "${tpl.config.category.displayName} • ${tpl.config.backgroundStyle.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(onClick = { onApplyTemplate(tpl) }) {
                                    Text("Apply & Customize")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
