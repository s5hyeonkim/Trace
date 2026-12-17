package kr.kotlines.trace.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kr.kotlines.trace.data.local.openLocalStores
import kr.kotlines.trace.ui.TraceApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val stores = openLocalStores(this)
        setContent {
            TraceApp(
                profiles = stores.profiles,
                learning = stores.learning,
                records = stores.records,
                catalog = stores.catalog,
            )
        }
    }
}
