package com.m3widgetstudio.app.ui.screens.favorites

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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox

@Composable
fun FavoritesScreen(
    uiState: M3UiState,
    onEditWidget: (String) -> Unit,
    onDuplicateWidget: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onShowLauncherGuide: (WidgetConfig) -> Unit,
    onExploreGallery: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Favorites", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Quick-access starred Material You widget designs ready for your home screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (uiState.favoriteWidgets.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.StarOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
                        Text("No Favorite Widgets Yet", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Star any design in My Widgets or the Customization Studio to keep it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onExploreGallery) { Text("Browse Gallery") }
                    }
                }
            }
        } else {
            items(uiState.favoriteWidgets, key = { it.id }) { cfg ->
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(cfg.name, style = MaterialTheme.typography.titleMedium)
                                Text(cfg.category.displayName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row {
                                IconButton(onClick = { onToggleFavorite(cfg.id) }) {
                                    Icon(Icons.Rounded.Star, contentDescription = "Unfavorite", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDuplicateWidget(cfg.id) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate")
                                }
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
                                Text("Add")
                            }
                        }
                    }
                }
            }
        }
    }
}
