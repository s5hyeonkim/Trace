package kr.kotlines.trace.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontWeight

private val TraceScheme = lightColorScheme(
    primary = TraceColors.primary,
    onPrimary = TraceColors.card,
    primaryContainer = TraceColors.primarySoft,
    onPrimaryContainer = TraceColors.primaryDark,
    secondary = TraceColors.chart,
    onSecondary = TraceColors.textPrimary,
    background = TraceColors.background,
    onBackground = TraceColors.textPrimary,
    surface = TraceColors.card,
    onSurface = TraceColors.textPrimary,
    surfaceVariant = TraceColors.note,
    onSurfaceVariant = TraceColors.textSecondary,
    surfaceContainer = TraceColors.card,
    surfaceContainerHigh = TraceColors.card,
    surfaceContainerHighest = TraceColors.card,
    surfaceContainerLow = TraceColors.background,
    surfaceContainerLowest = TraceColors.background,
    outline = TraceColors.border,
    outlineVariant = TraceColors.divider,
    error = TraceColors.wrong,
    onError = TraceColors.card,
)

@Composable
fun TraceTheme(content: @Composable () -> Unit) {
    val type = traceTypeScale(TraceFonts.sans(), TraceFonts.hand())
    CompositionLocalProvider(LocalTraceType provides type) {
        MaterialTheme(
            colorScheme = TraceScheme,
            typography = Typography(
                displayLarge = type.display,
                headlineLarge = type.title1,
                headlineMedium = type.title2,
                headlineSmall = type.title3,
                titleLarge = type.title2,
                titleMedium = type.title3,
                titleSmall = type.body1.copy(fontWeight = FontWeight.ExtraBold),
                bodyLarge = type.body1,
                bodyMedium = type.body2,
                bodySmall = type.body3,
                labelLarge = type.caption1,
                labelMedium = type.caption2,
                labelSmall = type.micro,
            ),
            content = content,
        )
    }
}
