package com.cellomsai.tuttiinbox.core.logger

import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 通知ロガーが保持する件数の上限（仕様 F5: 直近100件）。 */
const val LOGGER_CAPACITY = 100

/**
 * 通知ロガー（F5）用のメモリ上バッファ。
 *
 * オケ以外の通知も含むため、内容はファイルに保存しない。プロセス終了で消える。
 * 新しい通知を先頭に置き、[capacity] を超えた古い通知は捨てる。スレッドセーフ。
 *
 * @param capacity 保持する最大件数
 */
class NotificationLogBuffer(private val capacity: Int = LOGGER_CAPACITY) {

    init {
        require(capacity > 0) { "capacity must be positive" }
    }

    private val sequence = AtomicLong()
    private val _entries = MutableStateFlow<List<LoggedNotification>>(emptyList())

    /** 記録済みの通知（新しい順）。 */
    val entries: StateFlow<List<LoggedNotification>> = _entries.asStateFlow()

    /** 通知を1件記録する。上限を超えた分は古いものから捨てる。 */
    fun add(notification: RawNotification) {
        val entry = LoggedNotification(sequence.incrementAndGet(), notification)
        _entries.update { current -> (listOf(entry) + current).take(capacity) }
    }

    /** 記録をすべて消去する。 */
    fun clear() {
        _entries.value = emptyList()
    }
}
