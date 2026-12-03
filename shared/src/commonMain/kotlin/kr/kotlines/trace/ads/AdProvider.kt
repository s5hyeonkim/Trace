package kr.kotlines.trace.ads

enum class AdPlacement { SUBJECT_LIST_BANNER, RESULT_INTERSTITIAL }

/**
 * 광고 연동 인터페이스. 실제 AdMob SDK 연동은 하지 않으며 플랫폼별 구현은 TODO.
 */
interface AdProvider {
    fun isReady(placement: AdPlacement): Boolean
    fun show(placement: AdPlacement)
}

object NoOpAdProvider : AdProvider {
    override fun isReady(placement: AdPlacement): Boolean = false
    override fun show(placement: AdPlacement) = Unit
}
