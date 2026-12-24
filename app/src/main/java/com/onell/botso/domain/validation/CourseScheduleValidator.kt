package com.onell.botso.domain.validation

import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.CourseWithSession
import java.time.LocalTime

/**
 * Conflicto detectado en un bloque de horario del formulario de materia.
 */
sealed interface SessionConflict {
    val sessionId: String

    data class InvalidRange(override val sessionId: String) : SessionConflict

    data class OwnOverlap(
        override val sessionId: String,
        val otherSessionId: String
    ) : SessionConflict

    data class OtherCourseOverlap(
        override val sessionId: String,
        val otherCourseName: String,
        val otherDayOfWeek: Int,
        val otherStartTime: LocalTime,
        val otherEndTime: LocalTime
    ) : SessionConflict
}

/**
 * Resultado de validar el conjunto de sesiones de una materia.
 */
data class ScheduleValidation(val conflicts: List<SessionConflict>) {
    val isValid: Boolean get() = conflicts.isEmpty()

    fun conflictsFor(sessionId: String): List<SessionConflict> =
        conflicts.filter { it.sessionId == sessionId }
}

/**
 * Validación pura de horarios de clase.
 *
 * Reglas:
 * - `endTime` debe ser estrictamente posterior a `startTime`.
 * - Las sesiones de una misma materia no pueden solaparse entre sí.
 * - Ninguna sesión puede solaparse con una sesión de otra materia del mismo semestre.
 *
 * El solapamiento usa intervalos semiabiertos: `08:00–10:00` y `10:00–12:00`
 * conviven; el mismo día se permite mientras no haya solapamiento.
 */
object CourseScheduleValidator {

    fun validate(
        sessions: List<ClassSession>,
        otherCourseSessions: List<CourseWithSession>
    ): ScheduleValidation {
        val conflicts = mutableListOf<SessionConflict>()

        sessions.forEach { session ->
            if (session.endTime <= session.startTime) {
                conflicts += SessionConflict.InvalidRange(session.id)
            }
        }

        for (i in sessions.indices) {
            for (j in i + 1 until sessions.size) {
                val first = sessions[i]
                val second = sessions[j]
                if (overlaps(first, second)) {
                    conflicts += SessionConflict.OwnOverlap(
                        sessionId = first.id,
                        otherSessionId = second.id
                    )
                    conflicts += SessionConflict.OwnOverlap(
                        sessionId = second.id,
                        otherSessionId = first.id
                    )
                }
            }
        }

        sessions.forEach { session ->
            otherCourseSessions.forEach { other ->
                if (other.course.id == session.courseId) return@forEach
                if (overlaps(session, other.session)) {
                    conflicts += SessionConflict.OtherCourseOverlap(
                        sessionId = session.id,
                        otherCourseName = other.course.name,
                        otherDayOfWeek = other.session.dayOfWeek,
                        otherStartTime = other.session.startTime,
                        otherEndTime = other.session.endTime
                    )
                }
            }
        }

        return ScheduleValidation(conflicts)
    }

    private fun overlaps(first: ClassSession, second: ClassSession): Boolean =
        first.dayOfWeek == second.dayOfWeek &&
            first.startTime < second.endTime &&
            second.startTime < first.endTime
}
