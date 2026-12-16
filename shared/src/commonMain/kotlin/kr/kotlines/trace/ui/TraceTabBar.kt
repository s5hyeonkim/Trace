package kr.kotlines.trace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.unit.dp

/** 흰 바탕, 위 테두리, 높이 64와 아래 여백 4. 아이콘은 색만 바꾸고 채우지 않는다. */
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
        Row(Modifier.fillMaxWidth().height(64.dp)) {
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
        Box(Modifier.fillMaxWidth().height(4.dp))
    }
}
