package kr.kotlines.trace

import kotlinx.coroutines.test.runTest
import kr.kotlines.trace.data.local.RoomAnswerCreditStore
import kr.kotlines.trace.domain.usecase.GrantAnswerCredit
import kr.kotlines.trace.domain.usecase.ReadAnswerCredit
import kr.kotlines.trace.domain.usecase.SpendAnswerCredit
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class RoomAnswerCreditTest {
    @Test
    fun grantAddsOneAndSpendStopsAtZero() = runTest {
        val db = openMemoryDatabase()
        try {
            val store = RoomAnswerCreditStore(db.answerCreditDao())
            assertEquals(0, ReadAnswerCredit(store)().balance)
            assertNull(SpendAnswerCredit(store)())
            assertEquals(0, ReadAnswerCredit(store)().balance)
            assertEquals(1, GrantAnswerCredit(store)().balance)
            assertEquals(2, GrantAnswerCredit(store)().balance)
            assertEquals(1, SpendAnswerCredit(store)()?.balance)
            assertNull(ReadAnswerCredit(store)().userId)
        } finally {
            db.close()
        }
    }
}
