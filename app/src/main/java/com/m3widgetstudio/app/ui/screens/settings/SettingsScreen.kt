package com.m3widgetstudio.app.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.AppLanguageOption
import com.m3widgetstudio.app.domain.model.AppThemeMode
import com.m3widgetstudio.app.ui.M3UiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: M3UiState,
    hasLocationPermission: Boolean,
    hasCalendarPermission: Boolean,
    hasActivityPermission: Boolean,
    hasBluetoothPermission: Boolean = false,
    hasMediaAccess: Boolean,
    hasUsageAccess: Boolean,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetLanguage: (AppLanguageOption) -> Unit,
    onSetDefault24Hour: (Boolean) -> Unit,
    onSetDefaultCelsius: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onRefreshWeather: (String, Boolean) -> Unit,
    onRefreshSignals: () -> Unit,
    onOpenMediaSettings: () -> Unit,
    onOpenUsageSettings: () -> Unit,
    onOpenTroubleshooting: () -> Unit = {},
    onRefreshWidgets: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: (String, Boolean) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cityInput by remember(uiState.settings.weatherCity) { mutableStateOf(uiState.settings.weatherCity) }
    var useGps by remember(uiState.settings.weatherUseGps) { mutableStateOf(uiState.settings.weatherUseGps) }
    var showPasteDialog by remember { mutableStateOf(false) }
    var pasteJson by remember { mutableStateOf("") }
    var restoreSettings by remember { mutableStateOf(true) }

    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        if (res.values.any { it }) {
            onRefreshSignals()
            onRefreshWeather(cityInput, true)
        }
    }
    val calLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) onRefreshSignals() }
    val actLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) onRefreshSignals() }
    val btLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) onRefreshSignals() }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackupJson()
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) } != null
                }.getOrDefault(false)
                onShowMessage(if (ok) "Backup exported successfully." else "Unable to save backup file.")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val maxBytes = 1_000_005
                    val buf = ByteArray(maxBytes)
                    var total = 0
                    while (total < maxBytes) {
                        val read = stream.read(buf, total, maxBytes - total)
                        if (read <= 0) break
                        total += read
                    }
                    String(buf, 0, total, Charsets.UTF_8)
                }
            }.getOrNull()
            onImportBackupJson(content ?: "", restoreSettings)
        }
    }

    if (showPasteDialog) {
        AlertDialog(
            onDismissRequest = { showPasteDialog = false },
            title = { Text("Paste Shared Backup JSON") },
            text = {
                OutlinedTextField(
                    value = pasteJson,
                    onValueChange = { if (it.length <= 250_000) pasteJson = it },
                    label = { Text("M3 Widget Studio JSON") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onImportBackupJson(pasteJson, restoreSettings); pasteJson = ""; showPasteDialog = false }) {
                    Text("Import")
                }
            },
            dismissButton = { TextButton(onClick = { showPasteDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") } },
                title = { Text("Settings") }
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Theme, Dynamic Color & Accessibility
            item {
                SettingsCard("Theme & Dynamic Material You") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(selected = uiState.settings.themeMode == mode, onClick = { onSetThemeMode(mode) }, label = { Text(mode.label) })
                        }
                    }
                    SwitchRow("Material You Dynamic Colors", "Uses OS wallpaper colors on Android 12+", uiState.settings.dynamicColorEnabled, onSetDynamicColor)
                    SwitchRow("Reduced Motion", "Minimizes UI transition animations", uiState.settings.reducedMotion, onSetReducedMotion)
                }
            }

            // Language & Default Widget Behavior
            item {
                SettingsCard("Language & Default Widget Behavior") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguageOption.entries.forEach { lang ->
                            FilterChip(selected = uiState.settings.languageOption == lang, onClick = { onSetLanguage(lang) }, label = { Text(lang.displayName) })
                        }
                    }
                    SwitchRow("Default 24-Hour Clock", null, uiState.settings.defaultUse24Hour, onSetDefault24Hour)
                    SwitchRow("Default Celsius (°C)", null, uiState.settings.defaultUseCelsius, onSetDefaultCelsius)
                }
            }

            // Weather Integration
            item {
                SettingsCard("Weather Service (Open-Meteo HTTPS)") {
                    OutlinedTextField(
                        value = cityInput,
                        onValueChange = { if (it.length <= 80) cityInput = it },
                        label = { Text("Manual City (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SwitchRow("Use Device GPS Location", if (hasLocationPermission) "Permission granted" else "Optional permission", useGps) { checked ->
                        useGps = checked
                        if (checked && !hasLocationPermission) {
                            locLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onRefreshWeather(cityInput, useGps) }, modifier = Modifier.weight(1f)) {
                            Text("Sync Weather")
                        }
                        OutlinedButton(onClick = onRefreshWidgets, modifier = Modifier.weight(1f)) {
                            Text("Sync All Widgets")
                        }
                    }
                }
            }

            // Optional Permissions
            item {
                SettingsCard("Optional Device Permissions") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { calLauncher.launch(Manifest.permission.READ_CALENDAR) }, modifier = Modifier.weight(1f)) {
                            Text(if (hasCalendarPermission) "Calendar OK" else "Calendar")
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            OutlinedButton(onClick = { actLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }, modifier = Modifier.weight(1f)) {
                                Text(if (hasActivityPermission) "Steps OK" else "Steps")
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenMediaSettings, modifier = Modifier.weight(1f)) {
                            Text(if (hasMediaAccess) "Media Sync OK" else "Media Access")
                        }
                        OutlinedButton(onClick = onOpenUsageSettings, modifier = Modifier.weight(1f)) {
                            Text(if (hasUsageAccess) "Usage Access OK" else "Usage Access")
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        OutlinedButton(onClick = { btLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (hasBluetoothPermission) "Bluetooth Battery Access OK" else "Grant Bluetooth Access")
                        }
                    }
                    Button(onClick = onOpenTroubleshooting, modifier = Modifier.fillMaxWidth()) {
                        Text("Open Permission & OEM Troubleshooting Wizard")
                    }
                }
            }

            // Backup & Restore
            item {
                SettingsCard("Backup & Restore (Local JSON)") {
                    SwitchRow("Restore settings on import", null, restoreSettings) { restoreSettings = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { exportLauncher.launch("m3-widget-studio-backup.json") }, modifier = Modifier.weight(1f)) { Text("Export") }
                        OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) }, modifier = Modifier.weight(1f)) { Text("Import") }
                    }
                    OutlinedButton(onClick = { showPasteDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Paste Shared JSON")
                    }
                }
            }

            // Privacy, Feedback & About
            item {
                SettingsCard("Privacy, Feedback & About") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenPrivacyPolicy, modifier = Modifier.weight(1f)) { Text("Privacy Policy") }
                        OutlinedButton(onClick = onOpenAbout, modifier = Modifier.weight(1f)) { Text("About App") }
                    }
                    Button(onClick = onOpenFeedback, modifier = Modifier.fillMaxWidth()) {
                        Text("Send Feedback / Report Bug")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
