package kr.kotlines.trace.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 로고 심볼. 둥근 네모 위에 흰 직선 세 개로 이어진 풀이 길과 끝점.
 * 시안 "로고 규격"의 48 × 48 격자를 그대로 줄이고 늘린다.
 */
@Composable
fun TraceLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    background: Color = TraceColors.primary,
    mark: Color = TraceColors.card,
) {
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / 48f
        drawRoundRect(color = background, cornerRadius = CornerRadius(13.5f * unit))
        val path = Path().apply {
            moveTo(11f * unit, 34f * unit)
            lineTo(20f * unit, 25f * unit)
            lineTo(27f * unit, 31f * unit)
            lineTo(37f * unit, 16f * unit)
        }
        drawPath(
            path = path,
            color = mark,
            style = Stroke(width = 4f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(color = mark, radius = 4.5f * unit, center = Offset(37f * unit, 16f * unit))
    }
}
