package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.domain.Question

/** 같은 기반 문제에서 나온 다른 문항. 자기 자신은 빼다. */
class ListTwinQuestions(
    private val questions: CatalogQuestionRepository,
) {
    suspend operator fun invoke(questionId: String): List<Question> = questions.twinsOf(questionId)
}
