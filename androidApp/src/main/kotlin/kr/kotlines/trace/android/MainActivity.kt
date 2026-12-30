package kr.kotlines.trace.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kr.kotlines.trace.data.local.openLocalStores
import kr.kotlines.trace.ui.TraceApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 앱이 기기 끝까지 그리고, 안전 영역은 화면이 WindowInsets로 직접 비운다.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val stores = openLocalStores(this)
        setContent {
            TraceApp(
                profiles = stores.profiles,
                learning = stores.learning,
                records = stores.records,
                catalog = stores.catalog,
                states = stores.states,
            )
        }
    }
}
