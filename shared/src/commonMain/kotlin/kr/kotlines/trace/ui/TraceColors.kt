package kr.kotlines.trace.ui

import androidx.compose.ui.graphics.Color

/** Light & Shadow. HEX는 [docs/color.md]. 화면 파일은 이 토큰만 쓴다. */
object TraceColors {
    val cloudDancer = Color(0xFFF0EEE9)
    val veiledVista = Color(0xFFC7E2C8)
    val balticSea = Color(0xFF79B5D8)
    val goldenMist = Color(0xFFD5CD94)
    val quietViolet = Color(0xFFA693AC)
    val cloudCover = Color(0xFF999393)
    val hematite = Color(0xFF756F6A)
    val blueFusion = Color(0xFF496275)

    val textPrimary = Color(0xFF3D3936)
    val textSecondary = Color(0xFF5F5A56)
    val textMuted = Color(0xFF6E6864)

    val background = Color(0xFFF0EEE9)
    val card = Color(0xFFFFFFFF)
    val note = Color(0xFFFAF8F1)
    val noteLine = Color(0xFFE5E1D6)

    val border = Color(0xFFD6D2CC)
    val divider = Color(0xFFE7E4DE)

    val primary = Color(0xFF2D6A8F)
    val primaryDark = Color(0xFF245677)
    val primarySoft = Color(0xFFE3F0F7)
    val chart = Color(0xFF79B5D8)
    val cardDark = Color(0xFF496275)
    val highlight = Color(0xFFD5CD94)

    val correct = Color(0xFF3E6A4C)
    val correctFill = Color(0xFFC7E2C8)
    val correctSoft = Color(0xFFE3EFE3)

    val wrong = Color(0xFF6E5876)
    val wrongFill = Color(0xFFD2CAD1)
    val wrongSoft = Color(0xFFEFEAF0)

    val warning = Color(0xFF6E6128)
    val warningSoft = Color(0xFFF3EFD6)

    // 경고. 필수 항목을 빠뜨렸을 때처럼 바로 고쳐야 하는 안내에만 쓴다. 화면 바탕 위 4.6 : 1.
    val danger = Color(0xFFB8433A)

    /** 로그인 버튼만 쓰는 회사 색. 앱 팔레트와 따로 둔다. */
    val kakaoYellow = Color(0xFFFEE500)
    val kakaoSymbol = Color(0xFF000000)
    /** 카카오 로그인 가이드: 레이블은 #000000 85%. */
    val kakaoLabel = Color(0xD9000000)
    val appleBlack = Color(0xFF000000)
    val appleLabel = Color(0xFFFFFFFF)
    val googleFill = Color(0xFFFFFFFF)
    val googleLabel = Color(0xFF1F1F1F)
    val googleBorder = Color(0xFF747775)
}
