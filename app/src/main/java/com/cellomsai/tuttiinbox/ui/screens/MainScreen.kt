package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R

/**
 * メイン画面。
 *
 * 通知アクセスがない間は、タイムラインの代わりに権限案内（F6）を表示する。
 * タイムライン本体（F3）と要対応リスト（F4）は後続ステップで実装する。
 *
 * @param accessGranted 通知アクセスが許可されているか
 * @param onOpenSettings アプリ内の設定画面を開く
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    accessGranted: Boolean,
    onOpenSettings: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    TextButton(onClick = onOpenSettings) {
                        Text(stringResource(R.string.action_settings))
                    }
                },
            )
        },
    ) { innerPadding ->
        if (accessGranted) {
            TimelinePlaceholder(modifier = Modifier.padding(innerPadding))
        } else {
            PermissionGuide(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun TimelinePlaceholder(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.main_timeline_placeholder_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.main_timeline_placeholder_body),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
