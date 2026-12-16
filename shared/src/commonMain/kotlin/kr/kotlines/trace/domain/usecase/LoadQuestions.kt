package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.domain.Question

/** 연습 목록은 `CONTENT_PUBLIC`만 연다. */
class LoadQuestions(
    private val questions: CatalogQuestionRepository,
) {
    suspend operator fun invoke(subjectId: String, unitId: String? = null): List<Question> =
        questions.publicQuestions(subjectId, unitId)
}
