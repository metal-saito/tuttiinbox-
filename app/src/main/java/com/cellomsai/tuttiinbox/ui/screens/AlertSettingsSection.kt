package com.cellomsai.tuttiinbox.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cellomsai.tuttiinbox.R
import com.cellomsai.tuttiinbox.core.alert.AlertAction
import com.cellomsai.tuttiinbox.core.alert.AlertSettings
import com.cellomsai.tuttiinbox.core.alert.RingerMode
import com.cellomsai.tuttiinbox.core.alert.VOLUME_PERCENT_MAX
import com.cellomsai.tuttiinbox.core.alert.VOLUME_PERCENT_MIN
import com.cellomsai.tuttiinbox.core.alert.VOLUME_PERCENT_STEP
import com.cellomsai.tuttiinbox.ui.components.IconBadge
import com.cellomsai.tuttiinbox.ui.components.SurfaceCard
import kotlin.math.roundToInt

/**
 * お知らせ（通知音量・バイブ）の設定カード（F11）。
 *
 * 端末のマナーモードに従うことを、現在のモードと合わせてその場で示す。
 *
 * @param settings 現在の設定
 * @param ringerMode 端末の現在の着信モード
 * @param lastTestResult 直近の「ためしに鳴らす」で実際に行った内容。未実行なら null
 * @param onVolumeChange 音量（%）の変更
 * @param onVibrateChange バイブのオン・オフの変更
 * @param onTest ためしに鳴らす
 */
@Composable
fun AlertSettingsSection(
    settings: AlertSettings,
    ringerMode: RingerMode,
    lastTestResult: AlertAction?,
    onVolumeChange: (Int) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onTest: () -> Unit,
) {
    SurfaceCard {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBadge(icon = Icons.Filled.Notifications)
                RowTexts(
                    title = stringResource(R.string.alert_volume_title),
                    summary = stringResource(R.string.alert_volume_summary),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.alert_volume_value, settings.volumePercent),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = settings.volumePercent.toFloat(),
                onValueChange = { onVolumeChange(it.roundToInt()) },
                valueRange = VOLUME_PERCENT_MIN.toFloat()..VOLUME_PERCENT_MAX.toFloat(),
                steps = (VOLUME_PERCENT_MAX - VOLUME_PERCENT_MIN) / VOLUME_PERCENT_STEP - 1,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        CardDivider()
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(icon = Icons.Filled.Phone)
            RowTexts(
                title = stringResource(R.string.alert_vibrate_title),
                summary = stringResource(R.string.alert_vibrate_summary),
                modifier = Modifier.weight(1f),
            )
            Switch(checked = settings.vibrate, onCheckedChange = onVibrateChange)
        }
        CardDivider()
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RowTexts(
                title = stringResource(R.string.alert_mode_now, ringerModeLabel(ringerMode)),
                summary = lastTestResult?.let { testResultLabel(it) }
                    ?: stringResource(R.string.alert_mode_summary),
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(onClick = onTest) {
                Text(stringResource(R.string.alert_test))
            }
        }
    }
}

@Composable
private fun CardDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun RowTexts(title: String, summary: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
}

@Composable
private fun ringerModeLabel(mode: RingerMode): String = stringResource(
    when (mode) {
        RingerMode.NORMAL -> R.string.alert_mode_normal
        RingerMode.VIBRATE -> R.string.alert_mode_vibrate
        RingerMode.SILENT -> R.string.alert_mode_silent
    },
)

@Composable
private fun testResultLabel(action: AlertAction): String = stringResource(
    when {
        action.playSound && action.vibrate -> R.string.alert_test_result_both
        action.playSound -> R.string.alert_test_result_sound
        action.vibrate -> R.string.alert_test_result_vibrate
        else -> R.string.alert_test_result_none
    },
)
