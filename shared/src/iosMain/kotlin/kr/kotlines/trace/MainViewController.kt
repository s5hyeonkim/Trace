package kr.kotlines.trace

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import kr.kotlines.trace.data.local.RoomUserProfileStore
import kr.kotlines.trace.data.local.openTraceDatabase
import kr.kotlines.trace.data.local.traceDatabaseBuilder
import kr.kotlines.trace.ui.TraceApp

fun MainViewController() = ComposeUIViewController {
    val profiles = remember {
        RoomUserProfileStore(openTraceDatabase(traceDatabaseBuilder()).userProfileDao())
    }
    TraceApp(profiles = profiles)
}
