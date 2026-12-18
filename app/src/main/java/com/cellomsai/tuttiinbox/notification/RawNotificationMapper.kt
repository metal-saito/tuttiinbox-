package com.cellomsai.tuttiinbox.notification

import android.app.Person
import android.os.Build
import android.os.Bundle
import android.service.notification.StatusBarNotification
import com.cellomsai.tuttiinbox.core.logger.ExtraValueFormatter
import com.cellomsai.tuttiinbox.core.logger.OpaqueValue
import com.cellomsai.tuttiinbox.core.logger.RawExtra
import com.cellomsai.tuttiinbox.core.logger.RawNotification

/**
 * [StatusBarNotification] を、ロガー用の Android 非依存モデル [RawNotification] に変換する。
 *
 * 他アプリの通知形式は変わり得るため、読めない項目はスキップし、例外で落ちない作りにする。
 */
object RawNotificationMapper {

    /** [sbn] の全 extras をキー順に取り出して [RawNotification] にする。 */
    fun from(sbn: StatusBarNotification): RawNotification {
        val notification = sbn.notification
        return RawNotification(
            packageName = sbn.packageName,
            category = notification.category,
            postTimeMillis = sbn.postTime,
            extras = dumpExtras(notification.extras),
        )
    }

    private fun dumpExtras(extras: Bundle?): List<RawExtra> {
        if (extras == null) return emptyList()
        val keys = runCatching { extras.keySet().toList() }.getOrDefault(emptyList())
        return keys.sorted().mapNotNull { key ->
            runCatching {
                val value = readValue(extras, key)
                RawExtra(
                    key = key,
                    type = value?.javaClass?.simpleName ?: "null",
                    value = ExtraValueFormatter.format(toPlain(value)),
                )
            }.getOrNull()
        }
    }

    @Suppress("DEPRECATION")
    private fun readValue(bundle: Bundle, key: String): Any? = bundle.get(key)

    /** Android の値を、[ExtraValueFormatter] が扱えるプレーンな値へ再帰的に変換する。 */
    private fun toPlain(value: Any?): Any? = when (value) {
        null -> null
        is CharSequence -> value.toString()
        is Boolean, is Number, is Char -> value
        is Bundle -> bundleToMap(value)
        is Array<*> -> value.map { toPlain(it) }
        is Iterable<*> -> value.map { toPlain(it) }
        is BooleanArray, is ByteArray, is CharArray, is ShortArray,
        is IntArray, is LongArray, is FloatArray, is DoubleArray -> value
        else -> personToMap(value) ?: OpaqueValue(value.javaClass.name)
    }

    private fun bundleToMap(bundle: Bundle): Map<String, Any?> {
        val keys = runCatching { bundle.keySet().toList() }.getOrDefault(emptyList())
        val result = LinkedHashMap<String, Any?>()
        for (key in keys.sorted()) {
            runCatching { result[key] = toPlain(readValue(bundle, key)) }
        }
        return result
    }

    /** [value] が [Person]（API 28 以上）なら、名前などを取り出したマップにする。 */
    private fun personToMap(value: Any): Map<String, Any?>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P || value !is Person) return null
        return mapOf(
            "Person.name" to value.name?.toString(),
            "Person.key" to value.key,
            "Person.isBot" to value.isBot,
            "Person.isImportant" to value.isImportant,
        )
    }
}
