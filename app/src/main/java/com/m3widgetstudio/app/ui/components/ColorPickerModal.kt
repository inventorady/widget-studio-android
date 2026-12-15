package com.m3widgetstudio.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.m3widgetstudio.app.domain.model.PremiumColorPalettes
import com.m3widgetstudio.app.ui.theme.parseHexColor

private val Swatches = listOf(
    "#2B2440", "#F3EDFF", "#D0BCFF", "#6750A4",
    "#160B2E", "#A855F7", "#EC4899", "#00F5D4",
    "#F72585", "#2563EB", "#38BDF8", "#10B981",
    "#F97316", "#F59E0B", "#EF4444", "#000000",
    "#FFFFFF", "#F9BEC7", "#7DD3FC", "#FACC15"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPickerModal(
    title: String,
    initialHex: String,
    onDismiss: () -> Unit,
    onColorSelected: (String) -> Unit
) {
    val parsed = parseHexColor(initialHex, Color(0xFF6750A4))
    var r by remember { mutableFloatStateOf(parsed.red) }
    var g by remember { mutableFloatStateOf(parsed.green) }
    var b by remember { mutableFloatStateOf(parsed.blue) }
    var hexInput by remember { mutableStateOf(initialHex.uppercase()) }

    fun syncHex() {
        val c = Color(r, g, b, 1f)
        hexInput = String.format("#%06X", 0xFFFFFF and c.toArgb())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(r, g, b, 1f))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                )
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw.take(7).uppercase()
                        if (Regex("^#[0-9A-F]{6}$").matches(hexInput)) {
                            val c = parseHexColor(hexInput)
                            r = c.red
                            g = c.green
                            b = c.blue
                        }
                    },
                    label = { Text("HEX (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Red ${(r * 255).toInt()}", style = MaterialTheme.typography.labelMedium)
                Slider(value = r, onValueChange = { r = it; syncHex() })
                Text("Green ${(g * 255).toInt()}", style = MaterialTheme.typography.labelMedium)
                Slider(value = g, onValueChange = { g = it; syncHex() })
                Text("Blue ${(b * 255).toInt()}", style = MaterialTheme.typography.labelMedium)
                Slider(value = b, onValueChange = { b = it; syncHex() })

                Text("Quick Swatches (${PremiumColorPalettes.all.size} Palettes)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Swatches.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                .clickable {
                                    val c = parseHexColor(hex)
                                    r = c.red; g = c.green; b = c.blue
                                    hexInput = hex
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val outHex = String.format("#%06X", 0xFFFFFF and Color(r, g, b, 1f).toArgb())
                    onColorSelected(outHex)
                }
            ) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
