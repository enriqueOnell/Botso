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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.onell.botso.ui.components.common.BotsoBottomSheet
import com.onell.botso.ui.theme.BotsoTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * Hoja inferior para crear o editar un curso y su horario.
 *
 * Válida que el nombre, el profesor y la ubicación (o modalidad remota) estén
 * presentes antes de habilitar la acción principal. La lógica de construcción
 * de `Course` y `ClassSession` se conserva intacta; solo cambia la presentación.
 */
@Composable
fun AddEditCourseDialog(
    onDismiss: () -> Unit,
    onConfirm: (Course, ClassSession) -> Unit,
    modifier: Modifier = Modifier,
    semesterId: String = "",
    courseWithSession: CourseWithSession? = null
) {
    var courseId by remember(courseWithSession) {
        mutableStateOf(courseWithSession?.course?.id?.takeIf { it.isNotBlank() }
            ?: UUID.randomUUID().toString())
    }
    var sessionId by remember(courseWithSession) {
        mutableStateOf(courseWithSession?.session?.id?.takeIf { it.isNotBlank() } ?: courseId)
    }
    var currentSemesterId by remember(courseWithSession) {
        mutableStateOf(courseWithSession?.course?.semesterId?.takeIf { it.isNotBlank() }
            ?: semesterId)
    }
    var name by remember(courseWithSession) {
        mutableStateOf(
            courseWithSession?.course?.name ?: ""
        )
    }
    var dayOfWeek by remember(courseWithSession) {
        mutableIntStateOf(
            courseWithSession?.session?.dayOfWeek ?: 1
        )
    }
    var startTime by remember(courseWithSession) {
        mutableStateOf(
            courseWithSession?.session?.startTime ?: LocalTime.of(8, 0)
        )
    }
    var endTime by remember(courseWithSession) {
        mutableStateOf(
            courseWithSession?.session?.endTime ?: LocalTime.of(10, 0)
        )
    }
    var professor by remember(courseWithSession) {
        mutableStateOf(
            courseWithSession?.course?.professor ?: ""
        )
    }
    var location by remember(courseWithSession) {
        mutableStateOf(
            courseWithSession?.session?.room ?: ""
        )
    }
    var isRemote by remember(courseWithSession) {
        mutableStateOf(
            courseWithSession?.session?.isRemote ?: false
        )
    }

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    var expandedDay by remember { mutableStateOf(false) }
    val days = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
    val isNewCourse = courseWithSession?.course == null

    BotsoBottomSheet(
        title = if (isNewCourse) "Nueva materia" else "Editar materia",
        subtitle = "Completa la materia, el horario y el aula.",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        onDismiss = onDismiss,
        onConfirm = {
            if (name.isNotBlank()) {
                val newCourse = Course(
                    id = courseId,
                    semesterId = currentSemesterId,
                    name = name,
                    professor = professor
                )
                val newSession = ClassSession(
                    id = sessionId,
                    courseId = courseId,
                    dayOfWeek = dayOfWeek,
                    startTime = startTime,
                    endTime = endTime,
                    room = location,
                    isRemote = isRemote
                )
                onConfirm(newCourse, newSession)
            }
        },
        confirmLabel = if (isNewCourse) "Añadir" else "Guardar",
        confirmEnabled = name.isNotBlank() && professor.isNotBlank() && (location.isNotBlank() || isRemote),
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

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.weight(1f)) {
                ExposedDropdownMenuBox(
                    expanded = expandedDay,
                    onExpandedChange = { expandedDay = !expandedDay }
                ) {
                    OutlinedTextField(
                        value = days[dayOfWeek - 1],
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
                        days.forEachIndexed { index, day ->
                            DropdownMenuItem(
                                text = { Text(day) },
                                onClick = {
                                    dayOfWeek = index + 1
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
                        value = startTime.format(DateTimeFormatter.ofPattern("HH:mm")),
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
                        value = endTime.format(DateTimeFormatter.ofPattern("HH:mm")),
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
            value = if (isRemote) "Remota" else location,
            onValueChange = { location = it },
            enabled = !isRemote,
            label = { Text("Ubicación") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            singleLine = true
        )

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                Switch(checked = isRemote, onCheckedChange = { isRemote = it })
            }
        }
    }

    if (showStartTimePicker) {
        BotsoTimePickerDialog(
            onDismiss = { showStartTimePicker = false },
            onConfirm = { hour, minute ->
                startTime = LocalTime.of(hour, minute)
                showStartTimePicker = false
            },
            initialHour = startTime.hour,
            initialMinute = startTime.minute
        )
    }

    if (showEndTimePicker) {
        BotsoTimePickerDialog(
            onDismiss = { showEndTimePicker = false },
            onConfirm = { hour, minute ->
                endTime = LocalTime.of(hour, minute)
                showEndTimePicker = false
            },
            initialHour = endTime.hour,
            initialMinute = endTime.minute
        )
    }
}

@Preview(name = "AddEditCourse Light", showBackground = true, heightDp = 820)
@Preview(
    name = "AddEditCourse Dark",
    showBackground = true,
    heightDp = 820,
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

@Preview(name = "AddEditCourse Edit Light", showBackground = true, heightDp = 820)
@Preview(
    name = "AddEditCourse Edit Dark",
    showBackground = true,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditCourseDialogEditPreview() {
    BotsoTheme {
        AddEditCourseDialog(
            onDismiss = {},
            onConfirm = { _, _ -> },
            courseWithSession = CourseWithSession(
                course = Course(
                    id = "course-preview",
                    semesterId = "semester-preview",
                    name = "Redes de Computadores",
                    professor = "PhD. Camila Duarte"
                ),
                session = ClassSession(
                    id = "session-preview",
                    courseId = "course-preview",
                    dayOfWeek = 3,
                    startTime = LocalTime.of(10, 0),
                    endTime = LocalTime.of(12, 0),
                    room = "Laboratorio 4",
                    isRemote = false
                )
            )
        )
    }
}
