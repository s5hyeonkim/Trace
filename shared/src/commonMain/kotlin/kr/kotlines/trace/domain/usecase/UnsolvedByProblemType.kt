package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.domain.LearningStats
import kr.kotlines.trace.domain.QuestionTypeRef
import kr.kotlines.trace.domain.TypeUnsolvedCount

/** 고른 유형마다 공개 문항 중 아직 안 푼 수. 틀린 문항은 푼 것으로 센다. */
class UnsolvedByProblemType(
    private val catalog: CatalogQuestionRepository,
    private val states: StudentProblemStateRepository,
) {
    suspend operator fun invoke(subjectId: String, problemTypeIds: List<String>): List<TypeUnsolvedCount> {
        val questions = catalog.publicQuestions(subjectId, null).map {
            QuestionTypeRef(it.id, it.problemTypeId)
        }
        return LearningStats.unsolvedByType(questions, states.attemptedQuestionIds(), problemTypeIds)
    }
}
