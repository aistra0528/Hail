package com.aistra.hail.plugin

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class PluginWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private val executionMutex = Mutex()
    }

    override suspend fun doWork(): Result {
        Log.i("HailAutomation", "Worker started")
        val token = inputData.getString(
            PluginContract.KEY_TOKEN
        ) ?: return Result.failure()

        return executionMutex.withLock {

            val config = withContext(Dispatchers.IO) {
                PluginAuthorization.read(
                    applicationContext,
                    token
                )
            } ?: return@withLock Result.failure()


            if (
                config.action == PluginContract.TOGGLE &&
                runAttemptCount > 0
            ) {
                return@withLock Result.failure()
            }

            val result = PluginActions.execute(
                config.action,
                config.packages
            )

            Log.i("HailAutomation",
                "Completed: success=${result.successful}, failed=${result.failed}")
            if (result.failed == 0) {
                Result.success()
            } else {
                Result.failure()
            }
        }
    }
}
