package com.cellomsai.tuttiinbox.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.cellomsai.tuttiinbox.TuttiInboxApp
import com.cellomsai.tuttiinbox.core.TargetApp

/**
 * 他アプリの通知を受け取るリスナー。
 *
 * このクラスは薄く保ち、変換は [RawNotificationMapper] に委譲する。
 * 通知の本文・送信者名は Logcat に出さない（確認は通知ロガー画面で行う）。
 */
class TuttiNotificationListenerService : NotificationListenerService() {

    private val logBuffer
        get() = (application as TuttiInboxApp).container.notificationLogBuffer

    /** 接続時点で表示中の通知も記録し、導入直後から形式を確認できるようにする。 */
    override fun onListenerConnected() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        active.forEach(::record)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn?.let(::record)
    }

    private fun record(sbn: StatusBarNotification) {
        if (TargetApp.fromPackage(sbn.packageName) == null) return
        runCatching { logBuffer.add(RawNotificationMapper.from(sbn)) }
    }
}
