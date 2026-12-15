package com.m3widgetstudio.app.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.MainActivity
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.domain.model.LiveSystemSnapshot
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.components.WallpaperBackdropBox
import com.m3widgetstudio.app.ui.theme.M3WidgetStudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WidgetConfigureActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setResult(Activity.RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val c = (application as M3WidgetStudioApp).container
        setContent {
            var currentAssigned by remember { mutableStateOf<WidgetConfig?>(null) }
            LaunchedEffect(appWidgetId) {
                c.widgetRepository.ensureSeeded()
                currentAssigned = c.widgetRepository.resolveInstance(appWidgetId)
            }
            var baseSnapshot by remember { mutableStateOf(LiveSystemSnapshot()) }
            LaunchedEffect(Unit) {
                baseSnapshot = withContext(Dispatchers.IO) {
                    LiveSystemSnapshot(
                        battery = c.batteryProvider.getCurrent(),
                        calendar = c.calendarProvider.getUpcomingEvents(2),
                        media = c.mediaProvider.getCurrentMedia(),
                        device = c.deviceProvider.getTelemetry(),
                        screenTime = c.screenTimeProvider.getToday(),
                        compass = c.compassProvider.latest
                    )
                }
            }
            val settings by c.preferences.settingsFlow.collectAsState(initial = StudioSettings())
            val saved by c.widgetRepository.allWidgetsFlow.collectAsState(initial = emptyList())
            val weather by c.preferences.cachedWeatherFlow.collectAsState(initial = WeatherSnapshot.Unconfigured)
            val ttt by c.preferences.ticTacToeFlow.collectAsState(initial = com.m3widgetstudio.app.domain.model.TicTacToeState())
            val scope = rememberCoroutineScope()

            val live = remember(baseSnapshot, weather, ttt) {
                baseSnapshot.copy(
                    weather = weather,
                    ticTacToe = ttt
                )
            }

            M3WidgetStudioTheme(themeMode = settings.themeMode, dynamicColorEnabled = settings.dynamicColorEnabled) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Assign Widget Design") },
                            actions = { TextButton(onClick = { finish() }) { Text("Cancel") } }
                        )
                    }
                ) { inner ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(inner),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text(
                                "Pick a widget configuration for home instance #$appWidgetId.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            currentAssigned?.let { cur ->
                                Spacer(Modifier.height(8.dp))
                                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Text(
                                        "Currently assigned: ${cur.name} (${cur.category.displayName})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    startActivity(Intent(this@WidgetConfigureActivity, MainActivity::class.java))
                                    finish()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open Full Customization Studio")
                            }
                        }
                        items(saved, key = { it.id }) { cfg ->
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    WallpaperBackdropBox(
                                        paletteId = settings.selectedWallpaperPaletteId,
                                        modifier = Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(18.dp))
                                    ) {
                                        Box(Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
                                            M3WidgetPreviewCard(
                                                config = cfg,
                                                live = live,
                                                compact = true,
                                                modifier = Modifier.fillMaxWidth(if (cfg.widthCells <= 2) 0.56f else 0.96f).height(104.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(cfg.name, style = MaterialTheme.typography.titleMedium)
                                            Text(cfg.category.displayName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Button(onClick = {
                                            scope.launch {
                                                c.widgetRepository.bindInstance(appWidgetId, cfg.id, "Configured")
                                                WidgetUpdateCoordinator.updateAll(this@WidgetConfigureActivity)
                                                setResult(Activity.RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
                                                finish()
                                            }
                                        }) {
                                            Text("Apply")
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
}
