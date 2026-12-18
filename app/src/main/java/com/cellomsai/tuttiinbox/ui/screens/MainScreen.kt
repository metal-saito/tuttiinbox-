package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.core.TargetApp
import com.cellomsai.tuttiinbox.core.model.ChannelRule
import com.cellomsai.tuttiinbox.core.model.Post
import com.cellomsai.tuttiinbox.core.post.TimelineFilter
import com.cellomsai.tuttiinbox.ui.components.AppChip
import com.cellomsai.tuttiinbox.ui.components.AppTopBar
import com.cellomsai.tuttiinbox.ui.components.EmptyState
import com.cellomsai.tuttiinbox.ui.components.ScreenPadding
import com.cellomsai.tuttiinbox.ui.components.chipColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 折りたたみ時に本文を表示する最大行数。 */
private const val COLLAPSED_MAX_LINES = 4

private val TIME_TODAY: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val TIME_OTHER_DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("M/d HH:mm")

/**
 * メイン画面（一元タイムライン, F3）。
 *
 * 通知アクセスがない間は、タイムラインの代わりに権限案内（F6）を表示する。
 * 行をタップすると既読になり全文が開く。長押しで元のアプリを起動する。
 *
 * @param accessGranted 通知アクセスが許可されているか
 * @param posts 保存済みの投稿（新しい順）
 * @param rules チャンネルルール
 * @param onOpenSettings アプリ内の設定画面を開く
 * @param onOpenRules チャンネルルールの画面を開く
 * @param onMarkRead 投稿を既読にする
 * @param onLaunchApp 元のアプリを起動する
 */
@Composable
fun MainScreen(
    accessGranted: Boolean,
    posts: List<Post>,
    rules: List<ChannelRule>,
    onOpenSettings: () -> Unit,
    onOpenRules: () -> Unit,
    onMarkRead: (String) -> Unit,
    onLaunchApp: (TargetApp) -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.app_name),
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.action_settings),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when {
            !accessGranted -> PermissionGuide(modifier = modifier)
            rules.isEmpty() -> EmptyState(
                title = stringResource(R.string.timeline_no_rules_title),
                body = stringResource(R.string.timeline_no_rules_body),
                modifier = modifier,
                action = {
                    Button(onClick = onOpenRules, modifier = Modifier.padding(top = 8.dp)) {
                        Text(stringResource(R.string.timeline_add_rule))
                    }
                },
            )
            posts.isEmpty() -> EmptyState(
                title = stringResource(R.string.timeline_no_posts_title),
                body = stringResource(R.string.timeline_no_posts_body),
                modifier = modifier,
            )
            else -> Timeline(
                posts = posts,
                rules = rules,
                onMarkRead = onMarkRead,
                onLaunchApp = onLaunchApp,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun Timeline(
    posts: List<Post>,
    rules: List<ChannelRule>,
    onMarkRead: (String) -> Unit,
    onLaunchApp: (TargetApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var unreadOnly by rememberSaveable { mutableStateOf(false) }
    var selectedRuleId by rememberSaveable { mutableStateOf<String?>(null) }
    val rulesById = remember(rules) { rules.associateBy { it.id } }
    val visible = remember(posts, query, unreadOnly, selectedRuleId) {
        TimelineFilter.apply(posts, selectedRuleId, unreadOnly, query)
    }
    val unreadCount = remember(posts) { posts.count { !it.read } }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding),
            placeholder = { Text(stringResource(R.string.timeline_search_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.timeline_search_clear),
                        )
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = unreadOnly,
                onClick = { unreadOnly = !unreadOnly },
                label = { Text(stringResource(R.string.timeline_filter_unread, unreadCount)) },
            )
            rules.forEach { rule ->
                FilterChip(
                    selected = selectedRuleId == rule.id,
                    onClick = { selectedRuleId = if (selectedRuleId == rule.id) null else rule.id },
                    label = { Text(rule.displayName) },
                    leadingIcon = { ColorDot(Color(rule.colorArgb)) },
                )
            }
        }
        if (visible.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.timeline_no_match_title),
                body = stringResource(R.string.timeline_no_match_body),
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items = visible, key = { it.id }) { post ->
                    PostRow(
                        post = post,
                        rule = rulesById[post.ruleId],
                        onMarkRead = onMarkRead,
                        onLaunchApp = onLaunchApp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PostRow(
    post: Post,
    rule: ChannelRule?,
    onMarkRead: (String) -> Unit,
    onLaunchApp: (TargetApp) -> Unit,
) {
    var expanded by rememberSaveable(post.id) { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .combinedClickable(
                onClick = {
                    expanded = !expanded
                    onMarkRead(post.id)
                },
                onLongClick = { onLaunchApp(post.app) },
                onLongClickLabel = stringResource(R.string.timeline_open_app, post.app.label),
            ),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppChip(
                    label = rule?.displayName ?: post.app.label,
                    color = rule?.let { Color(it.colorArgb) } ?: post.app.chipColor(),
                )
                Box(modifier = Modifier.weight(1f))
                if (!post.read) ColorDot(MaterialTheme.colorScheme.primary)
                Text(
                    text = formatTime(post.timestamp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            post.sender?.let { sender ->
                Text(
                    text = sender,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (post.read) FontWeight.Normal else FontWeight.SemiBold,
                )
            }
            Text(
                text = post.text,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ColorDot(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color),
    )
}

private fun formatTime(epochMillis: Long): String {
    val time = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
    val formatter = if (time.toLocalDate() == LocalDate.now()) TIME_TODAY else TIME_OTHER_DAY
    return formatter.format(time)
}
