package com.cellomsai.tuttiinbox.notification

import android.app.Notification
import android.app.Person
import android.os.Build
import android.os.Bundle
import android.service.notification.StatusBarNotification
import com.cellomsai.tuttiinbox.core.parse.NotificationSnapshot
import com.cellomsai.tuttiinbox.core.parse.SnapshotMessage

/**
 * [StatusBarNotification] から、解析に必要な項目だけを取り出して [NotificationSnapshot] にする。
 *
 * 解析そのものは Android 非依存の `PostExtractor` が行う。読めない項目は null にして落ちない。
 */
object SnapshotMapper {

    private const val KEY_MESSAGE_TEXT = "text"
    private const val KEY_MESSAGE_TIME = "time"
    private const val KEY_MESSAGE_SENDER = "sender"
    private const val KEY_MESSAGE_SENDER_PERSON = "sender_person"

    /** [sbn] を [NotificationSnapshot] にする。 */
    fun from(sbn: StatusBarNotification): NotificationSnapshot {
        val notification = sbn.notification
        val extras = notification.extras ?: Bundle.EMPTY
        return NotificationSnapshot(
            packageName = sbn.packageName,
            postTime = sbn.postTime,
            title = extras.text(Notification.EXTRA_TITLE),
            text = extras.text(Notification.EXTRA_TEXT),
            bigText = extras.text(Notification.EXTRA_BIG_TEXT),
            subText = extras.text(Notification.EXTRA_SUB_TEXT),
            conversationTitle = extras.text(Notification.EXTRA_CONVERSATION_TITLE),
            messages = messages(extras),
            isGroupSummary = notification.flags and Notification.FLAG_GROUP_SUMMARY != 0,
        )
    }

    private fun Bundle.text(key: String): String? =
        runCatching { getCharSequence(key)?.toString() }.getOrNull()

    @Suppress("DEPRECATION")
    private fun messages(extras: Bundle): List<SnapshotMessage> {
        val raw = runCatching { extras.getParcelableArray(Notification.EXTRA_MESSAGES) }.getOrNull()
            ?: return emptyList()
        return raw.mapNotNull { item ->
            val bundle = item as? Bundle ?: return@mapNotNull null
            runCatching {
                SnapshotMessage(
                    sender = senderName(bundle),
                    text = bundle.getCharSequence(KEY_MESSAGE_TEXT)?.toString(),
                    timestamp = bundle.getLong(KEY_MESSAGE_TIME, 0L),
                )
            }.getOrNull()
        }
    }

    @Suppress("DEPRECATION")
    private fun senderName(bundle: Bundle): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val person = runCatching { bundle.getParcelable<Person>(KEY_MESSAGE_SENDER_PERSON) }.getOrNull()
            person?.name?.toString()?.let { return it }
        }
        return bundle.getCharSequence(KEY_MESSAGE_SENDER)?.toString()
    }
}
