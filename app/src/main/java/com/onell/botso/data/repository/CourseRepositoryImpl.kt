package com.onell.botso.data.repository

import androidx.room.withTransaction
import com.onell.botso.data.local.BotsoDataBase
import com.onell.botso.data.local.dao.ClassSessionDao
import com.onell.botso.data.local.dao.CourseDao
import com.onell.botso.data.mapper.toDomain
import com.onell.botso.data.mapper.toEntity
import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.CourseWithGrades
import com.onell.botso.domain.model.CourseWithSession
import com.onell.botso.domain.model.SessionChangeSet
import com.onell.botso.domain.repository.CourseRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación de `CourseRepository` sobre Room.
 *
 * Traduce `CourseDao` al lenguaje del dominio y expone cursos sueltos o cursos
 * con sus notas para el Dashboard y la pantalla de calificaciones. El guardado
 * de una materia con sus sesiones se hace dentro de una transacción para que
 * ambos cambios sean atómicos y para borrar únicamente las sesiones eliminadas.
 */
class CourseRepositoryImpl @Inject constructor(
    private val courseDao: CourseDao,
    private val classSessionDao: ClassSessionDao,
    private val database: BotsoDataBase
) : CourseRepository {
    override fun getAllCourses(): Flow<List<Course>> {
        return courseDao.getAllCourses().map { list -> list.map { entity -> entity.toDomain() } }
    }

    override fun getCoursesForSemester(semesterId: String): Flow<List<Course>> {
        return courseDao.getCoursesForSemester(semesterId)
            .map { list -> list.map { entity -> entity.toDomain() } }
    }

    override fun getCourseById(courseId: String): Flow<Course?> {
        return courseDao.getCourseById(courseId).map { entity -> entity?.toDomain() }
    }

    override fun getCoursesWithGrades(): Flow<List<CourseWithGrades>> {
        return courseDao.getCoursesWithGrades().map { list -> list.map { entity -> entity.toDomain() } }
    }

    override suspend fun insertCourse(course: Course) {
        courseDao.upsertCourse(course.toEntity())
    }

    override suspend fun updateCourse(course: Course) {
        courseDao.updateCourse(course.toEntity())
    }

    override suspend fun deleteCourse(course: Course) {
        courseDao.deleteCourse(course.toEntity())
    }

    override suspend fun saveCourseWithSessions(
        course: Course,
        sessions: List<ClassSession>
    ): SessionChangeSet = database.withTransaction {
        courseDao.upsertCourse(course.toEntity())

        val existing = classSessionDao.getSessionsForCourseOnce(course.id)
        val incoming = sessions.map { it.copy(courseId = course.id).toEntity() }
        val incomingIds = incoming.map { it.id }.toSet()

        val removed = existing.filter { it.id !in incomingIds }
        if (removed.isNotEmpty()) {
            classSessionDao.deleteSessionsByIds(removed.map { it.id })
        }
        classSessionDao.insertSessions(incoming)

        SessionChangeSet(
            saved = incoming.map { it.toDomain() },
            removed = removed.map { it.toDomain() }
        )
    }

    override suspend fun getSessionsForSemesterOnce(semesterId: String): List<CourseWithSession> {
        return courseDao.getCoursesWithSessionsOnce(semesterId).flatMap { courseWithSessions ->
            val course = courseWithSessions.course.toDomain()
            courseWithSessions.sessions.map { session ->
                CourseWithSession(
                    course = course,
                    session = session.toDomain()
                )
            }
        }
    }
}
