package com.cellomsai.tuttiinbox.data

import com.cellomsai.tuttiinbox.core.alert.AlertSettings
import com.cellomsai.tuttiinbox.core.alert.AlertSettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * お知らせ設定の唯一の窓口。
 *
 * 現在値を [settings] で公開し、変更は1本の直列化されたスレッドでファイルへ書き込む。
 *
 * @param store 永続化の実体
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AlertSettingsRepository(private val store: AlertSettingsStore) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
    private val _settings = MutableStateFlow(store.load())

    /** 現在のお知らせ設定。 */
    val settings: StateFlow<AlertSettings> = _settings.asStateFlow()

    /** 設定を変更して保存する。 */
    fun update(transform: (AlertSettings) -> AlertSettings) {
        _settings.update { transform(it).normalized() }
        // 書き込み時点の最新値を保存する（連続した変更は最後の値に収束する）
        scope.launch { store.save(_settings.value) }
    }
}
