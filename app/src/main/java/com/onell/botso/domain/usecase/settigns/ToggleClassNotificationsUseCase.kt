package com.onell.botso.domain.usecase.settigns

import com.onell.botso.domain.repository.ClassAlarmScheduler
import com.onell.botso.domain.repository.SettingsRepository
import com.onell.botso.domain.scheduling.ClassReminderTimeCalculator
import com.onell.botso.domain.usecase.semester.GetSemestersWithCoursesUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Caso de uso: activar/desactivar recordatorios de clase.
 *
 * Persiste la preferencia y, al activar, recorre todas las sesiones de todas las
 * materias para programar una alarma 30 minutos antes de la próxima ocurrencia
 * de cada una (si la hora ya pasó hoy, se programa para la semana siguiente).
 * Al desactivar, cancela las alarmas por id de sesión y limpia las alarmas
 * legacy identificadas por id de curso.
 */
class ToggleClassNotificationsUseCase @Inject constructor(
    private val repository: SettingsRepository,
    private val alarmScheduler: ClassAlarmScheduler,
    private val getSemestersWithCoursesUseCase: GetSemestersWithCoursesUseCase
) {
    suspend operator fun invoke(isEnabled: Boolean) {
        repository.toggleClassNotifications(isEnabled)

        val sessionRows = getSemestersWithCoursesUseCase().first()
            .flatMap { semester -> semester.courses }
            .flatMap { courseWithSessions ->
                courseWithSessions.sessions.map { session ->
                    courseWithSessions.course to session
                }
            }

        if (isEnabled) {
            sessionRows.groupBy { it.first.id }.forEach { (courseId, courseRows) ->
                // Limpieza de la alarma legacy identificada por id de curso.
                runCatching { alarmScheduler.cancelClassReminder(courseId) }

                courseRows.forEach { (course, session) ->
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
            }
        } else {
            sessionRows.forEach { (_, session) ->
                runCatching { alarmScheduler.cancelClassReminder(session.id) }
            }
            sessionRows.map { it.first.id }.distinct().forEach { courseId ->
                runCatching { alarmScheduler.cancelClassReminder(courseId) }
            }
        }
    }
}
