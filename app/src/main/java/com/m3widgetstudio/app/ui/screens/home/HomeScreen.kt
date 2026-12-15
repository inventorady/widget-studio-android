package com.m3widgetstudio.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.CuratedWallpaperPalettes
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetCategoryGroup
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.ui.M3UiState
import com.m3widgetstudio.app.ui.components.M3BrandEmblem
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox
import com.m3widgetstudio.app.ui.theme.parseHexColor

@Composable
fun HomeScreen(
    uiState: M3UiState,
    onOpenGallery: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenMyWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFolderStudio: () -> Unit = {},
    onOpenTemplates: () -> Unit = {},
    onOpenTroubleshooting: () -> Unit = {},
    onOpenSearchStudio: () -> Unit = {},
    onDismissOnboarding: () -> Unit = {},
    onOpenStudioNew: (WidgetCategory) -> Unit,
    onEditSavedWidget: (String) -> Unit,
    onSelectWallpaperPalette: (String) -> Unit,
    onRefreshWidgets: () -> Unit,
    onShowLauncherGuide: (WidgetConfig?) -> Unit
) {
    val featured = uiState.favoriteWidgets.firstOrNull()
        ?: uiState.recentWidgets.firstOrNull()
        ?: WidgetConfig(category = WidgetCategory.DIGITAL_EXPRESSIVE)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    M3BrandEmblem(size = 42.dp)
                    Column {
                        Text("M3 Widget Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "${WidgetCategory.entries.size} Material You widgets • ${uiState.bindings.size} pinned",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onRefreshWidgets) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh widgets")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                }
            }
        }

        // First-Run Skippable Onboarding Guide
        if (!uiState.settings.onboardingDismissed) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Welcome to M3 Widget Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "• Customize shapes, Material You tonal gradients & typography in Studio\n" +
                                "• Combine Clock, Weather, Battery & Notes in Smart Widget Stack\n" +
                                "• Create Interactive App Folders with 3D rotation & shape morph overlays",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = onDismissOnboarding) {
                                Text("Got it, hide guide")
                            }
                        }
                    }
                }
            }
        }

        // Featured Dynamic Preview Hero
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("FEATURED MATERIAL YOU CANVAS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(featured.name, style = MaterialTheme.typography.titleLarge)
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                text = if (uiState.settings.dynamicColorEnabled) "Dynamic" else "Custom",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    WallpaperBackdropBox(
                        paletteId = uiState.settings.selectedWallpaperPaletteId,
                        modifier = Modifier.fillMaxWidth().height(175.dp).clip(RoundedCornerShape(22.dp))
                    ) {
                        Box(Modifier.fillMaxSize().padding(18.dp), contentAlignment = Alignment.Center) {
                            M3WidgetPreviewCard(
                                config = featured.copy(wallpaperPaletteId = uiState.settings.selectedWallpaperPaletteId),
                                live = uiState.live,
                                modifier = Modifier
                                    .fillMaxWidth(if (featured.widthCells <= 2) 0.56f else 0.96f)
                                    .height(132.dp)
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (uiState.allWidgets.any { it.id == featured.id }) onEditSavedWidget(featured.id)
                                else onOpenStudioNew(featured.category)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Customize")
                        }
                        FilledTonalButton(
                            onClick = { onShowLauncherGuide(featured) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add to Home")
                        }
                    }
                }
            }
        }

        // Wallpaper-Aware Tonal Backdrop Switcher
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Wallpaper-Aware Palettes", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CuratedWallpaperPalettes.all, key = { it.id }) { pal ->
                        val selected = uiState.settings.selectedWallpaperPaletteId == pal.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectWallpaperPalette(pal.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(Modifier.size(20.dp).clip(CircleShape).background(parseHexColor(pal.darkAccentHex)))
                                Text(pal.name, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Quick Section Jump Cards (Gallery, Categories, Favorites, My Widgets)
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Explore Sections", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickHubCard("Gallery", "${WidgetCategory.entries.size} styles", Icons.Rounded.AutoAwesomeMosaic, Modifier.weight(1f), onOpenGallery)
                    QuickHubCard("Categories", "${WidgetCategoryGroup.entries.size} groups", Icons.Rounded.Category, Modifier.weight(1f), onOpenCategories)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickHubCard("Favorites", "${uiState.favoriteWidgets.size} starred", Icons.Rounded.Star, Modifier.weight(1f), onOpenFavorites)
                    QuickHubCard("My Widgets", "${uiState.allWidgets.size} saved", Icons.Rounded.Widgets, Modifier.weight(1f), onOpenMyWidgets)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickHubCard(
                        title = "Templates",
                        subtitle = "${uiState.templates.size} presets",
                        icon = Icons.Rounded.Palette,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenTemplates
                    )
                    QuickHubCard(
                        title = "Search Studio",
                        subtitle = "20+ bar styles",
                        icon = Icons.Rounded.Search,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenSearchStudio
                    )
                }
                QuickHubCard(
                    title = "Folders",
                    subtitle = "${uiState.folders.size} interactive rotating folders",
                    icon = Icons.Rounded.FolderOpen,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenFolderStudio
                )
                QuickHubCard(
                    title = "Permission & OEM Troubleshooting Wizard",
                    subtitle = "Battery exemption, Bluetooth earbuds, Calendar & Moto tips",
                    icon = Icons.Rounded.Build,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenTroubleshooting
                )
            }
        }

        // Recently Used Widgets
        if (uiState.recentWidgets.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recently Used", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onOpenMyWidgets) { Text("View All") }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.recentWidgets.take(8), key = { it.id }) { cfg ->
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.width(210.dp).clickable { onEditSavedWidget(cfg.id) }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    M3WidgetPreviewCard(
                                        config = cfg,
                                        live = uiState.live,
                                        compact = true,
                                        modifier = Modifier.fillMaxWidth().height(98.dp)
                                    )
                                    Text(cfg.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(cfg.category.displayName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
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
private fun QuickHubCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
