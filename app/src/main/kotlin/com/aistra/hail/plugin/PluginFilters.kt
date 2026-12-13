package com.aistra.hail.plugin

import androidx.compose.ui.res.stringResource

import com.aistra.hail.R

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun LazyRowFilters(
    selected: String,
    onSelect: (String) -> Unit
) {
    val filters = listOf(
        "All",
        "Frozen",
        "Active",
        "Selected",
        "In Home"
    )

    LazyRow(
        horizontalArrangement =
            Arrangement.spacedBy(6.dp)
    ) {
        items(filters) { filter ->
            FilterChip(
                selected = selected == filter,
                onClick = { onSelect(filter) },
                label = {
                    Text(stringResource(when (filter) {
                        "All" -> R.string.automation_all
                        "Frozen" -> R.string.filter_frozen_apps
                        "Active" -> R.string.automation_active
                        "Selected" -> R.string.automation_selected
                        "In Home" -> R.string.automation_in_home
                        else -> R.string.automation_unknown
                    }))
                }
            )
        }
    }
}
