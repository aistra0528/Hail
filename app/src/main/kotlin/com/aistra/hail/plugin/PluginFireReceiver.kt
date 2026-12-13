package com.aistra.hail.plugin

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf

class PluginFireReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.i("HailAutomation", "Receiver invoked")
        if (intent.action != PluginContract.FIRE_SETTING) return

        val bundle = runCatching {
            intent.getBundleExtra(PluginContract.EXTRA_BUNDLE)
        }.getOrNull() ?: return

        val config = PluginConfig.fromBundle(bundle) ?: return

        val token = runCatching {
            bundle.getString(PluginContract.KEY_TOKEN)
        }.getOrNull() ?: return

        if (!PluginAuthorization.matches(context, token, config)) {
            Log.w("HailAutomation", "Authorization rejected")
            return
        }
        Log.i("HailAutomation", "Authorization accepted")

        val request = OneTimeWorkRequestBuilder<PluginWorker>()
            .setInputData(
                workDataOf(PluginContract.KEY_TOKEN to token)
            )
            .build()

        WorkManager.getInstance(context).enqueue(request)
        Log.i("HailAutomation", "Worker enqueue requested")
    }
}
