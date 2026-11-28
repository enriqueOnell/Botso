package com.onell.botso.ui.components.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.CourseWithGrades
import com.onell.botso.domain.model.Grade
import com.onell.botso.ui.theme.BotsoTheme

/**
 * Sección del Dashboard que muestra las materias del estudiante con su promedio
 * acumulado en un carrusel horizontal (`HorizontalUncontainedCarousel`).
 *
 * Si no hay materias registradas, muestra `SectionEmptyState` indicando
 * cómo inscribirlas desde Semestres.
 */
@Composable
fun CourseGradeSectionCard(
    courses: List<CourseWithGrades>,
    modifier: Modifier = Modifier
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
                text = "Mis materias",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineSmall,
            )

            if (courses.isEmpty()) {
                SectionEmptyState(
                    title = "Sin materias registradas",
                    subtitle = "Inscribe materias en la sección de Semestres",
                    icon = Icons.Rounded.School
                )
            } else {
                HorizontalUncontainedCarousel(
                    state = rememberCarouselState { courses.size },
                    modifier = Modifier.fillMaxWidth(),
                    itemWidth = 180.dp,
                    itemSpacing = 12.dp,
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { index ->
                    val courseWithGrades = courses[index]

                    CourseGradeItem(
                        courseWithGrades = courseWithGrades,
                        modifier = Modifier.maskClip(MaterialTheme.shapes.large)
                    )
                }
            }
        }
    }
}

@Preview(name = "CourseGradeSectionCard Light", showBackground = true)
@Preview(
    name = "CourseGradeSectionCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewCourseGradeSectionCard() {
    val courses = listOf(
        CourseWithGrades(
            course = Course(
                id = "id1",
                semesterId = "semesterId",
                name = "Ecuaciones Diferenciales",
                professor = "Luis Bedoya"
            ),
            grades = listOf(
                Grade(
                    id = "g1",
                    courseId = "id1",
                    name = "Corte 1",
                    score = 4.2,
                    weight = 0.5,
                    termId = 1
                )
            )
        ),
        CourseWithGrades(
            course = Course(
                id = "id2",
                semesterId = "semesterId",
                name = "Sistemas Operativos",
                professor = "Edgar Morillo"
            ),
            grades = listOf(
                Grade(
                    id = "g2",
                    courseId = "id2",
                    name = "Corte 1",
                    score = 2.4,
                    weight = 0.5,
                    termId = 1
                )
            )
        )
    )
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CourseGradeSectionCard(
                courses = courses,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "CourseGradeSectionCardEmpty Light", showBackground = true)
@Preview(
    name = "CourseGradeSectionCardEmpty Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewCourseGradeSectionCardEmpty() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CourseGradeSectionCard(
                courses = emptyList(),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
