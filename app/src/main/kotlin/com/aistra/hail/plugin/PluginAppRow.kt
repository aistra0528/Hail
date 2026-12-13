package com.aistra.hail.plugin

import androidx.compose.ui.graphics.luminance

import androidx.compose.material.icons.filled.CheckCircle

import androidx.compose.material.icons.filled.AcUnit

import androidx.compose.material.icons.Icons

import androidx.compose.ui.res.stringResource

import com.aistra.hail.R

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun PluginAppRow(
    item: PluginApp,
    checked: Boolean,
    onClick: () -> Unit
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val statusColor = if (item.frozen) {
        if (dark) Color(0xFF90CAF9) else Color(0xFF1565C0)
    } else {
        if (dark) Color(0xFF81C784) else Color(0xFF2E7D32)
    }


    val iconSize = with(LocalDensity.current) {
        40.dp.roundToPx()
    }

    val bitmap by produceState<Bitmap?>(
        initialValue = null,
        item.packageName,
        iconSize
    ) {
        value = PluginIconCache.load(
            item,
            iconSize
        )
    }

    Surface(
        color = if (checked)
            MaterialTheme.colorScheme.secondaryContainer
        else
            MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    role = Role.Checkbox,
                    onValueChange = { onClick() }
                )
                .padding(
                    horizontal = 16.dp,
                    vertical = 6.dp
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                val icon = bitmap

                if (icon != null) {
                    Image(
                        bitmap = icon.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme
                            .surfaceVariant
                    ) {}
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography
                        .titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.packageName,
                    style = MaterialTheme.typography
                        .bodySmall,
                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (item.frozen)
                            Icons.Default.AcUnit
                        else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(12.dp)
                    )

                    Text(
                        text = stringResource(
                            if (item.frozen)
                                R.string.filter_frozen_apps
                            else R.string.automation_active
                        ),
                        style = MaterialTheme.typography
                            .labelSmall,
                        color = statusColor
                    )

                    if (item.inHome) {
                        Text(
                            stringResource(R.string.automation_in_home),
                            style = MaterialTheme.typography
                                .labelSmall
                        )
                    }

                    if (item.system) {
                        Text(
                            stringResource(R.string.filter_system_apps),
                            style = MaterialTheme.typography
                                .labelSmall
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Checkbox(
                checked = checked,
                onCheckedChange = null
            )
        }
    }

    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
