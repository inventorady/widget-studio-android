package com.m3widgetstudio.app.ui.screens.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.BuildConfig
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.ui.components.M3BrandEmblem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onOpenLauncherGuide: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenFeedback: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") } },
                title = { Text("About M3 Widget Studio") }
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        M3BrandEmblem(size = 64.dp)
                        Text("M3 Widget Studio", style = MaterialTheme.typography.headlineLarge)
                        Text("Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Standalone Material You Expressive widgets powered natively by Jetpack Compose, Material 3 dynamic color, and Jetpack Glance — no KWGT required.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Widget Ecosystem Highlights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("• ${WidgetCategory.entries.size} real widget variants: Pixel/Petal/Dot-Matrix Clocks, Open-Meteo Weather, Battery, System Telemetry, Calendar, Music Controls, Search, Quick Toggles, Contacts, Pedometer, Compass, Photos, Quotes & playable Tic-Tac-Toe.", style = MaterialTheme.typography.bodyMedium)
                        Text("• 100% Free & Open Access: Zero ads, zero paywalls, zero analytics SDKs.", style = MaterialTheme.typography.bodyMedium)
                        Text("• Original open vector artwork and clean Kotlin/Glance architecture.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onOpenLauncherGuide, modifier = Modifier.fillMaxWidth()) {
                        Text("How to Add Widgets to Home Screen")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onOpenPrivacy, modifier = Modifier.weight(1f)) { Text("Privacy Policy") }
                        OutlinedButton(onClick = onOpenFeedback, modifier = Modifier.weight(1f)) { Text("Feedback") }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
