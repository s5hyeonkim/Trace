package kr.kotlines.trace.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TraceScheme = lightColorScheme(
    primary = TraceColors.primary,
    onPrimary = TraceColors.card,
    primaryContainer = TraceColors.primarySoft,
    onPrimaryContainer = TraceColors.primaryDark,
    secondary = TraceColors.primary,
    onSecondary = TraceColors.card,
    background = TraceColors.background,
    onBackground = TraceColors.textPrimary,
    surface = TraceColors.background,
    onSurface = TraceColors.textPrimary,
    surfaceVariant = TraceColors.card,
    onSurfaceVariant = TraceColors.textSecondary,
    surfaceContainer = TraceColors.card,
    surfaceContainerHigh = TraceColors.card,
    surfaceContainerHighest = TraceColors.card,
    surfaceContainerLow = TraceColors.card,
    surfaceContainerLowest = TraceColors.card,
    outline = TraceColors.border,
    outlineVariant = TraceColors.divider,
    error = TraceColors.wrong,
    onError = TraceColors.card,
    errorContainer = TraceColors.wrongSoft,
    onErrorContainer = TraceColors.wrong,
    inverseSurface = TraceColors.cardDark,
    inverseOnSurface = TraceColors.card,
)

@Composable
fun TraceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TraceScheme, content = content)
}
