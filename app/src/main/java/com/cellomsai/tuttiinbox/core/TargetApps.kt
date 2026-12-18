package com.cellomsai.tuttiinbox.core

import kotlinx.serialization.Serializable

/**
 * 通知を取得する対象アプリ（仕様 F1 の初期値）。
 *
 * パッケージ名は実機の通知ロガーで確認できたら、ここを正とする。
 *
 * @property packageName アプリのパッケージ名
 * @property label 画面に表示する短い名前
 */
@Serializable
enum class TargetApp(val packageName: String, val label: String) {
    LINE("jp.naver.line.android", "LINE"),
    DISCORD("com.discord", "Discord"),
    GMAIL("com.google.android.gm", "Gmail"),
    ;

    companion object {
        private val byPackage = entries.associateBy { it.packageName }

        /** [packageName] が対象アプリなら返す。対象外なら null。 */
        fun fromPackage(packageName: String): TargetApp? = byPackage[packageName]
    }
}
