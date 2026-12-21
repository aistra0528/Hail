package com.aistra.hail.ui.groups

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import com.aistra.hail.app.LaunchGroup
import com.aistra.hail.ui.main.MainFragment
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.HPackages

class LaunchGroupFragment : MainFragment() {
    private var resumeCount by mutableIntStateOf(0)

    override fun onResume() {
        super.onResume()
        resumeCount++
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                    LaunchGroupScreen(
                        resumeCount = resumeCount,
                        onNewGroup = {
                            findNavController().navigate(
                                R.id.nav_launch_group_picker,
                                bundleOf(LaunchGroupPickerFragment.ARG_GROUP_ID to -1)
                            )
                        },
                        onAddApps = { groupId ->
                            findNavController().navigate(
                                R.id.nav_launch_group_picker,
                                bundleOf(LaunchGroupPickerFragment.ARG_GROUP_ID to groupId)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LaunchGroupScreen(
    resumeCount: Int, onNewGroup: () -> Unit, onAddApps: (Int) -> Unit
) {
    var detailId by rememberSaveable { mutableStateOf(0) }
    var refresh by remember { mutableIntStateOf(0) }
    val groups = remember(refresh, resumeCount) { HailData.launchGroups.toList() }
    BackHandler(enabled = detailId != 0) { detailId = 0 }
    val detailGroup = if (detailId > 0) groups.find { it.id == detailId } else null
    if (detailGroup != null) {
        GroupDetailScreen(
            group = detailGroup,
            onAdd = { onAddApps(detailGroup.id) },
            onRemove = { pkg ->
                HailData.removeAppFromLaunchGroup(detailGroup, pkg)
                refresh++
                if (detailGroup.packageNames.isEmpty()) detailId = 0
            }
        )
    } else {
        GroupListScreen(
            groups = groups,
            onNew = onNewGroup,
            onOpen = { detailId = it.id }
        )
    }
}

@Composable
private fun GroupListScreen(
    groups: List<LaunchGroup>, onNew: () -> Unit, onOpen: (LaunchGroup) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = "new_group") {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onNew)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(24.dp))
                Text(
                    text = stringResource(R.string.action_new_group),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            HorizontalDivider()
        }
        items(groups, key = { it.id }) { group ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpen(group) }
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.launch_group_name, group.id),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.msg_group_app_count, group.packageNames.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun GroupDetailScreen(
    group: LaunchGroup, onAdd: () -> Unit, onRemove: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.launch_group_name, group.id),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onAdd) {
                    Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(R.string.action_add_app))
                }
            }
            HorizontalDivider()
        }
        items(group.packageNames, key = { it }) { pkg ->
            val info = remember(pkg) { HPackages.getApplicationInfoOrNull(pkg) }
            val label = remember(info) {
                info?.loadLabel(app.packageManager)?.toString() ?: pkg
            }
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onRemove(pkg) }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_remove)
                    )
                }
            }
        }
    }
}
