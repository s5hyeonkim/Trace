package kr.kotlines.trace

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import kr.kotlines.trace.data.local.LocalCatalogStore
import kr.kotlines.trace.data.local.LocalLearningRecordStore
import kr.kotlines.trace.data.local.LocalStudentProblemStateStore
import kr.kotlines.trace.data.local.LocalUserProfileStore
import kr.kotlines.trace.data.local.openTraceDatabase
import kr.kotlines.trace.data.local.traceDatabaseBuilder
import kr.kotlines.trace.data.local.traceDatabasePath
import kr.kotlines.trace.domain.usecase.HomeLearningQueries
import kr.kotlines.trace.ui.TraceApp

fun MainViewController() = ComposeUIViewController {
    val stores = remember {
        val db = openTraceDatabase(traceDatabasePath(), traceDatabaseBuilder())
        val catalog = LocalCatalogStore(db.catalogDao())
        val records = LocalLearningRecordStore(db.learningDao())
        IosStores(
            profiles = LocalUserProfileStore(db.userProfileDao()),
            records = records,
            catalog = catalog,
            states = LocalStudentProblemStateStore(db.studentProblemStateDao()),
        )
    }
    val learning = remember(stores.records, stores.catalog) { HomeLearningQueries(stores.records, stores.catalog) }
    TraceApp(
        profiles = stores.profiles,
        learning = learning,
        records = stores.records,
        catalog = stores.catalog,
        states = stores.states,
    )
}

private data class IosStores(
    val profiles: LocalUserProfileStore,
    val records: LocalLearningRecordStore,
    val catalog: LocalCatalogStore,
    val states: LocalStudentProblemStateStore,
)
