package com.m3widgetstudio.app.ui.screens.mywidgets

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyWidgetsScreen(
    uiState: M3UiState,
    onCreateNew: (WidgetCategory) -> Unit,
    onEditWidget: (String) -> Unit,
    onEditInstance: (String?, Int) -> Unit = { _, _ -> },
    onDuplicateWidget: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteWidget: (String) -> Unit,
    onReassignInstance: (Int, String) -> Unit,
    onExportSingleJson: (WidgetConfig) -> String,
    onShowLauncherGuide: (WidgetConfig) -> Unit,
    onOpenFolders: () -> Unit = {},
    onEditFolder: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var filterTab by remember { mutableStateOf("All") }
    var reassignAppWidgetId by remember { mutableStateOf<Int?>(null) }

    val displayed = remember(uiState.allWidgets, filterTab) {
        when (filterTab) {
            "Presets" -> uiState.allWidgets.filter { it.isPreset }
            "Custom" -> uiState.allWidgets.filter { !it.isPreset }
            else -> uiState.allWidgets
        }
    }

    reassignAppWidgetId?.let { appWidgetId ->
        ModalBottomSheet(onDismissRequest = { reassignAppWidgetId = null }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Reassign Home Widget #$appWidgetId", style = MaterialTheme.typography.titleLarge)
                uiState.allWidgets.forEach { cfg ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().clickable {
                            onReassignInstance(appWidgetId, cfg.id)
                            reassignAppWidgetId = null
                        }
                    ) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cfg.name, style = MaterialTheme.typography.titleMedium)
                            Text(cfg.category.displayName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("My Widgets", style = MaterialTheme.typography.headlineLarge)
                    Text("${uiState.allWidgets.size} saved • ${uiState.bindings.size} pinned on home", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onOpenFolders) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Folders (${uiState.folders.size})")
                    }
                    Button(onClick = { onCreateNew(WidgetCategory.DIGITAL_EXPRESSIVE) }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New")
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Presets", "Custom").forEach { tab ->
                    FilterChip(selected = filterTab == tab, onClick = { filterTab = tab }, label = { Text(tab) })
                }
            }
        }

        if (uiState.bindings.isNotEmpty()) {
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Active Home Screen Instances (${uiState.bindings.size})", style = MaterialTheme.typography.titleMedium)
                        uiState.bindings.forEach { b ->
                            val isFolderBinding = b.folderId.isNotBlank()
                            val linked = if (isFolderBinding) null else uiState.allWidgets.firstOrNull { it.id == b.savedWidgetId }
                            val linkedFolder = if (isFolderBinding) uiState.folders.firstOrNull { it.id == b.folderId } else null
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        when {
                                            isFolderBinding -> "Folder #${b.appWidgetId} • ${linkedFolder?.name ?: "Folder Snapshot"}"
                                            else -> "Instance #${b.appWidgetId} • ${linked?.name ?: "Preserved Snapshot"}"
                                        },
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        when {
                                            isFolderBinding -> "${linkedFolder?.packageNames?.size ?: 0} apps • ${linkedFolder?.animationStyle?.label ?: "Interactive Folder"}"
                                            else -> linked?.category?.displayName ?: b.providerKey
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    TextButton(onClick = {
                                        if (isFolderBinding) onEditFolder(b.folderId)
                                        else onEditInstance(linked?.id, b.appWidgetId)
                                    }) { Text("Edit") }
                                    if (!isFolderBinding) {
                                        TextButton(onClick = { reassignAppWidgetId = b.appWidgetId }) { Text("Reassign") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (displayed.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
                        Text("No Saved Widgets Yet", style = MaterialTheme.typography.titleLarge)
                        Text("Create a Material You design in the Studio.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        Button(onClick = { onCreateNew(WidgetCategory.DIGITAL_EXPRESSIVE) }) { Text("Open Customization Studio") }
                    }
                }
            }
        } else {
            items(displayed, key = { it.id }) { cfg ->
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        WallpaperBackdropBox(
                            paletteId = cfg.wallpaperPaletteId,
                            modifier = Modifier.fillMaxWidth().height(138.dp).clip(RoundedCornerShape(18.dp))
                        ) {
                            Box(Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
                                M3WidgetPreviewCard(
                                    config = cfg,
                                    live = uiState.live,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth(if (cfg.widthCells <= 2) 0.56f else 0.96f).height(108.dp)
                                )
                            }
                        }

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(cfg.name, style = MaterialTheme.typography.titleMedium)
                                Text("${cfg.category.displayName} • ${cfg.widthCells}×${cfg.heightCells}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row {
                                IconButton(onClick = { onToggleFavorite(cfg.id) }) {
                                    Icon(
                                        if (cfg.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = "Favorite",
                                        tint = if (cfg.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDuplicateWidget(cfg.id) }) { Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate") }
                                IconButton(onClick = {
                                    val json = onExportSingleJson(cfg)
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(share, "Share Widget JSON")) }
                                }) { Icon(Icons.Rounded.Share, contentDescription = "Share") }
                                IconButton(onClick = { onDeleteWidget(cfg.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete") }
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { onEditWidget(cfg.id) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Edit")
                            }
                            FilledTonalButton(onClick = { onShowLauncherGuide(cfg) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pin")
                            }
                        }
                    }
                }
            }
        }
    }
}
