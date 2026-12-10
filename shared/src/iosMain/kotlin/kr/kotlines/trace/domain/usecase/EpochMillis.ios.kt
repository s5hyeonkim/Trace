package kr.kotlines.trace.domain.usecase

import platform.Foundation.NSDate

internal actual fun epochMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()
