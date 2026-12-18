package com.cellomsai.tuttiinbox.core.alert

import java.io.File
import kotlinx.serialization.json.Json

/**
 * [AlertSettings] を JSON ファイルに読み書きする。Android 非依存。
 *
 * 保存するのは設定値だけで、通知の内容は含まない。
 * 読めない・壊れている場合は初期値を返し、例外で落ちない。
 *
 * @param file 保存先のファイル
 */
class AlertSettingsStore(private val file: File) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** 保存済みの設定を読む。無い・壊れている場合は初期値。 */
    fun load(): AlertSettings = runCatching {
        if (!file.exists()) return AlertSettings()
        json.decodeFromString(AlertSettings.serializer(), file.readText()).normalized()
    }.getOrDefault(AlertSettings())

    /**
     * 設定を保存する。一時ファイルに書いてから置き換え、途中で止まっても壊れたファイルを残さない。
     *
     * @return 保存できたら true
     */
    fun save(settings: AlertSettings): Boolean = runCatching {
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile, file.name + TEMP_SUFFIX)
        temp.writeText(json.encodeToString(AlertSettings.serializer(), settings.normalized()))
        if (!temp.renameTo(file)) {
            temp.copyTo(file, overwrite = true)
            temp.delete()
        }
        true
    }.getOrDefault(false)

    private companion object {
        const val TEMP_SUFFIX = ".tmp"
    }
}
