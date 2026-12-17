package kr.kotlines.trace.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kr.kotlines.trace.resources.Res
import kr.kotlines.trace.resources.google_g
import org.jetbrains.compose.resources.painterResource

/** 로그인 화면에서 여는 문서. 문서 화면은 아직 없어 누르면 [LoginScreen]의 onOpenDocument만 부른다. */
enum class LegalDocument {
    Terms,
    Privacy,
    OverseasTransfer,
}

/** 시안 "로그인". 위쪽은 로고, 큰 문구, How와 Why, 뒤에 풀이 길 무늬. 아래쪽은 동의 3개와 로그인 버튼 3개. */
@Composable
fun LoginScreen(
    ageConfirmed: Boolean,
    termsAccepted: Boolean,
    overseasTransferConsent: Boolean,
    onAgeConfirmed: (Boolean) -> Unit,
    onTermsAccepted: (Boolean) -> Unit,
    onOverseasTransferConsent: (Boolean) -> Unit,
    onProvider: (AuthProvider) -> Unit,
    onOpenDocument: (LegalDocument) -> Unit = {},
) {
    val canLogin = ageConfirmed && termsAccepted
    // 버튼은 회사 색 그대로 늘 켜 둔다. 필수 동의 없이 누르면 동의 묶음을 강조하고 안내한다.
    var tried by remember { mutableStateOf(false) }
    val showConsentError = tried && !canLogin
    val signIn: (AuthProvider) -> Unit = { provider ->
        if (canLogin) onProvider(provider) else tried = true
    }
    // 위아래 여백은 Scaffold가 넣는 안전 영역(상태 표시줄, 카메라, 홈 바, 내비게이션 바) 위에 더한다.
    Scaffold(containerColor = TraceColors.card) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            PathMotif()
            Column(Modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, bottom = 16.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(top = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TraceLogo(size = 32.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Trace",
                            style = TraceType.title1,
                            letterSpacing = (-0.03).em,
                            color = TraceColors.textPrimary,
                        )
                    }
                    Text(
                        buildAnnotatedString {
                            append("풀이 과정을\n")
                            withStyle(SpanStyle(color = TraceColors.primary)) { append("Trace!") }
                        },
                        style = TraceType.display,
                        letterSpacing = (-0.02).em,
                        color = TraceColors.textPrimary,
                    )
                    Text(
                        buildAnnotatedString {
                            val key = SpanStyle(color = TraceColors.primary, fontWeight = FontWeight.Bold)
                            withStyle(key) { append("How") }
                            append(" 어떻게 풀까?\n")
                            withStyle(key) { append("Why") }
                            append(" 왜 이렇게 풀까?")
                        },
                        style = TraceType.body1,
                        color = TraceColors.textSecondary,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConsentBox(
                        ageConfirmed = ageConfirmed,
                        termsAccepted = termsAccepted,
                        overseasTransferConsent = overseasTransferConsent,
                        onAgeConfirmed = onAgeConfirmed,
                        onTermsAccepted = onTermsAccepted,
                        onOverseasTransferConsent = onOverseasTransferConsent,
                        onOpenDocument = onOpenDocument,
                        showError = showConsentError,
                    )
                    if (showConsentError) {
                        Text(
                            "필수 항목 2개에 동의해 주세요.",
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            style = TraceType.caption1,
                            fontWeight = FontWeight.Bold,
                            color = TraceColors.wrong,
                        )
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
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        style = TraceType.caption2,
                        color = TraceColors.textMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * 로고 속 꺾인 풀이 길과 끝점을 10배로 키워 아주 연하게 깐 배경 무늬. 장식이다.
 * 시안의 48 격자를 480 크기로 그대로 옮긴다.
 */
@Composable
private fun PathMotif() {
    val color = TraceColors.primarySoft
    Canvas(
        Modifier
            .wrapContentSize(Alignment.TopStart, unbounded = true)
            .offset(x = (-36).dp, y = (-16).dp)
            .requiredSize(480.dp),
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
            style = Stroke(width = 3.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(color, radius = 3.4f * u, center = Offset(37f * u, 16f * u))
    }
}

@Composable
private fun ConsentBox(
    ageConfirmed: Boolean,
    termsAccepted: Boolean,
    overseasTransferConsent: Boolean,
    onAgeConfirmed: (Boolean) -> Unit,
    onTermsAccepted: (Boolean) -> Unit,
    onOverseasTransferConsent: (Boolean) -> Unit,
    onOpenDocument: (LegalDocument) -> Unit,
    showError: Boolean,
) {
    val link = TextLinkStyles(
        style = SpanStyle(color = TraceColors.primary, textDecoration = TextDecoration.Underline),
    )
    fun AnnotatedString.Builder.doc(text: String, document: LegalDocument) {
        withLink(LinkAnnotation.Clickable(document.name, link) { onOpenDocument(document) }) { append(text) }
    }
    val required = SpanStyle(color = TraceColors.wrong)
    val optional = SpanStyle(color = TraceColors.textMuted)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TraceColors.background)
            .then(
                if (showError) Modifier.border(1.5.dp, TraceColors.wrong, RoundedCornerShape(14.dp)) else Modifier,
            )
            .padding(horizontal = 14.dp, vertical = 4.dp),
    ) {
        ConsentRow(
            checked = ageConfirmed,
            onChange = onAgeConfirmed,
            label = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("만 14세 이상입니다") }
                append(" ")
                withStyle(required) { append("(필수)") }
            },
        )
        HorizontalDivider(color = TraceColors.border)
        ConsentRow(
            checked = termsAccepted,
            onChange = onTermsAccepted,
            label = buildAnnotatedString {
                doc("이용약관", LegalDocument.Terms)
                append("과 ")
                doc("개인정보 처리방침", LegalDocument.Privacy)
                append(" 동의 ")
                withStyle(required) { append("(필수)") }
            },
        )
        HorizontalDivider(color = TraceColors.border)
        ConsentRow(
            checked = overseasTransferConsent,
            onChange = onOverseasTransferConsent,
            label = buildAnnotatedString {
                append("AI 기능을 위한 ")
                doc("개인정보 국외 이전", LegalDocument.OverseasTransfer)
                append(" 동의 ")
                withStyle(optional) { append("(선택)") }
            },
        )
    }
}

/** 줄 전체를 눌러도 체크가 바뀐다. 문서 링크를 누르면 체크는 그대로 두고 문서만 연다. */
@Composable
private fun ConsentRow(
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    label: AnnotatedString,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = TraceColors.primary,
                    uncheckedColor = TraceColors.textMuted,
                    checkmarkColor = TraceColors.card,
                ),
            )
        }
        Text(label, style = TraceType.body3, color = TraceColors.textPrimary)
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
