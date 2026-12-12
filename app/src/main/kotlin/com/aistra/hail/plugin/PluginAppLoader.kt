package com.aistra.hail.plugin

import android.content.pm.ApplicationInfo
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailData
import com.aistra.hail.utils.HPackages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PluginAppLoader {

    suspend fun load(): List<PluginApp> {
        val homePackages = withContext(Dispatchers.Main) {
            HailData.checkedList.map {
                it.packageName
            }.toHashSet()
        }

        return withContext(Dispatchers.IO) {
            val pm = app.packageManager

            HPackages.getInstalledApplications()
                .asSequence()
                .filter {
                    PluginActions.isAllowed(it.packageName)
                }
                .map {
                    PluginApp(
                        info = it,
                        name = runCatching {
                            it.loadLabel(pm).toString()
                        }.getOrDefault(it.packageName),
                        packageName = it.packageName,
                        system = it.flags and
                            ApplicationInfo.FLAG_SYSTEM != 0,
                        frozen = AppManager.isAppFrozen(
                            it.packageName
                        ),
                        inHome = it.packageName in homePackages
                    )
                }
                .sortedWith(
                    compareBy(String.CASE_INSENSITIVE_ORDER) {
                        it.name
                    }
                )
                .toList()
        }
    }
}
