package com.cellomsai.tuttiinbox.notification

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/** 通知アクセス権限（通知リスナー）の状態確認と、システム設定への誘導を担う。 */
object NotificationAccess {

    /** このアプリに通知アクセスが許可されていれば true。 */
    fun isGranted(context: Context): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

    /**
     * 通知アクセスのシステム設定画面を開く。
     *
     * Android 11 以上ではこのアプリの詳細画面を直接開き、開けなければ一覧画面にフォールバックする。
     *
     * @return 設定画面を開けたら true
     */
    fun openSettings(context: Context): Boolean {
        val intents = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val component = ComponentName(context, TuttiNotificationListenerService::class.java)
                add(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                        .putExtra(
                            Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                            component.flattenToString(),
                        ),
                )
            }
            add(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
                return true
            } catch (_: ActivityNotFoundException) {
                // 次の候補を試す
            } catch (_: SecurityException) {
                // 次の候補を試す
            }
        }
        return false
    }

    /** このアプリの「アプリ情報」画面を開く（制限付き設定の許可に使う）。 */
    fun openAppInfo(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(android.net.Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
