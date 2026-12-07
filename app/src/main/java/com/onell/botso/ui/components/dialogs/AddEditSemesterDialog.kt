package com.onell.botso.ui.components.dialogs

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.onell.botso.domain.model.Semester
import com.onell.botso.ui.components.common.BotsoBottomSheet
import com.onell.botso.ui.theme.BotsoTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * Hoja inferior para crear o editar un semestre con fechas de inicio y fin.
 *
 * La construcción del `Semester` y sus valores por defecto se conservan tal cual;
 * solo cambia la presentación, que ahora usa la estructura unificada
 * `BotsoBottomSheet` (encabezado, cuerpo desplazable y barra de acciones).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSemesterDialog(
    onDismiss: () -> Unit,
    onConfirm: (Semester) -> Unit,
    modifier: Modifier = Modifier,
    semester: Semester? = null
) {
    var name by remember { mutableStateOf(semester?.name ?: "") }

    val startDateMillis = semester?.startDate?.atStartOfDay(ZoneId.of("UTC"))?.toInstant()?.toEpochMilli() ?: System.currentTimeMillis()
    val endDateMillis = semester?.endDate?.atStartOfDay(ZoneId.of("UTC"))?.toInstant()?.toEpochMilli() ?: (System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 30 * 4)

    val startDatePickerState = rememberDatePickerState(initialSelectedDateMillis = startDateMillis)
    val endDatePickerState = rememberDatePickerState(initialSelectedDateMillis = endDateMillis)

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    val isNewSemester = semester == null

    BotsoBottomSheet(
        title = if (isNewSemester) "Nuevo semestre" else "Editar semestre",
        subtitle = "Define el periodo académico y sus fechas.",
        icon = Icons.Rounded.School,
        onDismiss = onDismiss,
        onConfirm = {
            if (name.isNotBlank()) {
                val startMillis = startDatePickerState.selectedDateMillis ?: System.currentTimeMillis()
                val finalStartDate = Instant.ofEpochMilli(startMillis).atZone(ZoneId.of("UTC")).toLocalDate()

                val endMillis = endDatePickerState.selectedDateMillis ?: System.currentTimeMillis()
                val finalEndDate = Instant.ofEpochMilli(endMillis).atZone(ZoneId.of("UTC")).toLocalDate()

                val resultSemester = Semester(
                    id = semester?.id ?: UUID.randomUUID().toString(),
                    name = name,
                    startDate = finalStartDate,
                    endDate = finalEndDate,
                    isActive = semester?.isActive ?: true
                )

                onConfirm(resultSemester)
            }
        },
        confirmLabel = if (isNewSemester) "Crear" else "Guardar",
        confirmEnabled = name.isNotBlank(),
        modifier = modifier
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre del semestre") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            singleLine = true
        )

        OutlinedTextField(
            value = startDatePickerState.selectedDateMillis?.let { millis ->
                Instant.ofEpochMilli(millis)
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha inicio") },
            trailingIcon = {
                IconButton(onClick = { showStartDatePicker = true }) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = "Seleccionar fecha de inicio")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small
        )

        OutlinedTextField(
            value = endDatePickerState.selectedDateMillis?.let { millis ->
                Instant.ofEpochMilli(millis)
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha fin") },
            trailingIcon = {
                IconButton(onClick = { showEndDatePicker = true }) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = "Seleccionar fecha de fin")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small
        )
    }

    if (showStartDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = { showStartDatePicker = false },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showStartDatePicker = false },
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
            DatePicker(state = startDatePickerState)
        }
    }
    if (showEndDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = { showEndDatePicker = false },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEndDatePicker = false },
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
            DatePicker(state = endDatePickerState)
        }
    }
}

@Preview(name = "AddEditSemester Light", showBackground = true, heightDp = 720)
@Preview(
    name = "AddEditSemester Dark",
    showBackground = true,
    heightDp = 720,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditSemesterDialogPreview() {
    BotsoTheme {
        AddEditSemesterDialog(
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@Preview(name = "AddEditSemester Edit Light", showBackground = true, heightDp = 720)
@Preview(
    name = "AddEditSemester Edit Dark",
    showBackground = true,
    heightDp = 720,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddEditSemesterDialogEditPreview() {
    BotsoTheme {
        AddEditSemesterDialog(
            semester = Semester(
                id = "semester-preview",
                name = "Semestre 2026-1",
                startDate = LocalDate.of(2026, 2, 2),
                endDate = LocalDate.of(2026, 6, 6),
                isActive = true
            ),
            onDismiss = {},
            onConfirm = {}
        )
    }
}
