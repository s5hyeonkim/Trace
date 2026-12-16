package kr.kotlines.trace

import kr.kotlines.trace.data.InMemoryQuestionRepository
import kr.kotlines.trace.data.InMemoryWrongNoteStore
import kr.kotlines.trace.data.QuestionLoader
import kr.kotlines.trace.data.SampleQuestions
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
}
