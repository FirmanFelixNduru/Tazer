package com.tazer.taskorganizer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Label for the last option of every dropdown that accepts a typed value (v2.0.1). */
internal const val CustomOptionLabel = "✎ Kustom..."

/**
 * Neumorphic dropdown (v2.0.1): a recessed field with the current [value] and an accent chevron that opens a raised
 * menu of [options]. [onSelect] gets the chosen index; a trailing `Kustom...` option is just the last index.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NeuDropdown(
    label: String, value: String, options: List<String>, onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true, showLabel: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val neu = neu()
    val shape = RoundedCornerShape(14.dp)
    Column(modifier) {
        if (showLabel) Text(label, style = MaterialTheme.typography.labelLarge, color = neu.muted, modifier = Modifier.padding(bottom = 6.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (enabled) expanded = it }) {
            Row(
                Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled).fillMaxWidth().heightIn(min = 48.dp)
                    .neumorphicInset(neu, 14.dp).border(1.dp, neu.outline.copy(alpha = .75f), shape)
                    .semantics { contentDescription = label; stateDescription = value }
                    .testTag("dropdown-$label")
                    .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(value, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = if (enabled) neu.ink else neu.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Box(Modifier.rotate(if (expanded) 180f else 0f)) {
                    CompositionLocalProvider(LocalContentColor provides neu.accent) { TazerIcon(TazerGlyph.Down) }
                }
            }
            ExposedDropdownMenu(
                expanded = expanded, onDismissRequest = { expanded = false },
                containerColor = neu.surface, shape = RoundedCornerShape(16.dp),
            ) {
                options.forEachIndexed { index, option ->
                    val chosen = option == value
                    DropdownMenuItem(
                        text = {
                            Text(option, color = if (chosen) neu.accent else neu.ink,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal))
                        },
                        onClick = { expanded = false; onSelect(index) },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }
    }
}

/** Dashed accent outline of the inline `Kustom...` box. */
internal fun Modifier.dashedBorder(color: Color, radius: Dp, width: Dp = 1.5.dp) = drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color, cornerRadius = CornerRadius(radius.toPx()),
        topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2),
        size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
    )
}

/**
 * Inline box under a dropdown after `Kustom...` (v2.0.1): a small field on the accent-soft fill with a dashed accent
 * outline, an optional unit [suffix] and an optional action such as `Pakai`.
 */
@Composable
internal fun CustomValueBox(
    value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier,
    numeric: Boolean = false, suffix: String? = null, isError: Boolean = false, enabled: Boolean = true,
    action: String? = null, actionEnabled: Boolean = true, onAction: () -> Unit = {},
) {
    val neu = neu()
    val colors = MaterialTheme.colorScheme
    val outline = if (isError) colors.error else neu.accent
    Row(
        modifier.fillMaxWidth().padding(top = 8.dp)
            .background(colors.primaryContainer.copy(alpha = if (LocalTazerDark.current) .55f else .7f), RoundedCornerShape(12.dp))
            .dashedBorder(outline, 12.dp).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicTextField(
            value, onValueChange = onValueChange, enabled = enabled, singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = neu.ink),
            cursorBrush = SolidColor(neu.accent),
            keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
            modifier = Modifier.weight(1f).semantics { contentDescription = label }.testTag("custom-$label"),
            decorationBox = { field ->
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 40.dp).background(neu.surface, RoundedCornerShape(9.dp))
                        .border(1.dp, if (isError) colors.error else neu.outline.copy(alpha = .6f), RoundedCornerShape(9.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) Text(label, style = MaterialTheme.typography.bodyMedium, color = neu.muted, maxLines = 1)
                    field()
                }
            },
        )
        suffix?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = if (isError) colors.error else neu.accent) }
        action?.let {
            PrimaryButton(onClick = onAction, enabled = enabled && actionEnabled,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) { Text(it) }
        }
    }
}

/** `15 menit` … `120 menit` plus `✎ Kustom...`; shows `Kustom · 75 menit` for a value outside the presets. */
internal fun minutesLabel(value: Int?, presets: List<Int>, custom: Boolean, unit: String = "menit"): String = when {
    custom || value == null || value !in presets -> if (value == null) "Kustom..." else "Kustom · $value $unit"
    else -> "$value $unit"
}
