package com.cellomsai.tuttiinbox.core.post

import com.cellomsai.tuttiinbox.core.TargetApp
import com.cellomsai.tuttiinbox.core.model.ChannelRule
import com.cellomsai.tuttiinbox.core.model.Post
import com.cellomsai.tuttiinbox.core.parse.ParsedMessage
import com.cellomsai.tuttiinbox.core.store.JsonListStore
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RuleMatcherTest {

    private fun rule(id: String, app: TargetApp, keyword: String) =
        ChannelRule(id = id, app = app, keyword = keyword, displayName = id, colorArgb = 0xFF000000)

    private fun message(
        app: TargetApp = TargetApp.LINE,
        conversation: String? = "サンプル管弦楽団 チェロパート",
        title: String? = null,
        sender: String? = "山田",
        text: String = "次回の練習は12/21です",
    ) = ParsedMessage(app, conversation, title, sender, text, 1_000L)

    @Test
    fun `会話タイトルに含めば一致する`() {
        assertEquals("cello", RuleMatcher.match(listOf(rule("cello", TargetApp.LINE, "チェロ")), message())?.id)
    }

    @Test
    fun `タイトル・送信者・本文のどれに含んでも一致する`() {
        val rules = listOf(rule("r", TargetApp.LINE, "事務局"))
        assertEquals("r", RuleMatcher.match(rules, message(conversation = null, title = "事務局より"))?.id)
        assertEquals("r", RuleMatcher.match(rules, message(conversation = null, sender = "事務局 田中"))?.id)
        assertEquals("r", RuleMatcher.match(rules, message(conversation = null, text = "事務局からのお知らせ"))?.id)
    }

    @Test
    fun `アプリが違えば一致しない`() {
        assertNull(RuleMatcher.match(listOf(rule("r", TargetApp.DISCORD, "チェロ")), message()))
    }

    @Test
    fun `どのルールにも合わなければ保存しない`() {
        assertNull(RuleMatcher.match(listOf(rule("r", TargetApp.LINE, "ビオラ")), message()))
        assertNull(RuleMatcher.match(emptyList(), message()))
    }

    @Test
    fun `空白だけのキーワードは一致させない`() {
        assertNull(RuleMatcher.match(listOf(rule("r", TargetApp.LINE, "  ")), message()))
    }

    @Test
    fun `大文字小文字を区別しない`() {
        val rules = listOf(rule("r", TargetApp.DISCORD, "ORCHESTRA"))
        assertEquals("r", RuleMatcher.match(rules, message(app = TargetApp.DISCORD, conversation = "orchestra #連絡"))?.id)
    }

    @Test
    fun `複数に合うときは先に登録したルールが勝つ`() {
        val rules = listOf(rule("first", TargetApp.LINE, "管弦楽団"), rule("second", TargetApp.LINE, "チェロ"))
        assertEquals("first", RuleMatcher.match(rules, message())?.id)
    }

    @Test
    fun `投稿に変換するとルールと重複排除IDが入る`() {
        val msg = message()
        val post = RuleMatcher.toPost(msg, rule("cello", TargetApp.LINE, "チェロ"))
        assertEquals("cello", post.ruleId)
        assertEquals(msg.dedupeId, post.id)
        assertEquals(false, post.read)
    }
}

class PostMergerTest {

    private fun post(id: String, time: Long, read: Boolean = false) =
        Post(id = id, app = TargetApp.LINE, ruleId = "r", sender = "山田", text = "t$id", timestamp = time, read = read)

    @Test
    fun `新しい順に並ぶ`() {
        val result = PostMerger.merge(listOf(post("a", 10)), listOf(post("b", 30), post("c", 20)))
        assertEquals(listOf("b", "c", "a"), result.posts.map { it.id })
        assertEquals(listOf("b", "c"), result.added.map { it.id })
    }

    @Test
    fun `同じIDは追加せず既読状態も保つ`() {
        val existing = listOf(post("a", 10, read = true))
        val result = PostMerger.merge(existing, listOf(post("a", 10)))
        assertTrue(result.added.isEmpty())
        assertEquals(existing, result.posts)
    }

    @Test
    fun `同じ呼び出しの中の重複も1件にする`() {
        val result = PostMerger.merge(emptyList(), listOf(post("a", 10), post("a", 10)))
        assertEquals(1, result.posts.size)
    }

    @Test
    fun `上限を超えたら古い順に捨てる`() {
        val existing = (1..5).map { post("e$it", it.toLong()) }
        val result = PostMerger.merge(existing, listOf(post("new", 100)), limit = 5)
        assertEquals(5, result.posts.size)
        assertEquals("new", result.posts.first().id)
        assertTrue(result.posts.none { it.id == "e1" })
    }

    @Test
    fun `上限より古い新着は追加扱いにしない`() {
        val existing = (1..3).map { post("e$it", 100L + it) }
        val result = PostMerger.merge(existing, listOf(post("old", 1)), limit = 3)
        assertTrue(result.added.isEmpty())
        assertEquals(3, result.posts.size)
    }

    @Test
    fun `既定の上限は2000件`() {
        val result = PostMerger.merge(emptyList(), (1..2100).map { post("p$it", it.toLong()) })
        assertEquals(MAX_POSTS, result.posts.size)
        assertEquals(2000, result.posts.size)
    }
}

class TimelineFilterTest {

    private val posts = listOf(
        Post("1", TargetApp.LINE, "cello", sender = "山田", text = "次回の練習は12/21です", timestamp = 3, read = false),
        Post("2", TargetApp.DISCORD, "ops", sender = "佐藤", text = "会費の集金について", timestamp = 2, read = true),
        Post("3", TargetApp.LINE, "cello", sender = "山田", text = "譜面を配ります", timestamp = 1, read = true),
    )

    @Test
    fun `条件なしなら全件`() {
        assertEquals(3, TimelineFilter.apply(posts, null, false, "").size)
    }

    @Test
    fun `チャンネルで絞り込む`() {
        assertEquals(listOf("1", "3"), TimelineFilter.apply(posts, "cello", false, "").map { it.id })
    }

    @Test
    fun `未読だけに絞り込む`() {
        assertEquals(listOf("1"), TimelineFilter.apply(posts, null, true, "").map { it.id })
    }

    @Test
    fun `本文の部分一致で検索する`() {
        assertEquals(listOf("2"), TimelineFilter.apply(posts, null, false, " 集金 ").map { it.id })
    }

    @Test
    fun `条件は組み合わせて効く`() {
        assertTrue(TimelineFilter.apply(posts, "cello", true, "譜面").isEmpty())
        assertEquals(listOf("3"), TimelineFilter.apply(posts, "cello", false, "譜面").map { it.id })
    }
}

class JsonListStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun store() = JsonListStore(File(folder.root, "rules.json"), ChannelRule.serializer())
    private val rule = ChannelRule("id1", TargetApp.LINE, "チェロ", "チェロパートLINE", 0xFFB9683A)

    @Test
    fun `ファイルが無ければ空`() {
        assertTrue(store().load().isEmpty())
    }

    @Test
    fun `保存したリストを読み戻せる`() {
        assertTrue(store().save(listOf(rule, rule.copy(id = "id2", app = TargetApp.GMAIL))))
        val loaded = store().load()
        assertEquals(2, loaded.size)
        assertEquals(rule, loaded.first())
    }

    @Test
    fun `壊れたファイルは空として読む`() {
        File(folder.root, "rules.json").writeText("[{ broken")
        assertTrue(store().load().isEmpty())
    }
}
