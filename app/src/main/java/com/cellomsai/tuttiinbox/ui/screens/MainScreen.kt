package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.ui.components.AppTopBar
import com.cellomsai.tuttiinbox.ui.components.EmptyState

/**
 * メイン画面。
 *
 * 通知アクセスがない間は、タイムラインの代わりに権限案内（F6）を表示する。
 * タイムライン本体（F3）と要対応リスト（F4）は後続ステップで実装する。
 *
 * @param accessGranted 通知アクセスが許可されているか
 * @param onOpenSettings アプリ内の設定画面を開く
 * @param onOpenLogger 通知ロガーを開く
 */
@Composable
fun MainScreen(
    accessGranted: Boolean,
    onOpenSettings: () -> Unit,
    onOpenLogger: () -> Unit,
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
        if (accessGranted) {
            EmptyState(
                title = stringResource(R.string.main_empty_title),
                body = stringResource(R.string.main_empty_body),
                modifier = Modifier.padding(innerPadding),
                action = {
                    FilledTonalButton(
                        onClick = onOpenLogger,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(stringResource(R.string.main_open_logger))
                    }
                },
            )
        } else {
            PermissionGuide(modifier = Modifier.padding(innerPadding))
        }
    }
}
