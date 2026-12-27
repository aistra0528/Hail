package com.aistra.hail.plugin

import androidx.compose.ui.res.stringResource

import com.aistra.hail.R

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.aistra.hail.app.HailData
import com.aistra.hail.ui.theme.AppTheme

class PluginEditActivity : ComponentActivity() {

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setResult(Activity.RESULT_CANCELED)

        val trustedHosts = setOf(
            "com.arlosoft.macrodroid"
        )

        if (callingPackage !in trustedHosts) {
            finish()
            return
        }

        val previous = runCatching {
            PluginConfig.fromBundle(
                intent.getBundleExtra(
                    PluginContract.EXTRA_BUNDLE
                )
            )
        }.getOrNull()

        setContent {
            val darkTheme = when (HailData.appTheme) {
                HailData.THEME_DARK -> true
                HailData.THEME_LIGHT -> false
                else -> isSystemInDarkTheme()
            }

            AppTheme(darkTheme = darkTheme) {

                var apps by remember {
                    mutableStateOf<List<PluginApp>>(
                        emptyList()
                    )
                }

                var loading by remember {
                    mutableStateOf(true)
                }

                var error by remember {
                    mutableStateOf<String?>(null)
                }

                LaunchedEffect(Unit) {
                    try {
                        apps = PluginAppLoader.load()
                    } catch (
                        e: kotlinx.coroutines.CancellationException
                    ) {
                        throw e
                    } catch (e: Exception) {
                        error = e.message
                            ?: getString(R.string.automation_load_failed)
                    } finally {
                        loading = false
                    }
                }

                PluginSelector(
                    apps = apps,
                    loading = loading,
                    initialAction = previous?.action
                        ?: PluginContract.FREEZE,
                    initialPackages = previous?.packages
                        ?.toSet() ?: emptySet(),
                    onCancel = { finish() },
                    onSave = { action, packages ->
                        saveConfiguration(
                            action,
                            packages,
                            apps
                        )
                    }
                )

                error?.let { message ->
                    AlertDialog(
                        onDismissRequest = { finish() },
                        title = {
                            Text(stringResource(R.string.automation_load_failed))
                        },
                        text = { Text(message) },
                        confirmButton = {
                            TextButton(
                                onClick = { finish() }
                            ) {
                                Text(stringResource(R.string.automation_close))
                            }
                        }
                    )
                }
            }
        }
    }

    private fun saveConfiguration(
        action: String,
        packages: Array<String>,
        apps: List<PluginApp>
    ) {
        val config = PluginConfig(
            action,
            packages
        )

        val names = apps.associate {
            it.packageName to it.name
        }

        val summary = packages.take(3).joinToString(
            ", "
        ) {
            names[it] ?: it
        }

        val remaining = packages.size - 3

        val blurb = buildString {
            append(
                getString(PluginContract.actionLabel(action))
            )
            append(": ")
            append(summary)

            if (remaining > 0) {
                append(" ")
                append(resources.getQuantityString(
                    R.plurals.automation_more_apps,
                    remaining,
                    remaining
                ))
            }
        }


        val token = try {
            PluginAuthorization.authorize(this, config)
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                this,
                R.string.automation_authorize_failed,
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }

        val authorizedBundle = config.toBundle().apply {
            putString(PluginContract.KEY_TOKEN, token)
        }

        val result = Intent().apply {
            putExtra(
                PluginContract.EXTRA_BUNDLE,
                authorizedBundle
            )
            putExtra(
                PluginContract.EXTRA_BLURB,
                blurb
            )
        }

        setResult(Activity.RESULT_OK, result)
        finish()
    }
}
