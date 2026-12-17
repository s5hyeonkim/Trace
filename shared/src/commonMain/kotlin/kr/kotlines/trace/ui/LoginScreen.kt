package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import kr.kotlines.trace.resources.Res
import kr.kotlines.trace.resources.google_g
import org.jetbrains.compose.resources.painterResource

/** 로그인 화면에서 여는 문서. 문서 화면은 아직 없어 누르면 [LoginScreen]의 onOpenDocument만 부른다. */
enum class LegalDocument {
    Terms,
    Privacy,
    OverseasTransfer,
}

/** Baltic Sea 계열 머리 그라데이션: 진한 Baltic → 중간 → Baltic Sea. */
private val HeroGradient = listOf(Color(0xFF2D6A8F), Color(0xFF4A8DB8), Color(0xFF79B5D8))

/** 머리 위 "Trace!" 글자. Golden Mist를 아주 옅게 해 파란 바탕 위에서 읽히게 한다. */
private val HeroAccent = Color(0xFFF3EFD6)

/**
 * 시안 "로그인"(하늘).
 * 위쪽은 파란 그라데이션 머리(로고, 큰 문구, How와 Why 필, 풀이 길 무늬). 상태 표시줄 뒤까지 칠한다.
 * 아래쪽은 머리에 살짝 겹친 흰 동의 카드, 회사 로그인 버튼 3개, 만 14세 안내.
 */
@Composable
fun LoginScreen(
    ageConfirmed: Boolean,
    termsAccepted: Boolean,
    privacyAccepted: Boolean,
    overseasTransferConsent: Boolean,
    onAgeConfirmed: (Boolean) -> Unit,
    onTermsAccepted: (Boolean) -> Unit,
    onPrivacyAccepted: (Boolean) -> Unit,
    onOverseasTransferConsent: (Boolean) -> Unit,
    onProvider: (AuthProvider) -> Unit,
    onOpenDocument: (LegalDocument) -> Unit = {},
) {
    val canLogin = ageConfirmed && termsAccepted && privacyAccepted
    // 버튼은 회사 색 그대로 늘 켜 둔다. 필수 동의 없이 누르면 동의 카드를 강조하고 안내한다.
    var tried by remember { mutableStateOf(false) }
    val showConsentError = tried && !canLogin
    val signIn: (AuthProvider) -> Unit = { provider ->
        if (canLogin) onProvider(provider) else tried = true
    }

    Column(Modifier.fillMaxSize().background(TraceColors.background)) {
        Hero(Modifier.weight(1f).fillMaxWidth())
        // 동의 카드가 머리 아래쪽에 40 겹친다.
        Column(
            Modifier
                .fillMaxWidth()
                .offset(y = (-40).dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ConsentCard(
                ageConfirmed = ageConfirmed,
                termsAccepted = termsAccepted,
                privacyAccepted = privacyAccepted,
                overseasTransferConsent = overseasTransferConsent,
                onAgeConfirmed = onAgeConfirmed,
                onTermsAccepted = onTermsAccepted,
                onPrivacyAccepted = onPrivacyAccepted,
                onOverseasTransferConsent = onOverseasTransferConsent,
                onOpenDocument = onOpenDocument,
                showError = showConsentError,
            )
            if (showConsentError) {
                // 카드 안 체크 표시와 같은 선(왼쪽 16)에 맞춘다.
                Row(
                    Modifier
                        .padding(start = 16.dp, top = 2.dp, bottom = 2.dp)
                        .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    WarningMark(TraceColors.danger)
                    Text(
                        "필수 항목 3개에 동의해 주세요.",
                        style = TraceType.caption1,
                        fontWeight = FontWeight.Bold,
                        color = TraceColors.danger,
                    )
                }
            }
            SignInButton(
                text = "카카오 로그인",
                container = TraceColors.kakaoYellow,
                content = TraceColors.kakaoLabel,
                onClick = { signIn(AuthProvider.Kakao) },
            ) { Icon(SocialLogos.KakaoSymbol, contentDescription = null, tint = Color.Unspecified) }
            SignInButton(
                text = "Google로 계속하기",
                container = TraceColors.googleFill,
                content = TraceColors.googleLabel,
                border = TraceColors.googleBorder,
                onClick = { signIn(AuthProvider.Google) },
            ) {
                Image(
                    painterResource(Res.drawable.google_g),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
            SignInButton(
                text = "Apple로 계속하기",
                container = TraceColors.appleBlack,
                content = TraceColors.appleLabel,
                onClick = { signIn(AuthProvider.Apple) },
            ) { Icon(SocialLogos.AppleLogo, contentDescription = null, tint = Color.Unspecified) }
            Text(
                "Trace는 만 14세 이상만 가입할 수 있어요.",
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                style = TraceType.caption2,
                color = TraceColors.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Hero(modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(Brush.linearGradient(HeroGradient)),
    ) {
        PathMotif(Modifier.align(Alignment.TopEnd))
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 64.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TraceLogo(size = 32.dp, background = TraceColors.card, mark = TraceColors.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Trace",
                    style = TraceType.title1,
                    letterSpacing = (-0.03).em,
                    color = TraceColors.card,
                )
            }
            Text(
                buildAnnotatedString {
                    append("풀이 과정을\n")
                    withStyle(SpanStyle(color = HeroAccent)) { append("Trace!") }
                },
                modifier = Modifier.padding(top = 4.dp),
                style = TraceType.display,
                letterSpacing = (-0.02).em,
                color = TraceColors.card,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroPill("How", "어떻게 풀까?")
                HeroPill("Why", "왜 이렇게 풀까?")
            }
        }
    }
}

/** 파란 바탕 위 반투명 흰 필. */
@Composable
private fun HeroPill(key: String, text: String) {
    val shape = RoundedCornerShape(50)
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(key) }
            append(" ")
            append(text)
        },
        modifier = Modifier
            .clip(shape)
            .background(TraceColors.card.copy(alpha = 0.18f))
            .border(1.dp, TraceColors.card.copy(alpha = 0.35f), shape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = TraceType.body3,
        color = TraceColors.card,
    )
}

/**
 * 로고 속 꺾인 풀이 길과 끝점을 크게 키운 연한 흰 무늬. 장식이다.
 * 시안의 48 격자를 420 크기로 옮기고 오른쪽 밖으로 120 내보낸다.
 */
@Composable
private fun PathMotif(modifier: Modifier = Modifier) {
    val color = TraceColors.card.copy(alpha = 0.16f)
    Canvas(
        modifier
            .wrapContentSize(Alignment.TopEnd, unbounded = true)
            .offset(x = 120.dp, y = 10.dp)
            .requiredSize(420.dp),
    ) {
        val u = size.minDimension / 48f
        val path = Path().apply {
            moveTo(11f * u, 34f * u)
            lineTo(20f * u, 25f * u)
            lineTo(27f * u, 31f * u)
            lineTo(37f * u, 16f * u)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(color, radius = 3.2f * u, center = Offset(37f * u, 16f * u))
    }
}

/**
 * 흰 동의 카드. 맨 위 "모두 동의하기"가 네 항목을 한 번에 켜고 끈다(선택 항목 포함).
 * 항목마다 필수/선택 필, 문서는 오른쪽 "보기"로 연다.
 */
@Composable
private fun ConsentCard(
    ageConfirmed: Boolean,
    termsAccepted: Boolean,
    privacyAccepted: Boolean,
    overseasTransferConsent: Boolean,
    onAgeConfirmed: (Boolean) -> Unit,
    onTermsAccepted: (Boolean) -> Unit,
    onPrivacyAccepted: (Boolean) -> Unit,
    onOverseasTransferConsent: (Boolean) -> Unit,
    onOpenDocument: (LegalDocument) -> Unit,
    showError: Boolean,
) {
    val all = ageConfirmed && termsAccepted && privacyAccepted && overseasTransferConsent
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = TraceColors.primary.copy(alpha = 0.14f),
                spotColor = TraceColors.primary.copy(alpha = 0.14f),
            )
            .clip(shape)
            .background(TraceColors.card)
            .then(if (showError) Modifier.border(1.5.dp, TraceColors.danger, shape) else Modifier)
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 6.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .toggleable(value = all, role = Role.Checkbox) { on ->
                    onAgeConfirmed(on)
                    onTermsAccepted(on)
                    onPrivacyAccepted(on)
                    onOverseasTransferConsent(on)
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (all) TraceColors.primary else TraceColors.card)
                    .border(1.5.dp, if (all) TraceColors.primary else TraceColors.border, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center,
            ) {
                CheckMark(color = if (all) TraceColors.card else TraceColors.border, size = 16.dp)
            }
            Text("모두 동의하기", style = TraceType.body2, fontWeight = FontWeight.ExtraBold, color = TraceColors.textPrimary)
        }
        HorizontalDivider(color = TraceColors.divider)
        ConsentRow(ageConfirmed, onAgeConfirmed, required = true, label = "만 14세 이상이에요")
        ConsentRow(termsAccepted, onTermsAccepted, required = true, label = "이용약관 동의") {
            DocLink { onOpenDocument(LegalDocument.Terms) }
        }
        ConsentRow(privacyAccepted, onPrivacyAccepted, required = true, label = "개인정보 처리방침 동의") {
            DocLink { onOpenDocument(LegalDocument.Privacy) }
        }
        ConsentRow(overseasTransferConsent, onOverseasTransferConsent, required = false, label = "AI 기능을 위한 개인정보 국외 이전") {
            DocLink { onOpenDocument(LegalDocument.OverseasTransfer) }
        }
    }
}

/** 줄 왼쪽을 눌러 체크. 오른쪽 "보기"는 체크를 바꾸지 않고 문서만 연다. */
@Composable
private fun ConsentRow(
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    required: Boolean,
    label: String,
    links: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .heightIn(min = 44.dp)
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CheckMark(color = if (checked) TraceColors.primary else TraceColors.border, size = 20.dp)
            ConsentPill(required)
            Text(label, style = TraceType.body3, color = TraceColors.textPrimary)
        }
        Row(content = links)
    }
}

/** 필수는 연보라 바탕에 보라 글자, 선택은 연한 Baltic 바탕에 진한 Baltic 글자. */
@Composable
private fun ConsentPill(required: Boolean) {
    Text(
        if (required) "필수" else "선택",
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (required) TraceColors.wrongSoft else TraceColors.primarySoft)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        style = TraceType.micro,
        fontWeight = FontWeight.Bold,
        color = if (required) TraceColors.wrong else TraceColors.primaryDark,
    )
}

@Composable
private fun DocLink(onClick: () -> Unit) {
    val color = TraceColors.textMuted
    Row(
        Modifier
            .heightIn(min = 44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("보기", style = TraceType.caption1, color = color)
        Canvas(Modifier.size(14.dp)) {
            val u = size.minDimension / 24f
            val path = Path().apply {
                moveTo(9f * u, 6f * u)
                lineTo(15f * u, 12f * u)
                lineTo(9f * u, 18f * u)
            }
            drawPath(path, color, style = Stroke(2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** 경고 표시: 채운 동그라미 안에 흰 느낌표. 16 크기. */
@Composable
private fun WarningMark(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val u = size.minDimension / 24f
        drawCircle(color, radius = 11f * u)
        drawLine(Color.White, Offset(12f * u, 6.5f * u), Offset(12f * u, 13.5f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)
        drawCircle(Color.White, radius = 1.6f * u, center = Offset(12f * u, 17.5f * u))
    }
}

/** 체크 표시(채우지 않은 선). 24 격자. */
@Composable
private fun CheckMark(color: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val path = Path().apply {
            moveTo(6f * u, 12.5f * u)
            lineTo(10f * u, 16.5f * u)
            lineTo(18f * u, 7.5f * u)
        }
        drawPath(path, color, style = Stroke(2.4f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** 로고와 문구를 가운데에 나란히(간격 10). 높이 52, 모서리 14. 회사 색은 바꾸지 않는다. */
@Composable
private fun SignInButton(
    text: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    border: Color? = null,
    logo: @Composable () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(TraceButtonSize.Large.height.dp),
        shape = RoundedCornerShape(TraceButtonSize.Large.corner.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        border = border?.let { BorderStroke(1.dp, it) },
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
    ) {
        logo()
        Spacer(Modifier.width(10.dp))
        Text(text, style = TraceType.body1, fontWeight = FontWeight.Bold)
    }
}
