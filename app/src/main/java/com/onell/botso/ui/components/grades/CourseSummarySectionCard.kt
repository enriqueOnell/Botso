package com.onell.botso.ui.components.grades

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.domain.model.PASSING_SCORE
import com.onell.botso.ui.theme.BotsoTheme
import com.onell.botso.ui.theme.LocalBotsoColors
import java.util.Locale

/**
 * Resumen principal de la materia.
 *
 * Es el héroe de la pantalla y sigue la inversión expresiva del héroe del
 * Dashboard: fondo `primary`, título en `primaryContainer` y métrica en
 * `onPrimary`. El estado (aprobando/reprobando) se encapsula en un chip
 * semántico; nunca tiñe la tarjeta completa.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CourseSummarySectionCard(
    courseName: String,
    average: Double,
    evaluatedPercent: Int,
    termId: Int,
    termAverage: Double,
    modifier: Modifier = Modifier,
) {
    val semanticColors = LocalBotsoColors.current
    val isPassing = average >= PASSING_SCORE
    val stateContainerColor = if (isPassing) {
        semanticColors.passContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val stateContentColor = if (isPassing) {
        semanticColors.onPassContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }
    val evaluatedProgress = (evaluatedPercent / 100f).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = courseName.ifBlank { "Materia" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Promedio actual",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Text(
                        text = String.format(Locale.US, "%.1f", average),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                SummaryBadge(
                    text = if (isPassing) "Aprobando" else "Reprobando",
                    containerColor = stateContainerColor,
                    contentColor = stateContentColor
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Evaluado",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "$evaluatedPercent%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    LinearProgressIndicator(
                        progress = { evaluatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            SummaryBadge(
                text = "Corte $termId · ${String.format(Locale.US, "%.1f", termAverage)}",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun SummaryBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Preview(name = "CourseSummary Passing Light", showBackground = true)
@Preview(
    name = "CourseSummary Passing Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CourseSummaryPassingPreview() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CourseSummarySectionCard(
                courseName = "Bases de Datos",
                average = 4.2,
                evaluatedPercent = 100,
                termId = 1,
                termAverage = 4.3,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "CourseSummary Failing Light", showBackground = true)
@Preview(
    name = "CourseSummary Failing Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CourseSummaryFailingPreview() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CourseSummarySectionCard(
                courseName = "Cálculo Diferencial",
                average = 2.2,
                evaluatedPercent = 60,
                termId = 2,
                termAverage = 2.4,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
