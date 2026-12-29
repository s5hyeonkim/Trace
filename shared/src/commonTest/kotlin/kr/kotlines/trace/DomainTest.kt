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
        assertEquals(listOf("대수", "미적분Ⅰ", "확률과 통계"), SubjectCatalog.math.courses.map { it.name })
        assertEquals(
            listOf(
                "지수함수와 로그함수",
                "삼각함수",
                "수열",
                "함수의 극한과 연속",
                "미분",
                "적분",
                "경우의 수",
                "확률",
                "통계",
            ),
            SubjectCatalog.math.units.map { it.name },
        )
        assertFalse(SubjectCatalog.korean.isAvailable)
        assertFalse(SubjectCatalog.english.isAvailable)
    }

    @Test
    fun gradingMatchesAnswerIndex() {
        val q = SampleQuestions.all.first()
        val answer = q.answerIndex!!
        assertTrue(q.grade(answer).isCorrect)
        assertFalse(q.grade((answer + 1) % q.choices.size).isCorrect)
    }

    @Test
    fun jsonRoundTrip() {
        val decoded = QuestionLoader.decode(QuestionLoader.encode(SampleQuestions.all))
        assertEquals(SampleQuestions.all, decoded)
    }

    @Test
    fun repositoryFiltersByUnit() {
        val repo = InMemoryQuestionRepository(SampleQuestions.all)
        assertEquals(3, repo.questionsFor(SubjectCatalog.MATH, SubjectCatalog.MATH_ALGEBRA_EXP_LOG).size)
        assertEquals(listOf(1, 3, 5), repo.questionsFor(SubjectCatalog.MATH, SubjectCatalog.MATH_ALGEBRA_EXP_LOG).map { it.number })
        assertEquals(5, repo.questionsFor(SubjectCatalog.MATH).size)
        assertTrue(repo.questionsFor(SubjectCatalog.KOREAN).isEmpty())
    }

    @Test
    fun wrongNoteTracksIncorrectAndClearsOnCorrect() {
        val store = InMemoryWrongNoteStore()
        val q = SampleQuestions.all.first()
        val answer = q.answerIndex!!
        store.record(q.grade((answer + 1) % q.choices.size))
        assertEquals(listOf(q.id), store.wrongQuestionIds())
        store.record(q.grade(answer))
        assertTrue(store.wrongQuestionIds().isEmpty())
    }
}
