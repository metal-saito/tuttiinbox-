package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.notification.NotificationAccess

/**
 * 設定画面。
 *
 * 現時点では通知アクセスの状態と、通知ロガー（F5）への入口を置く。
 * チャンネルルールの一覧・編集（F2）は後続ステップでここに追加する。
 *
 * @param accessGranted 通知アクセスが許可されているか
 * @param onBack 前の画面へ戻る
 * @param onOpenLogger 通知ロガーを開く
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    accessGranted: Boolean,
    onBack: () -> Unit,
    onOpenLogger: () -> Unit,
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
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
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_access_title)) },
                supportingContent = {
                    Text(
                        stringResource(
                            if (accessGranted) {
                                R.string.settings_access_granted
                            } else {
                                R.string.settings_access_denied
                            },
                        ),
                    )
                },
                modifier = Modifier.clickable { NotificationAccess.openSettings(context) },
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_logger_title)) },
                supportingContent = { Text(stringResource(R.string.settings_logger_summary)) },
                modifier = Modifier.clickable(onClick = onOpenLogger),
            )
            HorizontalDivider()
        }
    }
}
