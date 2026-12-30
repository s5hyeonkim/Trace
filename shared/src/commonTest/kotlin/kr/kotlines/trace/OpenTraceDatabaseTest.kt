package kr.kotlines.trace

import kr.kotlines.trace.data.local.TRACE_DATABASE_IDENTITY_HASH
import kr.kotlines.trace.data.local.schemaNeedsRecreate
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OpenTraceDatabaseTest {
    @Test
    fun oldOrMissingIdentityHashNeedsAFreshDatabase() {
        assertTrue(schemaNeedsRecreate("9395ff89cadaf728a9bbaf914dba7aff"))
        assertTrue(schemaNeedsRecreate(null))
        assertFalse(schemaNeedsRecreate(TRACE_DATABASE_IDENTITY_HASH))
    }
}
