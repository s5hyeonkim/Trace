package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.CatalogQuestionRepository
import kr.kotlines.trace.data.LearningRecordRepository
import kr.kotlines.trace.data.StudentProblemStateRepository
import kr.kotlines.trace.domain.GENERATE_POINTS
import kr.kotlines.trace.domain.GenerateKindCounts
import kr.kotlines.trace.domain.GenerateSessionConfig
import kr.kotlines.trace.domain.GenerateSolvedPolicy
import kr.kotlines.trace.domain.GenerateSummary
import kr.kotlines.trace.domain.KindGenerateCount
import kr.kotlines.trace.domain.ProblemType
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.SessionMode
import kr.kotlines.trace.domain.SubjectCatalog
import kr.kotlines.trace.domain.TypeGenerateCount
import kr.kotlines.trace.domain.UnitGenerateCount
import kr.kotlines.trace.domain.canStartGenerate
import kr.kotlines.trace.domain.generateSolvedPolicy
import kr.kotlines.trace.domain.generateSummary
import kr.kotlines.trace.domain.kindGenerateCounts
import kr.kotlines.trace.domain.pickGenerateQuestions
import kr.kotlines.trace.domain.pickGenerateQuestionsByKind
import kr.kotlines.trace.domain.typeGenerateCounts
import kr.kotlines.trace.domain.unitGenerateCounts

data class GenerateBoard(
    val types: List<ProblemType>,
    val questions: List<Question>,
    val attemptedQuestionIds: Set<String>,
) {
    fun counts(unitIds: Set<String>): List<TypeGenerateCount> =
        typeGenerateCounts(types, questions, attemptedQuestionIds, unitIds)

    fun unitCounts(unitIds: List<String>): List<UnitGenerateCount> =
        unitGenerateCounts(unitIds, questions, attemptedQuestionIds)

    fun kindCounts(
        unitIds: Set<String>,
        problemTypeIds: Set<String>,
        points: Set<Int>,
    ): List<KindGenerateCount> =
        kindGenerateCounts(questions, attemptedQuestionIds, unitIds, problemTypeIds, points)

    fun summary(kindCounts: GenerateKindCounts): GenerateSummary = generateSummary(kindCounts)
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
        kindCounts: GenerateKindCounts? = null,
        unsolvedOnly: Boolean = true,
        fillWithSolved: Boolean = false,
    ): GenerateStart {
        val policy = generateSolvedPolicy(unsolvedOnly, fillWithSolved)
        if (!canStartGenerate(problemTypeIds, unitIds, points, kindCounts)) return GenerateStart.NoSelection
        val allowedPoints = points.intersect(GENERATE_POINTS.toSet())
        if (allowedPoints.isEmpty()) return GenerateStart.NoSelection
        val questions = catalog.publicQuestions(subjectId, null)
        val attempted = states.attemptedQuestionIds()
        val picked = if (kindCounts == null) {
            pickGenerateQuestions(
                questions = questions,
                attemptedQuestionIds = attempted,
                unitIds = unitIds,
                problemTypeIds = problemTypeIds,
                points = allowedPoints,
                unsolvedOnly = policy != GenerateSolvedPolicy.IncludeSolved,
            ).let { pool ->
                if (policy != GenerateSolvedPolicy.FillWithSolved || pool.isNotEmpty()) pool
                else pickGenerateQuestions(
                    questions = questions,
                    attemptedQuestionIds = attempted,
                    unitIds = unitIds,
                    problemTypeIds = problemTypeIds,
                    points = allowedPoints,
                    unsolvedOnly = false,
                )
            }
        } else {
            pickGenerateQuestionsByKind(
                questions = questions,
                attemptedQuestionIds = attempted,
                unitIds = unitIds,
                problemTypeIds = problemTypeIds,
                points = allowedPoints,
                kindCounts = kindCounts,
                solvedPolicy = policy,
            )
        }
        if (picked.isEmpty()) return GenerateStart.Shortage
        val config = GenerateSessionConfig(
            unitIds = unitIds.sorted(),
            problemTypeIds = problemTypeIds.sorted(),
            points = allowedPoints.sorted(),
            unsolvedOnly = unsolvedOnly,
            kindCounts = kindCounts?.clamped(),
            solvedPolicy = policy,
            fillWithSolved = fillWithSolved && unsolvedOnly,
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
