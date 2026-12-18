package com.cellomsai.tuttiinbox.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val FurColor = Color(0xFFF3BC84)
private val FurShadeColor = Color(0xFFE39F62)
private val CreamColor = Color(0xFFFFF4E3)
private val LineColor = Color(0xFF5A4034)
private val PinkColor = Color(0xFFF2A3A0)

/**
 * アプリのマスコット。香箱座りでうとうとしている、ゆるい猫。
 *
 * 空状態や案内画面の目印に使う装飾で、情報は持たない（読み上げ対象にしない）。
 *
 * @param size 一辺の大きさ
 */
@Composable
fun YuruCat(modifier: Modifier = Modifier, size: Dp = 120.dp) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension
        drawTail(s)
        drawBody(s)
        drawEars(s)
        drawHead(s)
        drawFace(s)
    }
}

private fun DrawScope.drawTail(s: Float) {
    drawArc(
        color = FurShadeColor,
        startAngle = -70f,
        sweepAngle = 190f,
        useCenter = false,
        topLeft = Offset(0.66f * s, 0.52f * s),
        size = Size(0.26f * s, 0.32f * s),
        style = Stroke(width = 0.075f * s, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawBody(s: Float) {
    drawOval(
        color = FurColor,
        topLeft = Offset(0.12f * s, 0.52f * s),
        size = Size(0.72f * s, 0.40f * s),
    )
    // 前足
    listOf(0.35f, 0.52f).forEach { x ->
        drawOval(
            color = CreamColor,
            topLeft = Offset(x * s, 0.84f * s),
            size = Size(0.12f * s, 0.075f * s),
        )
    }
}

private fun DrawScope.drawEars(s: Float) {
    fun ear(mirror: Boolean, inner: Boolean) {
        fun x(v: Float) = (if (mirror) 1f - v else v) * s
        val points = if (inner) {
            listOf(0.27f to 0.27f, 0.295f to 0.15f, 0.39f to 0.22f)
        } else {
            listOf(0.21f to 0.32f, 0.26f to 0.07f, 0.45f to 0.20f)
        }
        val path = Path().apply {
            moveTo(x(points[0].first), points[0].second * s)
            lineTo(x(points[1].first), points[1].second * s)
            lineTo(x(points[2].first), points[2].second * s)
            close()
        }
        drawPath(path = path, color = if (inner) PinkColor else FurColor)
    }
    ear(mirror = false, inner = false)
    ear(mirror = true, inner = false)
    ear(mirror = false, inner = true)
    ear(mirror = true, inner = true)
}

private fun DrawScope.drawHead(s: Float) {
    drawOval(
        color = FurColor,
        topLeft = Offset(0.17f * s, 0.15f * s),
        size = Size(0.66f * s, 0.52f * s),
    )
    // おでこの模様
    listOf(0.44f, 0.50f, 0.56f).forEachIndexed { index, x ->
        val length = if (index == 1) 0.075f else 0.055f
        drawLine(
            color = FurShadeColor,
            start = Offset(x * s, 0.17f * s),
            end = Offset(x * s, (0.17f + length) * s),
            strokeWidth = 0.03f * s,
            cap = StrokeCap.Round,
        )
    }
    // 口元
    drawOval(
        color = CreamColor,
        topLeft = Offset(0.38f * s, 0.43f * s),
        size = Size(0.24f * s, 0.18f * s),
    )
}

private fun DrawScope.drawFace(s: Float) {
    val line = Stroke(width = 0.018f * s, cap = StrokeCap.Round)
    // うとうとした目
    listOf(0.30f, 0.59f).forEach { x ->
        drawArc(
            color = LineColor,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(x * s, 0.36f * s),
            size = Size(0.11f * s, 0.07f * s),
            style = line,
        )
    }
    // ほっぺ
    listOf(0.27f, 0.73f).forEach { x ->
        drawCircle(
            color = PinkColor.copy(alpha = 0.55f),
            radius = 0.04f * s,
            center = Offset(x * s, 0.50f * s),
        )
    }
    // 鼻
    drawOval(
        color = PinkColor,
        topLeft = Offset(0.48f * s, 0.455f * s),
        size = Size(0.04f * s, 0.028f * s),
    )
    // 口（ω）
    listOf(0.44f, 0.50f).forEach { x ->
        drawArc(
            color = LineColor,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(x * s, 0.475f * s),
            size = Size(0.06f * s, 0.05f * s),
            style = line,
        )
    }
    // ひげ
    listOf(false, true).forEach { mirror ->
        fun x(v: Float) = (if (mirror) 1f - v else v) * s
        listOf(0.47f to 0.45f, 0.52f to 0.535f).forEach { (startY, endY) ->
            drawLine(
                color = LineColor.copy(alpha = 0.7f),
                start = Offset(x(0.21f), startY * s),
                end = Offset(x(0.07f), endY * s),
                strokeWidth = 0.012f * s,
                cap = StrokeCap.Round,
            )
        }
    }
}
