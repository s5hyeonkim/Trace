package kr.kotlines.trace.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class TraceTypeScale(
    val display: TextStyle,
    val title1: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val body1: TextStyle,
    val body2: TextStyle,
    val body3: TextStyle,
    val caption1: TextStyle,
    val caption2: TextStyle,
    val micro: TextStyle,
    val hand1: TextStyle,
    val hand2: TextStyle,
    val handDisplay: TextStyle,
)

fun traceTypeScale(sans: FontFamily, hand: FontFamily): TraceTypeScale = TraceTypeScale(
    display = style(40, 48, FontWeight.ExtraBold, sans),
    title1 = style(24, 32, FontWeight.ExtraBold, sans),
    title2 = style(20, 28, FontWeight.ExtraBold, sans),
    title3 = style(16, 24, FontWeight.ExtraBold, sans),
    body1 = style(16, 26, FontWeight.Normal, sans),
    body2 = style(15, 24, FontWeight.Normal, sans),
    body3 = style(14, 22, FontWeight.Normal, sans),
    caption1 = style(13, 20, FontWeight.Normal, sans),
    caption2 = style(12, 16, FontWeight.Normal, sans),
    micro = style(11, 14, FontWeight.Normal, sans),
    hand1 = style(24, 32, FontWeight.Normal, hand),
    hand2 = style(20, 26, FontWeight.Normal, hand),
    handDisplay = style(30, 40, FontWeight.Normal, hand),
)

private fun style(size: Int, line: Int, weight: FontWeight, family: FontFamily) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
)

val LocalTraceType = staticCompositionLocalOf<TraceTypeScale> {
    error("TraceType is provided by TraceTheme")
}

object TraceType {
    val display: TextStyle @Composable get() = LocalTraceType.current.display
    val title1: TextStyle @Composable get() = LocalTraceType.current.title1
    val title2: TextStyle @Composable get() = LocalTraceType.current.title2
    val title3: TextStyle @Composable get() = LocalTraceType.current.title3
    val body1: TextStyle @Composable get() = LocalTraceType.current.body1
    val body2: TextStyle @Composable get() = LocalTraceType.current.body2
    val body3: TextStyle @Composable get() = LocalTraceType.current.body3
    val caption1: TextStyle @Composable get() = LocalTraceType.current.caption1
    val caption2: TextStyle @Composable get() = LocalTraceType.current.caption2
    val micro: TextStyle @Composable get() = LocalTraceType.current.micro
    val hand1: TextStyle @Composable get() = LocalTraceType.current.hand1
    val hand2: TextStyle @Composable get() = LocalTraceType.current.hand2
    val handDisplay: TextStyle @Composable get() = LocalTraceType.current.handDisplay
}
