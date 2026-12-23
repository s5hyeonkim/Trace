package kr.kotlines.trace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 흰 바탕, 위 테두리, 탭 높이 64. 아이콘은 색만 바꾸고 채우지 않는다.
 * 아래는 기기 하단 높이(홈 인디케이터, 내비게이션 바)에 [TabBarBottomGap]을 더해 비운다.
 * Android만 8을 더하고, iOS는 기기 하단 높이만 비운다.
 */
@Composable
fun TraceTabBar(
    selected: TraceTab,
    onSelect: (TraceTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(TraceColors.card)
            .drawBehind {
                drawLine(
                    color = TraceColors.divider,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .height(64.dp),
        ) {
            TraceTab.entries.forEach { tab ->
                val active = tab == selected
                val color = if (active) TraceColors.textPrimary else TraceColors.textMuted
                Column(
                    Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        TraceIcons.forTab(tab),
                        contentDescription = tab.label,
                        modifier = Modifier.size(24.dp),
                        tint = color,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tab.label,
                        style = TraceType.micro,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = color,
                    )
                }
            }
        }
        val deviceBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Spacer(Modifier.fillMaxWidth().height(deviceBottom + TabBarBottomGap))
    }
}

/**
 * 탭 라벨과 기기 하단 바 사이에 더 두는 여백.
 * Android는 뒤로·홈 바(제스처 바, 버튼 3개) 위로 8을 더 띄우고, iOS는 홈 인디케이터 높이만 비우고 더하지 않는다.
 */
expect val TabBarBottomGap: Dp
