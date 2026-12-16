package kr.kotlines.trace.ui

import androidx.compose.ui.graphics.Color

/**
 * PANTONE Light & Shadow 팔레트와 쓰임별 색. 기준은 [docs/color.md].
 * 화면 파일은 쓰임별 이름(textPrimary, primary, correct 등)만 쓴다.
 */
object TraceColors {
    // 팔레트 8색
    val cloudDancer = Color(0xFFF0EEE9)
    val veiledVista = Color(0xFFC7E2C8)
    val balticSea = Color(0xFF79B5D8)
    val goldenMist = Color(0xFFD5CD94)
    val quietViolet = Color(0xFFA693AC)
    val cloudCover = Color(0xFF999393)
    val hematite = Color(0xFF756F6A)
    val blueFusion = Color(0xFF496275)

    // 글자. 화면 바탕과 흰 카드 위에서 4.5 : 1 이상.
    val textPrimary = Color(0xFF3D3936)
    val textSecondary = Color(0xFF5F5A56)
    val textMuted = Color(0xFF6E6864)

    // 바탕
    val background = cloudDancer
    val card = Color(0xFFFFFFFF)
    val note = Color(0xFFFAF8F1)
    val noteLine = Color(0xFFE5E1D6)

    // 선
    val border = Color(0xFFD6D2CC)
    val divider = Color(0xFFE7E4DE)

    // 강조. Baltic Sea 그대로는 흰 글자와 2.2 : 1이라 진하게 만든 색을 쓴다.
    val primary = Color(0xFF2D6A8F)
    val primaryDark = Color(0xFF245677)
    val primarySoft = Color(0xFFE3F0F7)
    val chart = balticSea
    val cardDark = blueFusion
    val highlight = goldenMist

    // 정답
    val correct = Color(0xFF3E6A4C)
    val correctFill = veiledVista
    val correctSoft = Color(0xFFE3EFE3)

    // 오답. wrongFill은 Quiet Violet 40% + Cloud Dancer 60%.
    val wrong = Color(0xFF6E5876)
    val wrongFill = Color(0xFFD2CAD1)
    val wrongSoft = Color(0xFFEFEAF0)

    // 주의
    val warning = Color(0xFF6E6128)
    val warningSoft = Color(0xFFF3EFD6)
}
