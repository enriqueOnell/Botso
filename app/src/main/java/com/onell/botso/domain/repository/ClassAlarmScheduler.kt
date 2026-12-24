package com.onell.botso.domain.repository

/**
 * Contrato para programar y cancelar alarmas de clase.
 *
 * Recibe el id de la **sesión** (una materia puede tener hasta dos sesiones y
 * cada una programa su propia alarma), el nombre de la materia y el instante
 * de inicio en milisegundos.
 */
interface ClassAlarmScheduler {
    fun scheduleClassReminder(sessionId: String, className: String, triggerTimeInMillis: Long)
    fun cancelClassReminder(sessionId: String)
}