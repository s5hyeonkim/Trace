package kr.kotlines.trace.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val LOCAL_PROFILE_ID: String = "local"

@Entity(tableName = "exam_session")
data class ExamSessionEntity(
    @PrimaryKey val id: String,
    val mode: String,
    val config: String,
    val status: String,
    val startedAt: Long,
    val submittedAt: Long?,
    val score: Int?,
    val maxScore: Int?,
)

@Entity(
    tableName = "session_item",
    foreignKeys = [
        ForeignKey(
            entity = ExamSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId"), Index("questionId")],
)
data class SessionItemEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val questionId: String,
    val orderNo: Int,
)

@Entity(
    tableName = "answer",
    foreignKeys = [
        ForeignKey(
            entity = SessionItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionItemId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("questionId"), Index("gradedDay")],
)
data class AnswerEntity(
    @PrimaryKey val sessionItemId: String,
    val questionId: String,
    val choiceNo: Int?,
    val shortAnswer: String?,
    val essayText: String?,
    val markedDifficult: Boolean,
    val isCorrect: Boolean?,
    val score: Int?,
    val gradedBy: String?,
    val answeredAt: Long,
    val gradedAt: Long?,
    val gradedDay: String?,
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val provider: String,
    val grade: String,
    val ageConfirmedAt: Long,
    val termsAgreedAt: Long,
    val privacyAgreedAt: Long,
    val overseasConsentAt: Long?,
    val onboardedAt: Long,
)

data class UnitGradedRow(
    val unitId: String,
    val gradedAt: Long,
)
