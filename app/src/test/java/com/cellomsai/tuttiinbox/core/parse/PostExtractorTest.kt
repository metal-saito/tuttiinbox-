package com.cellomsai.tuttiinbox.core.parse

import com.cellomsai.tuttiinbox.core.TargetApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PostExtractorTest {

    private val line = TargetApp.LINE.packageName
    /** 分の境界ちょうどの時刻（同じ分の中で時刻をずらすテストのため）。 */
    private val baseTime = 1_797_576_960_000L

    /** 実機の形式が確認できるまでの仮フィクスチャ: MessagingStyle のグループ通知。 */
    private fun groupSnapshot(vararg messages: SnapshotMessage) = NotificationSnapshot(
        packageName = line,
        postTime = baseTime,
        title = "サンプル管弦楽団 チェロパート: 山田",
        text = messages.lastOrNull()?.text,
        conversationTitle = "サンプル管弦楽団 チェロパート",
        messages = messages.toList(),
    )

    @Test
    fun `MessagingStyleは1メッセージ1件に展開する`() {
        val result = PostExtractor.extract(
            groupSnapshot(
                SnapshotMessage("山田", "次回の練習は12/21です。", baseTime - 60_000),
                SnapshotMessage("佐藤", "了解です", baseTime),
            ),
        )
        assertEquals(2, result.size)
        assertEquals(listOf("山田", "佐藤"), result.map { it.sender })
        assertEquals(listOf(baseTime - 60_000, baseTime), result.map { it.timestamp })
        assertTrue(result.all { it.conversationTitle == "サンプル管弦楽団 チェロパート" && it.app == TargetApp.LINE })
    }

    @Test
    fun `メッセージに時刻が無ければ通知の時刻を使う`() {
        val result = PostExtractor.extract(groupSnapshot(SnapshotMessage("山田", "こんにちは", 0)))
        assertEquals(baseTime, result.single().timestamp)
    }

    @Test
    fun `送信者が無いメッセージはタイトルを送信者にする`() {
        val result = PostExtractor.extract(groupSnapshot(SnapshotMessage(null, "こんにちは", baseTime)))
        assertEquals("サンプル管弦楽団 チェロパート: 山田", result.single().sender)
    }

    @Test
    fun `本文が空のメッセージは捨てる`() {
        val result = PostExtractor.extract(
            groupSnapshot(SnapshotMessage("山田", "  ", baseTime), SnapshotMessage("佐藤", "OK", baseTime)),
        )
        assertEquals(listOf("OK"), result.map { it.text })
    }

    @Test
    fun `個別メッセージが無ければbigTextを優先して1件にする`() {
        val result = PostExtractor.extract(
            NotificationSnapshot(
                packageName = TargetApp.GMAIL.packageName,
                postTime = baseTime,
                title = "事務局",
                text = "演奏会のご案内",
                bigText = "演奏会のご案内\n集合は13:00です。",
            ),
        )
        assertEquals("演奏会のご案内\n集合は13:00です。", result.single().text)
        assertEquals("事務局", result.single().sender)
        assertEquals(TargetApp.GMAIL, result.single().app)
    }

    @Test
    fun `bigTextが無ければtextを使う`() {
        val result = PostExtractor.extract(
            NotificationSnapshot(packageName = line, postTime = baseTime, title = "山田", text = "こんにちは"),
        )
        assertEquals("こんにちは", result.single().text)
    }

    @Test
    fun `対象外のアプリは保存しない`() {
        val result = PostExtractor.extract(
            NotificationSnapshot(packageName = "com.example.other", postTime = baseTime, title = "a", text = "b"),
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun `グループの要約通知は保存しない`() {
        val result = PostExtractor.extract(
            NotificationSnapshot(
                packageName = line, postTime = baseTime, title = "LINE", text = "こんにちは", isGroupSummary = true,
            ),
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun `本文が無い通知は保存しない`() {
        val result = PostExtractor.extract(NotificationSnapshot(packageName = line, postTime = baseTime, title = "山田"))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `件数だけの要約は保存しない`() {
        listOf("新着3件", "3件の新着メッセージ", "新着メッセージ 12件", "２件のメッセージがあります。", "5 new messages", "未読 4件")
            .forEach { text ->
                assertTrue(text, PostExtractor.isSummaryText(text))
                assertTrue(
                    text,
                    PostExtractor.extract(
                        NotificationSnapshot(packageName = line, postTime = baseTime, title = "LINE", text = text),
                    ).isEmpty(),
                )
            }
    }

    @Test
    fun `件数を含むだけの普通の本文は保存する`() {
        listOf("譜面を3件送りました", "出欠の回答は3件です。残りの方もお願いします", "12/21は13時集合です")
            .forEach { text -> assertFalse(text, PostExtractor.isSummaryText(text)) }
    }

    @Test
    fun `同じ内容が同じ分に再通知されても同じIDになる`() {
        val first = PostExtractor.extract(groupSnapshot(SnapshotMessage("山田", "こんにちは", baseTime))).single()
        val again = PostExtractor.extract(groupSnapshot(SnapshotMessage("山田", "こんにちは", baseTime + 20_000))).single()
        assertEquals(first.dedupeId, again.dedupeId)
    }

    @Test
    fun `本文や送信者や分が違えば別のIDになる`() {
        val base = PostExtractor.extract(groupSnapshot(SnapshotMessage("山田", "こんにちは", baseTime))).single()
        val otherText = base.copy(text = "こんばんは")
        val otherSender = base.copy(sender = "佐藤")
        val otherMinute = base.copy(timestamp = baseTime + 120_000)
        val otherApp = base.copy(app = TargetApp.DISCORD)
        listOf(otherText, otherSender, otherMinute, otherApp).forEach { assertNotEquals(base.dedupeId, it.dedupeId) }
    }
}
