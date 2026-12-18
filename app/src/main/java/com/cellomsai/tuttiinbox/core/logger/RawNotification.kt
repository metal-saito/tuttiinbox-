package com.cellomsai.tuttiinbox.core.logger

/**
 * 通知 extras の1項目を、表示用の文字列に落としたもの。
 *
 * @property key extras のキー（例: `android.title`）
 * @property type 元の値の型名（例: `SpannableString`、`Bundle[]`）
 * @property value 表示用に整形した値
 */
data class RawExtra(
    val key: String,
    val type: String,
    val value: String,
)

/**
 * 通知ロガー（F5）が扱う、加工前の通知1件。Android の型に依存しない。
 *
 * @property packageName 通知を出したアプリのパッケージ名
 * @property category 通知カテゴリ（`Notification.category`）。未設定なら null
 * @property postTimeMillis 通知の投稿時刻（エポックミリ秒）
 * @property extras 全 extras をキー順に並べたもの
 */
data class RawNotification(
    val packageName: String,
    val category: String?,
    val postTimeMillis: Long,
    val extras: List<RawExtra>,
)

/**
 * ロガーに記録された通知。[sequence] は記録順の連番で、一覧表示のキーに使う。
 */
data class LoggedNotification(
    val sequence: Long,
    val notification: RawNotification,
)
