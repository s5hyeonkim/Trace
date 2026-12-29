package kr.kotlines.trace.data

import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.SubjectCatalog

interface QuestionRepository {
    fun questionsFor(subjectId: String, unitId: String? = null): List<Question>
    fun findById(id: String): Question?
}

class InMemoryQuestionRepository(
    private val questions: List<Question>,
) : QuestionRepository {
    override fun questionsFor(subjectId: String, unitId: String?): List<Question> {
        val unitOrder = SubjectCatalog.find(subjectId)?.units?.map { it.id }.orEmpty()
        return questions.filter { it.subjectId == subjectId && (unitId == null || it.unitId == unitId) }
            .sortedWith(
                compareBy(
                    { question ->
                        val index = unitOrder.indexOf(question.unitId)
                        if (index == -1) unitOrder.size else index
                    },
                    { it.number },
                ),
            )
    }

    override fun findById(id: String): Question? = questions.firstOrNull { it.id == id }
}
