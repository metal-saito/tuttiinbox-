package com.cellomsai.tuttiinbox.core.logger

/**
 * 中身を文字列化できない値（Bitmap、Icon、PendingIntent など）の代わりに置くマーカー。
 *
 * @property className 元の値のクラス名
 */
data class OpaqueValue(val className: String)

/**
 * 通知 extras の値を、ロガー画面に表示する文字列へ整形する。Android 非依存。
 *
 * 入力は、プリミティブ・文字列・配列・[Iterable]・[Map]・[OpaqueValue] の組み合わせを想定する。
 * 想定外の型は `toString()` で表示し、例外は投げない。
 */
object ExtraValueFormatter {

    /** 1項目あたりの表示文字数の上限。超えた分は切り詰める。 */
    const val MAX_VALUE_LENGTH = 4000

    private const val TRUNCATION_MARK = "…"
    private const val INDENT = "  "

    /** [value] を表示用の文字列にする。長すぎる場合は [MAX_VALUE_LENGTH] で切り詰める。 */
    fun format(value: Any?): String {
        val text = render(value, depth = 0)
        return if (text.length > MAX_VALUE_LENGTH) {
            text.take(MAX_VALUE_LENGTH) + TRUNCATION_MARK
        } else {
            text
        }
    }

    private fun render(value: Any?, depth: Int): String = when (value) {
        null -> "null"
        is CharSequence -> value.toString()
        is OpaqueValue -> "<${value.className}>"
        is Map<*, *> -> renderMap(value, depth)
        is Iterable<*> -> renderList(value.toList(), depth)
        is Array<*> -> renderList(value.toList(), depth)
        is BooleanArray -> renderList(value.toList(), depth)
        is ByteArray -> "<ByteArray size=${value.size}>"
        is CharArray -> renderList(value.toList(), depth)
        is ShortArray -> renderList(value.toList(), depth)
        is IntArray -> renderList(value.toList(), depth)
        is LongArray -> renderList(value.toList(), depth)
        is FloatArray -> renderList(value.toList(), depth)
        is DoubleArray -> renderList(value.toList(), depth)
        else -> value.toString()
    }

    private fun renderMap(map: Map<*, *>, depth: Int): String {
        if (map.isEmpty()) return "{}"
        val indent = INDENT.repeat(depth + 1)
        return map.entries.joinToString(separator = "\n", prefix = "{\n", postfix = "\n${INDENT.repeat(depth)}}") {
            "$indent${it.key}=${render(it.value, depth + 1)}"
        }
    }

    private fun renderList(items: List<*>, depth: Int): String {
        if (items.isEmpty()) return "[]"
        val structured = items.any { it is Map<*, *> }
        if (!structured) {
            return items.joinToString(separator = ", ", prefix = "[", postfix = "]") { render(it, depth) }
        }
        val indent = INDENT.repeat(depth + 1)
        return items.joinToString(separator = ",\n", prefix = "[\n", postfix = "\n${INDENT.repeat(depth)}]") {
            indent + render(it, depth + 1)
        }
    }
}
