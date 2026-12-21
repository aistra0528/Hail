package com.aistra.hail.utils

import android.content.pm.ApplicationInfo
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.app.AppInfo
import net.sourceforge.pinyin4j.PinyinHelper
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType
import java.text.Collator
import java.util.concurrent.ConcurrentHashMap

object NameComparator : Comparator<Any> {
    private val format = HanyuPinyinOutputFormat().apply {
        caseType = HanyuPinyinCaseType.LOWERCASE
        toneType = HanyuPinyinToneType.WITHOUT_TONE
        vCharType = HanyuPinyinVCharType.WITH_V
    }
    private val collator = ThreadLocal.withInitial { Collator.getInstance() }
    private val keyCache = ConcurrentHashMap<String, String>()

    private fun sortKey(name: String): String = keyCache.getOrPut(name) {
        buildString(name.length) {
            for (ch in name) {
                val pinyin = PinyinHelper.toHanyuPinyinStringArray(ch, format)
                append(pinyin?.firstOrNull() ?: ch.lowercaseChar())
            }
        }
    }

    fun sorted(list: List<AppInfo>): List<AppInfo> {
        val collator = collator.get()!!
        return list.map { it to sortKey(it.name.toString()) }
            .sortedWith(
                compareBy<Pair<AppInfo, String>> { if (it.first.pinned) 0 else 1 }
                    .thenBy(collator) { it.second }
            )
            .map { it.first }
    }

    override fun compare(a: Any, b: Any): Int = when {
        a is ApplicationInfo && b is ApplicationInfo -> collator.get()!!.compare(
            sortKey(a.loadLabel(app.packageManager).toString()),
            sortKey(b.loadLabel(app.packageManager).toString())
        )
        a is AppInfo && b is AppInfo -> when {
            a.pinned && !b.pinned -> -1
            b.pinned && !a.pinned -> 1
            else -> collator.get()!!.compare(sortKey(a.name.toString()), sortKey(b.name.toString()))
        }
        else -> 0
    }
}
