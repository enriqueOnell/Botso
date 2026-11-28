package com.onell.botso.ui.components.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.domain.model.Task
import com.onell.botso.domain.model.TaskStatus
import com.onell.botso.ui.theme.BotsoTheme
import java.time.LocalDate

/**
 * Sección del Dashboard que agrupa las tareas marcadas como prioritarias.
 *
 * Resuelve el nombre de la materia a partir de `coursesMap` para cada
 * `PriorityTaskItem` y muestra `SectionEmptyState` cuando no hay pendientes
 * prioritarios.
 */
@Composable
fun PriorityTasksSectionCard(
    priorityTasks: List<Task>,
    modifier: Modifier = Modifier,
    coursesMap: Map<String, String> = emptyMap()
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tareas con Prioridad",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineSmall,
            )

            if (priorityTasks.isEmpty()) {
                SectionEmptyState(
                    title = "¡Todo al día!",
                    subtitle = "No tienes tareas prioritarias pendientes",
                    icon = Icons.Rounded.TaskAlt
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    priorityTasks.forEach { task ->
                        key(task.id) {
                            PriorityTaskItem(
                                task = task,
                                courseName = coursesMap[task.courseId] ?: ""
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "PriorityTasksSectionCard Light", showBackground = true)
@Preview(
    name = "PriorityTasksSectionCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewPriorityTasksSectionCard() {
    val priorityTasks = listOf(
        Task(
            id = "t1",
            courseId = "58",
            title = "Taller de Redes OAuth2",
            dueDate = LocalDate.of(2026, 11, 28),
            isPriority = true,
            hasAttachment = true,
            status = TaskStatus.TODO,
            week = 14,
            description = "Subir captura de Wireshark y repositorio antes de medianoche."
        )
    )

    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            PriorityTasksSectionCard(
                priorityTasks = priorityTasks,
                coursesMap = mapOf("58" to "Estructuras de Datos"),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "PriorityTasksSectionCardEmpty Light", showBackground = true)
@Preview(
    name = "PriorityTasksSectionCardEmpty Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewPriorityTasksSectionCardEmpty() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            PriorityTasksSectionCard(
                priorityTasks = emptyList(),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
