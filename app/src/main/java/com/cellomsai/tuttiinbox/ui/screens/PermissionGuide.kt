package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.notification.NotificationAccess

/**
 * 通知アクセス権限の案内（F6）。
 *
 * なぜ権限が必要か・データがどこに保存されるかを説明し、システムの設定画面へ誘導する。
 * サイドロードしたアプリは Android 13 以降「制限付き設定」に阻まれるため、その解除手順も示す。
 */
@Composable
fun PermissionGuide(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var openFailed by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.permission_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.permission_body),
            style = MaterialTheme.typography.bodyLarge,
        )
        BulletText(stringResource(R.string.permission_point_local))
        BulletText(stringResource(R.string.permission_point_rules))
        BulletText(stringResource(R.string.permission_point_after))

        Button(
            onClick = { openFailed = !NotificationAccess.openSettings(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.permission_open_settings))
        }
        if (openFailed) {
            Text(
                text = stringResource(R.string.permission_open_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.permission_restricted_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.permission_restricted_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(onClick = { NotificationAccess.openAppInfo(context) }) {
                    Text(stringResource(R.string.permission_open_app_info))
                }
            }
        }
    }
}

@Composable
private fun BulletText(text: String) {
    Text(
        text = "・$text",
        style = MaterialTheme.typography.bodyMedium,
    )
}
