package kr.kotlines.trace.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kr.kotlines.trace.data.local.localUserProfiles
import kr.kotlines.trace.ui.TraceApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val profiles = localUserProfiles(this)
        setContent { TraceApp(profiles = profiles) }
    }
}
