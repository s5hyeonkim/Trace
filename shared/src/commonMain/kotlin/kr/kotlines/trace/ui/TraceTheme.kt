package kr.kotlines.trace.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TraceScheme = lightColorScheme(
    primary = TraceColors.prime,
    onPrimary = TraceColors.surface,
    primaryContainer = TraceColors.prime,
    onPrimaryContainer = TraceColors.surface,
    secondary = TraceColors.prime,
    onSecondary = TraceColors.surface,
    background = TraceColors.surface,
    onBackground = TraceColors.ink,
    surface = TraceColors.surface,
    onSurface = TraceColors.ink,
    surfaceVariant = TraceColors.surface,
    onSurfaceVariant = TraceColors.ink,
    surfaceContainer = TraceColors.surface,
    surfaceContainerHigh = TraceColors.surface,
    surfaceContainerHighest = TraceColors.surface,
    surfaceContainerLow = TraceColors.surface,
    surfaceContainerLowest = TraceColors.surface,
    outline = TraceColors.line,
    outlineVariant = TraceColors.line,
    error = TraceColors.prime,
    onError = TraceColors.surface,
    inverseSurface = TraceColors.prime,
    inverseOnSurface = TraceColors.surface,
)

@Composable
fun TraceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TraceScheme, content = content)
}
