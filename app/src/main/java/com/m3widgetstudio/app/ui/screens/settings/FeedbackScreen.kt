package com.m3widgetstudio.app.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.SaveAlt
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.BuildConfig
import com.m3widgetstudio.app.domain.model.FeedbackCategory
import com.m3widgetstudio.app.ui.M3UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FeedbackScreen(
    uiState: M3UiState,
    onRecordFeedback: (FeedbackCategory, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var category by remember { mutableStateOf(FeedbackCategory.BUG) }
    var summary by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var includeDiagnostics by remember { mutableStateOf(true) }

    var summaryErr by remember { mutableStateOf<String?>(null) }
    var detailsErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var confirmation by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        summaryErr = if (summary.trim().length < 3) "Enter at least 3 characters." else null
        detailsErr = if (details.trim().length < 10) "Enter at least 10 characters." else null
        emailErr = if (email.trim().isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            "Enter a valid email or leave empty."
        } else null
        return summaryErr == null && detailsErr == null && emailErr == null
    }

    fun formatReport(): String = buildString {
        appendLine("=== M3 Widget Studio Report ===")
        appendLine("Category: ${category.label}")
        appendLine("Summary: ${summary.trim()}")
        if (email.isNotBlank()) appendLine("Contact: ${email.trim()}")
        appendLine()
        appendLine(details.trim())
        if (includeDiagnostics) {
            appendLine()
            appendLine("--- Diagnostics ---")
            appendLine("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} / Android ${Build.VERSION.RELEASE}")
            appendLine("Widgets: ${uiState.allWidgets.size} saved | ${uiState.bindings.size} pinned")
        }
    }

    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(formatReport().toByteArray(Charsets.UTF_8)) } != null
            }.getOrDefault(false)
            if (ok) {
                onRecordFeedback(category, summary.trim(), "Saved File")
                confirmation = "Report saved to your chosen file."
            } else {
                confirmation = "Unable to write file."
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") } },
                title = { Text("Feedback & Bug Report") }
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        "M3 Widget Studio has no hidden backend server. Submitting hands your formatted report to an email/share app on your phone, or saves it locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (confirmation != null) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(confirmation.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FeedbackCategory.entries.forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                            }
                        }
                        OutlinedTextField(
                            value = summary,
                            onValueChange = { if (it.length <= 80) { summary = it; summaryErr = null } },
                            label = { Text("Summary *") },
                            isError = summaryErr != null,
                            supportingText = { Text(summaryErr ?: "${summary.length}/80") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = details,
                            onValueChange = { if (it.length <= 1500) { details = it; detailsErr = null } },
                            label = { Text("Details *") },
                            isError = detailsErr != null,
                            supportingText = { Text(detailsErr ?: "${details.length}/1500") },
                            minLines = 4,
                            maxLines = 8,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { if (it.length <= 100) { email = it; emailErr = null } },
                            label = { Text("Email (optional)") },
                            isError = emailErr != null,
                            supportingText = { emailErr?.let { Text(it) } },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Include Device Model & App Version", Modifier.weight(1f))
                            Switch(checked = includeDiagnostics, onCheckedChange = { includeDiagnostics = it })
                        }
                        Button(
                            onClick = {
                                if (!validate()) return@Button
                                val subject = "[M3 Widget Studio] ${summary.trim()}"
                                val body = formatReport()
                                val mail = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:")
                                    putExtra(Intent.EXTRA_SUBJECT, subject)
                                    putExtra(Intent.EXTRA_TEXT, body)
                                }
                                val sent = runCatching { context.startActivity(mail) }.isSuccess || runCatching {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, subject)
                                        putExtra(Intent.EXTRA_TEXT, body)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Share Feedback Report"))
                                }.isSuccess
                                if (sent) {
                                    onRecordFeedback(category, summary.trim(), "Share Intent")
                                    confirmation = "Report handed off to your chosen app."
                                } else {
                                    confirmation = "No email or share app found — use Save Report File below."
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Send via Email / Share App")
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { if (validate()) saveLauncher.launch("m3-widget-studio-feedback.txt") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.SaveAlt, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Save File")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!validate()) return@OutlinedButton
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("M3 Widget Studio Feedback", formatReport()))
                                    onRecordFeedback(category, summary.trim(), "Clipboard")
                                    confirmation = "Report copied to clipboard."
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                        }
                    }
                }
            }

            if (uiState.feedbackHistory.isNotEmpty()) {
                item { Text("Recent Local Reports", style = MaterialTheme.typography.titleMedium) }
                items(uiState.feedbackHistory, key = { it.id }) { item ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(item.summary, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${item.category.label} • ${item.deliveryMethod} • ${SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(item.createdAt))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
