package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalLearningRecordStore
import kr.kotlines.trace.data.local.LocalUserProfileStore
import kr.kotlines.trace.data.local.LocalWrongNoteStore
import kr.kotlines.trace.domain.GradedAnswerWrite
import kr.kotlines.trace.domain.GradedBy
import kr.kotlines.trace.domain.KoreaTime
import kr.kotlines.trace.domain.SessionAnswer
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SessionStatus
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.usecase.GradeExamSession
import kr.kotlines.trace.domain.usecase.HomeLearningQueries
import kr.kotlines.trace.domain.usecase.ReadStudentProblemStatus
import kr.kotlines.trace.domain.usecase.UnsolvedByProblemType
import kr.kotlines.trace.ui.AuthOnboarding
import kr.kotlines.trace.ui.AuthProvider
import kr.kotlines.trace.ui.AuthStep
import kr.kotlines.trace.ui.SchoolGrade
import kr.kotlines.trace.ui.toAuthOnboarding
import kr.kotlines.trace.ui.toUserProfile
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class LearningRecordRoomTest {
    @Test
    fun gradedAnswerUpdatesStateAndWrongNoteTogether() = runTest {
        val db = openMemoryDatabase()
        try {
            LocalCatalogStore(db.catalogDao()).all()
            val records = LocalLearningRecordStore(db.learningDao()) { "sess" }
            val at = KoreaTime.at(2026, 12, 17, 15)
            val sessionId = records.startSession(
                mode = SessionMode.Practice,
                configJson = "{}",
                questionIds = listOf("sample-algebra-001", "sample-calculus1-001"),
                startedAt = at,
            )
            val items = records.items(sessionId)
            records.recordGradedAnswer(
                GradedAnswerWrite(
                    sessionItemId = items[0].id,
                    questionId = "sample-algebra-001",
                    problemTypeId = "pt-al-log",
                    choiceNo = 1,
                    markedDifficult = true,
                    isCorrect = false,
                    score = 0,
                    gradedBy = GradedBy.Auto,
                    answeredAt = at,
                    gradedAt = at,
                    timeSpentSec = 40,
                ),
            )
            assertEquals(40, db.learningDao().answer(items[0].id)?.timeSpentSec)
            val wrong = ReadStudentProblemStatus(kr.kotlines.trace.data.local.LocalStudentProblemStateStore(db.studentProblemStateDao()))(
                "sample-algebra-001",
            )
            assertEquals(StudentProblemStatus.WRONG, wrong.status)
            assertTrue(wrong.markedDifficult)
            assertEquals(at, db.studentProblemStateDao().find("sample-algebra-001")?.updatedAt)
            assertEquals(listOf("sample-algebra-001"), LocalWrongNoteStore(db.wrongNoteDao()).localNotes().map { it.questionId })
            assertEquals(setOf("sample-algebra-001"), records.solvedQuestionIdsOn(KoreaTime.day(at)))
            assertEquals("sample-calculus1-001", records.resume()?.nextQuestionId)

            records.recordGradedAnswer(
                GradedAnswerWrite(
                    sessionItemId = items[1].id,
                    questionId = "sample-calculus1-001",
                    problemTypeId = "pt-ca-deriv-def",
                    choiceNo = 4,
                    isCorrect = true,
                    score = 2,
                    gradedBy = GradedBy.Auto,
                    answeredAt = at,
                    gradedAt = at,
                ),
            )
            val correct = ReadStudentProblemStatus(kr.kotlines.trace.data.local.LocalStudentProblemStateStore(db.studentProblemStateDao()))(
                "sample-calculus1-001",
            )
            assertEquals(StudentProblemStatus.CORRECT, correct.status)
            assertEquals(listOf("sample-algebra-001"), LocalWrongNoteStore(db.wrongNoteDao()).localNotes().map { it.questionId })
            assertNull(records.resume()?.nextQuestionId)
            assertEquals(sessionId, records.resume()?.sessionId)
        } finally {
            db.close()
        }
    }

    @Test
    fun storedGradesFollowTheMondayBoundary() = runTest {
        val db = openMemoryDatabase()
        try {
            LocalCatalogStore(db.catalogDao()).all()
            val records = LocalLearningRecordStore(db.learningDao()) { "week" }
            val now = KoreaTime.at(2026, 12, 17, 15)
            val monday = KoreaTime.at(2026, 12, 14)
            val sunday = KoreaTime.at(2026, 12, 13, 23, 59, 59)
            val sessionId = records.startSession(
                mode = SessionMode.Exam,
                configJson = """{"count":2}""",
                questionIds = listOf("sample-algebra-001", "sample-calculus1-001"),
                startedAt = sunday,
            )
            val items = records.items(sessionId)
            records.recordGradedAnswer(graded(items[0].id, "sample-algebra-001", "pt-al-log", sunday))
            records.recordGradedAnswer(graded(items[1].id, "sample-calculus1-001", "pt-ca-deriv-def", monday))
            val home = HomeLearningQueries(records, LocalCatalogStore(db.catalogDao())) { now }
            val counts = home.practiceCounts()
            assertEquals(2, counts.total)
            assertEquals(1, counts.thisWeek)
            val shares = home.unitShares()
            assertEquals(listOf("math-algebra-exp-log", "math-calculus-1-diff"), shares.map { it.unitId })
            assertEquals(listOf(0.5, 0.5), shares.map { it.ratio })
            assertEquals(0, home.streak())
        } finally {
            db.close()
        }
    }

    @Test
    fun profileRoundTripSkipsLogin() = runTest {
        val db = openMemoryDatabase()
        try {
            val profiles = LocalUserProfileStore(db.userProfileDao())
            assertNull(profiles.current())
            val now = KoreaTime.at(2026, 12, 17, 15)
            val profile = AuthOnboarding(
                step = AuthStep.Ready,
                ageConfirmed = true,
                termsAccepted = true,
                privacyAccepted = true,
                overseasTransferConsent = true,
                provider = AuthProvider.Kakao,
                grade = SchoolGrade.Second,
            ).finish().toUserProfile(now)
            profiles.save(profile)
            val loaded = profiles.current()
            assertEquals(profile, loaded)
            assertEquals(AuthStep.Done, loaded!!.toAuthOnboarding().step)
            assertEquals(SchoolGrade.Second, loaded.toAuthOnboarding().grade)
        } finally {
            db.close()
        }
    }

    @Test
    fun quickSessionGradesOnceAndStoresEnteredTime() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = LocalCatalogStore(db.catalogDao())
            catalog.all()
            val records = LocalLearningRecordStore(db.learningDao()) { "quick" }
            val at = KoreaTime.at(2026, 12, 17, 15)
            val sessionId = records.startSession(
                mode = SessionMode.Quick,
                configJson = """{"types":["pt-al-log"]}""",
                questionIds = listOf("sample-algebra-001", "sample-calculus1-003", "sample-algebra-essay"),
                startedAt = at,
            )
            val items = records.items(sessionId)
            val graded = GradeExamSession(records, catalog) { at }.invoke(
                sessionId,
                listOf(
                    SessionAnswer(items[0].id, choiceNo = 3),
                    SessionAnswer(items[1].id, shortAnswer = "4"),
                    SessionAnswer(
                        items[2].id,
                        essayText = "8 = 2³",
                        essayAnswerCorrect = true,
                        metCriteria = setOf(1),
                    ),
                ),
                elapsedSec = 480,
            )
            assertEquals(12, graded.score)
            assertEquals(14, graded.maxScore)
            val session = records.sessions().single()
            assertEquals(SessionMode.Quick, session.mode)
            assertEquals(480, session.elapsedSec)
            assertEquals(SessionStatus.Graded, session.status)
            assertNull(db.learningDao().answer(items[0].id)?.timeSpentSec)
            assertEquals(12, session.score)
            assertEquals(14, session.maxScore)
            assertEquals(at, session.submittedAt)
            assertNull(session.explanationUnlockedUntil)
            assertEquals(
                listOf("sample-algebra-essay"),
                LocalWrongNoteStore(db.wrongNoteDao()).localNotes().map { it.questionId },
            )
            assertEquals(
                setOf("sample-algebra-001", "sample-calculus1-003", "sample-algebra-essay"),
                records.solvedQuestionIdsOn(KoreaTime.day(at)),
            )
            val until = at + 24L * 60 * 60 * 1000
            records.setExplanationUnlockedUntil(sessionId, until)
            assertEquals(until, records.sessions().single().explanationUnlockedUntil)

            val unsolved = UnsolvedByProblemType(
                catalog,
                kr.kotlines.trace.data.local.LocalStudentProblemStateStore(db.studentProblemStateDao()),
            ).invoke(SubjectCatalog.MATH, listOf("pt-al-log", "pt-ca-deriv-def"))
            assertEquals(listOf(1, 1), unsolved.map { it.count })

            val profiles = LocalUserProfileStore(db.userProfileDao())
            profiles.save(
                AuthOnboarding(
                    step = AuthStep.Ready,
                    ageConfirmed = true,
                    termsAccepted = true,
                    privacyAccepted = true,
                    provider = AuthProvider.Apple,
                    grade = SchoolGrade.First,
                ).finish().toUserProfile(at),
            )
            assertNull(profiles.current()?.nickname)
            profiles.setNickname("sohyeon")
            assertEquals("sohyeon", profiles.current()?.nickname)
        } finally {
            db.close()
        }
    }

    private fun graded(itemId: String, questionId: String, problemTypeId: String, at: Long) = GradedAnswerWrite(
        sessionItemId = itemId,
        questionId = questionId,
        problemTypeId = problemTypeId,
        choiceNo = 1,
        isCorrect = false,
        score = 0,
        gradedBy = GradedBy.Auto,
        answeredAt = at,
        gradedAt = at,
    )
}
