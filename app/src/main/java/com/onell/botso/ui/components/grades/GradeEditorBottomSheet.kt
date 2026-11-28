package com.onell.botso.ui.components.grades

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.ui.components.common.BotsoBottomSheet
import com.onell.botso.ui.theme.BotsoTheme

/**
 * Hoja inferior para registrar las notas Formativa y Cognitiva de un corte.
 *
 * Conserva la misma lógica de captura que tenía el editor inline: selección de
 * campo activo, teclado numérico propio y límite de 0.0 a 5.0 (la validación
 * final sigue en `CourseGradesViewModel`).
 */
@Composable
fun GradeEditorBottomSheet(
    termId: Int,
    formativa: String,
    cognitiva: String,
    onFormativaChange: (String) -> Unit,
    onCognitivaChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initialField: String = "formativa",
) {
    var activeField by remember(initialField) { mutableStateOf(initialField) }
    val percentage = if (termId == 3) "20%" else "15%"

    BotsoBottomSheet(
        title = "Registrar notas",
        subtitle = "Corte $termId · Peso $percentage",
        icon = Icons.Rounded.EditNote,
        onDismiss = onDismiss,
        onConfirm = onSave,
        confirmLabel = "Guardar",
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GradeInputField(
                label = "Formativa",
                value = formativa,
                isActive = activeField == "formativa",
                onValueChange = onFormativaChange,
                onClick = { activeField = "formativa" },
                modifier = Modifier.weight(1f)
            )

            GradeInputField(
                label = "Cognitiva",
                value = cognitiva,
                isActive = activeField == "cognitiva",
                onValueChange = onCognitivaChange,
                onClick = { activeField = "cognitiva" },
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = "Toca un campo y usa el teclado numérico. Escala de 0.0 a 5.0.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        NumericPad(
            onNumberClick = { number ->
                val currentField = if (activeField == "formativa") formativa else cognitiva

                val newValue = when {
                    currentField.isEmpty() -> {
                        if (number in "0".."5") "$number." else ""
                    }

                    currentField.length < 4 -> {
                        currentField + number
                    }

                    else -> currentField
                }

                if (newValue.isNotEmpty() || currentField.isEmpty()) {
                    if (activeField == "formativa") {
                        onFormativaChange(newValue)
                    } else {
                        onCognitivaChange(newValue)
                    }
                }
            },
            onDeleteClick = {
                val currentField = if (activeField == "formativa") formativa else cognitiva

                if (currentField.isNotEmpty()) {
                    val newValue =
                        if (currentField.endsWith(".")) "" else currentField.dropLast(1)

                    if (activeField == "formativa") {
                        onFormativaChange(newValue)
                    } else {
                        onCognitivaChange(newValue)
                    }
                }
            },
            onSaveClick = onSave,
            showSaveAction = false
        )
    }
}

@Preview(name = "GradeEditorSheet Light", showBackground = true, heightDp = 760)
@Preview(
    name = "GradeEditorSheet Dark",
    showBackground = true,
    heightDp = 760,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun GradeEditorBottomSheetPreview() {
    BotsoTheme {
        GradeEditorBottomSheet(
            termId = 3,
            formativa = "3.5",
            cognitiva = "4.0",
            onFormativaChange = {},
            onCognitivaChange = {},
            onSave = {},
            onDismiss = {}
        )
    }
}
