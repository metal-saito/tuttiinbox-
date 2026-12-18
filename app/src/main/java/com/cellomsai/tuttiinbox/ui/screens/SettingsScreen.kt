package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.core.alert.AlertAction
import com.cellomsai.tuttiinbox.core.alert.AlertSettings
import com.cellomsai.tuttiinbox.core.alert.RingerMode
import com.cellomsai.tuttiinbox.notification.NotificationAccess
import com.cellomsai.tuttiinbox.ui.components.AppTopBar
import com.cellomsai.tuttiinbox.ui.components.IconBadge
import com.cellomsai.tuttiinbox.ui.components.ScreenPadding
import com.cellomsai.tuttiinbox.ui.components.SectionLabel
import com.cellomsai.tuttiinbox.ui.components.StatusPill
import com.cellomsai.tuttiinbox.ui.components.SurfaceCard
import com.cellomsai.tuttiinbox.ui.components.YuruCat
import com.cellomsai.tuttiinbox.ui.theme.LocalStatusColors

/**
 * 設定画面。
 *
 * 通知アクセスの状態、お知らせ（音量・バイブ）の設定（F11）、通知ロガー（F5）への入口を置く。
 * チャンネルルールの一覧・編集（F2）は後続ステップでここに追加する。
 *
 * @param accessGranted 通知アクセスが許可されているか
 * @param ruleCount 登録済みのチャンネルルールの数
 * @param onOpenRules チャンネルルールの画面を開く
 * @param alertSettings お知らせ（音量・バイブ）の設定
 * @param ringerMode 端末の現在の着信モード
 * @param lastTestResult 直近の「ためしに鳴らす」の結果
 * @param onVolumeChange 音量（%）の変更
 * @param onVibrateChange バイブのオン・オフの変更
 * @param onTestAlert ためしに鳴らす
 * @param onBack 前の画面へ戻る
 * @param onOpenLogger 通知ロガーを開く
 */
@Composable
fun SettingsScreen(
    accessGranted: Boolean,
    ruleCount: Int,
    alertSettings: AlertSettings,
    ringerMode: RingerMode,
    lastTestResult: AlertAction?,
    onOpenRules: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onTestAlert: () -> Unit,
    onBack: () -> Unit,
    onOpenLogger: () -> Unit,
) {
    val context = LocalContext.current
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.settings_title), onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
        ) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.settings_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                YuruCat(size = 104.dp)
            }

            Spacer(Modifier.height(28.dp))
            SectionLabel(stringResource(R.string.settings_section_permission))
            SurfaceCard {
                SettingsRow(
                    icon = Icons.Filled.Notifications,
                    title = stringResource(R.string.settings_access_title),
                    summary = stringResource(R.string.settings_access_summary),
                    onClick = { NotificationAccess.openSettings(context) },
                    trailing = { AccessStatus(accessGranted) },
                )
            }

            Spacer(Modifier.height(28.dp))
            SectionLabel(stringResource(R.string.settings_section_channels))
            SurfaceCard {
                SettingsRow(
                    icon = Icons.Filled.Email,
                    title = stringResource(R.string.settings_rules_title),
                    summary = if (ruleCount == 0) {
                        stringResource(R.string.settings_rules_none)
                    } else {
                        stringResource(R.string.settings_rules_count, ruleCount)
                    },
                    onClick = onOpenRules,
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
            }

            Spacer(Modifier.height(28.dp))
            SectionLabel(stringResource(R.string.settings_section_alert))
            AlertSettingsSection(
                settings = alertSettings,
                ringerMode = ringerMode,
                lastTestResult = lastTestResult,
                onVolumeChange = onVolumeChange,
                onVibrateChange = onVibrateChange,
                onTest = onTestAlert,
            )

            Spacer(Modifier.height(28.dp))
            SectionLabel(stringResource(R.string.settings_section_tools))
            SurfaceCard {
                SettingsRow(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = stringResource(R.string.settings_logger_title),
                    summary = stringResource(R.string.settings_logger_summary),
                    onClick = onOpenLogger,
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
            }

            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(R.string.settings_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AccessStatus(granted: Boolean) {
    if (granted) {
        val colors = LocalStatusColors.current
        StatusPill(
            text = stringResource(R.string.settings_access_granted),
            contentColor = colors.success,
            containerColor = colors.successContainer,
        )
    } else {
        StatusPill(
            text = stringResource(R.string.settings_access_denied),
            contentColor = MaterialTheme.colorScheme.error,
            containerColor = MaterialTheme.colorScheme.errorContainer,
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon = icon)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailing()
    }
}
