package com.onell.botso.domain.model

/**
 * Resultado de sincronizar el horario de una materia con Room.
 *
 * `saved` contiene las sesiones insertadas o actualizadas (mismas que quedaron
 * en el formulario) y `removed` las que existían y ya no están.
 */
data class SessionChangeSet(
    val saved: List<ClassSession>,
    val removed: List<ClassSession>
)
