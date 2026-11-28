package com.onell.botso.ui.components.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.domain.model.ClassSession
import com.onell.botso.domain.model.Course
import com.onell.botso.domain.model.CourseWithSession
import com.onell.botso.ui.theme.BotsoTheme
import java.time.LocalTime

/**
 * Sección del Dashboard con el carrusel horizontal de clases programadas para hoy.
 *
 * Muestra cada sesión mediante `ClassItem` o `SectionEmptyState` cuando el día
 * no tiene clases registradas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayClassSectionCard(
    todayClasses: List<CourseWithSession>,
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
                text = "Clases del Día",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineSmall,
            )

            if (todayClasses.isEmpty()) {
                SectionEmptyState(
                    title = "¡Día libre!",
                    subtitle = "No tienes clases programadas para hoy",
                    icon = Icons.Rounded.EventAvailable
                )
            } else {
                HorizontalUncontainedCarousel(
                    state = rememberCarouselState { todayClasses.size },
                    modifier = Modifier.fillMaxWidth(),
                    itemWidth = 280.dp,
                    itemSpacing = 12.dp,
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { index ->
                    val todayClass = todayClasses[index]

                    ClassItem(
                        sessionWithCourse = todayClass,
                        modifier = Modifier.maskClip(MaterialTheme.shapes.large)
                    )
                }
            }
        }
    }
}

@Preview(name = "TodayClassSectionCard Light", showBackground = true)
@Preview(
    name = "TodayClassSectionCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewTodayClassSectionCard() {
    val todayClasses = listOf(
        CourseWithSession(
            session = ClassSession(
                id = "12",
                courseId = "id2",
                dayOfWeek = 1,
                startTime = LocalTime.of(10, 0),
                endTime = LocalTime.of(12, 0),
                room = "Salón 302",
                isRemote = true
            ),
            course = Course(
                id = "id2",
                semesterId = "semesterId",
                name = "Sistemas Operativos",
                professor = "Edgar Morillo"
            )
        ),
        CourseWithSession(
            session = ClassSession(
                id = "13",
                courseId = "id3",
                dayOfWeek = 1,
                startTime = LocalTime.of(14, 0),
                endTime = LocalTime.of(16, 0),
                room = "Lab 4",
                isRemote = false
            ),
            course = Course(
                id = "id3",
                semesterId = "semesterId",
                name = "Calidad de Software",
                professor = "Luis Bedoya"
            )
        )
    )

    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            TodayClassSectionCard(
                todayClasses = todayClasses,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "TodayClassSectionCardEmpty Light", showBackground = true)
@Preview(
    name = "TodayClassSectionCardEmpty Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewTodayClassSectionCardEmpty() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            TodayClassSectionCard(
                todayClasses = emptyList(),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}