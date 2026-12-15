package com.m3widgetstudio.app.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.MainActivity
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.ui.theme.M3WidgetStudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Configuration activity shown by the Android home launcher when placing an M3 Studio App Folder widget.
 */
class FolderConfigureActivity : ComponentActivity() {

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
            val settings by c.preferences.settingsFlow.collectAsState(initial = StudioSettings())
            val folders by c.folderRepository.allFoldersFlow.collectAsState(initial = emptyList())
            var iconCache by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }
            val scope = rememberCoroutineScope()

            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    val starterPkgs = c.installedAppsProvider.getLaunchableApps().take(6).map { it.packageName }
                    c.folderRepository.ensureSeeded(starterPkgs)
                }
            }

            LaunchedEffect(folders) {
                val needed = folders.flatMap { it.packageNames.take(4) }.distinct()
                iconCache = withContext(Dispatchers.IO) {
                    buildMap {
                        needed.forEach { pkg ->
                            c.installedAppsProvider.loadAppIconBitmap(pkg, 96)?.let { put(pkg, it) }
                        }
                    }
                }
            }

            M3WidgetStudioTheme(themeMode = settings.themeMode, dynamicColorEnabled = settings.dynamicColorEnabled) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Choose Home Folder") },
                            actions = { TextButton(onClick = { finish() }) { Text("Cancel") } }
                        )
                    }
                ) { inner ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(inner),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            OutlinedButton(
                                onClick = {
                                    startActivity(Intent(this@FolderConfigureActivity, MainActivity::class.java).apply {
                                        action = MainActivity.ACTION_OPEN_FOLDER_STUDIO
                                    })
                                    finish()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Create or Customize Folders in Studio")
                            }
                        }

                        items(folders, key = { it.id }) { folder ->
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.secondaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val rowIcons = folder.packageNames.mapNotNull { iconCache[it] }.take(4)
                                            if (rowIcons.isEmpty()) {
                                                Text(folder.name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
                                            } else {
                                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                        rowIcons.take(2).forEach { bmp ->
                                                            Image(bmp.asImageBitmap(), null, modifier = Modifier.size(20.dp))
                                                        }
                                                    }
                                                    if (rowIcons.size > 2) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                            rowIcons.drop(2).take(2).forEach { bmp ->
                                                                Image(bmp.asImageBitmap(), null, modifier = Modifier.size(20.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(folder.name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${folder.packageNames.size} apps • ${folder.animationStyle.label}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Button(onClick = {
                                        scope.launch {
                                            c.folderRepository.bindInstance(appWidgetId, folder.id, "M3FolderWidgetReceiver")
                                            WidgetUpdateCoordinator.updateAll(this@FolderConfigureActivity)
                                            setResult(Activity.RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
                                            finish()
                                        }
                                    }) {
                                        Text("Use")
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
