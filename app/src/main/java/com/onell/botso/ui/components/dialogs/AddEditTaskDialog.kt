package com.onell.botso.ui.components.dialogs

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.Task
import com.onell.botso.domain.model.TaskStatus
import com.onell.botso.ui.components.common.BotsoBottomSheet
import com.onell.botso.ui.theme.BotsoTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Hoja inferior para crear o editar una tarea.
 *
 * Incluye selector de materia, fecha, semana y prioridad. La prioridad manual
 * solo se habilita si la tarea vence en más de 3 días (las urgentes se marcan
 * automáticamente). Esa regla y la validación de campos se conservan intactas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskDialog(
    courses: List<Course>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, LocalDate, Boolean, Int, String) -> Unit,
    modifier: Modifier = Modifier,
    task: Task? = null
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var selectedCourseId by remember {
        mutableStateOf(
            task?.courseId ?: ""
        )
    }

    LaunchedEffect(courses) {
        if (selectedCourseId.isBlank() && courses.isNotEmpty()) {
            selectedCourseId = courses.first().id
        }
    }
    var isPriority by remember { mutableStateOf(task?.isPriority ?: false) }
    var week by remember { mutableIntStateOf(task?.week ?: 1) }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var expandedCourse by remember { mutableStateOf(false) }
    var expandedWeek by remember { mutableStateOf(false) }

    val initialDateMillis =
        task?.dueDate?.atStartOfDay(ZoneId.of("UTC"))?.toInstant()?.toEpochMilli()
            ?: System.currentTimeMillis()
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDateMillis
    )
    var showDatePicker by remember { mutableStateOf(false) }

    val isNewTask = task == null

    BotsoBottomSheet(
        title = if (isNewTask) "Nueva tarea" else "Editar tarea",
        subtitle = "Organiza la entrega dentro de tu semana.",
        icon = Icons.AutoMirrored.Rounded.Assignment,
        onDismiss = onDismiss,
        onConfirm = {
            if (title.isNotBlank() && selectedCourseId.isNotBlank()) {
                val dueDateMillis =
                    datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                val dueDate = Instant.ofEpochMilli(dueDateMillis)
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()
                onConfirm(
                    selectedCourseId,
                    title,
                    dueDate,
                    isPriority,
                    week,
                    description
                )
            }
        },
        confirmLabel = if (isNewTask) "Añadir" else "Guardar",
        confirmEnabled = title.isNotBlank() && selectedCourseId.isNotBlank() &&
                courses.isNotEmpty() && description.isNotBlank(),
        modifier = modifier
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título de la tarea") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            singleLine = true
        )

        ExposedDropdownMenuBox(
            expanded = expandedCourse,
            onExpandedChange = { expandedCourse = !expandedCourse }
        ) {
            OutlinedTextField(
                value = courses.find { it.id == selectedCourseId }?.name
                    ?: "Seleccionar materia",
                onValueChange = {},
                readOnly = true,
                label = { Text("Materia") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCourse) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            )
            ExposedDropdownMenu(
                expanded = expandedCourse,
                onDismissRequest = { expandedCourse = false },
                shape = MaterialTheme.shapes.medium,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                courses.forEach { course ->
                    DropdownMenuItem(
                        text = { Text(course.name) },
                        onClick = {
                            selectedCourseId = course.id
                            expandedCourse = false
                        }
                    )
                }
            }
        }
        if (courses.isEmpty()) {
            Text(
                text = "No hay materias disponibles.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = datePickerState.selectedDateMillis?.let { millis ->
                    Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.of("UTC"))
                        .toLocalDate()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                } ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            Icons.Rounded.CalendarToday,
                            contentDescription = "Seleccionar fecha"
                        )
                    }
                },
                modifier = Modifier.weight(1.5f),
                shape = MaterialTheme.shapes.small
            )

            ExposedDropdownMenuBox(
                expanded = expandedWeek,
                onExpandedChange = { expandedWeek = !expandedWeek },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = "S$week",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Semana") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedWeek) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth(),
                    shape = MaterialTheme.shapes.small
                )
                ExposedDropdownMenu(
                    expanded = expandedWeek,
                    onDismissRequest = { expandedWeek = false },
                    shape = MaterialTheme.shapes.medium,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    (1..16).forEach { w ->
                        DropdownMenuItem(
                            text = { Text("S$w") },
                            onClick = {
                                week = w
                                expandedWeek = false
                            }
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            shape = MaterialTheme.shapes.small
        )

        val selectedDateMillis =
            datePickerState.selectedDateMillis ?: System.currentTimeMillis()
        val selectedLocalDate = Instant.ofEpochMilli(selectedDateMillis)
            .atZone(ZoneId.of("UTC"))
            .toLocalDate()

        val daysDifference = ChronoUnit.DAYS.between(LocalDate.now(), selectedLocalDate)
        val isSwitchEnabled = daysDifference > 3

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
                        text = "Marcar como prioridad",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isSwitchEnabled) {
                            "Se mostrará destacada en el Dashboard."
                        } else {
                            "Se marca automáticamente si vence en 3 días o menos."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = !isSwitchEnabled || isPriority,
                    onCheckedChange = { isPriority = it },
                    enabled = isSwitchEnabled
                )
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Cancelar")
                }
            },
            shape = MaterialTheme.shapes.medium,
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun previewCourses(): List<Course> = listOf(
    Course(
        id = "course-networks",
        semesterId = "semester-preview",
        name = "Redes de Computadores",
        professor = "PhD. Camila Duarte"
    ),
    Course(
        id = "course-software",
        semesterId = "semester-preview",
        name = "Calidad de Software",
        professor = "Mg. Andrés Molina"
    )
)

@Preview(name = "AddEditTask Light", showBackground = true, heightDp = 820)
@Preview(
    name = "AddEditTask Dark",
    showBackground = true,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditTaskDialogPreview() {
    BotsoTheme {
        AddEditTaskDialog(
            courses = previewCourses(),
            onDismiss = {},
            onConfirm = { _, _, _, _, _, _ -> }
        )
    }
}

@Preview(name = "AddEditTask Edit Light", showBackground = true, heightDp = 820)
@Preview(
    name = "AddEditTask Edit Dark",
    showBackground = true,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditTaskDialogEditPreview() {
    BotsoTheme {
        AddEditTaskDialog(
            courses = previewCourses(),
            task = Task(
                id = "task-preview",
                courseId = "course-networks",
                title = "Taller de Redes OAuth2",
                description = "Subir captura de Wireshark y el repositorio antes de medianoche.",
                dueDate = LocalDate.of(2026, 12, 2),
                isPriority = true,
                week = 14,
                status = TaskStatus.TODO
            ),
            onDismiss = {},
            onConfirm = { _, _, _, _, _, _ -> }
        )
    }
}
