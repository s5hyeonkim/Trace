package kr.kotlines.trace.data.local

import java.io.File

internal actual fun traceDatabaseFileExists(path: String): Boolean = File(path).exists()

internal actual fun deleteTraceDatabaseFiles(path: String) {
    listOf(path, "$path-wal", "$path-shm", "$path-journal", "$path.lck").forEach { File(it).delete() }
}
