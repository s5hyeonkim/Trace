package kr.kotlines.trace.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily

/** 글꼴 파일은 #54에서 넣는다. 그 전까지 시스템 글꼴. */
object TraceFonts {
    @Composable
    fun sans(): FontFamily = FontFamily.Default

    @Composable
    fun hand(): FontFamily = FontFamily.Cursive
}
