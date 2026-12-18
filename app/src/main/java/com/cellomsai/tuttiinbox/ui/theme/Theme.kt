package com.cellomsai.tuttiinbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFFB9683A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF9DCC2),
    onPrimaryContainer = Color(0xFF4A2A14),
    secondary = Color(0xFF7A6455),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF1E0CC),
    onSecondaryContainer = Color(0xFF3B2F2A),
    background = Color(0xFFF7EBDA),
    onBackground = Color(0xFF3B2F2A),
    surface = Color(0xFFFFF8EC),
    onSurface = Color(0xFF3B2F2A),
    surfaceVariant = Color(0xFFF1E2CE),
    onSurfaceVariant = Color(0xFF7A6A5E),
    outline = Color(0xFFC9B6A2),
    outlineVariant = Color(0xFFEBDCC8),
    error = Color(0xFFB3362B),
    errorContainer = Color(0xFFFBDDD6),
    onErrorContainer = Color(0xFF5C1A12),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF0B58A),
    onPrimary = Color(0xFF4A2A14),
    primaryContainer = Color(0xFF5E3A22),
    onPrimaryContainer = Color(0xFFF9DCC2),
    secondary = Color(0xFFD8C3B1),
    onSecondary = Color(0xFF3B2F2A),
    secondaryContainer = Color(0xFF44372F),
    onSecondaryContainer = Color(0xFFF1E0CC),
    background = Color(0xFF1F1915),
    onBackground = Color(0xFFF1E6DA),
    surface = Color(0xFF2B231E),
    onSurface = Color(0xFFF1E6DA),
    surfaceVariant = Color(0xFF382E27),
    onSurfaceVariant = Color(0xFFC4B3A4),
    outline = Color(0xFF7A6A5E),
    outlineVariant = Color(0xFF453A32),
    error = Color(0xFFF2B8B0),
    errorContainer = Color(0xFF5A211A),
    onErrorContainer = Color(0xFFFBDDD6),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
)

/**
 * Material 3 の配色に無い、状態表示用の色。
 *
 * @property success 「許可済み」など肯定的な状態の文字・アイコン色
 * @property successContainer [success] の背景色
 */
@Immutable
data class StatusColors(
    val success: Color,
    val successContainer: Color,
)

private val LightStatusColors = StatusColors(
    success = Color(0xFF3F7A45),
    successContainer = Color(0xFFDDEFD9),
)

private val DarkStatusColors = StatusColors(
    success = Color(0xFF8FD9B6),
    successContainer = Color(0xFF173B2B),
)

/** 現在のテーマの [StatusColors]。 */
val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

/**
 * アプリ共通のテーマ。
 *
 * 「ゆるい猫」をイメージした、生成りと茶トラ色の温かい配色。
 * 画面ごとの見た目を揃えるため、端末のダイナミックカラーは使わず固定の配色にする。
 */
@Composable
fun TuttiInboxTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    androidx.compose.runtime.CompositionLocalProvider(
        LocalStatusColors provides if (dark) DarkStatusColors else LightStatusColors,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            shapes = AppShapes,
            content = content,
        )
    }
}
