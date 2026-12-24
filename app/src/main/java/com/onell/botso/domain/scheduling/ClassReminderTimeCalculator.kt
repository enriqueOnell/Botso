package com.onell.botso.domain.scheduling

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/**
 * Calcula el instante de la próxima ocurrencia de una sesión de clase.
 *
 * Si la hora de hoy ya pasó, devuelve la misma hora de la semana siguiente.
 */
object ClassReminderTimeCalculator {

    fun nextOccurrenceMillis(
        dayOfWeek: Int,
        startTime: LocalTime,
        now: LocalDateTime = LocalDateTime.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): Long {
        val targetDay = DayOfWeek.of(dayOfWeek)
        val today = now.toLocalDate()
        var targetDate = today.with(TemporalAdjusters.nextOrSame(targetDay))
        var candidate = targetDate.atTime(startTime)

        if (!candidate.isAfter(now)) {
            targetDate = targetDate.plusWeeks(1)
            candidate = targetDate.atTime(startTime)
        }

        return candidate.atZone(zone).toInstant().toEpochMilli()
    }
}
