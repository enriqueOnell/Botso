package com.onell.botso.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.Semester
import com.onell.botso.domain.usecase.course.DeleteCourseWithSessionsUseCase
import com.onell.botso.domain.usecase.course.SaveCourseResult
import com.onell.botso.domain.usecase.course.SaveCourseWithSessionsUseCase
import com.onell.botso.domain.usecase.semester.DeleteSemesterWithSessionsUseCase
import com.onell.botso.domain.usecase.semester.GetAllSemestersUseCase
import com.onell.botso.domain.usecase.semester.GetSemestersWithCoursesUseCase
import com.onell.botso.domain.usecase.semester.InsertSemesterUseCase
import com.onell.botso.domain.usecase.semester.UpdateSemesterUseCase
import com.onell.botso.ui.uistate.SemestersUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de Semestres.
 *
 * Combina semestres y semestres-con-cursos en un `SemestersUiState.Success` y
 * ofrece operaciones CRUD de semestres y materias (con 1–2 sesiones por
 * materia) delegando la atomicidad y las alarmas en los casos de uso.
 */
@HiltViewModel
class SemestersViewModel @Inject constructor(
    private val getAllSemestersUseCase: GetAllSemestersUseCase,
    private val getSemestersWithCoursesUseCase: GetSemestersWithCoursesUseCase,
    private val insertSemesterUseCase: InsertSemesterUseCase,
    private val updateSemesterUseCase: UpdateSemesterUseCase,
    private val saveCourseWithSessionsUseCase: SaveCourseWithSessionsUseCase,
    private val deleteCourseWithSessionsUseCase: DeleteCourseWithSessionsUseCase,
    private val deleteSemesterWithSessionsUseCase: DeleteSemesterWithSessionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SemestersUiState>(SemestersUiState.Loading)
    val uiState: StateFlow<SemestersUiState> = _uiState.asStateFlow()

    init {
        loadSemestersAndCourses()
    }

    private fun loadSemestersAndCourses() {
        viewModelScope.launch {
            try {
                combine(
                    getAllSemestersUseCase(),
                    getSemestersWithCoursesUseCase(),
                ) {
                    allSemester, courseForSemester ->
                        SemestersUiState.Success(
                            allSemester = allSemester,
                            semesterWithCourses = courseForSemester,
                        )
                }
                    .collect { updatedState -> _uiState.value = updatedState }


            } catch (e: Exception) {
                _uiState.value =
                    SemestersUiState.Error("Error al cargar los semestres: ${e.message}")
            }
        }
    }

    fun addSemester(semester: Semester) {
        viewModelScope.launch {
            try {
                insertSemesterUseCase(semester)
            } catch (e: Exception) {
                _uiState.value = SemestersUiState.Error("Error adding semester: ${e.message}")
            }
        }
    }

    fun updateSemester(semester: Semester) {
        viewModelScope.launch {
            try {
                updateSemesterUseCase(semester)
            } catch (e: Exception) {
                _uiState.value = SemestersUiState.Error("Error updating semester: ${e.message}")
            }
        }
    }

    fun deleteSemester(semester: Semester, sessions: List<ClassSession>) {
        viewModelScope.launch {
            try {
                deleteSemesterWithSessionsUseCase(semester, sessions)
            } catch (e: Exception) {
                _uiState.value = SemestersUiState.Error("Error deleting semester: ${e.message}")
            }
        }
    }

    fun saveCourse(course: Course, sessions: List<ClassSession>) {
        viewModelScope.launch {
            try {
                when (val result = saveCourseWithSessionsUseCase(course, sessions)) {
                    SaveCourseResult.Saved -> Unit
                    SaveCourseResult.InvalidSessionCount ->
                        _uiState.value = SemestersUiState.Error(
                            "Cada materia debe tener entre 1 y 2 horarios."
                        )
                    is SaveCourseResult.InvalidSchedule ->
                        _uiState.value = SemestersUiState.Error(
                            "El horario tiene conflictos. Revísalo e inténtalo de nuevo."
                        )
                }
            } catch (e: Exception) {
                _uiState.value = SemestersUiState.Error("Error saving course: ${e.message}")
            }
        }
    }

    fun deleteCourse(course: Course, sessions: List<ClassSession>) {
        viewModelScope.launch {
            try {
                deleteCourseWithSessionsUseCase(course, sessions)
            } catch (e: Exception) {
                _uiState.value = SemestersUiState.Error("Error deleting course: ${e.message}")
            }
        }
    }

}
