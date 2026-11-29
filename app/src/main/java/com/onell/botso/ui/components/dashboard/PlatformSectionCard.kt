package com.onell.botso.ui.components.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.onell.botso.ui.theme.BotsoTheme

/**
 * Sección del Dashboard con accesos rápidos a las plataformas académicas EVA y SINU.
 *
 * Cada botón delega en `PlatformItem` para abrir la URL correspondiente
 * mediante AndroidX Browser (Custom Tabs).
 */
@Composable
fun PlatformSectionCard(
    modifier: Modifier = Modifier
) {
    val eva = "https://evapresencial.americana.edu.co"
    val sinu = "https://campus.americana.edu.co/cua/sgacampus/#notr62"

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
                text = "Plataformas",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.headlineSmall,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlatformItem(
                    text = "EVA",
                    url = eva,
                    modifier = Modifier.weight(1f)
                )
                PlatformItem(
                    text = "SINU",
                    url = sinu,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(name = "PlatformSectionCard Light", showBackground = true)
@Preview(
    name = "PlatformSectionCard Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewPlatformSectionCard() {
    BotsoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            PlatformSectionCard(modifier = Modifier.padding(16.dp))
        }
    }
}