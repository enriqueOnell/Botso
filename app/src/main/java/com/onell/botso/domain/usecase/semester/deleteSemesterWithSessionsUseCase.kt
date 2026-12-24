package com.onell.botso.domain.usecase.semester

import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Semester
import com.onell.botso.domain.repository.ClassAlarmScheduler
import com.onell.botso.domain.repository.SemesterRepository
import javax.inject.Inject

/**
 * Caso de uso: eliminar un semestre cancelando antes las alarmas de todas las
 * sesiones de sus materias.
 */
class DeleteSemesterWithSessionsUseCase @Inject constructor(
    private val semesterRepository: SemesterRepository,
    private val alarmScheduler: ClassAlarmScheduler
) {
    suspend operator fun invoke(semester: Semester, sessions: List<ClassSession>) {
        sessions.forEach { session ->
            runCatching { alarmScheduler.cancelClassReminder(session.id) }
        }
        sessions.map { it.courseId }.distinct().forEach { courseId ->
            runCatching { alarmScheduler.cancelClassReminder(courseId) }
        }
        semesterRepository.deleteSemester(semester)
    }
}
