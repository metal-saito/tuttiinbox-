package com.cellomsai.tuttiinbox.data

import com.cellomsai.tuttiinbox.core.model.ChannelRule
import com.cellomsai.tuttiinbox.core.model.Post
import com.cellomsai.tuttiinbox.core.parse.NotificationSnapshot
import com.cellomsai.tuttiinbox.core.parse.PostExtractor
import com.cellomsai.tuttiinbox.core.post.PostMerger
import com.cellomsai.tuttiinbox.core.post.RuleMatcher
import com.cellomsai.tuttiinbox.core.store.JsonListStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * チャンネルルール（F2）の唯一の窓口。変更は1本の直列化されたスレッドでファイルへ書き込む。
 *
 * @param store 永続化の実体
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RuleRepository(private val store: JsonListStore<ChannelRule>) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
    private val _rules = MutableStateFlow(store.load())

    /** 現在のルール一覧（追加順）。 */
    val rules: StateFlow<List<ChannelRule>> = _rules.asStateFlow()

    /** ルールを追加する。同じ id があれば置き換える。 */
    fun upsert(rule: ChannelRule) {
        _rules.update { current ->
            if (current.any { it.id == rule.id }) {
                current.map { if (it.id == rule.id) rule else it }
            } else {
                current + rule
            }
        }
        persist()
    }

    /** ルールを削除する。保存済みの投稿は残す。 */
    fun delete(ruleId: String) {
        _rules.update { current -> current.filterNot { it.id == ruleId } }
        persist()
    }

    private fun persist() {
        scope.launch { store.save(_rules.value) }
    }
}

/**
 * 投稿（F3）の唯一の窓口。変更は1本の直列化されたスレッドでファイルへ書き込む。
 *
 * @param store 永続化の実体
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PostRepository(private val store: JsonListStore<Post>) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
    private val _posts = MutableStateFlow(store.load().sortedByDescending { it.timestamp })

    /** 保存済みの投稿（新しい順）。 */
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    /**
     * 投稿を追加する。重複は無視し、保存上限を超えた古い投稿は捨てる。
     *
     * @return 今回新しく加わった投稿
     */
    fun addAll(incoming: List<Post>): List<Post> {
        if (incoming.isEmpty()) return emptyList()
        var added: List<Post> = emptyList()
        _posts.update { current ->
            val result = PostMerger.merge(current, incoming)
            added = result.added
            result.posts
        }
        if (added.isNotEmpty()) persist()
        return added
    }

    /** 投稿を既読にする。 */
    fun markRead(postId: String) {
        var changed = false
        _posts.update { current ->
            current.map { post ->
                if (post.id == postId && !post.read) {
                    changed = true
                    post.copy(read = true)
                } else {
                    post
                }
            }
        }
        if (changed) persist()
    }

    private fun persist() {
        scope.launch { store.save(_posts.value) }
    }
}

/**
 * 通知1件を投稿として取り込む流れ（解析 → ルール判定 → 保存）をまとめる。
 *
 * ルールに一致しない通知の内容は、ここで捨てて保存しない。
 */
class PostIngestor(
    private val ruleRepository: RuleRepository,
    private val postRepository: PostRepository,
) {

    /**
     * [snapshot] を取り込む。
     *
     * @return 今回新しく保存された投稿（お知らせを鳴らすかの判断に使う）
     */
    fun ingest(snapshot: NotificationSnapshot): List<Post> {
        val rules = ruleRepository.rules.value
        if (rules.isEmpty()) return emptyList()
        val posts = PostExtractor.extract(snapshot).mapNotNull { message ->
            RuleMatcher.match(rules, message)?.let { rule -> RuleMatcher.toPost(message, rule) }
        }
        return postRepository.addAll(posts)
    }
}
