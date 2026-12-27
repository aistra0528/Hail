package com.aistra.hail.plugin

import android.content.Context
import java.io.File

internal object PluginStorage {

    fun directory(context: Context): File {
        val directory = File(
            context.noBackupFilesDir,
            "automation"
        )

        check(
            directory.isDirectory ||
                directory.mkdirs() || directory.isDirectory
        ) {
            "Unable to create automation storage"
        }

        return directory
    }
}
