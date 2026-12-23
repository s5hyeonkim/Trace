package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.data.SubjectRepository
import kr.kotlines.trace.domain.ContentTier
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog

class LocalCatalogStore(
    private val dao: CatalogDao,
) : SubjectRepository, CatalogQuestionRepository {
    override suspend fun all(): List<Subject> {
        seedIfEmpty()
        return subjectsFrom(dao.subjects(), dao.units())
    }

    override suspend fun publicQuestions(subjectId: String, unitId: String?): List<Question> {
        seedIfEmpty()
        return dao.questions(subjectId, ContentTier.CONTENT_PUBLIC.name)
            .map { it.toDomain() }
            .filter { unitId == null || it.unitId == unitId }
            .sortedWith(compareBy({ it.unitId }, { it.number }))
    }

    override suspend fun findById(id: String): Question? {
        seedIfEmpty()
        return dao.question(id)?.toDomain()
    }

    override suspend fun twinsOf(questionId: String): List<Question> {
        seedIfEmpty()
        val question = dao.question(questionId)?.toDomain() ?: return emptyList()
        return dao.twins(question.baseProblemId, questionId).map { it.toDomain() }
    }

    private suspend fun seedIfEmpty() {
        if (dao.subjectCount() > 0) return
        dao.insertCatalog(
            subjects = SubjectCatalog.all.map { SubjectEntity(it.id, it.name) },
            units = SubjectCatalog.all.flatMap { subject ->
                subject.units.map { CurriculumUnitEntity(it.id, subject.id, it.name) }
            },
            questions = SampleQuestions.all.map { it.toEntity() },
            subunits = SampleQuestions.subunits.map { it.toEntity() },
            problemTypes = SampleQuestions.problemTypes.map { it.toEntity() },
            baseProblems = SampleQuestions.baseProblems.map { it.toEntity() },
        )
    }
}
