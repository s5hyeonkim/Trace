package kr.kotlines.trace

import kr.kotlines.trace.data.SampleExamRefs
import kr.kotlines.trace.domain.ExamGradeOutcome
import kr.kotlines.trace.domain.usecase.GradeExamRef
import kotlin.test.Test
import kotlin.test.assertIs

class GradeExamRefTest {
    @Test
    fun missingAnswerIsNotGraded() {
        val ref = SampleExamRefs.all.first()
        assertIs<ExamGradeOutcome.AnswerNotEntered>(GradeExamRef()(ref, 1))
    }
}
