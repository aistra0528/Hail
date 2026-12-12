package com.aistra.hail.plugin

import androidx.compose.ui.graphics.luminance

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun PluginActionCards(
    selected: String,
    onSelect: (String) -> Unit
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val colors = listOf(
        if (dark) Color(0xFF90CAF9) else Color(0xFF1565C0),
        if (dark) Color(0xFF81C784) else Color(0xFF2E7D32),
        if (dark) Color(0xFFFFCC80) else Color(0xFF995500)
    )

    val icons = listOf(
        Icons.Default.AcUnit,
        Icons.Default.WbSunny,
        Icons.Default.SwapHoriz
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PluginContract.actions.forEachIndexed { index, action ->
            val checked = selected == action
            val color = colors[index]

            Surface(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                color = if (checked)
                    color.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    if (checked) 2.dp else 1.dp,
                    if (checked) color
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = checked,
                            role = Role.RadioButton,
                            onClick = { onSelect(action) }
                        )
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icons[index],
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(28.dp)
                    )

                    Text(
                        text = stringResource(PluginContract.actionLabel(action)),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (checked) color
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )

                    Icon(
                        imageVector = if (checked)
                            Icons.Default.CheckCircle
                        else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (checked) color
                        else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}
