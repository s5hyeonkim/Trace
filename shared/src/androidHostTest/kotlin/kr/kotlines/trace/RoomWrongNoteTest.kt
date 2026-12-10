package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.RoomCatalogStore
import kr.kotlines.trace.data.local.RoomExamRefStore
import kr.kotlines.trace.data.local.RoomWrongNoteStore
import kr.kotlines.trace.domain.usecase.ListWrongNotes
import kr.kotlines.trace.domain.usecase.RecordPracticeResult
import kr.kotlines.trace.domain.SubjectCatalog
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class RoomWrongNoteTest {
    @Test
    fun wrongAnswerKeepsOneRowAndCorrectAnswerDeletesIt() = runTest {
        val db = openMemoryDatabase()
        try {
            val catalog = RoomCatalogStore(db.catalogDao())
            val notes = RoomWrongNoteStore(db.wrongNoteDao())
            val record = RecordPracticeResult(notes) { 1_700_000_000_000 }
            val question = catalog.publicQuestions(SubjectCatalog.MATH, null).first()
            record(question.grade((question.answerIndex + 1) % question.choices.size), problemTypeId = "pt-sample")
            record(question.grade((question.answerIndex + 1) % question.choices.size), problemTypeId = "pt-sample")
            val listed = ListWrongNotes(
                notes,
                catalog,
                RoomExamRefStore(db.examRefDao(), catalog),
            )()
            assertEquals(1, listed.size)
            assertEquals(question.prompt, listed.first().title)
            assertEquals(question.answerIndex + 1, listed.first().answerNumber)
            assertEquals("pt-sample", listed.first().note.problemTypeId)
            assertNull(listed.first().note.userId)
            record(question.grade(question.answerIndex))
            assertTrue(ListWrongNotes(notes, catalog, RoomExamRefStore(db.examRefDao(), catalog))().isEmpty())
        } finally {
            db.close()
        }
    }
}
