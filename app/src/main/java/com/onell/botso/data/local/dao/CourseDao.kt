package com.onell.botso.data.local.dao

import androidx.room.*
import com.onell.botso.data.local.entity.CourseEntity
import com.onell.botso.data.local.entity.CourseWithGradesEntity
import com.onell.botso.data.local.entity.CourseWithSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO de cursos.
 *
 * Permite consultar cursos por semestre, por id y todos los cursos, incluyendo la
 * consulta `@Transaction` que devuelve cada curso con sus notas
 * (`CourseWithGradesEntity`) y la que devuelve cursos con sus sesiones. Las
 * escrituras usan `@Upsert` para no disparar `CASCADE` sobre las sesiones.
 */
@Dao
interface CourseDao {
    @Query("SELECT * FROM courses WHERE semester_id = :semesterId")
    fun getCoursesForSemester(semesterId: String): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId")
    fun getCourseById(courseId: String): Flow<CourseEntity?>

    @Query("SELECT * FROM courses")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Transaction
    @Query("SELECT * FROM courses")
    fun getCoursesWithGrades(): Flow<List<CourseWithGradesEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId")
    suspend fun getCourseByIdOnce(courseId: String): CourseEntity?

    @Transaction
    @Query("SELECT * FROM courses WHERE semester_id = :semesterId")
    suspend fun getCoursesWithSessionsOnce(semesterId: String): List<CourseWithSessionEntity>

    @Upsert
    suspend fun upsertCourse(course: CourseEntity)

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Delete
    suspend fun deleteCourse(course: CourseEntity)
}
