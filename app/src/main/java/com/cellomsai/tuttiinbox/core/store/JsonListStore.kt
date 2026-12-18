package com.cellomsai.tuttiinbox.core.store

import java.io.File
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * 要素のリストを JSON ファイルに読み書きする。Android 非依存。
 *
 * 読めない・壊れている場合は空リストを返し、例外で落ちない。
 *
 * @param file 保存先のファイル
 * @param serializer 要素のシリアライザー
 */
class JsonListStore<T>(private val file: File, serializer: KSerializer<T>) {

    private val listSerializer = ListSerializer(serializer)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** 保存済みのリストを読む。無い・壊れている場合は空。 */
    fun load(): List<T> = runCatching {
        if (!file.exists()) return emptyList()
        json.decodeFromString(listSerializer, file.readText())
    }.getOrDefault(emptyList())

    /**
     * リストを保存する。一時ファイルに書いてから置き換え、途中で止まっても壊れたファイルを残さない。
     *
     * @return 保存できたら true
     */
    fun save(items: List<T>): Boolean = runCatching {
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile, file.name + TEMP_SUFFIX)
        temp.writeText(json.encodeToString(listSerializer, items))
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
