package com.aistra.hail.plugin

import androidx.compose.ui.res.pluralStringResource

import androidx.compose.ui.res.stringResource

import com.aistra.hail.R
import com.aistra.hail.app.HailData

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginSelector(
    apps: List<PluginApp>,
    loading: Boolean,
    initialAction: String,
    initialPackages: Set<String>,
    onCancel: () -> Unit,
    onSave: (String, Array<String>) -> Unit
) {
    var action by rememberSaveable {
        mutableStateOf(initialAction.takeIf { it in PluginContract.actions } ?: PluginContract.FREEZE)
    }

    var query by rememberSaveable {
        mutableStateOf("")
    }

    var filter by rememberSaveable {
        mutableStateOf("All")
    }

    var showSystem by rememberSaveable {
        mutableStateOf(false)
    }


    var selected by rememberSaveable {
        mutableStateOf(ArrayList(initialPackages))
    }

    val stopMode = HailData.workingMode.endsWith(HailData.STOP)
    val actionSupported = !stopMode || action == PluginContract.FREEZE

    val selectedSet = remember(selected) {
        selected.toHashSet()
    }

    val visibleApps = remember(
        apps, query, filter, showSystem, selectedSet
    ) {
        apps.filter { item ->
            (showSystem || !item.system ||
                item.packageName in selectedSet) &&
            when (filter) {
                "Frozen" -> item.frozen
                "Active" -> !item.frozen
                "Selected" ->
                    item.packageName in selectedSet
                "In Home" -> item.inHome
                else -> true
            } &&
            (query.isBlank() ||
                item.name.contains(query, true) ||
                item.packageName.contains(query, true))
        }
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.automation_title)) },
                navigationIcon = {
                    TextButton(onClick = onCancel) {
                        Text(stringResource(android.R.string.cancel))
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(12.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        pluralStringResource(R.plurals.automation_selected_count, selected.size, selected.size),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        enabled = actionSupported && selected.isNotEmpty() &&
                            selected.size <= PluginConfig.MAX_PACKAGES &&
                            !loading,
                        onClick = {
                            onSave(
                                action,
                                selected.toTypedArray()
                            )
                        }
                    ) {
                        Text(stringResource(R.string.automation_save))
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp
                ),
                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {
                PluginActionCards(
                    selected = action,
                    onSelect = { action = it }
                )

                if (stopMode) {
                    Text(
                        text = stringResource(R.string.automation_stop_mode_warning),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(stringResource(R.string.automation_search_hint))
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Search, stringResource(R.string.action_search))
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, stringResource(R.string.automation_clear_search))
                            }
                        }
                    }
                )

                LazyRowFilters(filter) {
                    filter = it
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.automation_show_system),
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = showSystem,
                        onCheckedChange = {
                            showSystem = it
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(pluralStringResource(R.plurals.automation_app_count, visibleApps.size, visibleApps.size))

                    Spacer(Modifier.weight(1f))

                    TextButton(onClick = {
                        selected = ArrayList(
                            selectedSet +
                            visibleApps.map {
                                it.packageName
                            }
                        )
                    }) {
                        Text(stringResource(R.string.automation_select_visible))
                    }

                    TextButton(onClick = {
                        selected = arrayListOf()
                    }) {
                        Text(stringResource(R.string.automation_clear))
                    }
                }
            }

            HorizontalDivider()

            if (loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = visibleApps,
                        key = { it.packageName }
                    ) { item ->
                        PluginAppRow(
                            item = item,
                            checked = item.packageName
                                in selectedSet,
                            onClick = {
                                selected = ArrayList(
                                    if (item.packageName
                                        in selectedSet
                                    ) {
                                        selectedSet -
                                            item.packageName
                                    } else {
                                        selectedSet +
                                            item.packageName
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
