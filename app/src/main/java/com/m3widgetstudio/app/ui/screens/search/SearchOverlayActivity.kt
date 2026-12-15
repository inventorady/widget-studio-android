package com.m3widgetstudio.app.ui.screens.search

import android.app.Activity
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.data.local.StudioSettings
import com.m3widgetstudio.app.data.system.SearchCapabilityHelper
import com.m3widgetstudio.app.data.system.SystemLaunchers
import com.m3widgetstudio.app.domain.model.SearchConfigCodec
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.SearchShortcutType
import com.m3widgetstudio.app.domain.model.SearchWidgetConfig
import com.m3widgetstudio.app.ui.components.iconVector
import com.m3widgetstudio.app.ui.theme.M3WidgetStudioTheme
import com.m3widgetstudio.app.ui.theme.parseHexColor
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class SearchOverlayActivity : ComponentActivity() {

    @OptIn(ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val startVoice = intent?.getBooleanExtra(EXTRA_VOICE, false) ?: false
        val widgetId = intent?.getStringExtra(EXTRA_WIDGET_ID).orEmpty()
        val appWidgetId = intent?.getIntExtra(EXTRA_APP_WIDGET_ID, -1) ?: -1
        val container = (application as? M3WidgetStudioApp)?.container

        setContent {
            val scope = rememberCoroutineScope()
            val settings by if (container != null) {
                container.preferences.settingsFlow.collectAsState(initial = StudioSettings())
            } else {
                remember { mutableStateOf(StudioSettings()) }
            }
            val history by if (container != null) {
                container.preferences.searchHistoryFlow.collectAsState(initial = emptyList())
            } else {
                flowOf(emptyList<String>()).collectAsState(initial = emptyList())
            }

            var loadedSearchCfg by remember { mutableStateOf(SearchWidgetConfig(searchProvider = settings.defaultSearchProvider)) }
            var selectedProvider by remember { mutableStateOf(settings.defaultSearchProvider) }

            LaunchedEffect(widgetId, appWidgetId) {
                if (container != null) {
                    val resolvedWidget = when {
                        appWidgetId > 0 -> container.widgetRepository.resolveInstance(appWidgetId)
                        widgetId.isNotBlank() -> container.widgetRepository.getById(widgetId)
                        else -> null
                    }
                    if (resolvedWidget != null && resolvedWidget.searchConfigJson.isNotBlank()) {
                        val decoded = SearchConfigCodec.decode(resolvedWidget.searchConfigJson, resolvedWidget)
                        loadedSearchCfg = decoded
                        selectedProvider = decoded.searchProvider
                    }
                }
            }

            var query by remember { mutableStateOf("") }
            val focusReq = remember { FocusRequester() }
            val capabilities = remember { SearchCapabilityHelper.probeCapabilities(this@SearchOverlayActivity) }
            val shortcutStatuses = remember {
                SearchCapabilityHelper.inspectShortcuts(this@SearchOverlayActivity).filter { it.isSupported }
            }

            fun executeSearch(q: String) {
                val clean = q.trim()
                if (clean.isEmpty()) return
                scope.launch {
                    container?.preferences?.recordSearchQueryIfConsented(clean)
                    val launched = SearchCapabilityHelper.launchQuery(this@SearchOverlayActivity, selectedProvider, clean)
                    if (launched) {
                        finish()
                    } else {
                        Toast.makeText(this@SearchOverlayActivity, "No web browser available to open results", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
                if (res.resultCode == Activity.RESULT_OK) {
                    val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        executeSearch(spoken)
                    }
                }
            }

            fun runVoice() {
                if (!capabilities.voiceAvailable) {
                    Toast.makeText(this@SearchOverlayActivity, "Voice search unavailable on this device", Toast.LENGTH_SHORT).show()
                    return
                }
                val vi = SystemLaunchers.voiceSearchIntent()
                if (vi.resolveActivity(packageManager) != null) {
                    voiceLauncher.launch(vi)
                } else {
                    Toast.makeText(this@SearchOverlayActivity, "Voice search unavailable", Toast.LENGTH_SHORT).show()
                }
            }

            LaunchedEffect(startVoice) {
                if (startVoice) runVoice() else runCatching { focusReq.requestFocus() }
            }

            val starterSuggestions = remember {
                listOf("Weather today", "Latest tech news", "Translate English to Spanish", "Nearby restaurants")
            }
            val dynamicQuickPicks = remember(query) {
                if (query.isBlank()) starterSuggestions
                else listOf(
                    query.trim(),
                    "${query.trim()} meaning",
                    "${query.trim()} near me",
                    "${query.trim()} images"
                )
            }

            M3WidgetStudioTheme(themeMode = settings.themeMode, dynamicColorEnabled = settings.dynamicColorEnabled) {
                val accentColor = parseHexColor(loadedSearchCfg.searchIconColorHex, MaterialTheme.colorScheme.primary)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.60f))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { finish() }
                        .padding(horizontal = 16.dp, vertical = 28.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp)
                            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Widget Studio Search", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Engine: ${selectedProvider.displayName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = accentColor
                                    )
                                }
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                                }
                            }

                            // Search Provider Switcher
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SearchProvider.entries.forEach { provider ->
                                    FilterChip(
                                        selected = selectedProvider == provider,
                                        onClick = { selectedProvider = provider },
                                        label = { Text(provider.displayName) }
                                    )
                                }
                            }

                            // Functional Query Input
                            OutlinedTextField(
                                value = query,
                                onValueChange = { if (it.length <= 200) query = it },
                                placeholder = { Text("Search ${selectedProvider.displayName}…") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accentColor) },
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (query.isNotEmpty()) {
                                            IconButton(onClick = { query = "" }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Clear query")
                                            }
                                        }
                                        if (capabilities.voiceAvailable) {
                                            IconButton(onClick = { runVoice() }) {
                                                Icon(Icons.Rounded.Mic, contentDescription = "Voice Search", tint = accentColor)
                                            }
                                        }
                                        if (capabilities.lensAvailable || capabilities.browserAvailable) {
                                            IconButton(onClick = {
                                                if (SearchCapabilityHelper.launchShortcut(this@SearchOverlayActivity, SearchShortcutType.LENS, selectedProvider, query)) {
                                                    finish()
                                                }
                                            }) {
                                                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Visual Search", tint = accentColor)
                                            }
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { executeSearch(query) }),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusReq)
                            )

                            // Primary Submit Row
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Switch(
                                        checked = settings.searchHistoryEnabled,
                                        onCheckedChange = { enabled ->
                                            scope.launch { container?.preferences?.setSearchHistoryEnabled(enabled) }
                                        }
                                    )
                                    Text("Save local history", style = MaterialTheme.typography.bodySmall)
                                }
                                Button(
                                    enabled = query.isNotBlank(),
                                    onClick = { executeSearch(query) }
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Search")
                                }
                            }

                            // Suggestions / Quick Queries
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    if (query.isBlank()) "Quick Suggestions" else "Query Ideas",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    dynamicQuickPicks.forEach { suggestion ->
                                        AssistChip(
                                            onClick = {
                                                query = suggestion
                                                executeSearch(suggestion)
                                            },
                                            label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                        )
                                    }
                                }
                            }

                            // Available Real Shortcuts
                            if (shortcutStatuses.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Search Modes & Quick Tools", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        shortcutStatuses.forEach { status ->
                                            AssistChip(
                                                onClick = {
                                                    if (status.shortcut == SearchShortcutType.VOICE) {
                                                        runVoice()
                                                    } else if (SearchCapabilityHelper.launchShortcut(this@SearchOverlayActivity, status.shortcut, selectedProvider, query)) {
                                                        finish()
                                                    } else {
                                                        Toast.makeText(this@SearchOverlayActivity, "${status.shortcut.label} unavailable", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                leadingIcon = {
                                                    Icon(status.shortcut.iconVector(), contentDescription = null, modifier = Modifier.size(16.dp))
                                                },
                                                label = { Text(status.shortcut.shortLabel) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Consented Recent Search History
                            if (settings.searchHistoryEnabled && history.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Recent Searches", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        TextButton(onClick = { scope.launch { container?.preferences?.clearSearchHistory() } }) {
                                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Clear All")
                                        }
                                    }
                                    history.take(8).forEach { past ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { executeSearch(past) }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                                Text(past, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            IconButton(
                                                onClick = { scope.launch { container?.preferences?.removeSearchHistoryItem(past) } },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Remove $past", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_VOICE = "extra_voice"
        const val EXTRA_WIDGET_ID = "extra_widget_id"
        const val EXTRA_APP_WIDGET_ID = "extra_app_widget_id"
    }
}
