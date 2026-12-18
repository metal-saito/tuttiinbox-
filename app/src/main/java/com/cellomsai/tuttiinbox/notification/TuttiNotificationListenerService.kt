package com.cellomsai.tuttiinbox.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.cellomsai.tuttiinbox.TuttiInboxApp
import com.cellomsai.tuttiinbox.core.TargetApp

/**
 * 他アプリの通知を受け取るリスナー。
 *
 * このクラスは薄く保ち、変換・判定・保存は委譲する。
 * 通知の本文・送信者名は Logcat に出さない（確認は通知ロガー画面で行う）。
 */
class TuttiNotificationListenerService : NotificationListenerService() {

    private val container
        get() = (application as TuttiInboxApp).container

    /** 接続時点で表示中の通知も取り込む（お知らせは鳴らさない）。 */
    override fun onListenerConnected() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        active.forEach { handle(it, alert = false) }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn?.let { handle(it, alert = true) }
    }

    private fun handle(sbn: StatusBarNotification, alert: Boolean) {
        if (TargetApp.fromPackage(sbn.packageName) == null) return
        // ロガー（F5）: 生の内容をメモリ上にだけ記録する
        runCatching { container.notificationLogBuffer.add(RawNotificationMapper.from(sbn)) }
        // 取り込み（F1〜F3）: ルールに一致したものだけ保存し、新着があればお知らせする（F11）
        runCatching {
            val added = container.postIngestor.ingest(SnapshotMapper.from(sbn))
            if (alert && added.isNotEmpty()) {
                container.postAlerter.alert(container.alertSettingsRepository.settings.value)
            }
        }
    }
}
