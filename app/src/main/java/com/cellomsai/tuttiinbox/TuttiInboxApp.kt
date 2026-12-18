package com.cellomsai.tuttiinbox

import android.app.Application
import com.cellomsai.tuttiinbox.core.logger.NotificationLogBuffer

/**
 * 手動 DI のコンテナ。アプリ全体で共有するオブジェクトをここに集める。
 *
 * @property notificationLogBuffer 通知ロガー（F5）のメモリ上バッファ
 */
class AppContainer(
    val notificationLogBuffer: NotificationLogBuffer = NotificationLogBuffer(),
)

/** アプリケーションクラス。[AppContainer] を保持する。 */
class TuttiInboxApp : Application() {

    /** アプリ全体で共有する依存オブジェクト。 */
    val container: AppContainer by lazy { AppContainer() }
}
