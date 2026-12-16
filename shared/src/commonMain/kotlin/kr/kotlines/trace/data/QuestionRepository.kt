package kr.kotlines.trace.data

import kr.kotlines.trace.domain.Question

interface QuestionRepository {
    fun questionsFor(subjectId: String, unitId: String? = null): List<Question>
    fun findById(id: String): Question?
}

class InMemoryQuestionRepository(
    private val questions: List<Question>,
) : QuestionRepository {
    override fun questionsFor(subjectId: String, unitId: String?): List<Question> =
        questions.filter { it.subjectId == subjectId && (unitId == null || it.unitId == unitId) }
            .sortedWith(compareBy({ it.subunitId }, { it.number }))

    override fun findById(id: String): Question? = questions.firstOrNull { it.id == id }
}
