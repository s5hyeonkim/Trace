package kr.kotlines.trace.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kr.kotlines.trace.domain.BaseProblem
import kr.kotlines.trace.domain.ContentTier
import kr.kotlines.trace.domain.Course
import kr.kotlines.trace.domain.CurriculumUnit
import kr.kotlines.trace.domain.EssayRubric
import kr.kotlines.trace.domain.ExplanationStep
import kr.kotlines.trace.domain.ProblemType
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.QuestionKind
import kr.kotlines.trace.domain.ShortAnswerMatch
import kr.kotlines.trace.domain.StudentProblemState
import kr.kotlines.trace.domain.Subject

@Entity(tableName = "subject")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val name: String,
)

@Entity(
    tableName = "course",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("subjectId")],
)
data class CourseEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val name: String,
    val sortOrder: Int,
)

@Entity(
    tableName = "curriculum_unit",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("courseId")],
)
data class CurriculumUnitEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val name: String,
    val sortOrder: Int,
)

@Entity(
    tableName = "problem_types",
    foreignKeys = [
        ForeignKey(
            entity = CurriculumUnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("unitId")],
)
data class ProblemTypeEntity(
    @PrimaryKey val id: String,
    val unitId: String,
    val name: String,
    val achievementCodes: String,
)

@Entity(
    tableName = "base_problems",
    foreignKeys = [
        ForeignKey(
            entity = ProblemTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["problemTypeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("problemTypeId")],
)
data class BaseProblemEntity(
    @PrimaryKey val id: String,
    val problemTypeId: String,
    val statement: String,
)

@Entity(
    tableName = "question",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CurriculumUnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ProblemTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["problemTypeId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = BaseProblemEntity::class,
            parentColumns = ["id"],
            childColumns = ["baseProblemId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("subjectId"),
        Index("unitId"),
        Index("problemTypeId"),
        Index("baseProblemId"),
        Index(value = ["unitId", "number"], unique = true),
    ],
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val unitId: String,
    val number: Int,
    val problemTypeId: String,
    val baseProblemId: String,
    val kind: String,
    val points: Int,
    val contentTier: String,
    val prompt: String,
    val choices: String,
    val answerIndex: Int?,
    val shortAnswer: String?,
    val shortAnswerMatch: String,
    val acceptedAnswers: String,
    val essayRubric: String?,
    val intent: String,
    val steps: String,
    val source: String,
)

private val choiceList = ListSerializer(String.serializer())
private val stepList = ListSerializer(ExplanationStep.serializer())
private val rubricJson = Json { ignoreUnknownKeys = true }

internal fun Question.toEntity(): QuestionEntity = QuestionEntity(
    id = id,
    subjectId = subjectId,
    unitId = unitId,
    number = number,
    problemTypeId = problemTypeId,
    baseProblemId = baseProblemId,
    kind = kind.name,
    points = points,
    contentTier = contentTier.name,
    prompt = prompt,
    choices = Json.encodeToString(choiceList, choices),
    answerIndex = answerIndex,
    shortAnswer = shortAnswer,
    shortAnswerMatch = shortAnswerMatch.name,
    acceptedAnswers = Json.encodeToString(choiceList, acceptedAnswers),
    essayRubric = essayRubric?.let { rubricJson.encodeToString(EssayRubric.serializer(), it) },
    intent = intent,
    steps = Json.encodeToString(stepList, steps),
    source = source,
)

internal fun QuestionEntity.toDomain(): Question = Question(
    id = id,
    subjectId = subjectId,
    unitId = unitId,
    number = number,
    problemTypeId = problemTypeId,
    baseProblemId = baseProblemId,
    kind = QuestionKind.valueOf(kind),
    points = points,
    prompt = prompt,
    choices = Json.decodeFromString(choiceList, choices),
    answerIndex = answerIndex,
    shortAnswer = shortAnswer,
    shortAnswerMatch = ShortAnswerMatch.valueOf(shortAnswerMatch),
    acceptedAnswers = Json.decodeFromString(choiceList, acceptedAnswers),
    essayRubric = essayRubric?.let { rubricJson.decodeFromString(EssayRubric.serializer(), it) },
    intent = intent,
    steps = Json.decodeFromString(stepList, steps),
    contentTier = ContentTier.valueOf(contentTier),
    source = source,
)

internal fun ProblemType.toEntity(): ProblemTypeEntity =
    ProblemTypeEntity(id, unitId, name, Json.encodeToString(choiceList, achievementCodes))

internal fun ProblemTypeEntity.toDomain(): ProblemType =
    ProblemType(id, unitId, name, Json.decodeFromString(choiceList, achievementCodes))

internal fun BaseProblem.toEntity(): BaseProblemEntity = BaseProblemEntity(id, problemTypeId, statement)

@Entity(
    tableName = "student_problem_state",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("questionId")],
)
data class StudentProblemStateEntity(
    @PrimaryKey val questionId: String,
    val status: String,
    val markedDifficult: Boolean,
    val updatedAt: Long,
)

internal fun StudentProblemState.toEntity(questionId: String, updatedAt: Long): StudentProblemStateEntity =
    StudentProblemStateEntity(questionId, status.name, markedDifficult, updatedAt)

internal fun subjectsFrom(
    subjects: List<SubjectEntity>,
    courses: List<CourseEntity>,
    units: List<CurriculumUnitEntity>,
): List<Subject> =
    subjects.map { subject ->
        Subject(
            id = subject.id,
            name = subject.name,
            courses = courses
                .filter { it.subjectId == subject.id }
                .sortedBy { it.sortOrder }
                .map { course ->
                    Course(
                        id = course.id,
                        name = course.name,
                        units = units
                            .filter { it.courseId == course.id }
                            .sortedBy { it.sortOrder }
                            .map { CurriculumUnit(it.id, it.name) },
                    )
                },
        )
    }
