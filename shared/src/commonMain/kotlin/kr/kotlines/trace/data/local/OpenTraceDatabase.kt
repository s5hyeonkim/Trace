package kr.kotlines.trace.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/** [TraceDatabase_Impl]과 `schemas/.../1.json`의 identity hash. 스키마가 바뀌면 같이 고친다. */
internal const val TRACE_DATABASE_IDENTITY_HASH = "5b58481494f244a2b62ceca99cfd9e54"

/**
 * 파일 DB를 연다. 버전은 1로 두고, 저장된 identity hash가 지금 스키마와 다르면
 * 이전 파일을 지우고 새로 만든다. 아직 출시 전이라 이전 데이터를 옮기지 않는다.
 */
fun openTraceDatabase(
    path: String,
    builder: RoomDatabase.Builder<TraceDatabase>,
): TraceDatabase {
    recreateTraceDatabaseIfSchemaChanged(path)
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}

internal fun schemaNeedsRecreate(storedHash: String?): Boolean = storedHash != TRACE_DATABASE_IDENTITY_HASH

internal fun recreateTraceDatabaseIfSchemaChanged(path: String) {
    if (!traceDatabaseFileExists(path)) return
    if (!schemaNeedsRecreate(readTraceDatabaseIdentityHash(path))) return
    deleteTraceDatabaseFiles(path)
}

internal fun readTraceDatabaseIdentityHash(path: String): String? {
    val connection = BundledSQLiteDriver().open(path)
    return try {
        val statement = connection.prepare("SELECT identity_hash FROM room_master_table LIMIT 1")
        try {
            if (statement.step()) statement.getText(0) else null
        } finally {
            statement.close()
        }
    } catch (_: Throwable) {
        null
    } finally {
        connection.close()
    }
}
