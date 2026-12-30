package kr.kotlines.trace.domain.usecase

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.data.SubjectRepository
import kr.kotlines.trace.domain.Course
import kr.kotlines.trace.domain.CurriculumUnit
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SetsGrade
import kr.kotlines.trace.domain.SetsGradeOption
import kr.kotlines.trace.domain.SetsQuestionList
import kr.kotlines.trace.domain.SetsSubjectOption
import kr.kotlines.trace.domain.SetsTypeProgress
import kr.kotlines.trace.domain.SetsUnitProgress
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.questionList
import kr.kotlines.trace.domain.setsGradeOptions
import kr.kotlines.trace.domain.setsPracticeQuestionIds
import kr.kotlines.trace.domain.typeProgress
import kr.kotlines.trace.domain.unitProgress

data class SetsState(
    val grades: List<SetsGradeOption>,
    val subjects: List<SetsSubjectOption>,
    val units: List<SetsUnitProgress>,
)

class LoadSetsState(
    private val subjects: SubjectRepository,
    private val catalog: CatalogQuestionRepository,
    private val states: StudentProblemStateRepository,
) {
    suspend fun grades(): List<SetsGradeOption> {
        val hasQuestions = SubjectCatalog.all.any { subject ->
            catalog.publicQuestions(subject.id, null).isNotEmpty()
        }
        return setsGradeOptions(hasQuestions)
    }

    suspend fun subjects(grade: SetsGrade): List<SetsSubjectOption> {
        val ready = grades().first { it.grade == grade }.ready
        return ListSubjects(subjects)().map { subject ->
            SetsSubjectOption(
                id = subject.id,
                name = subject.name,
                ready = ready && subject.isAvailable && catalog.publicQuestions(subject.id, null).isNotEmpty(),
            )
        }
    }

    suspend fun units(grade: SetsGrade, subjectId: String): List<SetsUnitProgress> {
        if (subjects(grade).none { it.id == subjectId && it.ready }) return emptyList()
        val subject = ListSubjects(subjects)().firstOrNull { it.id == subjectId } ?: return emptyList()
        val questions = catalog.publicQuestions(subjectId, null)
        val statesById = states.states(questions.map { it.id })
        return unitProgress(subject.unitCourses(), questions, statesById)
    }

    suspend fun types(grade: SetsGrade, subjectId: String, unitIds: List<String>): List<SetsTypeProgress> {
        if (unitIds.isEmpty()) return emptyList()
        val units = units(grade, subjectId).filter { it.unitId in unitIds }
        if (units.isEmpty()) return emptyList()
        val questions = catalog.publicQuestions(subjectId, null).filter { it.unitId in unitIds }
        return typeProgress(
            units = units.map { CurriculumUnit(it.unitId, it.unitName) },
            types = catalog.problemTypes().filter { it.unitId in unitIds },
            questions = questions,
            states = states.states(questions.map { it.id }),
        )
    }

    suspend fun questions(
        grade: SetsGrade,
        subjectId: String,
        unitId: String,
        typeId: String?,
    ): SetsQuestionList {
        if (units(grade, subjectId).none { it.unitId == unitId }) {
            return SetsQuestionList(emptyList(), solved = 0, total = 0, wrong = 0)
        }
        val pool = pool(subjectId, unitId, typeId)
        return questionList(pool, states.states(pool.map { it.id }))
    }

    suspend fun pool(subjectId: String, unitId: String, typeId: String?): List<Question> {
        val questions = catalog.publicQuestions(subjectId, unitId)
        return if (typeId == null) questions else questions.filter { it.problemTypeId == typeId }
    }
}

@Serializable
data class SetsPracticeConfig(
    val source: String = "sets",
    val questionIds: List<String>,
)

sealed interface SetsPracticeStart {
    data class Started(val sessionId: String, val questionIds: List<String>) : SetsPracticeStart
    data object Empty : SetsPracticeStart
}

class StartSetsPractice(
    private val catalog: CatalogQuestionRepository,
    private val states: StudentProblemStateRepository,
    private val records: LearningRecordRepository,
) {
    suspend operator fun invoke(
        subjectId: String,
        unitId: String,
        typeId: String?,
        selectedQuestionIds: Set<String>,
        startedAt: Long,
    ): SetsPracticeStart {
        val questions = catalog.publicQuestions(subjectId, unitId)
        val pool = if (typeId == null) questions else questions.filter { it.problemTypeId == typeId }
        val ids = setsPracticeQuestionIds(pool, selectedQuestionIds, states.states(pool.map { it.id }))
        if (ids.isEmpty()) return SetsPracticeStart.Empty
        val sessionId = records.startSession(
            mode = SessionMode.Practice,
            configJson = Json.encodeToString(SetsPracticeConfig(questionIds = ids)),
            questionIds = ids,
            startedAt = startedAt,
        )
        return SetsPracticeStart.Started(sessionId, ids)
    }
}

private fun Subject.unitCourses(): List<Pair<CurriculumUnit, Course>> =
    courses.flatMap { course -> course.units.map { unit -> unit to course } }
