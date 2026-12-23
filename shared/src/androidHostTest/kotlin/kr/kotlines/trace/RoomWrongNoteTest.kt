package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalWrongNoteStore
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
            val catalog = LocalCatalogStore(db.catalogDao())
            val notes = LocalWrongNoteStore(db.wrongNoteDao())
            val record = RecordPracticeResult(notes) { 1_700_000_000_000 }
            val question = catalog.publicQuestions(SubjectCatalog.MATH, null).first()
            val answer = question.answerIndex!!
            record(question.grade((answer + 1) % question.choices.size), problemTypeId = "pt-sample")
            record(question.grade((answer + 1) % question.choices.size), problemTypeId = "pt-sample")
            val listed = ListWrongNotes(notes, catalog)()
            assertEquals(1, listed.size)
            assertEquals(question.prompt, listed.first().title)
            assertEquals(answer + 1, listed.first().answerNumber)
            assertEquals("pt-sample", listed.first().note.problemTypeId)
            assertNull(listed.first().note.userId)
            record(question.grade(answer))
            assertTrue(ListWrongNotes(notes, catalog)().isEmpty())
        } finally {
            db.close()
        }
    }
}
