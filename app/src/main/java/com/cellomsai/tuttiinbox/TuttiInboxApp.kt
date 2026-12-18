package com.cellomsai.tuttiinbox

import android.app.Application
import android.content.Context
import com.cellomsai.tuttiinbox.core.alert.AlertSettingsStore
import com.cellomsai.tuttiinbox.core.logger.NotificationLogBuffer
import com.cellomsai.tuttiinbox.core.model.ChannelRule
import com.cellomsai.tuttiinbox.core.model.Post
import com.cellomsai.tuttiinbox.core.store.JsonListStore
import com.cellomsai.tuttiinbox.data.AlertSettingsRepository
import com.cellomsai.tuttiinbox.data.PostIngestor
import com.cellomsai.tuttiinbox.data.PostRepository
import com.cellomsai.tuttiinbox.data.RuleRepository
import com.cellomsai.tuttiinbox.notification.PostAlerter
import java.io.File

/** お知らせ設定の保存ファイル名（`filesDir` 配下）。 */
private const val ALERT_SETTINGS_FILE = "alert_settings.json"

/** チャンネルルールの保存ファイル名（`filesDir` 配下）。 */
private const val RULES_FILE = "rules.json"

/** 投稿の保存ファイル名（`filesDir` 配下）。 */
private const val POSTS_FILE = "posts.json"

/**
 * 手動 DI のコンテナ。アプリ全体で共有するオブジェクトをここに集める。
 *
 * @param context アプリケーションコンテキスト
 */
class AppContainer(context: Context) {

    /** 通知ロガー（F5）のメモリ上バッファ。 */
    val notificationLogBuffer: NotificationLogBuffer = NotificationLogBuffer()

    /** お知らせ設定（F11）。 */
    val alertSettingsRepository: AlertSettingsRepository =
        AlertSettingsRepository(AlertSettingsStore(File(context.filesDir, ALERT_SETTINGS_FILE)))

    /** 通知音とバイブを鳴らす（F11）。 */
    val postAlerter: PostAlerter = PostAlerter(context)

    /** チャンネルルール（F2）。 */
    val ruleRepository: RuleRepository =
        RuleRepository(JsonListStore(File(context.filesDir, RULES_FILE), ChannelRule.serializer()))

    /** 投稿（F3）。 */
    val postRepository: PostRepository =
        PostRepository(JsonListStore(File(context.filesDir, POSTS_FILE), Post.serializer()))

    /** 通知を投稿として取り込む（F1）。 */
    val postIngestor: PostIngestor = PostIngestor(ruleRepository, postRepository)
}

/** アプリケーションクラス。[AppContainer] を保持する。 */
class TuttiInboxApp : Application() {

    /** アプリ全体で共有する依存オブジェクト。 */
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
