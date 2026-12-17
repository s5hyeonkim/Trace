package kr.kotlines.trace.admin.math

/**
 * 해설 작성도구 키보드 모드의 자동 변환 규칙 (디자인 Author 보드와 동일).
 * 화면 렌더(위첨자·아래첨자·분수)는 :shared ui/math 의 MathText 몫이고, 여기서는 입력 문자열 치환과 순환 키만 다룬다.
 */
object MathAutoConvert {

    /** 긴 토큰부터 치환해야 `<=` 가 `<` 보다 먼저 잡힌다. */
    private val replacements: List<Pair<String, String>> = listOf(
        "root4" to "∜",
        "root5" to "⁵√",
        "sqrt" to "√",
        "cbrt" to "∛",
        "inf" to "∞",
        "pi" to "π",
        "<=" to "≤",
        ">=" to "≥",
        "->" to "→",
        "*" to "×",
        "'" to "′",
    )

    fun convert(raw: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < raw.length) {
            val hit = replacements.firstOrNull { (from, _) -> raw.startsWith(from, i) && !isInsideWord(raw, i, from) }
            if (hit != null) {
                out.append(hit.second)
                i += hit.first.length
            } else {
                out.append(raw[i])
                i += 1
            }
        }
        return out.toString()
    }

    /** `pi`, `inf` 같은 글자 토큰은 앞뒤가 영문자면 변환하지 않는다 (예: `spin`, `info`). */
    private fun isInsideWord(raw: String, at: Int, token: String): Boolean {
        if (!token.first().isLetter()) return false
        val before = raw.getOrNull(at - 1)
        val after = raw.getOrNull(at + token.length)
        return (before?.isLetter() == true) || (after?.isLetter() == true)
    }

    /** 같은 키를 다시 누르면 다음 값으로 순환 (≤↔<, ≥↔>, √→∛→∜→⁵√, sin→cos→tan). */
    private val cycles: List<List<String>> = listOf(
        listOf("≤", "<"),
        listOf("≥", ">"),
        listOf("√", "∛", "∜", "⁵√"),
        listOf("sin", "cos", "tan"),
    )

    /** [current] 가 순환 키 값이면 다음 값을, 아니면 null 을 돌려준다. */
    fun nextInCycle(current: String): String? {
        val cycle = cycles.firstOrNull { current in it } ?: return null
        return cycle[(cycle.indexOf(current) + 1) % cycle.size]
    }

    /** 키캡 오른쪽 아래에 흐리게 표시할 힌트. */
    fun cycleHint(key: String): String? = when (key) {
        "≤" -> "<"
        "≥" -> ">"
        "√" -> "ⁿ√"
        "sin" -> "cos"
        else -> null
    }
}
