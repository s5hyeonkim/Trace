package kr.kotlines.trace.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** 24 격자 선 아이콘. 끝은 둥글고 채우지 않는다. */
object TraceIcons {
    val Home = icon("Home") {
        moveTo(4f, 11f)
        lineTo(12f, 4f)
        lineTo(20f, 11f)
        moveTo(7f, 10f)
        lineTo(7f, 20f)
        lineTo(17f, 20f)
        lineTo(17f, 10f)
    }

    val Exam = icon("Exam") {
        moveTo(7f, 3.5f)
        lineTo(14.5f, 3.5f)
        lineTo(18.5f, 7.5f)
        lineTo(18.5f, 20.5f)
        lineTo(7f, 20.5f)
        close()
        moveTo(14.5f, 3.5f)
        lineTo(14.5f, 7.5f)
        lineTo(18.5f, 7.5f)
        moveTo(10f, 12f)
        lineTo(15.5f, 12f)
        moveTo(10f, 16f)
        lineTo(15.5f, 16f)
    }

    val Ai = icon("Ai") {
        moveTo(12f, 3.5f)
        lineTo(13.1f, 9.2f)
        lineTo(19f, 12f)
        lineTo(13.1f, 14.8f)
        lineTo(12f, 20.5f)
        lineTo(10.9f, 14.8f)
        lineTo(5f, 12f)
        lineTo(10.9f, 9.2f)
        close()
        moveTo(18.2f, 4.2f)
        lineTo(18.2f, 6.8f)
        moveTo(16.9f, 5.5f)
        lineTo(19.5f, 5.5f)
    }

    val WrongNotes = icon("WrongNotes") {
        moveTo(7f, 4f)
        lineTo(17f, 4f)
        lineTo(17f, 20f)
        lineTo(7f, 20f)
        close()
        moveTo(10f, 9f)
        lineTo(14f, 9f)
        moveTo(10f, 13f)
        lineTo(14f, 13f)
        moveTo(10f, 17f)
        lineTo(13f, 17f)
    }

    val My = icon("My") {
        moveTo(12f, 5f)
        curveTo(14.2f, 5f, 16f, 6.8f, 16f, 9f)
        curveTo(16f, 11.2f, 14.2f, 13f, 12f, 13f)
        curveTo(9.8f, 13f, 8f, 11.2f, 8f, 9f)
        curveTo(8f, 6.8f, 9.8f, 5f, 12f, 5f)
        close()
        moveTo(6f, 19.5f)
        curveTo(6.8f, 15.8f, 8.8f, 14.2f, 12f, 14.2f)
        curveTo(15.2f, 14.2f, 17.2f, 15.8f, 18f, 19.5f)
    }

    val Back = icon("Back") {
        moveTo(14.5f, 5.5f)
        lineTo(8.5f, 12f)
        lineTo(14.5f, 18.5f)
    }

    val Bookmark = icon("Bookmark") {
        moveTo(7f, 4f)
        lineTo(17f, 4f)
        lineTo(17f, 20f)
        lineTo(12f, 15.5f)
        lineTo(7f, 20f)
        close()
    }

    fun forTab(tab: TraceTab): ImageVector = when (tab) {
        TraceTab.Home -> Home
        TraceTab.Exam -> Exam
        TraceTab.Ai -> Ai
        TraceTab.WrongNotes -> WrongNotes
        TraceTab.My -> My
    }
}

private fun icon(name: String, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()
