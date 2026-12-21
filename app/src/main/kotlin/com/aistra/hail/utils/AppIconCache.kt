package com.aistra.hail.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.DrawableWrapper
import android.os.Build
import android.os.Process
import android.widget.ImageView
import androidx.collection.LruCache
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import kotlinx.coroutines.*
import me.zhanghai.android.appiconloader.iconloaderlib.BaseIconFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import kotlin.coroutines.CoroutineContext

/**
 * @author Rikka
 * Source
 * https://raw.githubusercontent.com/RikkaApps/Shizuku/master/manager/src/main/java/moe/shizuku/manager/utils/AppIconCache.kt
 */
object AppIconCache : CoroutineScope {

    private class AppIconLruCache constructor(maxSize: Int) :
        LruCache<Triple<String, Int, Int>, Bitmap>(maxSize) {

        override fun sizeOf(key: Triple<String, Int, Int>, value: Bitmap): Int {
            return value.byteCount / 1024
        }
    }

    /**
     * 将非自适应图标裁剪为系统自适应图标形状（圆角正方形），不改变图标本身大小与内容。
     */
    private class MaskedIconDrawable(
        drawable: Drawable, private val systemMask: Path?
    ) : DrawableWrapper(drawable) {
        private val path = Path()
        private val matrix = Matrix()
        private val rect = RectF()

        override fun draw(canvas: Canvas) {
            val bounds = bounds
            if (bounds.isEmpty) {
                super.draw(canvas)
                return
            }
            path.reset()
            if (systemMask != null) {
                matrix.setScale(bounds.width() / 100f, bounds.height() / 100f)
                systemMask.transform(matrix, path)
                path.offset(bounds.left.toFloat(), bounds.top.toFloat())
            } else {
                rect.set(bounds)
                path.addRoundRect(rect, bounds.width() * 0.2f, bounds.height() * 0.2f, Path.Direction.CW)
            }
            val save = canvas.save()
            canvas.clipPath(path)
            super.draw(canvas)
            canvas.restoreToCount(save)
        }
    }

    private class IconFactory(context: Context, iconSize: Int) : BaseIconFactory(
        context, context.resources.configuration.densityDpi, iconSize, true
    ) {
        private val appContext = context.applicationContext
        private val systemMask: Path? by lazy {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                AdaptiveIconDrawable(null, null).iconMask
            else null
        }

        init {
            disableColorExtraction()
        }

        fun loadIcon(info: ApplicationInfo, synthesizeAdaptiveIcons: Boolean): Bitmap {
            val icon = info.loadUnbadgedIcon(appContext.packageManager)
            val drawable = if (synthesizeAdaptiveIcons && icon !is AdaptiveIconDrawable)
                MaskedIconDrawable(icon, systemMask) else icon
            return createBadgedIconBitmap(drawable, Process.myUserHandle(), false, false, null).icon
        }
    }

    override val coroutineContext: CoroutineContext get() = Dispatchers.Main

    private val lruCache: LruCache<Triple<String, Int, Int>, Bitmap>

    private val dispatcher: CoroutineDispatcher

    private val iconFactoryPools = ConcurrentHashMap<Int, ConcurrentLinkedQueue<IconFactory>>()

    private val factoryLock = Any()

    private var shrinkNonAdaptiveIcons: Boolean

    private val cf by lazy { ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) }) }

    init {
        // Initialize app icon lru cache
        val maxMemory = Runtime.getRuntime().maxMemory() / 1024
        val availableCacheSize = (maxMemory / 4).toInt()
        lruCache = AppIconLruCache(availableCacheSize)

        // Initialize load icon scheduler
        val availableProcessorsCount = try {
            Runtime.getRuntime().availableProcessors()
        } catch (ignored: Exception) {
            1
        }
        val threadCount = 1.coerceAtLeast(availableProcessorsCount / 2)
        val loadIconExecutor: Executor = Executors.newFixedThreadPool(threadCount)
        dispatcher = loadIconExecutor.asCoroutineDispatcher()
        shrinkNonAdaptiveIcons = HailData.synthesizeAdaptiveIcons
    }

    private fun get(packageName: String, userId: Int, size: Int): Bitmap? {
        return lruCache[Triple(packageName, userId, size)]
    }

    private fun put(packageName: String, userId: Int, size: Int, bitmap: Bitmap) {
        if (get(packageName, userId, size) == null) {
            lruCache.put(Triple(packageName, userId, size), bitmap)
        }
    }

    fun clear() = lruCache.evictAll()

    @SuppressLint("NewApi")
    fun getOrLoadBitmap(context: Context, info: ApplicationInfo, userId: Int, size: Int): Bitmap {
        val cachedBitmap = get(info.packageName, userId, size)
        if (cachedBitmap != null) {
            return cachedBitmap
        }
        val shrink = HailData.synthesizeAdaptiveIcons
        val factory = acquireFactory(context, size, shrink)
        val bitmap = try {
            IconPack.loadIcon(info.packageName) ?: factory.loadIcon(info, shrink)
        } finally {
            releaseFactory(size, factory)
        }
        put(info.packageName, userId, size, bitmap)
        return bitmap
    }

    private fun acquireFactory(context: Context, size: Int, shrink: Boolean): IconFactory {
        val pool = synchronized(factoryLock) {
            if (shrinkNonAdaptiveIcons != shrink) {
                shrinkNonAdaptiveIcons = shrink
                iconFactoryPools.clear()
            }
            iconFactoryPools.getOrPut(size) { ConcurrentLinkedQueue() }
        }
        return pool.poll() ?: IconFactory(context, size)
    }

    private fun releaseFactory(size: Int, factory: IconFactory) {
        synchronized(factoryLock) { iconFactoryPools[size]?.offer(factory) }
    }

    @JvmStatic
    fun loadIconBitmapAsync(
        context: Context,
        info: ApplicationInfo,
        userId: Int,
        view: ImageView,
        setColorFilter: Boolean = false
    ): Job {
        return launch {
            val size = view.measuredWidth.let {
                if (it > 0) it else context.resources.getDimensionPixelSize(R.dimen.app_icon_size)
            }
            if (shrinkNonAdaptiveIcons != HailData.synthesizeAdaptiveIcons) {
                lruCache.evictAll()
            } else {
                val cachedBitmap = get(info.packageName, userId, size)
                if (cachedBitmap != null) {
                    view.setImageBitmap(cachedBitmap)
                    view.colorFilter = if (setColorFilter) cf else null
                    return@launch
                }
            }

            val bitmap = try {
                withContext(dispatcher) {
                    getOrLoadBitmap(context, info, userId, size)
                }
            } catch (e: CancellationException) {
                // do nothing if canceled
                return@launch
            } catch (e: Throwable) {
                null
            }

            if (bitmap != null) {
                view.setImageBitmap(bitmap)
            } else {
                view.setImageDrawable(if (HTarget.O) context.packageManager.defaultActivityIcon else null)
            }
            view.colorFilter = if (setColorFilter) cf else null
        }
    }
}
