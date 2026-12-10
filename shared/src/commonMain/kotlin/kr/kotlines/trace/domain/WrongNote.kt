package kr.kotlines.trace.domain

/**
 * 사용자 오답 한 행. 반·숙제·좌석 id는 없다.
 * [recordedAt]은 epoch millis.
 */
data class WrongNote(
    val id: String,
    val userId: String?,
    val questionId: String,
    val problemTypeId: String?,
    val recordedAt: Long,
)

/** 목록에 보이는 문항 식별과 정답 번호. 해설은 담지 않는다. */
data class WrongNoteEntry(
    val note: WrongNote,
    val title: String,
    val answerNumber: Int?,
)
