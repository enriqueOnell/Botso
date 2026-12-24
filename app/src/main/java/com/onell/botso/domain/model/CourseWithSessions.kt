package com.onell.botso.domain.model

/**
 * Fila de lectura curso + una sesión de horario.
 *
 * Se usa para pintar tarjetas de clase del día (Dashboard) y consultas de
 * sesiones sueltas sin volver a consultar la BD.
 */
data class CourseWithSession(
    val course: Course,
    val session: ClassSession
)

/**
 * Agregado curso + todas sus sesiones de horario.
 *
 * Se usa en Semestres y en el formulario de alta/edición de materias.
 */
data class CourseWithSessions(
    val course: Course,
    val sessions: List<ClassSession>
)
