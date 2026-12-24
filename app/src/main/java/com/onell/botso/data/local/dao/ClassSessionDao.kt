package com.onell.botso.data.local.dao

import androidx.room.*
import com.onell.botso.data.local.entity.ClassSessionEntity
import com.onell.botso.data.local.entity.CourseWithSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO de sesiones de clase (horarios).
 *
 * Consulta las sesiones de un curso o de un día de la semana concreto y mantiene
 * las operaciones de alta, edición y borrado de horarios.
 */
@Dao
interface ClassSessionDao {
    @Transaction
    @Query("SELECT DISTINCT c.* FROM courses c INNER JOIN class_sessions s ON c.id = s.course_id WHERE s.course_id = :courseId")
    fun getSessionsForCourse(courseId: String): Flow<List<CourseWithSessionEntity>>

    @Transaction
    @Query("SELECT DISTINCT c.* FROM courses c INNER JOIN class_sessions s ON c.id = s.course_id WHERE s.day_of_week = :dayOfWeek")
    fun getSessionsForDay(dayOfWeek: Int): Flow<List<CourseWithSessionEntity>>

    @Query("SELECT * FROM class_sessions")
    fun getAllSessions(): Flow<List<ClassSessionEntity>>

    @Query("SELECT * FROM class_sessions WHERE course_id = :courseId")
    suspend fun getSessionsForCourseOnce(courseId: String): List<ClassSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ClassSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<ClassSessionEntity>)

    @Update
    suspend fun updateSession(session: ClassSessionEntity)

    @Delete
    suspend fun deleteSession(session: ClassSessionEntity)

    @Query("DELETE FROM class_sessions WHERE id IN (:ids)")
    suspend fun deleteSessionsByIds(ids: List<String>)
}
