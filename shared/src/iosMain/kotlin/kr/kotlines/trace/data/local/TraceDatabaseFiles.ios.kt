package kr.kotlines.trace.data.local

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager

@OptIn(ExperimentalForeignApi::class)
internal actual fun traceDatabaseFileExists(path: String): Boolean =
    NSFileManager.defaultManager.fileExistsAtPath(path)

@OptIn(ExperimentalForeignApi::class)
internal actual fun deleteTraceDatabaseFiles(path: String) {
    val files = NSFileManager.defaultManager
    listOf(path, "$path-wal", "$path-shm", "$path-journal", "$path.lck").forEach { file ->
        if (files.fileExistsAtPath(file)) {
            files.removeItemAtPath(file, error = null)
        }
    }
}
