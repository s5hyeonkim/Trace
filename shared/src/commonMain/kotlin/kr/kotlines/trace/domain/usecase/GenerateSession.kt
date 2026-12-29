package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.domain.GENERATE_POINTS
import kr.kotlines.trace.domain.GenerateSessionConfig
import kr.kotlines.trace.domain.ProblemType
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.TypeGenerateCount
import kr.kotlines.trace.domain.canStartGenerate
import kr.kotlines.trace.domain.pickGenerateQuestions
import kr.kotlines.trace.domain.typeGenerateCounts

data class GenerateBoard(
    val types: List<ProblemType>,
    val questions: List<Question>,
    val attemptedQuestionIds: Set<String>,
) {
    fun counts(unitIds: Set<String>): List<TypeGenerateCount> =
        typeGenerateCounts(types, questions, attemptedQuestionIds, unitIds)
}

class LoadGenerateBoard(
    private val catalog: CatalogQuestionRepository,
    private val states: StudentProblemStateRepository,
) {
    suspend operator fun invoke(subjectId: String = SubjectCatalog.MATH): GenerateBoard = GenerateBoard(
        types = catalog.problemTypes(),
        questions = catalog.publicQuestions(subjectId, null),
        attemptedQuestionIds = states.attemptedQuestionIds(),
    )
}

sealed interface GenerateStart {
    data class Started(
        val sessionId: String,
        val questions: List<Question>,
        val configJson: String,
    ) : GenerateStart

    data object NoSelection : GenerateStart
    data object Shortage : GenerateStart
}

class StartGenerateSession(
    private val catalog: CatalogQuestionRepository,
    private val states: StudentProblemStateRepository,
    private val records: LearningRecordRepository,
) {
    suspend operator fun invoke(
        mode: SessionMode,
        unitIds: Set<String>,
        problemTypeIds: Set<String>,
        points: Set<Int>,
        startedAt: Long,
        subjectId: String = SubjectCatalog.MATH,
    ): GenerateStart {
        if (!canStartGenerate(problemTypeIds, unitIds, points)) return GenerateStart.NoSelection
        val allowedPoints = points.intersect(GENERATE_POINTS.toSet())
        if (allowedPoints.isEmpty()) return GenerateStart.NoSelection
        val questions = catalog.publicQuestions(subjectId, null)
        val picked = pickGenerateQuestions(
            questions = questions,
            attemptedQuestionIds = states.attemptedQuestionIds(),
            unitIds = unitIds,
            problemTypeIds = problemTypeIds,
            points = allowedPoints,
            unsolvedOnly = true,
        )
        if (picked.isEmpty()) return GenerateStart.Shortage
        val config = GenerateSessionConfig(
            unitIds = unitIds.sorted(),
            problemTypeIds = problemTypeIds.sorted(),
            points = allowedPoints.sorted(),
            unsolvedOnly = true,
        )
        val configJson = config.toJson()
        val sessionId = records.startSession(
            mode = mode,
            configJson = configJson,
            questionIds = picked.map { it.id },
            startedAt = startedAt,
        )
        return GenerateStart.Started(sessionId, picked, configJson)
    }
}
