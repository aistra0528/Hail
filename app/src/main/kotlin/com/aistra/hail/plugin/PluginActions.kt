package com.aistra.hail.plugin

import android.content.pm.ApplicationInfo
import com.aistra.hail.BuildConfig
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailData
import com.aistra.hail.utils.HPackages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PluginActions {

    data class Result(
        val successful: Int,
        val failed: Int
    )

    private val packagePattern =
        Regex("[a-zA-Z0-9_]+(\\.[a-zA-Z0-9_]+)+")

    private val protectedPackages = setOf(
        BuildConfig.APPLICATION_ID,
        "com.aistra.hail",
        "com.aistra.hail.debug",
        "com.arlosoft.macrodroid",
        "com.arlosoft.macrodroid.connectivityhelper",
        "net.dinglisch.android.taskerm",
        "com.android.systemui",
        "com.android.settings"
    )

    fun isAllowed(packageName: String): Boolean {
        if (!packagePattern.matches(packageName)) return false
        if (packageName in protectedPackages) return false

        val info = HPackages.getApplicationInfoOrNull(packageName)
            ?: return false

        return info.flags and ApplicationInfo.FLAG_INSTALLED != 0
    }

    private suspend fun addToHome(packageName: String) =
        withContext(Dispatchers.Main) {
            if (!HailData.isChecked(packageName)) {
                HailData.addCheckedApp(packageName)
            }
            true
        }

    private suspend fun freeze(packageName: String): Boolean {
        val success = withContext(Dispatchers.IO) {
            AppManager.isAppFrozen(packageName) ||
                AppManager.setAppFrozen(packageName, true)
        }

        return success && addToHome(packageName)
    }

    private suspend fun unfreeze(packageName: String): Boolean =
        withContext(Dispatchers.IO) {
            !AppManager.isAppFrozen(packageName) ||
                AppManager.setAppFrozen(packageName, false)
        }

    private suspend fun apply(
        action: String,
        packageName: String
    ): Boolean {
        if (!isAllowed(packageName)) return false

        if (action != PluginContract.FREEZE &&
            HailData.workingMode.endsWith(HailData.STOP)
        ) return false


        return when (action) {
            PluginContract.FREEZE -> freeze(packageName)

            PluginContract.UNFREEZE -> unfreeze(packageName)

            PluginContract.TOGGLE -> {
                val frozen = withContext(Dispatchers.IO) {
                    AppManager.isAppFrozen(packageName)
                }
                if (frozen) unfreeze(packageName)
                else freeze(packageName)
            }



            else -> false
        }
    }

    suspend fun execute(
        action: String,
        packages: Array<String>
    ): Result {
        var successful = 0
        var failed = 0

        for (packageName in packages.distinct()) {
            val success = try {
                apply(action, packageName)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }

            if (success) {
                successful++
            } else {
                failed++
            }
        }

        return Result(successful, failed)
    }
}
