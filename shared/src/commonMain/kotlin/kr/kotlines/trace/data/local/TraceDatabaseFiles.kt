package kr.kotlines.trace.data.local

internal expect fun traceDatabaseFileExists(path: String): Boolean

internal expect fun deleteTraceDatabaseFiles(path: String)
