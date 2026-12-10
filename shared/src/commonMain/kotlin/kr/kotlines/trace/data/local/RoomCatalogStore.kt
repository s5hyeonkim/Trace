package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.domain.ContentTier
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog

interface SubjectStore {
    suspend fun all(): List<Subject>
}

interface QuestionStore {
    suspend fun publicQuestions(subjectId: String, unitId: String?): List<Question>
    suspend fun findById(id: String): Question?
}

class RoomCatalogStore(
    private val dao: CatalogDao,
) : SubjectStore, QuestionStore {
    override suspend fun all(): List<Subject> {
        seedIfEmpty()
        return subjectsFrom(dao.subjects(), dao.units())
    }

    override suspend fun publicQuestions(subjectId: String, unitId: String?): List<Question> {
        seedIfEmpty()
        return dao.questions(subjectId, ContentTier.CONTENT_PUBLIC.name)
            .map { it.toDomain() }
            .filter { unitId == null || it.unitId == unitId }
    }

    override suspend fun findById(id: String): Question? {
        seedIfEmpty()
        return dao.question(id)?.toDomain()
    }

    private suspend fun seedIfEmpty() {
        if (dao.subjectCount() > 0) return
        dao.insertCatalog(
            subjects = SubjectCatalog.all.map { SubjectEntity(it.id, it.name) },
            units = SubjectCatalog.all.flatMap { subject ->
                subject.units.map { CurriculumUnitEntity(it.id, subject.id, it.name) }
            },
            questions = SampleQuestions.all.map { it.toEntity() },
        )
    }
}
