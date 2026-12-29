package kr.kotlines.trace.data.local

import android.content.Context
import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.data.UserProfileRepository
import kr.kotlines.trace.domain.usecase.HomeLearningQueries

class LocalStores(
    val profiles: UserProfileRepository,
    val learning: HomeLearningQueries,
    val records: LearningRecordRepository,
    val catalog: CatalogQuestionRepository,
)

fun openLocalStores(context: Context): LocalStores {
    val db = openTraceDatabase(traceDatabaseBuilder(context))
    val catalog = LocalCatalogStore(db.catalogDao())
    val records = LocalLearningRecordStore(db.learningDao())
    return LocalStores(
        profiles = LocalUserProfileStore(db.userProfileDao()),
        learning = HomeLearningQueries(records, catalog),
        records = records,
        catalog = catalog,
    )
}
