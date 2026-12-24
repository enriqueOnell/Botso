package com.onell.botso.domain.usecase.course

import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.repository.ClassAlarmScheduler
import com.onell.botso.domain.repository.CourseRepository
import javax.inject.Inject

/**
 * Caso de uso: eliminar una materia cancelando antes las alarmas de todas sus
 * sesiones (y la alarma legacy identificada por id de curso).
 */
class DeleteCourseWithSessionsUseCase @Inject constructor(
    private val courseRepository: CourseRepository,
    private val alarmScheduler: ClassAlarmScheduler
) {
    suspend operator fun invoke(course: Course, sessions: List<ClassSession>) {
        sessions.forEach { session ->
            runCatching { alarmScheduler.cancelClassReminder(session.id) }
        }
        runCatching { alarmScheduler.cancelClassReminder(course.id) }
        courseRepository.deleteCourse(course)
    }
}
