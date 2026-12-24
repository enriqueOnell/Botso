package com.onell.botso.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.CourseWithSession
import com.onell.botso.domain.model.CourseWithSessions
import com.onell.botso.domain.model.Semester
import com.onell.botso.domain.model.Task
import com.onell.botso.domain.model.TaskStatus
import com.onell.botso.ui.components.common.BotsoConfirmDeleteDialog
import com.onell.botso.ui.components.dialogs.AddEditCourseDialog
import com.onell.botso.ui.components.dialogs.AddEditSemesterDialog
import com.onell.botso.ui.components.dialogs.AddEditTaskDialog
import com.onell.botso.ui.screens.CourseGradesScreen
import com.onell.botso.ui.screens.DashboardScreen
import com.onell.botso.ui.screens.SemestersScreen
import com.onell.botso.ui.screens.SettingsScreen
import com.onell.botso.ui.screens.TasksScreen
import com.onell.botso.ui.uistate.SemestersUiState
import com.onell.botso.ui.uistate.TasksUiState
import com.onell.botso.ui.viewmodel.SemestersViewModel
import com.onell.botso.ui.viewmodel.TasksViewModel
import java.util.UUID

/**
 * Contenedor principal de la interfaz y de la navegación de Botso.
 *
 * Estructura un `Scaffold` con:
 * - `CenterAlignedTopAppBar`: título dinámico según la ruta actual.
 * - Barra flotante inferior (`HorizontalFloatingToolbar`) con accesos a Dashboard,
 *   Tareas y Semestres, además del FAB contextual de cada pantalla.
 * - `NavHost` con las rutas type-safe definidas en `Routes.kt`.
 *
 * También centraliza el estado de los diálogos de alta/edición/borrado de tareas,
 * semestres y cursos. Los datos provienen de `TasksViewModel` y
 * `SemestersViewModel`; la UI solo dispara eventos y refleja el estado.
 */
@Suppress("ViewModelForwarding")
@Composable
fun BotsoMainApp(
    modifier: Modifier = Modifier,
    taskViewModel: TasksViewModel = hiltViewModel(),
    semesterViewModel: SemestersViewModel = hiltViewModel(),
    navController: NavHostController = rememberNavController()
) {
    val taskUiState by taskViewModel.uiState.collectAsStateWithLifecycle()
    val semesterUiState by semesterViewModel.uiState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var currentCourseName by remember { mutableStateOf("") }

    var showTaskDialog by remember { mutableStateOf(false) }
    var showSemesterDialog by remember { mutableStateOf(false) }
    var showAddCourseDialogForSemesterId by remember { mutableStateOf<String?>(null) }
    var semesterToEdit by remember { mutableStateOf<Semester?>(null) }
    var courseWithSessionsToEdit by remember { mutableStateOf<CourseWithSessions?>(null) }
    var courseToDelete by remember { mutableStateOf<CourseWithSessions?>(null) }
    var semesterToDelete by remember { mutableStateOf<Semester?>(null) }

    val courses = (taskUiState as? TasksUiState.Success)?.courses ?: emptyList()

    val isDashboard = currentDestination?.hasRoute<Route.Dashboard>() == true
    val isTasks = currentDestination?.hasRoute<Route.Tasks>() == true
    val isSemesters = currentDestination?.hasRoute<Route.Semesters>() == true
    val isCourseGrades = currentDestination?.hasRoute<Route.CourseGrades>() == true
    val isSettings = currentDestination?.hasRoute<Route.Settings>() == true


    val appBarScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val toolbarScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(
        exitDirection = FloatingToolbarExitDirection.Bottom
    )

    LaunchedEffect(currentDestination) {
        if (!isCourseGrades) {
            currentCourseName = ""
        }

        appBarScrollBehavior.state.heightOffset = 0f
        toolbarScrollBehavior.state.offset = 0f
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(appBarScrollBehavior.nestedScrollConnection)
            .nestedScroll(toolbarScrollBehavior),
        topBar = {
            val title = when {
                isDashboard -> "Botso"
                isTasks -> "Tareas"
                isSemesters -> "Semestres"
                isCourseGrades -> "Notas del curso"
                else -> "Botso"
            }

            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                scrollBehavior = appBarScrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .background(Color.Transparent)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,

                ) {
                HorizontalFloatingToolbar(
                    modifier = Modifier.navigationBarsPadding(),
                    expanded = true,
                    scrollBehavior = toolbarScrollBehavior,
                    colors = FloatingToolbarDefaults.standardFloatingToolbarColors(MaterialTheme.colorScheme.primaryContainer),
                    floatingActionButton = {
                        if (isCourseGrades) {
                            FloatingActionButton(
                                onClick = { navController.popBackStack() },
                                elevation = FloatingActionButtonDefaults.elevation(
                                    1.dp,
                                    0.dp,
                                    0.dp,
                                    0.dp
                                ),
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver"
                                )
                            }
                        } else if (isTasks || isSemesters) {
                            FloatingActionButton(
                                elevation = FloatingActionButtonDefaults.elevation(
                                    1.dp,
                                    0.dp,
                                    0.dp,
                                    0.dp
                                ),
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                                onClick = {
                                    if (isTasks) showTaskDialog = true
                                    if (isSemesters) showSemesterDialog = true
                                },
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Agregar")
                            }
                        } else if (isDashboard) {
                            FloatingActionButton(
                                elevation = FloatingActionButtonDefaults.elevation(
                                    1.dp,
                                    0.dp,
                                    0.dp,
                                    0.dp
                                ),
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                                onClick = {
                                    navController.navigate(Route.Settings) {
                                        popUpTo(Route.Dashboard) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                shape = MaterialTheme.shapes.medium

                            ) { Icon(Icons.Default.Settings, contentDescription = "Ajustes") }
                        } else if (isSettings) {
                            FloatingActionButton(
                                elevation = FloatingActionButtonDefaults.elevation(
                                    1.dp,
                                    0.dp,
                                    0.dp,
                                    0.dp
                                ),
                                onClick = { navController.popBackStack() },
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver"
                                )
                            }
                        }
                    },
                    content = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isCourseGrades) {
                                Text(
                                    modifier = Modifier.padding(horizontal = 32.dp),
                                    text = currentCourseName.ifEmpty { "..." },
                                )
                            } else if (isDashboard || isTasks || isSemesters) {
                                Button(
                                    onClick = {
                                        if (!isDashboard) {
                                            navController.navigate(Route.Dashboard) {
                                                popUpTo(Route.Dashboard) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDashboard) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = if (isDashboard) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    shape = MaterialTheme.shapes.medium,
                                    contentPadding = PaddingValues(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Dashboard,
                                        contentDescription = "Inicio",
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (!isTasks) {
                                            navController.navigate(Route.Tasks) {
                                                popUpTo(Route.Dashboard) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isTasks) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = if (isTasks) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    shape = MaterialTheme.shapes.medium,
                                    contentPadding = PaddingValues(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TaskAlt,
                                        contentDescription = "Tareas",
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (!isSemesters) {
                                            navController.navigate(Route.Semesters) {
                                                popUpTo(Route.Dashboard) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSemesters) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = if (isSemesters) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    shape = MaterialTheme.shapes.medium,
                                    contentPadding = PaddingValues(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = "Semestres",
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            } else if (isSettings) {
                                Text(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    text = "Ajustes",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Route.Dashboard,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
        ) {

            composable<Route.Dashboard> {
                DashboardScreen()
            }

            composable<Route.Tasks> {
                TasksScreen(taskViewModel, taskUiState)
            }

            composable<Route.Semesters> {
                SemestersScreen(
                    viewModel = semesterViewModel,
                    uiState = semesterUiState,
                    onNavigateToCourseGrades = { courseId ->
                        navController.navigate(Route.CourseGrades(courseId = courseId))
                    },
                    onAddCourseClick = { semesterId ->
                        showAddCourseDialogForSemesterId = semesterId
                    },
                    onEditSemesterClick = { semester -> semesterToEdit = semester },
                    onEditCourseClick = { courseWithSessions ->
                        courseWithSessionsToEdit = courseWithSessions
                    },
                    onDeleteCourseClick = { courseWithSessions ->
                        courseToDelete = courseWithSessions
                    },
                    onDeleteSemesterClick = { semester -> semesterToDelete = semester }
                )
            }

            composable<Route.CourseGrades> { backStackEntry ->
                val routeArgs = backStackEntry.toRoute<Route.CourseGrades>()
                CourseGradesScreen(
                    courseId = routeArgs.courseId,
                    onCourseLoad = { name ->
                        currentCourseName = name
                    }
                )
            }

            composable<Route.Settings> {
                SettingsScreen()
            }
        }

        if (showTaskDialog) {
            AddEditTaskDialog(
                courses = courses,
                onDismiss = { showTaskDialog = false },
                onConfirm = { courseId, title, dueDate, isPriority, week, description ->
                    taskViewModel.insertTask(
                        Task(
                            id = UUID.randomUUID().toString(),
                            courseId = courseId,
                            title = title,
                            description = description,
                            dueDate = dueDate,
                            isPriority = isPriority,
                            week = week,
                            status = TaskStatus.TODO
                        )
                    )
                    showTaskDialog = false
                }
            )
        }

        if (showSemesterDialog) {
            AddEditSemesterDialog(
                onDismiss = { showSemesterDialog = false },
                onConfirm = { nuevoSemestre ->
                    semesterViewModel.addSemester(nuevoSemestre)
                    showSemesterDialog = false
                }
            )
        }

        semesterToEdit?.let { semester ->
            AddEditSemesterDialog(
                semester = semester,
                onDismiss = { semesterToEdit = null },
                onConfirm = { semestreActualizado ->
                    semesterViewModel.updateSemester(semestreActualizado)
                    semesterToEdit = null
                }
            )
        }

        showAddCourseDialogForSemesterId?.let { semesterId ->
            AddEditCourseDialog(
                semesterId = semesterId,
                otherCourseSessions = otherSessionsFor(
                    uiState = semesterUiState,
                    semesterId = semesterId,
                    excludingCourseId = null
                ),
                onDismiss = { showAddCourseDialogForSemesterId = null },
                onConfirm = { newCourse, newSessions ->
                    semesterViewModel.saveCourse(newCourse, newSessions)
                    showAddCourseDialogForSemesterId = null
                }
            )
        }

        courseWithSessionsToEdit?.let { courseWithSessions ->
            AddEditCourseDialog(
                courseWithSessions = courseWithSessions,
                otherCourseSessions = otherSessionsFor(
                    uiState = semesterUiState,
                    semesterId = courseWithSessions.course.semesterId,
                    excludingCourseId = courseWithSessions.course.id
                ),
                onDismiss = { courseWithSessionsToEdit = null },
                onConfirm = { updatedCourse, updatedSessions ->
                    semesterViewModel.saveCourse(updatedCourse, updatedSessions)
                    courseWithSessionsToEdit = null
                }
            )
        }

        courseToDelete?.let { courseWithSessions ->
            BotsoConfirmDeleteDialog(
                title = "Eliminar materia",
                message = "¿Seguro que quieres eliminar \"${courseWithSessions.course.name}\"? Esta acción no se puede deshacer.",
                onConfirm = {
                    semesterViewModel.deleteCourse(
                        course = courseWithSessions.course,
                        sessions = courseWithSessions.sessions
                    )
                    courseToDelete = null
                },
                onDismiss = { courseToDelete = null }
            )
        }

        semesterToDelete?.let { semester ->
            BotsoConfirmDeleteDialog(
                title = "Eliminar semestre",
                message = "¿Seguro que quieres eliminar \"${semester.name}\"? Esta acción no se puede deshacer.",
                onConfirm = {
                    semesterViewModel.deleteSemester(
                        semester = semester,
                        sessions = sessionsForSemester(
                            uiState = semesterUiState,
                            semesterId = semester.id
                        )
                    )
                    semesterToDelete = null
                },
                onDismiss = { semesterToDelete = null }
            )
        }
    }
}

private fun otherSessionsFor(
    uiState: SemestersUiState,
    semesterId: String,
    excludingCourseId: String?
): List<CourseWithSession> {
    val success = uiState as? SemestersUiState.Success ?: return emptyList()
    return success.semesterWithCourses
        .firstOrNull { it.semester.id == semesterId }
        ?.courses
        ?.filter { it.course.id != excludingCourseId }
        ?.flatMap { courseWithSessions ->
            courseWithSessions.sessions.map { session ->
                CourseWithSession(
                    course = courseWithSessions.course,
                    session = session
                )
            }
        }
        ?: emptyList()
}

private fun sessionsForSemester(
    uiState: SemestersUiState,
    semesterId: String
): List<ClassSession> {
    val success = uiState as? SemestersUiState.Success ?: return emptyList()
    return success.semesterWithCourses
        .firstOrNull { it.semester.id == semesterId }
        ?.courses
        ?.flatMap { it.sessions }
        ?: emptyList()
}