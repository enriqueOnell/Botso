package com.onell.botso.ui.components.dialogs

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.CourseWithSession
import com.onell.botso.domain.model.CourseWithSessions
import com.onell.botso.domain.validation.CourseScheduleValidator
import com.onell.botso.domain.validation.SessionConflict
import com.onell.botso.ui.components.common.BotsoBottomSheet
import com.onell.botso.ui.theme.BotsoTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

private val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

private data class SessionDraft(
    val id: String,
    val dayOfWeek: Int,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val room: String,
    val isRemote: Boolean
)

private fun defaultDraft(): SessionDraft = SessionDraft(
    id = UUID.randomUUID().toString(),
    dayOfWeek = 1,
    startTime = LocalTime.of(8, 0),
    endTime = LocalTime.of(10, 0),
    room = "",
    isRemote = false
)

private fun ClassSession.toDraft(): SessionDraft = SessionDraft(
    id = id,
    dayOfWeek = dayOfWeek,
    startTime = startTime,
    endTime = endTime,
    room = room,
    isRemote = isRemote
)

private fun SessionDraft.toDomain(courseId: String): ClassSession = ClassSession(
    id = id,
    courseId = courseId,
    dayOfWeek = dayOfWeek,
    startTime = startTime,
    endTime = endTime,
    room = if (isRemote) "" else room.trim(),
    isRemote = isRemote
)

private fun SessionConflict.toMessage(timeFormatter: DateTimeFormatter): String = when (this) {
    is SessionConflict.InvalidRange ->
        "La hora de fin debe ser posterior a la de inicio."
    is SessionConflict.OwnOverlap ->
        "Este horario se cruza con el otro horario de la materia."
    is SessionConflict.OtherCourseOverlap ->
        "Se cruza con «$otherCourseName» (${dayNames.getOrElse(otherDayOfWeek - 1) { "" }} " +
            "${otherStartTime.format(timeFormatter)}–${otherEndTime.format(timeFormatter)})."
}

/**
 * Hoja inferior para crear o editar un curso y sus 1–2 sesiones de horario.
 *
 * El formulario abre con un bloque (o con los horarios guardados si está
 * editando) y permite añadir un segundo bloque con su propio UUID. La
 * validación de rangos y cruces se calcula en vivo contra las demás materias
 * del mismo semestre. Eliminar una sesión solo la quita del estado del
 * formulario; el borrado real ocurre al confirmar.
 */
@Composable
fun AddEditCourseDialog(
    onDismiss: () -> Unit,
    onConfirm: (Course, List<ClassSession>) -> Unit,
    modifier: Modifier = Modifier,
    semesterId: String = "",
    courseWithSessions: CourseWithSessions? = null,
    otherCourseSessions: List<CourseWithSession> = emptyList()
) {
    val courseId = remember(courseWithSessions) {
        courseWithSessions?.course?.id?.takeIf { it.isNotBlank() }
            ?: UUID.randomUUID().toString()
    }
    val currentSemesterId = remember(courseWithSessions) {
        courseWithSessions?.course?.semesterId?.takeIf { it.isNotBlank() }
            ?: semesterId
    }
    var name by remember(courseWithSessions) {
        mutableStateOf(
            courseWithSessions?.course?.name ?: ""
        )
    }
    var professor by remember(courseWithSessions) {
        mutableStateOf(
            courseWithSessions?.course?.professor ?: ""
        )
    }
    val drafts = remember(courseWithSessions) {
        mutableStateListOf<SessionDraft>().apply {
            addAll(
                courseWithSessions?.sessions
                    ?.takeIf { it.isNotEmpty() }
                    ?.map { it.toDraft() }
                    ?: listOf(defaultDraft())
            )
        }
    }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val isNewCourse = courseWithSessions?.course == null

    val validation = remember(drafts.toList(), otherCourseSessions, courseId) {
        CourseScheduleValidator.validate(
            sessions = drafts.map { it.toDomain(courseId) },
            otherCourseSessions = otherCourseSessions
        )
    }

    val confirmEnabled = name.isNotBlank() &&
        professor.isNotBlank() &&
        drafts.all { it.isRemote || it.room.isNotBlank() } &&
        validation.isValid

    BotsoBottomSheet(
        title = if (isNewCourse) "Nueva materia" else "Editar materia",
        subtitle = "Completa la materia y hasta dos horarios.",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        onDismiss = onDismiss,
        onConfirm = {
            if (confirmEnabled) {
                val newCourse = Course(
                    id = courseId,
                    semesterId = currentSemesterId,
                    name = name,
                    professor = professor
                )
                val newSessions = drafts.map { it.toDomain(courseId) }
                onConfirm(newCourse, newSessions)
            }
        },
        confirmLabel = if (isNewCourse) "Añadir" else "Guardar",
        confirmEnabled = confirmEnabled,
        modifier = modifier
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre de la materia") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            singleLine = true
        )

        OutlinedTextField(
            value = professor,
            onValueChange = { professor = it },
            label = { Text("Profesor") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            singleLine = true
        )

        drafts.forEachIndexed { index, draft ->
            key(draft.id) {
                CourseSessionBlock(
                    index = index,
                    draft = draft,
                    conflicts = validation.conflictsFor(draft.id),
                    canDelete = drafts.size == 2,
                    onDraftChange = { updatedDraft ->
                        val position = drafts.indexOfFirst { it.id == updatedDraft.id }
                        if (position >= 0) drafts[position] = updatedDraft
                    },
                    onRemove = {
                        if (drafts.size == 2) {
                            drafts.removeAll { it.id == draft.id }
                        }
                    }
                )
            }
        }

        if (drafts.size == 1) {
            OutlinedButton(
                onClick = { drafts.add(defaultDraft()) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Añadir segundo horario",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CourseSessionBlock(
    index: Int,
    draft: SessionDraft,
    conflicts: List<SessionConflict>,
    canDelete: Boolean,
    onDraftChange: (SessionDraft) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedDay by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Horario ${index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (canDelete) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Eliminar horario",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(
                        expanded = expandedDay,
                        onExpandedChange = { expandedDay = !expandedDay }
                    ) {
                        OutlinedTextField(
                            value = dayNames.getOrElse(draft.dayOfWeek - 1) { "" },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Día de clase") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDay) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                            shape = MaterialTheme.shapes.small
                        )
                        ExposedDropdownMenu(
                            expanded = expandedDay,
                            onDismissRequest = { expandedDay = false },
                            shape = MaterialTheme.shapes.medium,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            dayNames.forEachIndexed { dayIndex, day ->
                                DropdownMenuItem(
                                    text = { Text(day) },
                                    onClick = {
                                        onDraftChange(draft.copy(dayOfWeek = dayIndex + 1))
                                        expandedDay = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = draft.startTime.format(timeFormatter),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Inicio") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showStartTimePicker = true }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = draft.endTime.format(timeFormatter),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Fin") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showEndTimePicker = true }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = if (draft.isRemote) "Remota" else draft.room,
                onValueChange = { onDraftChange(draft.copy(room = it)) },
                enabled = !draft.isRemote,
                label = { Text("Ubicación") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                singleLine = true
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Clase remota",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Sin aula física",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.isRemote,
                        onCheckedChange = { remote ->
                            onDraftChange(
                                draft.copy(
                                    isRemote = remote,
                                    room = if (remote) "" else draft.room
                                )
                            )
                        }
                    )
                }
            }

            if (!draft.isRemote && draft.room.isBlank()) {
                SessionErrorSurface(message = "Indica el aula o activa clase remota.")
            }

            conflicts.forEach { conflict ->
                SessionErrorSurface(message = conflict.toMessage(timeFormatter))
            }
        }
    }

    if (showStartTimePicker) {
        BotsoTimePickerDialog(
            onDismiss = { showStartTimePicker = false },
            onConfirm = { hour, minute ->
                onDraftChange(draft.copy(startTime = LocalTime.of(hour, minute)))
                showStartTimePicker = false
            },
            initialHour = draft.startTime.hour,
            initialMinute = draft.startTime.minute
        )
    }

    if (showEndTimePicker) {
        BotsoTimePickerDialog(
            onDismiss = { showEndTimePicker = false },
            onConfirm = { hour, minute ->
                onDraftChange(draft.copy(endTime = LocalTime.of(hour, minute)))
                showEndTimePicker = false
            },
            initialHour = draft.endTime.hour,
            initialMinute = draft.endTime.minute
        )
    }
}

@Composable
private fun SessionErrorSurface(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Preview(name = "AddEditCourse New Light", showBackground = true, heightDp = 900)
@Preview(
    name = "AddEditCourse New Dark",
    showBackground = true,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditCourseDialogPreview() {
    BotsoTheme {
        AddEditCourseDialog(
            semesterId = "semester-preview",
            onDismiss = {},
            onConfirm = { _, _ -> }
        )
    }
}

@Preview(name = "AddEditCourse Edit Light", showBackground = true, heightDp = 1100)
@Preview(
    name = "AddEditCourse Edit Dark",
    showBackground = true,
    heightDp = 1100,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditCourseDialogEditPreview() {
    BotsoTheme {
        AddEditCourseDialog(
            onDismiss = {},
            onConfirm = { _, _ -> },
            courseWithSessions = CourseWithSessions(
                course = Course(
                    id = "course-preview",
                    semesterId = "semester-preview",
                    name = "Redes de Computadores",
                    professor = "PhD. Camila Duarte"
                ),
                sessions = listOf(
                    ClassSession(
                        id = "session-preview-1",
                        courseId = "course-preview",
                        dayOfWeek = 3,
                        startTime = LocalTime.of(10, 0),
                        endTime = LocalTime.of(12, 0),
                        room = "Laboratorio 4",
                        isRemote = false
                    ),
                    ClassSession(
                        id = "session-preview-2",
                        courseId = "course-preview",
                        dayOfWeek = 5,
                        startTime = LocalTime.of(14, 0),
                        endTime = LocalTime.of(16, 0),
                        room = "",
                        isRemote = true
                    )
                )
            )
        )
    }
}

@Preview(name = "AddEditCourse Conflict Light", showBackground = true, heightDp = 1100)
@Preview(
    name = "AddEditCourse Conflict Dark",
    showBackground = true,
    heightDp = 1100,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditCourseDialogConflictPreview() {
    BotsoTheme {
        AddEditCourseDialog(
            onDismiss = {},
            onConfirm = { _, _ -> },
            courseWithSessions = CourseWithSessions(
                course = Course(
                    id = "course-preview",
                    semesterId = "semester-preview",
                    name = "Redes de Computadores",
                    professor = "PhD. Camila Duarte"
                ),
                sessions = listOf(
                    ClassSession(
                        id = "session-preview-1",
                        courseId = "course-preview",
                        dayOfWeek = 1,
                        startTime = LocalTime.of(8, 0),
                        endTime = LocalTime.of(10, 0),
                        room = "Laboratorio 4",
                        isRemote = false
                    ),
                    ClassSession(
                        id = "session-preview-2",
                        courseId = "course-preview",
                        dayOfWeek = 1,
                        startTime = LocalTime.of(9, 0),
                        endTime = LocalTime.of(11, 0),
                        room = "Laboratorio 4",
                        isRemote = false
                    )
                )
            ),
            otherCourseSessions = listOf(
                CourseWithSession(
                    course = Course(
                        id = "other-course",
                        semesterId = "semester-preview",
                        name = "Bases de Datos",
                        professor = "Ing. Laura Restrepo"
                    ),
                    session = ClassSession(
                        id = "other-session",
                        courseId = "other-course",
                        dayOfWeek = 1,
                        startTime = LocalTime.of(10, 0),
                        endTime = LocalTime.of(12, 0),
                        room = "Bloque B · 302",
                        isRemote = false
                    )
                )
            )
        )
    }
}
