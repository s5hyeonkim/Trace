package kr.kotlines.trace

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import kr.kotlines.trace.data.local.RoomCatalogStore
import kr.kotlines.trace.data.local.RoomLearningRecordStore
import kr.kotlines.trace.data.local.RoomUserProfileStore
import kr.kotlines.trace.data.local.openTraceDatabase
import kr.kotlines.trace.data.local.traceDatabaseBuilder
import kr.kotlines.trace.domain.usecase.HomeLearningQueries
import kr.kotlines.trace.ui.TraceApp

fun MainViewController() = ComposeUIViewController {
    val stores = remember {
        val db = openTraceDatabase(traceDatabaseBuilder())
        val catalog = RoomCatalogStore(db.catalogDao())
        val records = RoomLearningRecordStore(db.learningDao())
        Triple(RoomUserProfileStore(db.userProfileDao()), records, catalog)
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
