package com.aistra.hail.utils

import android.content.Intent
import com.aistra.hail.app.HailData

/**
 * 通过 Shizuku/Root 的 shell 身份启动应用，调用方 UID 为 shell(2000)/root(0)，
 * 可绕过 MIUI/HyperOS 的链式启动确认弹窗（“xxx 要打开 xxx，是否允许”）。
 */
object HLaunch {
    fun launchApp(intent: Intent): Boolean {
        val component = intent.component ?: return false
        val command = "am start -n '${component.flattenToString()}'"
        val (exitCode, _) = when {
            HailData.workingMode.startsWith(HailData.SHIZUKU) -> HShizuku.execute(command)
            HailData.workingMode.startsWith(HailData.SU) || HailData.workingMode.startsWith(HailData.JAILBREAK) ->
                HShell.execute(command, true)

            else -> return false
        }
        return exitCode == 0
    }
}
