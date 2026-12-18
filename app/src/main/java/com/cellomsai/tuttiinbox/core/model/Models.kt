package com.cellomsai.tuttiinbox.core.model

import com.cellomsai.tuttiinbox.core.TargetApp
import kotlinx.serialization.Serializable

/**
 * チャンネル振り分けルール（F2）。
 *
 * [app] の通知のうち、会話タイトル・タイトル・送信者・本文のいずれかに [keyword] を含むものを、
 * [displayName] のチャンネルとして保存する。
 *
 * @property id ルールの識別子
 * @property app 対象アプリ
 * @property keyword 一致条件（含む）。空白のみは不可
 * @property displayName タイムラインに表示するチャンネル名
 * @property colorArgb チップの表示色（ARGB）
 */
@Serializable
data class ChannelRule(
    val id: String,
    val app: TargetApp,
    val keyword: String,
    val displayName: String,
    val colorArgb: Long,
)

/**
 * タイムラインに表示する投稿1件（F3）。ルールに一致した通知だけが投稿になる。
 *
 * @property id 重複排除用のハッシュ（アプリ + チャンネル + 送信者 + 本文 + 分単位の時刻）
 * @property app 取得元のアプリ
 * @property ruleId 一致したルールの識別子
 * @property conversationTitle 会話（グループ）名。無ければ null
 * @property sender 送信者名。無ければ null
 * @property text 本文
 * @property timestamp 投稿時刻（エポックミリ秒）
 * @property read 既読か
 */
@Serializable
data class Post(
    val id: String,
    val app: TargetApp,
    val ruleId: String,
    val conversationTitle: String? = null,
    val sender: String? = null,
    val text: String,
    val timestamp: Long,
    val read: Boolean = false,
)
