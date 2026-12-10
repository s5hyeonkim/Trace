package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.ExamSession
import kr.kotlines.trace.data.SampleExamRefs
import kr.kotlines.trace.data.local.RoomCatalogStore
import kr.kotlines.trace.data.local.RoomExamRefStore
import kr.kotlines.trace.domain.ExamType
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.usecase.ListExamQuestions
import kr.kotlines.trace.domain.usecase.ListExamSessions
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class RoomExamRefTest {
    @Test
    fun sessionsAndMathQuestionsComeFromSeed() = runTest {
        val db = openMemoryDatabase()
        try {
            val store = RoomExamRefStore(db.examRefDao(), RoomCatalogStore(db.catalogDao()))
            val sessions = ListExamSessions(store)()
            assertEquals(
                listOf(
                    ExamSession(2026, ExamType.SUNEUNG),
                    ExamSession(2026, ExamType.JUNE_MOCK),
                ),
                sessions,
            )
            val questions = ListExamQuestions(store)(sessions.first())
            assertEquals(listOf(1, 2), questions.map { it.number })
            assertEquals(SubjectCatalog.MATH, questions.first().subjectId)
            assertNull(questions.first().answerNumber)
            assertNull(questions.first().officialUrl)
            assertEquals(SampleExamRefs.all.size, store.all().size)
        } finally {
            db.close()
        }
    }
}
