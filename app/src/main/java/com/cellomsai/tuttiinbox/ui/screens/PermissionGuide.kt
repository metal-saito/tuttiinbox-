package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.notification.NotificationAccess
import com.cellomsai.tuttiinbox.ui.components.InfoRow
import com.cellomsai.tuttiinbox.ui.components.ScreenPadding
import com.cellomsai.tuttiinbox.ui.components.SurfaceCard
import com.cellomsai.tuttiinbox.ui.components.YuruCat

/**
 * 通知アクセス権限の案内（F6）。
 *
 * なぜ権限が必要か・データがどこに保存されるかを短く伝え、主ボタン1つでシステム設定へ誘導する。
 *
 * サイドロードしたアプリは Android 13 以降「制限付き設定」の対象になり、設定画面でスイッチが
 * 無効になる（「アクセスを拒否されました」「制限付き設定」などと表示される）。アプリ側からは
 * 解除できないため、設定画面から許可されないまま戻ってきたら、解除手順を自動で前面に出す。
 */
@Composable
fun PermissionGuide(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var openFailed by rememberSaveable { mutableStateOf(false) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var showHelp by rememberSaveable { mutableStateOf(false) }

    // この画面は未許可の間だけ表示される。設定を開いたのに未許可のまま戻ってきたら、手順を出す。
    LifecycleResumeEffect(Unit) {
        if (attempted) showHelp = true
        onPauseOrDispose { }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
        ) {
            AnimatedVisibility(visible = showHelp) {
                RestrictedSettingsHelp(
                    onOpenAppInfo = { NotificationAccess.openAppInfo(context) },
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                )
            }
            AnimatedVisibility(visible = !showHelp) {
                Column {
                    Spacer(Modifier.height(8.dp))
                    YuruCat(size = 132.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.permission_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.permission_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(28.dp))
                }
            }
            SurfaceCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    InfoRow(
                        icon = Icons.Filled.Lock,
                        title = stringResource(R.string.permission_local_title),
                        body = stringResource(R.string.permission_local_body),
                    )
                    InfoRow(
                        icon = Icons.Filled.CheckCircle,
                        title = stringResource(R.string.permission_rules_title),
                        body = stringResource(R.string.permission_rules_body),
                    )
                    InfoRow(
                        icon = Icons.Filled.DateRange,
                        title = stringResource(R.string.permission_after_title),
                        body = stringResource(R.string.permission_after_body),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (openFailed) {
                Text(
                    text = stringResource(R.string.permission_open_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Button(
                onClick = {
                    attempted = true
                    openFailed = !NotificationAccess.openSettings(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = stringResource(
                        if (showHelp) R.string.permission_retry else R.string.permission_open_settings,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            TextButton(onClick = { showHelp = !showHelp }) {
                Text(
                    stringResource(
                        if (showHelp) R.string.permission_help_close else R.string.permission_help_toggle,
                    ),
                )
            }
        }
    }
}

/**
 * 「制限付き設定」の解除手順。番号付きの3ステップで、いま押すボタンを1つだけ示す。
 *
 * @param onOpenAppInfo このアプリの「アプリ情報」を開く
 */
@Composable
private fun RestrictedSettingsHelp(onOpenAppInfo: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.permission_restricted_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.permission_restricted_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SurfaceCard {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                StepRow(number = 1, text = stringResource(R.string.permission_step_1))
                FilledTonalButton(
                    onClick = onOpenAppInfo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 44.dp),
                ) {
                    Text(stringResource(R.string.permission_open_app_info))
                }
                StepRow(number = 2, text = stringResource(R.string.permission_step_2))
                StepRow(number = 3, text = stringResource(R.string.permission_step_3))
            }
        }
        Text(
            text = stringResource(R.string.permission_restricted_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StepRow(number: Int, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
