package com.aistra.hail.plugin

import android.content.pm.ApplicationInfo

data class PluginApp(
    val info: ApplicationInfo,
    val name: String,
    val packageName: String,
    val system: Boolean,
    val frozen: Boolean,
    val inHome: Boolean
)
