package com.m3widgetstudio.app.widget

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.MainActivity
import com.m3widgetstudio.app.domain.model.LiveSystemSnapshot
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.ui.components.M3WidgetPreviewCard
import com.m3widgetstudio.app.ui.theme.M3WidgetStudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Lightweight transparent overlay used when a user taps a home-screen widget
 * configured for 3D Flip / Interactive Expanded Card mode.
 * Respects Android RemoteViews limitations without keeping any background service alive.
 */
class WidgetCardFlipActivity : ComponentActivity() {

    companion object {
        const val EXTRA_WIDGET_ID = "extra_flip_widget_id"
        const val EXTRA_APP_WIDGET_ID = "extra_flip_app_widget_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as M3WidgetStudioApp
        val c = app.container
        val appWidgetId = intent.getIntExtra(EXTRA_APP_WIDGET_ID, -1)
        val widgetId = intent.getStringExtra(EXTRA_WIDGET_ID).orEmpty()

        setContent {
            val settings by c.preferences.settingsFlow.collectAsState(
                initial = com.m3widgetstudio.app.data.local.StudioSettings()
            )
            var config by remember { mutableStateOf<WidgetConfig?>(null) }
            var live by remember { mutableStateOf(LiveSystemSnapshot()) }
            var flipped by remember { mutableStateOf(false) }

            LaunchedEffect(appWidgetId, widgetId) {
                withContext(Dispatchers.IO) {
                    val resolved = (if (appWidgetId > 0) c.widgetRepository.resolveInstance(appWidgetId) else null)
                        ?: widgetId.takeIf { it.isNotBlank() }?.let { c.widgetRepository.getById(it) }
                        ?: WidgetConfig(category = WidgetCategory.ANALOG_3D)
                    val bat = c.batteryProvider.getCurrent()
                    val weather = c.preferences.cachedWeatherForFlow(resolved.weatherCity, resolved.weatherUseGps).first()
                    val cal = c.calendarProvider.getUpcomingEvents(3)
                    val dev = c.deviceProvider.getTelemetry()
                    val focus = c.preferences.focusSessionFlow.first()
                    val cd = c.countdownRepository.getAllOnce()
                    config = resolved
                    live = LiveSystemSnapshot(
                        battery = bat,
                        weather = weather,
                        calendar = cal,
                        device = dev,
                        focusSession = focus,
                        countdowns = cd,
                        countdownIndex = settings.countdownIndex
                    )
                }
            }

            M3WidgetStudioTheme(
                themeMode = settings.themeMode,
                dynamicColorEnabled = settings.dynamicColorEnabled
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { finish() },
                    contentAlignment = Alignment.Center
                ) {
                    val active = config
                    if (active != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {},
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(
                                    "${active.name} • ${active.animationStyle.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                            M3WidgetPreviewCard(
                                config = active,
                                live = live,
                                forceFlipped = flipped,
                                reducedMotion = settings.reducedMotion,
                                modifier = Modifier
                                    .fillMaxWidth(if (active.widthCells <= 2) 0.72f else 1f)
                                    .height(if (active.heightCells >= 4) 240.dp else 175.dp),
                                onClick = { flipped = !flipped }
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilledTonalButton(onClick = { flipped = !flipped }, modifier = Modifier.weight(1f)) {
                                    Text(if (flipped) "Show Front" else "3D Flip / Animate")
                                }
                                Button(
                                    onClick = {
                                        startActivity(
                                            Intent(this@WidgetCardFlipActivity, MainActivity::class.java).apply {
                                                putExtra(MainActivity.EXTRA_WIDGET_ID, active.id)
                                                putExtra(MainActivity.EXTRA_APP_WIDGET_ID, appWidgetId)
                                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                            }
                                        )
                                        finish()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Customize")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
