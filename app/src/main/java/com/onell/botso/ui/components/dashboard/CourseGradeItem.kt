package com.onell.botso.ui.components.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.CourseWithGrades
import com.onell.botso.domain.model.Grade
import com.onell.botso.ui.theme.BotsoSemanticColors
import com.onell.botso.ui.theme.BotsoTheme
import com.onell.botso.ui.theme.LocalBotsoColors
import java.lang.String.format
import java.util.Locale

private const val PASSING_SCORE = 3.0

/**
 * Fila resumen de una materia con su promedio.
 *
 * El contenedor semántico del promedio depende de si aprueba (>= 3.0),
 * manteniendo contraste garantizado incluso con color dinámico.
 */
@Composable
fun CourseGradeItem(
    courseWithGrades: CourseWithGrades,
    modifier: Modifier = Modifier,
    botsoColors: BotsoSemanticColors = LocalBotsoColors.current,
) {
    val isPassing = courseWithGrades.averageGrade >= PASSING_SCORE
    val scoreContainerColor = if (isPassing) {
        botsoColors.passContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val scoreContentColor = if (isPassing) {
        botsoColors.onPassContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = courseWithGrades.course.name,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (courseWithGrades.course.professor.isNotBlank()) {
                    Text(
                        text = courseWithGrades.course.professor,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomEnd
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = scoreContainerColor,
                    contentColor = scoreContentColor
                ) {
                    Text(
                        text = format(Locale.US, "%.2f", courseWithGrades.averageGrade),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = scoreContentColor,
                        style = MaterialTheme.typography.displaySmall,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CourseGradeItemPreview() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CourseGradeItem(
                    courseWithGrades = CourseWithGrades(
                        course = Course(
                            id = "id1",
                            semesterId = "semesterId",
                            name = "Estructuras de Datos",
                            professor = "Profesor Salcedo"
                        ),
                        grades = listOf(
                            Grade(
                                id = "g1",
                                courseId = "id1",
                                name = "Formativa",
                                score = 4.6,
                                weight = 1.0,
                                termId = 1
                            )
                        )
                    )
                )
                CourseGradeItem(
                    courseWithGrades = CourseWithGrades(
                        course = Course(
                            id = "id2",
                            semesterId = "semesterId",
                            name = "Cálculo Vectorial",
                            professor = "Luis Bedoya"
                        ),
                        grades = listOf(
                            Grade(
                                id = "g2",
                                courseId = "id2",
                                name = "Formativa",
                                score = 2.0,
                                weight = 1.0,
                                termId = 1
                            )
                        )
                    )
                )
            }
        }
    }
}
