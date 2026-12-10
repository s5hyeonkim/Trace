package kr.kotlines.trace.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kr.kotlines.trace.domain.ContentTier
import kr.kotlines.trace.domain.CurriculumUnit
import kr.kotlines.trace.domain.Difficulty
import kr.kotlines.trace.domain.Question
import kr.kotlines.trace.domain.Subject

@Entity(tableName = "subject")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val name: String,
)

@Entity(
    tableName = "curriculum_unit",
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
data class CurriculumUnitEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val name: String,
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
    ],
    indices = [Index("subjectId"), Index("unitId")],
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val unitId: String,
    val contentTier: String,
    val achievementStandard: String,
    val prompt: String,
    val choices: String,
    val answerIndex: Int,
    val explanation: String,
    val difficulty: String,
    val source: String,
)

private val choiceList = ListSerializer(String.serializer())

internal fun Question.toEntity(): QuestionEntity = QuestionEntity(
    id = id,
    subjectId = subjectId,
    unitId = unitId,
    contentTier = contentTier.name,
    achievementStandard = achievementStandard,
    prompt = prompt,
    choices = Json.encodeToString(choiceList, choices),
    answerIndex = answerIndex,
    explanation = explanation,
    difficulty = difficulty.name,
    source = source,
)

internal fun QuestionEntity.toDomain(): Question = Question(
    id = id,
    subjectId = subjectId,
    unitId = unitId,
    achievementStandard = achievementStandard,
    prompt = prompt,
    choices = Json.decodeFromString(choiceList, choices),
    answerIndex = answerIndex,
    explanation = explanation,
    difficulty = Difficulty.valueOf(difficulty),
    source = source,
    contentTier = ContentTier.valueOf(contentTier),
)

internal fun subjectsFrom(
    subjects: List<SubjectEntity>,
    units: List<CurriculumUnitEntity>,
): List<Subject> =
    subjects.map { subject ->
        Subject(
            id = subject.id,
            name = subject.name,
            units = units.filter { it.subjectId == subject.id }.map { CurriculumUnit(it.id, it.name) },
        )
    }
