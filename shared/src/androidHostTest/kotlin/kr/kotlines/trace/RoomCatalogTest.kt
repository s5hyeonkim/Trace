package kr.kotlines.trace

import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalStudentProblemStateStore
import kr.kotlines.trace.data.local.TraceDatabase
import kr.kotlines.trace.data.local.toDomain
import kr.kotlines.trace.data.local.toEntity
import kr.kotlines.trace.domain.ContentTier
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.StudentProblemStatus
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.usecase.ListSubjects
import kr.kotlines.trace.domain.usecase.ListTwinQuestions
import kr.kotlines.trace.domain.usecase.LoadQuestions
import kr.kotlines.trace.domain.usecase.ReadStudentProblemStatus
import kr.kotlines.trace.domain.usecase.SaveStudentProblemStatus
import kr.kotlines.trace.domain.usecase.SetMarkedDifficult
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class RoomCatalogTest {
    @Test
    fun subjectsKeepCatalogOrderAndEmptyUnitsStayUnavailable() = runTest {
        val db = openMemoryDatabase()
        try {
            val subjects = ListSubjects(LocalCatalogStore(db.catalogDao()))()
            assertEquals(SubjectCatalog.all.map { it.id }, subjects.map { it.id })
            val math = subjects.first { it.id == SubjectCatalog.MATH }
            assertEquals(listOf("대수", "미적분Ⅰ", "확률과 통계"), math.courses.map { it.name })
            assertEquals(SubjectCatalog.math.units.map { it.id }, math.units.map { it.id })
            assertEquals(9, math.units.size)
            assertEquals(emptyList(), db.catalogDao().problemTypes().filter { type ->
                type.unitId !in SampleQuestions.problemTypes.map { it.unitId }
            })
            assertEquals(
                listOf("[12대수01-04]"),
                db.catalogDao().problemTypes().first { it.id == "pt-al-log" }.toDomain().achievementCodes,
            )
            assertEquals(
                SampleQuestions.problemTypes.map { it.id }.toSet(),
                LocalCatalogStore(db.catalogDao()).problemTypes().map { it.id }.toSet(),
            )
            assertFalse(subjects.first { it.id == SubjectCatalog.KOREAN }.isAvailable)
            assertFalse(subjects.first { it.id == SubjectCatalog.ENGLISH }.isAvailable)
        } finally {
            db.close()
        }
    }

    @Test
    fun loadQuestionsReturnsPublicSampleOnly() = runTest {
        val db = openMemoryDatabase()
        try {
            val store = LocalCatalogStore(db.catalogDao())
            store.all()
            val teacher = store.findById("sample-algebra-001")!!.copy(
                id = "teacher-only",
                number = 99,
                contentTier = ContentTier.CONTENT_TEACHER,
            )
            db.catalogDao().insertQuestions(listOf(teacher.toEntity()))
            val loaded = LoadQuestions(store)(SubjectCatalog.MATH, SubjectCatalog.MATH_ALGEBRA_EXP_LOG)
            assertEquals(listOf("sample-algebra-001", "sample-algebra-003", "sample-algebra-essay"), loaded.map { it.id })
            assertTrue(loaded.all { it.contentTier == ContentTier.CONTENT_PUBLIC })
            assertEquals(ContentTier.CONTENT_TEACHER, store.findById("teacher-only")?.contentTier)
            assertEquals(listOf("sample-algebra-003", "teacher-only"), ListTwinQuestions(store)("sample-algebra-001").map { it.id })
            val states = LocalStudentProblemStateStore(db.studentProblemStateDao())
            val missing = ReadStudentProblemStatus(states)("sample-algebra-001")
            assertEquals(StudentProblemStatus.NOT_ATTEMPTED, missing.status)
            assertFalse(missing.markedDifficult)
            SaveStudentProblemStatus(states)(
                "sample-algebra-001",
                StudentProblemState(StudentProblemStatus.WRONG, markedDifficult = true),
            )
            val saved = ReadStudentProblemStatus(states)("sample-algebra-001")
            assertEquals(StudentProblemStatus.WRONG, saved.status)
            assertTrue(saved.markedDifficult)
            SetMarkedDifficult(states)("sample-algebra-001", false)
            val cleared = ReadStudentProblemStatus(states)("sample-algebra-001")
            assertEquals(StudentProblemStatus.WRONG, cleared.status)
            assertFalse(cleared.markedDifficult)
        } finally {
            db.close()
        }
    }
}

internal fun openMemoryDatabase(): TraceDatabase =
    Room.inMemoryDatabaseBuilder<TraceDatabase>(ApplicationProvider.getApplicationContext())
        .setDriver(AndroidSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
