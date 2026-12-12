package com.aistra.hail.plugin

import android.graphics.Bitmap
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import com.aistra.hail.HailApp.Companion.app
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PluginIconCache {

    private val cache =
        object : LruCache<String, Bitmap>(8192) {
            override fun sizeOf(
                key: String,
                value: Bitmap
            ): Int = value.byteCount / 1024
        }

    private val dispatcher =
        Dispatchers.IO.limitedParallelism(4)

    suspend fun load(
        item: PluginApp,
        size: Int
    ): Bitmap? {
        val key = "${item.packageName}:$size"

        cache.get(key)?.let { return it }

        return withContext(dispatcher) {
            cache.get(key) ?: runCatching {
                item.info.loadIcon(app.packageManager)
                    .toBitmap(size, size)
            }.getOrNull()?.also {
                cache.put(key, it)
            }
        }
    }
}
