package com.cellomsai.tuttiinbox.core.logger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtraValueFormatterTest {

    @Test
    fun `nullは文字列nullになる`() {
        assertEquals("null", ExtraValueFormatter.format(null))
    }

    @Test
    fun `文字列と数値と真偽値はそのまま`() {
        assertEquals("チェロパート", ExtraValueFormatter.format("チェロパート"))
        assertEquals("42", ExtraValueFormatter.format(42))
        assertEquals("true", ExtraValueFormatter.format(true))
    }

    @Test
    fun `CharSequenceは中身を表示する`() {
        assertEquals("abc", ExtraValueFormatter.format(StringBuilder("abc")))
    }

    @Test
    fun `単純な配列とリストは1行で表示する`() {
        assertEquals("[a, b]", ExtraValueFormatter.format(arrayOf("a", "b")))
        assertEquals("[1, 2, 3]", ExtraValueFormatter.format(intArrayOf(1, 2, 3)))
        assertEquals("[10, 20]", ExtraValueFormatter.format(longArrayOf(10, 20)))
        assertEquals("[x, null]", ExtraValueFormatter.format(listOf("x", null)))
        assertEquals("[]", ExtraValueFormatter.format(emptyList<String>()))
    }

    @Test
    fun `バイト配列は中身を出さずサイズだけ`() {
        assertEquals("<ByteArray size=3>", ExtraValueFormatter.format(byteArrayOf(1, 2, 3)))
    }

    @Test
    fun `文字列化できない値はクラス名で表示する`() {
        assertEquals(
            "<android.graphics.Bitmap>",
            ExtraValueFormatter.format(OpaqueValue("android.graphics.Bitmap")),
        )
    }

    @Test
    fun `マップはキーごとに改行する`() {
        val value = linkedMapOf("sender" to "山田", "text" to "明日の練習は中止です")
        assertEquals(
            "{\n  sender=山田\n  text=明日の練習は中止です\n}",
            ExtraValueFormatter.format(value),
        )
        assertEquals("{}", ExtraValueFormatter.format(emptyMap<String, Any>()))
    }

    @Test
    fun `MessagingStyleのメッセージ配列は1件ずつ読める形になる`() {
        val messages = listOf(
            linkedMapOf("sender" to "山田", "text" to "出欠の回答をお願いします", "time" to 1000L),
            linkedMapOf("sender" to "佐藤", "text" to "了解です", "time" to 2000L),
        )
        val expected = """
            [
              {
                sender=山田
                text=出欠の回答をお願いします
                time=1000
              },
              {
                sender=佐藤
                text=了解です
                time=2000
              }
            ]
        """.trimIndent()
        assertEquals(expected, ExtraValueFormatter.format(messages))
    }

    @Test
    fun `長すぎる値は上限で切り詰める`() {
        val formatted = ExtraValueFormatter.format("あ".repeat(ExtraValueFormatter.MAX_VALUE_LENGTH + 500))
        assertEquals(ExtraValueFormatter.MAX_VALUE_LENGTH + 1, formatted.length)
        assertTrue(formatted.endsWith("…"))
    }

    @Test
    fun `上限ちょうどの値は切り詰めない`() {
        val text = "a".repeat(ExtraValueFormatter.MAX_VALUE_LENGTH)
        assertEquals(text, ExtraValueFormatter.format(text))
    }
}
