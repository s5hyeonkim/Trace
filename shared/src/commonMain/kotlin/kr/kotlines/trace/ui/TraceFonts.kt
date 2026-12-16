package kr.kotlines.trace.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kr.kotlines.trace.resources.Res
import kr.kotlines.trace.resources.nanum_pen_script
import kr.kotlines.trace.resources.noto_sans_kr_bold
import kr.kotlines.trace.resources.noto_sans_kr_extrabold
import kr.kotlines.trace.resources.noto_sans_kr_medium
import kr.kotlines.trace.resources.noto_sans_kr_regular
import org.jetbrains.compose.resources.Font

object TraceFonts {
    @Composable
    fun sans(): FontFamily = FontFamily(
        Font(Res.font.noto_sans_kr_regular, FontWeight.Normal),
        Font(Res.font.noto_sans_kr_medium, FontWeight.Medium),
        Font(Res.font.noto_sans_kr_bold, FontWeight.Bold),
        Font(Res.font.noto_sans_kr_extrabold, FontWeight.ExtraBold),
    )

    @Composable
    fun hand(): FontFamily = FontFamily(
        Font(Res.font.nanum_pen_script, FontWeight.Normal),
    )
}
