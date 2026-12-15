package kr.kotlines.trace.data.local

import kr.kotlines.trace.data.SampleExamRefs
import kr.kotlines.trace.data.SubjectRepository
import kr.kotlines.trace.domain.ExamQuestionRef

interface ExamRefStore {
    suspend fun all(): List<ExamQuestionRef>
    suspend fun findById(id: String): ExamQuestionRef?
}

class RoomExamRefStore(
    private val dao: ExamRefDao,
    private val subjects: SubjectRepository,
) : ExamRefStore {
    override suspend fun all(): List<ExamQuestionRef> {
        seedIfEmpty()
        return dao.all().map { it.toDomain() }
    }

    override suspend fun findById(id: String): ExamQuestionRef? {
        seedIfEmpty()
        return dao.find(id)?.toDomain()
    }

    private suspend fun seedIfEmpty() {
        if (dao.count() > 0) return
        subjects.all()
        dao.insertAll(SampleExamRefs.all.map { it.toEntity() })
    }
}
