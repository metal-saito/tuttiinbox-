package com.cellomsai.tuttiinbox.core.post

import com.cellomsai.tuttiinbox.core.model.ChannelRule
import com.cellomsai.tuttiinbox.core.model.Post
import com.cellomsai.tuttiinbox.core.parse.ParsedMessage

/** 投稿の保存上限（仕様 4章）。超えたら古い順に削除する。 */
const val MAX_POSTS = 2000

/** チャンネル振り分けルールの判定（F2）。Android 非依存。 */
object RuleMatcher {

    /**
     * [message] に一致する最初のルールを返す。無ければ null（＝保存しない）。
     *
     * 対象アプリが同じで、会話タイトル・タイトル・送信者・本文のいずれかに
     * キーワードを含む（大文字小文字は区別しない）ものを一致とする。
     */
    fun match(rules: List<ChannelRule>, message: ParsedMessage): ChannelRule? =
        rules.firstOrNull { rule ->
            val keyword = rule.keyword.trim()
            rule.app == message.app && keyword.isNotEmpty() &&
                listOf(message.conversationTitle, message.title, message.sender, message.text)
                    .any { it?.contains(keyword, ignoreCase = true) == true }
        }

    /** [message] を、一致した [rule] の投稿にする。 */
    fun toPost(message: ParsedMessage, rule: ChannelRule): Post = Post(
        id = message.dedupeId,
        app = message.app,
        ruleId = rule.id,
        conversationTitle = message.conversationTitle,
        sender = message.sender,
        text = message.text,
        timestamp = message.timestamp,
    )
}

/**
 * 投稿の追加結果。
 *
 * @property posts 追加後の全投稿（新しい順）
 * @property added 今回新しく加わった投稿
 */
data class MergeResult(
    val posts: List<Post>,
    val added: List<Post>,
)

/** 投稿一覧への追加・重複排除・件数制限。Android 非依存。 */
object PostMerger {

    /**
     * [existing] に [incoming] を加える。
     *
     * 同じ [Post.id] は追加しない（既読状態も保つ）。新しい順に並べ、[limit] を超えた古い投稿は捨てる。
     */
    fun merge(existing: List<Post>, incoming: List<Post>, limit: Int = MAX_POSTS): MergeResult {
        val knownIds = existing.mapTo(HashSet()) { it.id }
        val added = incoming.filter { knownIds.add(it.id) }
        if (added.isEmpty()) return MergeResult(existing, emptyList())
        val merged = (existing + added).sortedByDescending { it.timestamp }.take(limit)
        val keptIds = merged.mapTo(HashSet()) { it.id }
        return MergeResult(merged, added.filter { it.id in keptIds })
    }
}

/** タイムラインの絞り込み（F3）。Android 非依存。 */
object TimelineFilter {

    /**
     * 条件に合う投稿だけを返す。
     *
     * @param ruleId 指定するとそのチャンネルだけ
     * @param unreadOnly true なら未読だけ
     * @param query 本文の部分一致（空なら絞り込まない）
     */
    fun apply(posts: List<Post>, ruleId: String?, unreadOnly: Boolean, query: String): List<Post> {
        val needle = query.trim()
        return posts.filter { post ->
            (ruleId == null || post.ruleId == ruleId) &&
                (!unreadOnly || !post.read) &&
                (needle.isEmpty() || post.text.contains(needle, ignoreCase = true))
        }
    }
}
