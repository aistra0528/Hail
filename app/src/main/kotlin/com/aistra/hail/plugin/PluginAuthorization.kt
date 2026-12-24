package com.aistra.hail.plugin

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

internal object PluginAuthorization {

    private val tokenPattern =
        Regex("[a-f0-9]{32}")

    @Synchronized
    fun authorize(
        context: Context,
        config: PluginConfig
    ): String {
        require(
            PluginConfig.fromBundle(config.toBundle()) != null
        )

        require(
            config.packages.all {
                PluginActions.isAllowed(it)
            }
        )

        val token = UUID.randomUUID()
            .toString()
            .replace("-", "")

        val json = JSONObject().apply {
            put("action", config.action)
            put("packages", JSONArray(config.packages.toList()))
        }

        val file = AtomicFile(
            File(PluginStorage.directory(context), token)
        )

        val output = file.startWrite()

        try {
            output.write(
                json.toString().toByteArray(Charsets.UTF_8)
            )
            file.finishWrite(output)
        } catch (e: Exception) {
            file.failWrite(output)
            throw e
        }

        return token
    }


    @Synchronized
    fun read(
        context: Context,
        token: String
    ): PluginConfig? {
        if (!tokenPattern.matches(token)) return null

        return runCatching {
            val file = AtomicFile(
                File(PluginStorage.directory(context), token)
            )

            val json = JSONObject(
                file.readFully().toString(Charsets.UTF_8)
            )

            val array = json.getJSONArray("packages")

            if (array.length() !in 1..PluginConfig.MAX_PACKAGES) {
                return null
            }

            val packages = Array(array.length()) {
                array.getString(it)
            }

            val config = PluginConfig(
                json.getString("action"),
                packages
            )

            PluginConfig.fromBundle(config.toBundle())
        }.getOrNull()
    }


    fun matches(
        context: Context,
        token: String,
        requested: PluginConfig
    ): Boolean {
        val approved = read(context, token)
            ?: return false

        return approved.action == requested.action &&
            approved.packages.contentEquals(
                requested.packages
            )
    }


    @Synchronized
    fun revokeAll(context: Context): Boolean {
        val directory = PluginStorage.directory(context)
        return directory.deleteRecursively()
    }

    @Synchronized
    fun revoke(
        context: Context,
        token: String
    ) {
        if (!tokenPattern.matches(token)) return

        AtomicFile(
            File(PluginStorage.directory(context), token)
        ).delete()
    }
}
