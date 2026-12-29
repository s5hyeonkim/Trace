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
    /** 간편 채점은 학생이 적은 초. 연습·시험 보기는 앱이 잰 초. */
    val elapsedSec: Int?,
    /** 보상형 광고로 연 시험지 해설의 만료 시각. 서버 값의 기기 캐시. */
    val explanationUnlockedUntil: Long?,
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
    val timeSpentSec: Int?,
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
    /** PDF 워터마크와 마이 화면. 아직 없으면 null. */
    val nickname: String?,
)

data class UnitGradedRow(
    val unitId: String,
    val gradedAt: Long,
)
