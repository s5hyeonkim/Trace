package kr.kotlines.trace.data

import kotlinx.serialization.json.Json
import kr.kotlines.trace.domain.ExamQuestionRef
import kr.kotlines.trace.domain.ExamType

object ExamRefLoader {
    private val json = Json {
        ignoreUnknownKeys = false
        prettyPrint = true
    }

    fun decode(text: String): List<ExamQuestionRef> = json.decodeFromString(text)

    fun encode(refs: List<ExamQuestionRef>): String = json.encodeToString(refs)
}

interface ExamRefRepository {
    fun all(): List<ExamQuestionRef>
    fun sessions(): List<ExamSession>
    fun refsIn(session: ExamSession, subjectId: String): List<ExamQuestionRef>
    fun findById(id: String): ExamQuestionRef?
}

data class ExamSession(val year: Int, val examType: ExamType) {
    val label: String get() = "${year}학년도 ${examType.label}"
}

class InMemoryExamRefRepository(private val refs: List<ExamQuestionRef>) : ExamRefRepository {
    override fun all(): List<ExamQuestionRef> = refs

    override fun sessions(): List<ExamSession> =
        refs.map { ExamSession(it.year, it.examType) }.distinct()
            .sortedWith(compareByDescending<ExamSession> { it.year }.thenBy { it.examType.ordinal })

    override fun refsIn(session: ExamSession, subjectId: String): List<ExamQuestionRef> =
        refs.filter { it.year == session.year && it.examType == session.examType && it.subjectId == subjectId }
            .sortedBy { it.number }

    override fun findById(id: String): ExamQuestionRef? = refs.firstOrNull { it.id == id }
}
