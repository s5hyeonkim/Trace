package kr.kotlines.trace.domain.usecase

import kr.kotlines.trace.data.SubjectRepository
import kr.kotlines.trace.domain.Subject
import kr.kotlines.trace.domain.SubjectCatalog

/** 저장 순서가 아니라 카탈로그 순서로 과목을 돌려준다. 단원이 없으면 준비 중이다. */
class ListSubjects(
    private val subjects: SubjectRepository,
) {
    suspend operator fun invoke(): List<Subject> {
        val stored = subjects.all()
        val order = SubjectCatalog.all.map { it.id }
        return stored
            .sortedBy { subject ->
                val index = order.indexOf(subject.id)
                if (index == -1) order.size else index
            }
            .map { subject ->
                val catalog = SubjectCatalog.find(subject.id) ?: return@map subject
                val courseOrder = catalog.courses.map { it.id }
                if (courseOrder.isEmpty()) subject
                else subject.copy(
                    courses = subject.courses
                        .sortedBy { course ->
                            val index = courseOrder.indexOf(course.id)
                            if (index == -1) courseOrder.size else index
                        }
                        .map { course ->
                            val unitOrder = catalog.courses
                                .firstOrNull { it.id == course.id }
                                ?.units
                                ?.map { it.id }
                                .orEmpty()
                            course.copy(
                                units = course.units.sortedBy { unit ->
                                    val index = unitOrder.indexOf(unit.id)
                                    if (index == -1) unitOrder.size else index
                                },
                            )
                        },
                )
            }
    }
}
