package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.core.TargetApp
import com.cellomsai.tuttiinbox.core.model.ChannelRule
import com.cellomsai.tuttiinbox.ui.components.AppTopBar
import com.cellomsai.tuttiinbox.ui.components.EmptyState
import com.cellomsai.tuttiinbox.ui.components.ScreenPadding
import com.cellomsai.tuttiinbox.ui.components.SurfaceCard
import java.util.UUID

/** ルールの表示色として選べる色（ARGB）。 */
val RULE_COLORS: List<Long> = listOf(
    0xFFB9683A, 0xFF3F7A45, 0xFF3F6FB0, 0xFF8A56A8,
    0xFFC2485B, 0xFF2F8C8C, 0xFFB08A1E, 0xFF6B5B50,
)

/**
 * ルール編集中の入力内容。
 *
 * @property id 既存ルールを編集中ならその id。新規なら null
 * @property app 対象アプリ
 * @property keyword 一致条件（含む）
 * @property displayName チャンネルの表示名
 * @property colorArgb 表示色
 */
data class RuleDraft(
    val id: String? = null,
    val app: TargetApp = TargetApp.LINE,
    val keyword: String = "",
    val displayName: String = "",
    val colorArgb: Long = RULE_COLORS.first(),
) {
    /** 保存できる内容か（キーワードと表示名が入力済み）。 */
    val isValid: Boolean get() = keyword.isNotBlank() && displayName.isNotBlank()

    /** 保存用の [ChannelRule] にする。 */
    fun toRule(): ChannelRule = ChannelRule(
        id = id ?: UUID.randomUUID().toString(),
        app = app,
        keyword = keyword.trim(),
        displayName = displayName.trim(),
        colorArgb = colorArgb,
    )
}

/**
 * チャンネルルールの一覧・編集画面（F2）。
 *
 * @param rules 現在のルール
 * @param initialDraft 開いた直後に編集を始める内容（通知ロガーからの作成など）。無ければ null
 * @param onInitialDraftConsumed [initialDraft] を使い終えた通知
 * @param onSave ルールの追加・更新
 * @param onDelete ルールの削除
 * @param onBack 前の画面へ戻る
 */
@Composable
fun RulesScreen(
    rules: List<ChannelRule>,
    initialDraft: RuleDraft?,
    onInitialDraftConsumed: () -> Unit,
    onSave: (ChannelRule) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
) {
    var draft by remember { mutableStateOf(initialDraft) }
    LaunchedEffect(Unit) { onInitialDraftConsumed() }

    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.rules_title), onBack = onBack) },
        bottomBar = {
            Button(
                onClick = { draft = RuleDraft(colorArgb = RULE_COLORS[rules.size % RULE_COLORS.size]) },
                // bottomBar は自分で OS のナビゲーションバーを避ける必要がある（3ボタン操作の端末で重なるため）
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = ScreenPadding, vertical = 12.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
            ) {
                Text(stringResource(R.string.rules_add))
            }
        },
    ) { innerPadding ->
        if (rules.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.rules_empty_title),
                body = stringResource(R.string.rules_empty_body),
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "hint") {
                    Text(
                        text = stringResource(R.string.rules_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                items(items = rules, key = { it.id }) { rule ->
                    RuleRow(
                        rule = rule,
                        onClick = {
                            draft = RuleDraft(rule.id, rule.app, rule.keyword, rule.displayName, rule.colorArgb)
                        },
                    )
                }
            }
        }
    }

    draft?.let { current ->
        RuleEditDialog(
            draft = current,
            onChange = { draft = it },
            onDismiss = { draft = null },
            onSave = {
                onSave(current.toRule())
                draft = null
            },
            onDelete = current.id?.let { id ->
                {
                    onDelete(id)
                    draft = null
                }
            },
        )
    }
}

@Composable
private fun RuleRow(rule: ChannelRule, onClick: () -> Unit) {
    SurfaceCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(rule.colorArgb)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = rule.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.rules_row_summary, rule.app.label, rule.keyword),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RuleEditDialog(
    draft: RuleDraft,
    onChange: (RuleDraft) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                stringResource(if (draft.id == null) R.string.rules_dialog_new else R.string.rules_dialog_edit),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TargetApp.entries.forEach { app ->
                        FilterChip(
                            selected = draft.app == app,
                            onClick = { onChange(draft.copy(app = app)) },
                            label = { Text(app.label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = draft.keyword,
                    onValueChange = { onChange(draft.copy(keyword = it)) },
                    label = { Text(stringResource(R.string.rules_field_keyword)) },
                    supportingText = { Text(stringResource(R.string.rules_field_keyword_help)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = draft.displayName,
                    onValueChange = { onChange(draft.copy(displayName = it)) },
                    label = { Text(stringResource(R.string.rules_field_name)) },
                    supportingText = { Text(stringResource(R.string.rules_field_name_help)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    RULE_COLORS.forEach { argb ->
                        val selected = draft.colorArgb == argb
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .clickable { onChange(draft.copy(colorArgb = argb)) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = draft.isValid) {
                Text(stringResource(R.string.rules_save))
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(
                            text = stringResource(R.string.rules_delete),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.rules_cancel))
                }
            }
        },
    )
}
