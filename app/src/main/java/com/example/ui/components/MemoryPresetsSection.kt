package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MemoryPreset
import com.example.ui.theme.VoltifyThemeTokens
import java.util.Locale

/**
 * Section 2: MEMORY PRESETS — Horizontal 3x2 crisp white benchtop preset cards.
 * - Active preset displays a subtle sky-blue wash, Royal Blue border, and live blue dot.
 * - Tap sends memory command (0x5F, SetV, SetA, 0x5B).
 * - Long press edits button name, button icon, Set Volt, and Set Amp.
 */
@Composable
fun MemoryPresetsSection(
    presets: List<MemoryPreset>,
    activePresetIndex: Int?,
    onPresetClick: (MemoryPreset) -> Unit,
    onPresetLongClick: (MemoryPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = VoltifyThemeTokens.extendedColors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Memory,
                    contentDescription = null,
                    tint = ext.secondaryInk,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "MEMORY PRESETS",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ext.secondaryInk
                )
            }

            Text(
                text = stringResource(R.string.section_memory_hint),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = ext.mutedInk
            )
        }

        // 3 columns x 2 rows
        val rows = presets.chunked(3)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { preset ->
                        val isActive = activePresetIndex == preset.index
                        MemoryPresetButtonCard(
                            preset = preset,
                            isActive = isActive,
                            onClick = { onPresetClick(preset) },
                            onLongClick = { onPresetLongClick(preset) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("memory_button_${preset.index}")
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MemoryPresetButtonCard(
    preset: MemoryPreset,
    isActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics
    val chipShape = RoundedCornerShape(style.chipCornerRadius)

    Card(
        modifier = modifier
            .clip(chipShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = chipShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) ext.voltContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else style.cardBorderWidth,
            color = if (isActive) ext.voltAccent
            else if (style.isGlassStyle) MaterialTheme.colorScheme.outlineVariant
            else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (style.isGlassStyle) 0.dp else if (isActive) 1.dp else 0.5.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = VoltifyMemoryIcons.resolve(preset.iconKey),
                contentDescription = preset.name,
                tint = if (isActive) ext.voltAccent else ext.secondaryInk,
                modifier = Modifier.size(18.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = String.format(Locale.US, "%.1f V", preset.setVolt),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = if (isActive) ext.onVoltContainer.copy(alpha = 0.85f) else ext.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(ext.voltAccent)
                )
            }
        }
    }
}

@Composable
fun EditMemoryPresetDialog(
    preset: MemoryPreset,
    onDismiss: () -> Unit,
    onSave: (MemoryPreset) -> Unit
) {
    var name by remember(preset.index) { mutableStateOf(preset.name) }
    var selectedIconKey by remember(preset.index) { mutableStateOf(preset.iconKey) }
    var voltText by remember(preset.index) {
        mutableStateOf(String.format(Locale.US, "%.2f", preset.setVolt))
    }
    var ampText by remember(preset.index) {
        mutableStateOf(String.format(Locale.US, "%.2f", preset.setAmp))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = stringResource(R.string.dialog_edit_memory_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(18) },
                    label = { Text(stringResource(R.string.label_button_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_memory_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = voltText,
                        onValueChange = { raw -> voltText = filterDecimal(raw) },
                        label = { Text(stringResource(R.string.label_set_volt)) },
                        suffix = { Text(stringResource(R.string.unit_volt)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_memory_volt_input")
                    )
                    OutlinedTextField(
                        value = ampText,
                        onValueChange = { raw -> ampText = filterDecimal(raw) },
                        label = { Text(stringResource(R.string.label_set_amp)) },
                        suffix = { Text(stringResource(R.string.unit_amp)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_memory_amp_input")
                    )
                }

                Text(
                    text = stringResource(R.string.label_button_icon),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(2.dp)
                ) {
                    items(VoltifyMemoryIcons.options) { option ->
                        val selected = option.key == selectedIconKey
                        Surface(
                            onClick = { selectedIconKey = option.key },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                            ),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = option.label,
                                    tint = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = voltText.toFloatOrNull() ?: preset.setVolt
                    val a = ampText.toFloatOrNull() ?: preset.setAmp
                    onSave(
                        preset.copy(
                            name = name.trim().ifEmpty { preset.name },
                            iconKey = selectedIconKey,
                            setVolt = v,
                            setAmp = a
                        )
                    )
                },
                modifier = Modifier.testTag("save_memory_preset_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

private fun filterDecimal(raw: String): String {
    var seenDot = false
    val sb = StringBuilder()
    for (ch in raw) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !seenDot) {
            seenDot = true
            sb.append(ch)
        }
    }
    return sb.toString().take(6)
}
