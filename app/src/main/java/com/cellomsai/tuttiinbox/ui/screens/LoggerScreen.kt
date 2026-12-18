package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.core.TargetApp
import com.cellomsai.tuttiinbox.core.logger.LOGGER_CAPACITY
import com.cellomsai.tuttiinbox.core.logger.LoggedNotification
import com.cellomsai.tuttiinbox.core.logger.NotificationLogBuffer
import com.cellomsai.tuttiinbox.core.logger.RawExtra
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 折りたたみ時に先に見せる extras のキー（グループ名・送信者・本文の当たりを付けるため）。 */
private val PREVIEW_KEYS = listOf(
    "android.conversationTitle",
    "android.title",
    "android.text",
    "android.subText",
)

private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd HH:mm:ss")

/**
 * 通知ロガー画面（F5）。
 *
 * 対象アプリの生の通知内容（パッケージ名・カテゴリ・全 extras）を新しい順に表示する。
 * 内容はメモリ上の [logBuffer] にだけあり、アプリ終了で消える。
 *
 * @param logBuffer 通知ロガーのバッファ
 * @param accessGranted 通知アクセスが許可されているか
 * @param onBack 前の画面へ戻る
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoggerScreen(
    logBuffer: NotificationLogBuffer,
    accessGranted: Boolean,
    onBack: () -> Unit,
) {
    val entries by logBuffer.entries.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.logger_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    TextButton(onClick = logBuffer::clear, enabled = entries.isNotEmpty()) {
                        Text(stringResource(R.string.logger_clear))
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "notice") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.logger_notice, LOGGER_CAPACITY),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (!accessGranted) {
                        Text(
                            text = stringResource(R.string.logger_no_access),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Text(
                        text = if (entries.isEmpty()) {
                            stringResource(R.string.logger_empty)
                        } else {
                            stringResource(R.string.logger_count, entries.size)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            items(items = entries, key = { it.sequence }) { entry ->
                LoggedNotificationCard(entry)
            }
        }
    }
}

@Composable
private fun LoggedNotificationCard(entry: LoggedNotification) {
    val notification = entry.notification
    var expanded by rememberSaveable(entry.sequence) { mutableStateOf(false) }
    val appLabel = TargetApp.fromPackage(notification.packageName)?.label

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = appLabel ?: notification.packageName,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = formatTime(notification.postTimeMillis),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = notification.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = stringResource(
                            R.string.logger_category,
                            notification.category ?: stringResource(R.string.logger_category_none),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    val shown = if (expanded) {
                        notification.extras
                    } else {
                        PREVIEW_KEYS.mapNotNull { key -> notification.extras.firstOrNull { it.key == key } }
                    }
                    shown.forEach { ExtraRow(it) }
                }
            }
            TextButton(onClick = { expanded = !expanded }) {
                Text(
                    if (expanded) {
                        stringResource(R.string.logger_collapse)
                    } else {
                        stringResource(R.string.logger_expand) + "（" +
                            stringResource(R.string.logger_extras_count, notification.extras.size) + "）"
                    },
                )
            }
        }
    }
}

@Composable
private fun ExtraRow(extra: RawExtra) {
    Column {
        Text(
            text = "${extra.key} (${extra.type})",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = extra.value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
}

private fun formatTime(epochMillis: Long): String =
    TIME_FORMATTER.format(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()))
