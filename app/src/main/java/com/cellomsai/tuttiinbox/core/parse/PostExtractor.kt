package com.cellomsai.tuttiinbox.core.parse

import com.cellomsai.tuttiinbox.core.TargetApp
import java.security.MessageDigest

/**
 * `MessagingStyle` の個別メッセージ1件。
 *
 * @property sender 送信者名
 * @property text 本文
 * @property timestamp 送信時刻（エポックミリ秒）。不明なら 0
 */
data class SnapshotMessage(
    val sender: String?,
    val text: String?,
    val timestamp: Long,
)

/**
 * 通知から取り出した、解析に必要な項目だけの写し。Android の型に依存しない。
 *
 * @property packageName 通知を出したアプリ
 * @property postTime 通知の投稿時刻（エポックミリ秒）
 * @property title `EXTRA_TITLE`
 * @property text `EXTRA_TEXT`
 * @property bigText `EXTRA_BIG_TEXT`
 * @property subText `EXTRA_SUB_TEXT`
 * @property conversationTitle `EXTRA_CONVERSATION_TITLE`
 * @property messages `EXTRA_MESSAGES` の個別メッセージ
 * @property isGroupSummary 複数の通知をまとめる要約通知か
 */
data class NotificationSnapshot(
    val packageName: String,
    val postTime: Long,
    val title: String? = null,
    val text: String? = null,
    val bigText: String? = null,
    val subText: String? = null,
    val conversationTitle: String? = null,
    val messages: List<SnapshotMessage> = emptyList(),
    val isGroupSummary: Boolean = false,
)

/**
 * 通知から展開したメッセージ1件。ルール判定と保存の元になる。
 *
 * @property app 取得元のアプリ
 * @property conversationTitle 会話（グループ）名
 * @property title 通知のタイトル
 * @property sender 送信者名
 * @property text 本文
 * @property timestamp 時刻（エポックミリ秒）
 */
data class ParsedMessage(
    val app: TargetApp,
    val conversationTitle: String?,
    val title: String?,
    val sender: String?,
    val text: String,
    val timestamp: Long,
) {
    /**
     * 重複排除用のハッシュ。同じ通知が更新されて何度も届いても同じ値になる。
     * `アプリ + チャンネル + 送信者 + 本文 + 時刻(分単位)` から作る。
     */
    val dedupeId: String
        get() {
            val channel = conversationTitle ?: title.orEmpty()
            val minute = timestamp / MILLIS_PER_MINUTE
            val source = listOf(app.name, channel, sender.orEmpty(), text, minute.toString())
                .joinToString(FIELD_SEPARATOR)
            return MessageDigest.getInstance("SHA-256")
                .digest(source.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
        const val FIELD_SEPARATOR = "\u0001"
    }
}

/**
 * 通知をメッセージに展開する（F1）。Android 非依存。
 *
 * 他アプリの通知形式は変わり得るため、取れない項目があればその通知をスキップし、例外は投げない。
 */
object PostExtractor {

    /** 「新着3件」のように、件数だけを伝える要約通知の本文。 */
    private val SUMMARY_PATTERNS = listOf(
        Regex("""^\s*(新着)?\s*[0-9０-９]+\s*件(の(新着|未読)?(メッセージ|メール|通知|トーク)?(があります)?)?[。.]?\s*$"""),
        Regex("""^\s*(新着|未読)(メッセージ|メール)?\s*[0-9０-９]+\s*件[。.]?\s*$"""),
        Regex("""^\s*[0-9]+\s+new\s+(messages?|emails?|notifications?)\s*$""", RegexOption.IGNORE_CASE),
    )

    /**
     * [snapshot] をメッセージに展開する。
     *
     * - 対象外のアプリ、要約通知、本文が空の通知は空リストを返す
     * - `MessagingStyle` の個別メッセージがあれば 1メッセージ＝1件 に展開する
     * - 無ければ `bigText`（無ければ `text`）を本文、タイトルを送信者として1件にする
     */
    fun extract(snapshot: NotificationSnapshot): List<ParsedMessage> {
        val app = TargetApp.fromPackage(snapshot.packageName) ?: return emptyList()
        if (snapshot.isGroupSummary) return emptyList()

        val conversationTitle = snapshot.conversationTitle.clean()
        val title = snapshot.title.clean()

        val expanded = snapshot.messages.mapNotNull { message ->
            val text = message.text.clean() ?: return@mapNotNull null
            if (isSummaryText(text)) return@mapNotNull null
            ParsedMessage(
                app = app,
                conversationTitle = conversationTitle,
                title = title,
                sender = message.sender.clean() ?: title,
                text = text,
                timestamp = if (message.timestamp > 0) message.timestamp else snapshot.postTime,
            )
        }
        if (expanded.isNotEmpty()) return expanded

        val text = snapshot.bigText.clean() ?: snapshot.text.clean() ?: return emptyList()
        if (isSummaryText(text)) return emptyList()
        return listOf(
            ParsedMessage(
                app = app,
                conversationTitle = conversationTitle,
                title = title,
                sender = title,
                text = text,
                timestamp = snapshot.postTime,
            ),
        )
    }

    /** [text] が件数だけの要約なら true。 */
    fun isSummaryText(text: String): Boolean = SUMMARY_PATTERNS.any { it.matches(text) }

    private fun String?.clean(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}
