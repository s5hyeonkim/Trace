package kr.kotlines.trace

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalLearningRecordStore
import kr.kotlines.trace.data.local.LocalUserProfileStore
import kr.kotlines.trace.data.local.openTraceDatabase
import kr.kotlines.trace.data.local.traceDatabaseBuilder
import kr.kotlines.trace.domain.usecase.HomeLearningQueries
import kr.kotlines.trace.ui.TraceApp

fun MainViewController() = ComposeUIViewController {
    val stores = remember {
        val db = openTraceDatabase(traceDatabaseBuilder())
        val catalog = LocalCatalogStore(db.catalogDao())
        val records = LocalLearningRecordStore(db.learningDao())
        Triple(LocalUserProfileStore(db.userProfileDao()), records, catalog)
    }
    val (profiles, records, catalog) = stores
    val learning = remember(records, catalog) { HomeLearningQueries(records, catalog) }
    TraceApp(
        profiles = profiles,
        learning = learning,
        records = records,
        catalog = catalog,
    )
}
