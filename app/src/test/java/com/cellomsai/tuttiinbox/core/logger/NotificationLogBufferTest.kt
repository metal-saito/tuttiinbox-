package com.cellomsai.tuttiinbox.core.logger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationLogBufferTest {

    private fun notification(time: Long) = RawNotification(
        packageName = "jp.naver.line.android",
        category = "msg",
        postTimeMillis = time,
        extras = listOf(RawExtra("android.title", "String", "title$time")),
    )

    @Test
    fun `初期状態は空`() {
        assertTrue(NotificationLogBuffer().entries.value.isEmpty())
    }

    @Test
    fun `新しい通知が先頭に来る`() {
        val buffer = NotificationLogBuffer()
        buffer.add(notification(1))
        buffer.add(notification(2))
        assertEquals(listOf(2L, 1L), buffer.entries.value.map { it.notification.postTimeMillis })
    }

    @Test
    fun `上限を超えたら古いものから捨てる`() {
        val buffer = NotificationLogBuffer(capacity = 3)
        (1L..5L).forEach { buffer.add(notification(it)) }
        assertEquals(listOf(5L, 4L, 3L), buffer.entries.value.map { it.notification.postTimeMillis })
    }

    @Test
    fun `既定の上限は100件`() {
        val buffer = NotificationLogBuffer()
        repeat(LOGGER_CAPACITY + 20) { buffer.add(notification(it.toLong())) }
        assertEquals(100, buffer.entries.value.size)
    }

    @Test
    fun `連番は消去後も重複しない`() {
        val buffer = NotificationLogBuffer()
        buffer.add(notification(1))
        val first = buffer.entries.value.single().sequence
        buffer.clear()
        assertTrue(buffer.entries.value.isEmpty())
        buffer.add(notification(2))
        assertTrue(buffer.entries.value.single().sequence > first)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `上限0は不正`() {
        NotificationLogBuffer(capacity = 0)
    }

    @Test
    fun `並行に追加しても件数と連番が壊れない`() {
        val buffer = NotificationLogBuffer(capacity = 1000)
        val threads = (1..8).map { t ->
            Thread { repeat(100) { buffer.add(notification((t * 1000 + it).toLong())) } }
        }
        threads.forEach(Thread::start)
        threads.forEach(Thread::join)
        val entries = buffer.entries.value
        assertEquals(800, entries.size)
        assertEquals(800, entries.map { it.sequence }.toSet().size)
    }
}
