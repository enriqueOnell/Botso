package com.onell.botso.domain.usecase.course

import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.repository.ClassAlarmScheduler
import com.onell.botso.domain.repository.CourseRepository
import com.onell.botso.domain.repository.SettingsRepository
import com.onell.botso.domain.scheduling.ClassReminderTimeCalculator
import com.onell.botso.domain.validation.CourseScheduleValidator
import com.onell.botso.domain.validation.ScheduleValidation
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Resultado de guardar una materia con sus sesiones.
 */
sealed interface SaveCourseResult {
    data object Saved : SaveCourseResult
    data object InvalidSessionCount : SaveCourseResult
    data class InvalidSchedule(val validation: ScheduleValidation) : SaveCourseResult
}

/**
 * Caso de uso: crear o editar una materia y sincronizar sus 1–2 sesiones.
 *
 * Valida el conteo y los cruces antes de persistir, guarda materia + sesiones
 * en una transacción y solo después reprograma/cancela las alarmas de cada
 * sesión. Las alarmas nunca hacen fallar el guardado.
 */
class SaveCourseWithSessionsUseCase @Inject constructor(
    private val courseRepository: CourseRepository,
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: ClassAlarmScheduler
) {
    suspend operator fun invoke(
        course: Course,
        sessions: List<ClassSession>
    ): SaveCourseResult {
        if (sessions.size !in 1..2) return SaveCourseResult.InvalidSessionCount

        val otherCourseSessions = courseRepository.getSessionsForSemesterOnce(course.semesterId)
            .filter { it.course.id != course.id }

        val validation = CourseScheduleValidator.validate(sessions, otherCourseSessions)
        if (!validation.isValid) return SaveCourseResult.InvalidSchedule(validation)

        val changes = courseRepository.saveCourseWithSessions(course, sessions)

        // Limpieza de la alarma legacy identificada por id de curso.
        runCatching { alarmScheduler.cancelClassReminder(course.id) }

        val notificationsEnabled = runCatching {
            settingsRepository.isClassNotificationsEnabled.first()
        }.getOrDefault(false)

        if (notificationsEnabled) {
            changes.saved.forEach { session ->
                val triggerTimeInMillis = ClassReminderTimeCalculator.nextOccurrenceMillis(
                    dayOfWeek = session.dayOfWeek,
                    startTime = session.startTime
                )
                runCatching {
                    alarmScheduler.scheduleClassReminder(
                        sessionId = session.id,
                        className = course.name,
                        triggerTimeInMillis = triggerTimeInMillis
                    )
                }
            }
        } else {
            changes.saved.forEach { session ->
                runCatching { alarmScheduler.cancelClassReminder(session.id) }
            }
        }

        changes.removed.forEach { session ->
            runCatching { alarmScheduler.cancelClassReminder(session.id) }
        }

        return SaveCourseResult.Saved
    }
}
