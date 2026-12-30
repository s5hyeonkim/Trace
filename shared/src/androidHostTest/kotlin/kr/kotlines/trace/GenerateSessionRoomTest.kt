package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalLearningRecordStore
import kr.kotlines.trace.data.local.LocalStudentProblemStateStore
import kr.kotlines.trace.domain.GenerateSessionConfig
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.usecase.GenerateStart
import kr.kotlines.trace.domain.usecase.LoadGenerateBoard
import kr.kotlines.trace.domain.usecase.StartGenerateSession
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class GenerateSessionRoomTest {
    @Test
    fun practiceAndExamSessionsKeepChosenConfigAndSkipSolved() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            val states = LocalStudentProblemStateStore(db.studentProblemStateDao())
            var nextId = 0
            val records = LocalLearningRecordStore(db.learningDao()) { "gen-${nextId++}" }
            states.save(
                "sample-algebra-001",
                StudentProblemState(StudentProblemStatus.CORRECT, markedDifficult = false),
                updatedAt = 1L,
            )

            val board = LoadGenerateBoard(catalog, states)()
            val counts = board.counts(setOf(SubjectCatalog.MATH_ALGEBRA_EXP_LOG))
            assertEquals(listOf("pt-al-log"), counts.map { it.problemTypeId })
            assertEquals(3, counts.single().total)
            assertEquals(2, counts.single().unsolved)

            val start = StartGenerateSession(catalog, states, records)
            val practice = start(
                mode = SessionMode.Practice,
                unitIds = setOf(SubjectCatalog.MATH_ALGEBRA_EXP_LOG),
                problemTypeIds = setOf("pt-al-log"),
                points = setOf(2, 3, 4),
                startedAt = 10L,
            )
            val started = practice as GenerateStart.Started
            assertEquals(listOf("sample-algebra-003"), started.questions.map { it.id })
            val session = records.sessions().single()
            assertEquals(SessionMode.Practice, session.mode)
            assertEquals(
                GenerateSessionConfig(
                    unitIds = listOf(SubjectCatalog.MATH_ALGEBRA_EXP_LOG),
                    problemTypeIds = listOf("pt-al-log"),
                    points = listOf(2, 3, 4),
                ),
                GenerateSessionConfig.fromJson(session.configJson),
            )
            assertEquals(listOf("sample-algebra-003"), records.items(started.sessionId).map { it.questionId })

            val exam = start(
                mode = SessionMode.Exam,
                unitIds = setOf(SubjectCatalog.MATH_CALCULUS_1_DIFF),
                problemTypeIds = setOf("pt-ca-deriv-def"),
                points = setOf(4),
                startedAt = 20L,
            ) as GenerateStart.Started
            assertEquals(SessionMode.Exam, records.sessions().first { it.id == exam.sessionId }.mode)
            assertEquals(listOf("sample-calculus1-003"), exam.questions.map { it.id })

            val none = start(
                mode = SessionMode.Practice,
                unitIds = setOf(SubjectCatalog.MATH_ALGEBRA_EXP_LOG),
                problemTypeIds = emptySet(),
                points = setOf(2, 3, 4),
                startedAt = 30L,
            )
            assertEquals(GenerateStart.NoSelection, none)

            val shortage = start(
                mode = SessionMode.Practice,
                unitIds = setOf(SubjectCatalog.MATH_ALGEBRA_TRIG),
                problemTypeIds = setOf("pt-al-log"),
                points = setOf(2, 3, 4),
                startedAt = 40L,
            )
            assertEquals(GenerateStart.Shortage, shortage)
            assertTrue(records.sessions().none { it.startedAt == 40L })
        } finally {
            db.close()
        }
    }
}
