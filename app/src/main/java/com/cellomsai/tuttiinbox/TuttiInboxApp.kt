package com.cellomsai.tuttiinbox

import android.app.Application
import android.content.Context
import com.cellomsai.tuttiinbox.core.alert.AlertSettingsStore
import com.cellomsai.tuttiinbox.core.logger.NotificationLogBuffer
import com.cellomsai.tuttiinbox.data.AlertSettingsRepository
import com.cellomsai.tuttiinbox.notification.PostAlerter
import java.io.File

/** お知らせ設定の保存ファイル名（`filesDir` 配下）。 */
private const val ALERT_SETTINGS_FILE = "alert_settings.json"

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
}

/** アプリケーションクラス。[AppContainer] を保持する。 */
class TuttiInboxApp : Application() {

    /** アプリ全体で共有する依存オブジェクト。 */
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
