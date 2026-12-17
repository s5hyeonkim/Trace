package kr.kotlines.trace.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 높이 56(상태 표시줄 아래), 좌우 칸 72. Android와 iOS가 같다.
 * 뒤로 버튼은 44 × 44. 제목은 16/22 800 가운데. 부제 12/16는 선택.
 * 오른쪽은 작은 라벨 또는 북마크 중 하나다. 북마크가 있으면 라벨은 숨긴다.
 * 상태 표시줄과 카메라 높이만큼 위로 늘어난다(시안 "공통 · 안전 영역").
 */
@Composable
fun TraceTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    bookmarked: Boolean = false,
    onBookmark: (() -> Unit)? = null,
) {
    Box(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .height(56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.align(Alignment.CenterStart).width(72.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(44.dp).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    TraceIcons.Back,
                    contentDescription = "뒤로",
                    modifier = Modifier.size(24.dp),
                    tint = TraceColors.textPrimary,
                )
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title,
                color = TraceColors.textPrimary,
                fontFamily = TraceType.title3.fontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = TraceType.caption2,
                    color = TraceColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Box(Modifier.align(Alignment.CenterEnd).width(72.dp), contentAlignment = Alignment.Center) {
            if (onBookmark != null) {
                Box(
                    Modifier.size(44.dp).clickable(onClick = onBookmark),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        TraceIcons.Bookmark,
                        contentDescription = "북마크",
                        modifier = Modifier.size(24.dp),
                        tint = if (bookmarked) TraceColors.primary else TraceColors.textMuted,
                    )
                }
            } else if (actionLabel != null) {
                Text(
                    actionLabel,
                    style = TraceType.caption2,
                    color = TraceColors.textSecondary,
                    modifier = if (onAction != null) Modifier.clickable(onClick = onAction) else Modifier,
                    maxLines = 1,
                )
            }
        }
    }
}
