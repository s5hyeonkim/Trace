package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.SampleQuestions
import kr.kotlines.trace.data.SubjectRepository
import kr.kotlines.trace.domain.ContentTier
import kr.kotlines.trace.domain.ProblemType
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog

class LocalCatalogStore(
    private val dao: CatalogDao,
) : SubjectRepository, CatalogQuestionRepository {
    override suspend fun all(): List<Subject> {
        seedIfEmpty()
        return subjectsFrom(dao.subjects(), dao.courses(), dao.units())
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

    override suspend fun twinsOf(questionId: String): List<Question> {
        seedIfEmpty()
        val question = dao.question(questionId)?.toDomain() ?: return emptyList()
        return dao.twins(question.baseProblemId, questionId).map { it.toDomain() }
    }

    override suspend fun problemTypes(): List<ProblemType> {
        seedIfEmpty()
        return dao.problemTypes().map { it.toDomain() }
    }

    private suspend fun seedIfEmpty() {
        if (dao.subjectCount() > 0) return
        var courseOrder = 0
        var unitOrder = 0
        dao.insertCatalog(
            subjects = SubjectCatalog.all.map { SubjectEntity(it.id, it.name) },
            courses = SubjectCatalog.all.flatMap { subject ->
                subject.courses.map { course ->
                    CourseEntity(course.id, subject.id, course.name, courseOrder++)
                }
            },
            units = SubjectCatalog.all.flatMap { subject ->
                subject.courses.flatMap { course ->
                    course.units.map { unit ->
                        CurriculumUnitEntity(unit.id, course.id, unit.name, unitOrder++)
                    }
                }
            },
            questions = SampleQuestions.all.map { it.toEntity() },
            problemTypes = SampleQuestions.problemTypes.map { it.toEntity() },
            baseProblems = SampleQuestions.baseProblems.map { it.toEntity() },
        )
    }
}
