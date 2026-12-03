package kr.kotlines.trace

import kr.kotlines.trace.data.ExamRefLoader
import kr.kotlines.trace.data.InMemoryExamRefRepository
import kr.kotlines.trace.data.InMemoryQuestionRepository
import kr.kotlines.trace.data.InMemoryWrongNoteStore
import kr.kotlines.trace.data.QuestionLoader
import kr.kotlines.trace.data.SampleExamRefs
import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.ExamGradeOutcome
import kr.kotlines.trace.domain.ExamQuestionRef
import kr.kotlines.trace.domain.ExamType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kr.kotlines.trace.domain.SubjectCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DomainTest {
    @Test
    fun catalogHasOnlyMathUnitsFilled() {
        assertEquals(listOf("대수", "미적분Ⅰ"), SubjectCatalog.math.units.map { it.name })
        assertFalse(SubjectCatalog.korean.isAvailable)
        assertFalse(SubjectCatalog.english.isAvailable)
    }

    @Test
    fun gradingMatchesAnswerIndex() {
        val q = SampleQuestions.all.first()
        assertTrue(q.grade(q.answerIndex).isCorrect)
        assertFalse(q.grade((q.answerIndex + 1) % q.choices.size).isCorrect)
    }

    @Test
    fun jsonRoundTrip() {
        val decoded = QuestionLoader.decode(QuestionLoader.encode(SampleQuestions.all))
        assertEquals(SampleQuestions.all, decoded)
    }

    @Test
    fun repositoryFiltersByUnit() {
        val repo = InMemoryQuestionRepository(SampleQuestions.all)
        assertEquals(1, repo.questionsFor(SubjectCatalog.MATH, SubjectCatalog.MATH_ALGEBRA).size)
        assertEquals(2, repo.questionsFor(SubjectCatalog.MATH).size)
        assertTrue(repo.questionsFor(SubjectCatalog.KOREAN).isEmpty())
    }

    @Test
    fun wrongNoteTracksIncorrectAndClearsOnCorrect() {
        val store = InMemoryWrongNoteStore()
        val q = SampleQuestions.all.first()
        store.record(q.grade((q.answerIndex + 1) % q.choices.size))
        assertEquals(listOf(q.id), store.wrongQuestionIds())
        store.record(q.grade(q.answerIndex))
        assertTrue(store.wrongQuestionIds().isEmpty())
    }

    private val gradable = ExamQuestionRef(
        year = 2026, examType = ExamType.SUNEUNG, subjectId = SubjectCatalog.MATH,
        number = 3, answerNumber = 4, explanation = "자체 해설",
    )

    @Test
    fun examRefGradesCorrectAndWrong() {
        val ok = assertIs<ExamGradeOutcome.Graded>(gradable.grade(4))
        assertTrue(ok.result.isCorrect)
        val bad = assertIs<ExamGradeOutcome.Graded>(gradable.grade(2))
        assertFalse(bad.result.isCorrect)
        assertEquals(3, bad.result.correctIndex)
        assertEquals(gradable.id, bad.result.questionId)
    }

    @Test
    fun examRefWithoutAnswerIsNotGradable() {
        SampleExamRefs.all.forEach {
            assertEquals(null, it.answerNumber)
            assertEquals(null, it.officialUrl)
            assertEquals(ExamGradeOutcome.AnswerNotEntered, it.grade(1))
        }
    }

    @Test
    fun examRefWrongNoteRoundTrip() {
        val store = InMemoryWrongNoteStore()
        val repo = InMemoryExamRefRepository(listOf(gradable))
        store.record(assertIs<ExamGradeOutcome.Graded>(gradable.grade(1)).result)
        assertEquals(gradable, repo.findById(store.wrongQuestionIds().single()))
    }

    @Test
    fun examRefJsonRoundTripHasNoBodyFields() {
        val refs = SampleExamRefs.all + gradable.copy(officialUrl = "https://example.com/x")
        val text = ExamRefLoader.encode(refs)
        assertEquals(refs, ExamRefLoader.decode(text))
        val allowed = setOf("year", "examType", "subjectId", "number", "answerNumber", "explanation", "officialUrl")
        Json.parseToJsonElement(text).jsonArray.forEach {
            assertTrue(allowed.containsAll(it.jsonObject.keys))
        }
    }

    @Test
    fun examRefRejectsNonHttpsUrl() {
        assertFailsWith<IllegalArgumentException> { gradable.copy(officialUrl = "http://example.com") }
    }

    @Test
    fun examSessionsAreGroupedAndSorted() {
        val sessions = InMemoryExamRefRepository(SampleExamRefs.all).sessions()
        assertEquals(listOf(ExamType.SUNEUNG, ExamType.JUNE_MOCK), sessions.map { it.examType })
    }
}
