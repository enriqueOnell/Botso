package com.onell.botso.domain.repository

import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.CourseWithGrades
import com.onell.botso.domain.model.CourseWithSession
import com.onell.botso.domain.model.SessionChangeSet
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a cursos y cursos con notas.
 */
interface CourseRepository {

    fun getAllCourses(): Flow<List<Course>>
    fun getCoursesForSemester(semesterId: String): Flow<List<Course>>
    fun getCourseById(courseId: String): Flow<Course?>
    fun getCoursesWithGrades(): Flow<List<CourseWithGrades>>
    suspend fun insertCourse(course: Course)
    suspend fun updateCourse(course: Course)
    suspend fun deleteCourse(course: Course)

    /**
     * Persiste la materia y sincroniza sus sesiones en una sola transacción.
     * Debe usarse siempre en lugar de insertar/actualizar cursos y sesiones por
     * separado.
     */
    suspend fun saveCourseWithSessions(
        course: Course,
        sessions: List<ClassSession>
    ): SessionChangeSet

    /**
     * Lectura puntual de todas las sesiones del semestre para validar cruces.
     */
    suspend fun getSessionsForSemesterOnce(semesterId: String): List<CourseWithSession>
}
