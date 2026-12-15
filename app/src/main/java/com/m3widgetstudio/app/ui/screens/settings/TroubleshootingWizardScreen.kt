package com.m3widgetstudio.app.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TroubleshootingWizardScreen(
    isBatteryOptimizationIgnored: Boolean,
    hasBluetoothPermission: Boolean,
    hasLocationPermission: Boolean,
    hasCalendarPermission: Boolean,
    hasActivityPermission: Boolean,
    hasMediaAccess: Boolean,
    hasUsageAccess: Boolean,
    onOpenBatterySettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenMediaSettings: () -> Unit,
    onOpenUsageSettings: () -> Unit,
    onRefreshSignals: () -> Unit,
    onBack: () -> Unit
) {
    val btLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onRefreshSignals()
    }
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        onRefreshSignals()
    }
    val calLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onRefreshSignals()
    }
    val actLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onRefreshSignals()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Permission & OEM Wizard") }
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Keep Home Widgets Live & Reliable",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Android launchers and OEM battery managers can throttle widget updates or hide Bluetooth, Calendar, and Media telemetry unless optional permissions and unrestricted battery status are enabled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Battery Optimization Check
            item {
                DiagnosticRowCard(
                    title = "Battery Optimization Exemption",
                    detail = if (isBatteryOptimizationIgnored) {
                        "Unrestricted — Android will not aggressively freeze WorkManager widget syncs."
                    } else {
                        "Optimized — some OEMs pause clock/weather/focus updates after screen-off. Tap Fix to allow Unrestricted battery usage."
                    },
                    isOk = isBatteryOptimizationIgnored,
                    actionLabel = if (isBatteryOptimizationIgnored) "Open Battery Settings" else "Disable Optimization",
                    onAction = onOpenBatterySettings
                )
            }

            // Bluetooth Connect
            item {
                DiagnosticRowCard(
                    title = "Bluetooth Peripheral Battery",
                    detail = if (hasBluetoothPermission) {
                        "Granted — shows live battery percentage for connected earbuds/watches when exposed by Android."
                    } else {
                        "Required on Android 12+ to inspect connected Bluetooth audio & wearable peripherals."
                    },
                    isOk = hasBluetoothPermission,
                    actionLabel = if (hasBluetoothPermission) "Refresh Devices" else "Grant Bluetooth",
                    onAction = {
                        if (hasBluetoothPermission) onRefreshSignals()
                        else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) btLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                        else onOpenAppSettings()
                    }
                )
            }

            // Location
            item {
                DiagnosticRowCard(
                    title = "GPS Weather & Local City Status",
                    detail = if (hasLocationPermission) {
                        "Granted — GPS weather & location widget read local coordinates safely."
                    } else {
                        "Optional — enter a manual city in Studio/Settings or grant Location for automatic local forecasts."
                    },
                    isOk = hasLocationPermission,
                    actionLabel = if (hasLocationPermission) "Sync Now" else "Grant Location",
                    onAction = {
                        if (hasLocationPermission) onRefreshSignals()
                        else locLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                    }
                )
            }

            // Calendar
            item {
                DiagnosticRowCard(
                    title = "Calendar Agenda & Month Events",
                    detail = if (hasCalendarPermission) {
                        "Granted — upcoming Calendar events display inside Agenda & Month widgets."
                    } else {
                        "Optional — grant READ_CALENDAR to display upcoming meetings on home widgets."
                    },
                    isOk = hasCalendarPermission,
                    actionLabel = if (hasCalendarPermission) "Calendar OK" else "Grant Calendar",
                    onAction = {
                        if (hasCalendarPermission) onRefreshSignals()
                        else calLauncher.launch(Manifest.permission.READ_CALENDAR)
                    }
                )
            }

            // Activity Recognition
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                item {
                    DiagnosticRowCard(
                        title = "Step Counter Sensor",
                        detail = if (hasActivityPermission) {
                            "Granted — hardware TYPE_STEP_COUNTER telemetry active."
                        } else {
                            "Optional — required on Android 10+ to read hardware step counts."
                        },
                        isOk = hasActivityPermission,
                        actionLabel = if (hasActivityPermission) "Steps OK" else "Grant Activity",
                        onAction = {
                            if (hasActivityPermission) onRefreshSignals()
                            else actLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }
                    )
                }
            }

            // Special Access: Media & Usage Stats
            item {
                DiagnosticRowCard(
                    title = "Media Track Metadata (Notification Listener)",
                    detail = if (hasMediaAccess) {
                        "Enabled — active song title & artist syncs with Music widget."
                    } else {
                        "Optional — needed to display song title/artist alongside Play/Pause/Next buttons."
                    },
                    isOk = hasMediaAccess,
                    actionLabel = "Notification Listener Settings",
                    onAction = onOpenMediaSettings
                )
            }

            item {
                DiagnosticRowCard(
                    title = "Screen Time (Usage Access)",
                    detail = if (hasUsageAccess) {
                        "Enabled — shows today's screen-on time & top app."
                    } else {
                        "Optional — enables daily screen time telemetry inside System widgets."
                    },
                    isOk = hasUsageAccess,
                    actionLabel = "Usage Access Settings",
                    onAction = onOpenUsageSettings
                )
            }

            // Verified OEM Guidance Cards
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Device & Launcher Guidance", style = MaterialTheme.typography.titleMedium)
                        }
                        OemTipBlock(
                            oem = "Motorola (Moto G45 5G / Hello UI)",
                            steps = "App Info → App battery usage → select 'Unrestricted'. On Moto App Launcher, long-press empty Home space → Widgets → drag any M3 Studio widget and resize edges."
                        )
                        OemTipBlock(
                            oem = "Samsung (One UI)",
                            steps = "Device Care → Battery → Background usage limits → ensure M3 Widget Studio is NOT in Sleeping/Deep Sleeping apps. App Info → Battery → Unrestricted."
                        )
                        OemTipBlock(
                            oem = "Xiaomi (HyperOS / MIUI)",
                            steps = "App Info → Battery saver → 'No restrictions', and enable 'Autostart' so WorkManager & boot receivers can refresh pinned widgets."
                        )
                        OemTipBlock(
                            oem = "OnePlus / Oppo (OxygenOS / ColorOS)",
                            steps = "App Info → Battery usage → enable 'Allow background activity' & 'Allow auto launch'."
                        )
                        OutlinedButton(onClick = onOpenAppSettings, modifier = Modifier.fillMaxWidth()) {
                            Text("Open M3 Widget Studio App Info")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRowCard(
    title: String,
    detail: String,
    isOk: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (isOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isOk) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        if (isOk) "OK" else "Check",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOk) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (isOk) {
                FilledTonalButton(onClick = onAction, modifier = Modifier.fillMaxWidth()) {
                    Text(actionLabel)
                }
            } else {
                Button(onClick = onAction, modifier = Modifier.fillMaxWidth()) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
private fun OemTipBlock(oem: String, steps: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(oem, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(steps, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
