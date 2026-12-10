package kr.kotlines.trace.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kr.kotlines.trace.domain.ExamQuestionRef
import kr.kotlines.trace.domain.ExamType

@Entity(
    tableName = "exam_question_ref",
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
data class ExamQuestionRefEntity(
    @PrimaryKey val id: String,
    val year: Int,
    val examType: String,
    val subjectId: String,
    val number: Int,
    val answerNumber: Int?,
    val explanation: String,
    val officialUrl: String?,
)

internal fun ExamQuestionRef.toEntity(): ExamQuestionRefEntity = ExamQuestionRefEntity(
    id = id,
    year = year,
    examType = examType.name,
    subjectId = subjectId,
    number = number,
    answerNumber = answerNumber,
    explanation = explanation,
    officialUrl = officialUrl,
)

internal fun ExamQuestionRefEntity.toDomain(): ExamQuestionRef = ExamQuestionRef(
    year = year,
    examType = ExamType.valueOf(examType),
    subjectId = subjectId,
    number = number,
    answerNumber = answerNumber,
    explanation = explanation,
    officialUrl = officialUrl,
)
