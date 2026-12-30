package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalLearningRecordStore
import kr.kotlines.trace.data.local.LocalStudentProblemStateStore
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SetsGrade
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.usecase.LoadSetsState
import kr.kotlines.trace.domain.usecase.SetsPracticeStart
import kr.kotlines.trace.domain.usecase.StartSetsPractice
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class SetsStateRoomTest {
    @Test
    fun setsStateReadsProgressInOneBatchAndStartsPractice() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            val states = LocalStudentProblemStateStore(db.studentProblemStateDao())
            val records = LocalLearningRecordStore(db.learningDao()) { "sets" }
            states.save(
                "sample-algebra-001",
                StudentProblemState(StudentProblemStatus.CORRECT, markedDifficult = false),
                updatedAt = 1L,
            )
            states.save(
                "sample-algebra-003",
                StudentProblemState(StudentProblemStatus.WRONG, markedDifficult = true),
                updatedAt = 2L,
            )

            val batch = states.states(
                listOf("sample-algebra-001", "sample-algebra-003", "sample-algebra-essay"),
            )
            assertEquals(StudentProblemStatus.CORRECT, batch.getValue("sample-algebra-001").status)
            assertTrue(batch.getValue("sample-algebra-003").markedDifficult)
            assertEquals(StudentProblemStatus.NOT_ATTEMPTED, batch.getValue("sample-algebra-essay").status)

            val load = LoadSetsState(catalog, catalog, states)
            assertFalse(load.grades().first { it.grade == SetsGrade.First }.ready)
            assertTrue(load.grades().first { it.grade == SetsGrade.Second }.ready)
            assertTrue(load.subjects(SetsGrade.Second).first { it.id == SubjectCatalog.MATH }.ready)
            assertFalse(load.subjects(SetsGrade.First).first { it.id == SubjectCatalog.MATH }.ready)

            val units = load.units(SetsGrade.Second, SubjectCatalog.MATH)
            val expLog = units.first { it.unitId == SubjectCatalog.MATH_ALGEBRA_EXP_LOG }
            assertEquals(2, expLog.solved)
            assertEquals(3, expLog.total)

            val types = load.types(
                SetsGrade.Second,
                SubjectCatalog.MATH,
                listOf(SubjectCatalog.MATH_ALGEBRA_EXP_LOG, SubjectCatalog.MATH_ALGEBRA_TRIG),
            )
            assertEquals(listOf("로그의 뜻과 성질", "대단원 전체"), types.map { it.name })
            assertTrue(types.last().isWhole)

            val list = load.questions(
                SetsGrade.Second,
                SubjectCatalog.MATH,
                SubjectCatalog.MATH_ALGEBRA_EXP_LOG,
                "pt-al-log",
            )
            assertEquals(listOf(1, 3, 5), list.cells.map { it.number })
            assertEquals(2, list.solved)
            assertEquals(1, list.wrong)

            val started = StartSetsPractice(catalog, states, records)(
                subjectId = SubjectCatalog.MATH,
                unitId = SubjectCatalog.MATH_ALGEBRA_EXP_LOG,
                typeId = "pt-al-log",
                selectedQuestionIds = emptySet(),
                startedAt = 10L,
            ) as SetsPracticeStart.Started
            assertEquals(listOf("sample-algebra-essay"), started.questionIds)
            assertEquals(SessionMode.Practice, records.sessions().single().mode)
            assertEquals(listOf("sample-algebra-essay"), records.items(started.sessionId).map { it.questionId })
        } finally {
            db.close()
        }
    }
}
