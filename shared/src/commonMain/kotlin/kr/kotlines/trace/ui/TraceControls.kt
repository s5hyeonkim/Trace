package kr.kotlines.trace.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** L 52(모서리 14), M 44(12), S 36. 누르는 높이는 44 이상. */
enum class TraceButtonSize(val height: Int, val corner: Int) {
    Large(52, 14),
    Medium(44, 12),
    Small(36, 10),
}

@Composable
fun TraceButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: TraceButtonSize = TraceButtonSize.Medium,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = maxOf(size.height, 44).dp),
        shape = RoundedCornerShape(size.corner.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = TraceColors.primary,
            contentColor = TraceColors.card,
            disabledContainerColor = TraceColors.border,
            disabledContentColor = TraceColors.textMuted,
        ),
    ) {
        Text(text, style = TraceType.body2, fontWeight = FontWeight.Bold)
    }
}
