package com.aistra.hail.plugin

import android.os.Bundle

data class PluginConfig(
    val action: String,
    val packages: Array<String>
) {
    fun toBundle(): Bundle = Bundle().apply {
        putString(
            PluginContract.KEY_ACTION,
            action
        )
        putStringArray(
            PluginContract.KEY_PACKAGES,
            packages
        )
    }

    companion object {
        const val MAX_PACKAGES = 500

        private val packagePattern =
            Regex("[a-zA-Z0-9_]+(\\.[a-zA-Z0-9_]+)+")

        fun fromBundle(bundle: Bundle?): PluginConfig? {
            if (bundle == null) return null

            return runCatching {
                val action = bundle.getString(
                    PluginContract.KEY_ACTION
                ) ?: return null

                if (action !in PluginContract.actions)
                    return null

                val packages = bundle.getStringArray(
                    PluginContract.KEY_PACKAGES
                ) ?: return null

                if (packages.isEmpty() ||
                    packages.size > MAX_PACKAGES)
                    return null

                if (packages.any {
                    it.length > 255 ||
                        !packagePattern.matches(it)
                }) return null

                PluginConfig(
                    action,
                    packages.distinct().toTypedArray()
                )
            }.getOrNull()
        }
    }
}
