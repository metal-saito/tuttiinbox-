package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.core.TargetApp
import com.cellomsai.tuttiinbox.core.logger.LOGGER_CAPACITY
import com.cellomsai.tuttiinbox.core.logger.LoggedNotification
import com.cellomsai.tuttiinbox.core.logger.NotificationLogBuffer
import com.cellomsai.tuttiinbox.core.logger.RawExtra
import com.cellomsai.tuttiinbox.ui.components.AppChip
import com.cellomsai.tuttiinbox.ui.components.AppTopBar
import com.cellomsai.tuttiinbox.ui.components.EmptyState
import com.cellomsai.tuttiinbox.ui.components.ScreenPadding
import com.cellomsai.tuttiinbox.ui.components.SurfaceCard
import com.cellomsai.tuttiinbox.ui.components.chipColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 折りたたみ時に見せる主要な extras（キーと、その表示ラベル）。 */
private val SUMMARY_FIELDS = listOf(
    "android.conversationTitle" to R.string.logger_field_conversation,
    "android.title" to R.string.logger_field_title,
    "android.text" to R.string.logger_field_text,
    "android.subText" to R.string.logger_field_sub_text,
)

/** ルール作成時のキーワード候補にする extras（先に見つかったものを使う）。 */
private val RULE_KEYWORD_KEYS = listOf("android.conversationTitle", "android.title")

/** 折りたたみ時に本文などを表示する最大行数。 */
private const val SUMMARY_MAX_LINES = 3

private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("M/d HH:mm:ss")

/**
 * 通知ロガー画面（F5）。
 *
 * 対象アプリの通知を新しい順に並べる。各カードは要点（会話・タイトル・本文）を先に見せ、
 * 「生データ」を開くとパッケージ名・カテゴリ・全 extras を確認できる。
 * 内容はメモリ上の [logBuffer] にだけあり、アプリ終了で消える。
 *
 * @param logBuffer 通知ロガーのバッファ
 * @param accessGranted 通知アクセスが許可されているか
 * @param onCreateRule この通知のアプリと会話名から、チャンネルルールを作り始める
 * @param onBack 前の画面へ戻る
 */
@Composable
fun LoggerScreen(
    logBuffer: NotificationLogBuffer,
    accessGranted: Boolean,
    onCreateRule: (TargetApp, String) -> Unit,
    onBack: () -> Unit,
) {
    val entries by logBuffer.entries.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.logger_title),
                onBack = onBack,
                actions = {
                    IconButton(onClick = logBuffer::clear, enabled = entries.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.logger_clear),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (!accessGranted) {
                NoAccessBanner(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                )
            }
            if (entries.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.logger_empty_title),
                    body = stringResource(R.string.logger_empty_body),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = ScreenPadding,
                        end = ScreenPadding,
                        top = 4.dp,
                        bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.logger_count, entries.size),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = stringResource(R.string.logger_notice, LOGGER_CAPACITY),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    items(items = entries, key = { it.sequence }) { entry ->
                        LoggedNotificationCard(entry, onCreateRule)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoAccessBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = stringResource(R.string.logger_no_access),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Composable
private fun LoggedNotificationCard(
    entry: LoggedNotification,
    onCreateRule: (TargetApp, String) -> Unit,
) {
    val notification = entry.notification
    var expanded by rememberSaveable(entry.sequence) { mutableStateOf(false) }
    val app = TargetApp.fromPackage(notification.packageName)

    SurfaceCard {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppChip(
                    label = app?.label ?: notification.packageName,
                    color = app?.chipColor() ?: MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = formatTime(notification.postTimeMillis),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SUMMARY_FIELDS.forEach { (key, labelRes) ->
                        val extra = notification.extras.firstOrNull { it.key == key }
                        if (extra != null && extra.value != "null") {
                            SummaryField(label = stringResource(labelRes), value = extra.value)
                        }
                    }
                }
            }
        }

        val ruleKeyword = RULE_KEYWORD_KEYS.firstNotNullOfOrNull { key ->
            notification.extras.firstOrNull { it.key == key }?.value?.takeIf { it.isNotBlank() && it != "null" }
        }
        if (app != null && ruleKeyword != null) {
            FilledTonalButton(
                onClick = { onCreateRule(app, ruleKeyword) },
                modifier = Modifier.padding(start = 16.dp, top = 12.dp),
            ) {
                Text(stringResource(R.string.logger_create_rule))
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(top = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.logger_raw_toggle, notification.extras.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        AnimatedVisibility(visible = expanded) {
            SelectionContainer {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RawRow(key = "package", type = null, value = notification.packageName)
                    RawRow(
                        key = "category",
                        type = null,
                        value = notification.category ?: stringResource(R.string.logger_category_none),
                    )
                    notification.extras.forEach { RawRow(key = it.key, type = it.type, value = it.value) }
                }
            }
        }
    }
}

@Composable
private fun SummaryField(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .width(56.dp)
                .padding(top = 2.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = SUMMARY_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RawRow(key: String, type: String?, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = if (type == null) key else "$key  ·  $type",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
}

private fun formatTime(epochMillis: Long): String =
    TIME_FORMATTER.format(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()))
