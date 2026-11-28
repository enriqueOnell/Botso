package com.onell.botso.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.CourseWithGrades
import com.onell.botso.domain.model.CourseWithSession
import com.onell.botso.domain.model.Grade
import com.onell.botso.domain.model.Task
import com.onell.botso.domain.model.TaskStatus
import com.onell.botso.ui.components.dashboard.CourseGradeSectionCard
import com.onell.botso.ui.components.dashboard.PendingTasksCard
import com.onell.botso.ui.components.dashboard.PlatformSectionCard
import com.onell.botso.ui.components.dashboard.PriorityTasksSectionCard
import com.onell.botso.ui.components.dashboard.TodayClassSectionCard
import com.onell.botso.ui.theme.BotsoTheme
import com.onell.botso.ui.uistate.DashboardUiState
import com.onell.botso.ui.viewmodel.DashboardViewModel
import java.time.LocalDate
import java.time.LocalTime

/**
 * Pantalla principal (Dashboard).
 *
 * Muestra las clases de hoy, el contador de tareas pendientes, el acceso a las
 * plataformas académicas (EVA/SINU), las tareas prioritarias y el promedio de
 * cada materia. Solo consume `DashboardUiState`; no contiene lógica de negocio.
 */
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardContent(
        modifier = modifier,
        uiState = uiState
    )
}

/**
 * Contenido puro del Dashboard.
 *
 * No conoce el ViewModel: recibe `DashboardUiState`. La raíz permanece
 * transparente para respetar el fondo de `BotsoMainApp` y la lista reserva
 * espacio inferior para no solaparse con la `HorizontalFloatingToolbar`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        is DashboardUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        }

        is DashboardUiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }

        is DashboardUiState.Success -> {
            val coursesMap = remember(uiState.coursesWithGrades) {
                uiState.coursesWithGrades.associate { it.course.id to it.course.name }
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                item(key = "pending-tasks", contentType = "Pending Tasks Section") {
                    PendingTasksCard(count = uiState.pendingTasksCount)
                }

                item(key = "platforms", contentType = "Platform Cards Section") {
                    PlatformSectionCard()
                }

                item(key = "today-classes", contentType = "Today Classes Section") {
                    TodayClassSectionCard(uiState.todayClasses)
                }

                item(key = "priority-tasks", contentType = "Priority Tasks Section") {
                    PriorityTasksSectionCard(
                        priorityTasks = uiState.priorityTasks,
                        coursesMap = coursesMap
                    )
                }

                item(key = "course-grades", contentType = "Course Grade Section") {
                    CourseGradeSectionCard(uiState.coursesWithGrades)
                }
            }
        }
    }
}

@Preview(name = "Dashboard Light", showBackground = true)
@Preview(
    name = "Dashboard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DashboardContentPreview() {
    val courses = listOf(
        CourseWithGrades(
            course = Course(
                id = "c1",
                semesterId = "sem1",
                name = "Redes de Computadores",
                professor = "Edgar Morillo"
            ),
            grades = listOf(
                Grade(
                    id = "g1",
                    courseId = "c1",
                    name = "Formativa",
                    score = 4.2,
                    weight = 0.5,
                    termId = 1
                )
            )
        ),
        CourseWithGrades(
            course = Course(
                id = "c2",
                semesterId = "sem1",
                name = "Calidad de Software",
                professor = "Luis Bedoya"
            ),
            grades = listOf(
                Grade(
                    id = "g2",
                    courseId = "c2",
                    name = "Cognitiva",
                    score = 2.6,
                    weight = 0.5,
                    termId = 1
                )
            )
        )
    )
    val tasks = listOf(
        Task(
            id = "t1",
            courseId = "c1",
            title = "Taller de Redes OAuth2",
            dueDate = LocalDate.of(2026, 11, 28),
            isPriority = true,
            hasAttachment = true,
            status = TaskStatus.TODO,
            week = 14,
            description = "Subir captura de Wireshark y repositorio antes de medianoche."
        )
    )
    val todayClasses = listOf(
        CourseWithSession(
            session = ClassSession(
                id = "s1",
                courseId = "c1",
                dayOfWeek = 1,
                startTime = LocalTime.of(10, 0),
                endTime = LocalTime.of(12, 0),
                room = "",
                isRemote = true
            ),
            course = courses[0].course
        ),
        CourseWithSession(
            session = ClassSession(
                id = "s2",
                courseId = "c2",
                dayOfWeek = 1,
                startTime = LocalTime.of(14, 0),
                endTime = LocalTime.of(16, 0),
                room = "Salón 404",
                isRemote = false
            ),
            course = courses[1].course
        )
    )

    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            DashboardContent(
                uiState = DashboardUiState.Success(
                    todayClasses = todayClasses,
                    pendingTasksCount = 3,
                    priorityTasks = tasks,
                    coursesWithGrades = courses
                )
            )
        }
    }
}

@Preview(name = "Dashboard Empty Light", showBackground = true)
@Preview(
    name = "Dashboard Empty Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DashboardContentEmptyPreview() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            DashboardContent(
                uiState = DashboardUiState.Success(
                    todayClasses = emptyList(),
                    pendingTasksCount = 0,
                    priorityTasks = emptyList(),
                    coursesWithGrades = emptyList()
                )
            )
        }
    }
}
