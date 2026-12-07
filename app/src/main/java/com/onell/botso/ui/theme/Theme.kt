package com.onell.botso.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.ColorUtils

private const val MIN_CONTRAST_RATIO = 4.5
private const val RELATIVE_LUMINANCE_THRESHOLD = 0.179

/**
 * Tema Compose de Botso.
 *
 * Usa `MaterialExpressiveTheme` con la tipografía, formas y esquema de color
 * propios. Si el usuario activa el color dinámico y el dispositivo es Android
 * 12+, se usan los colores del sistema auditando por luminancia cada pareja
 * `contenedor` / `on*` (incluidos `tertiary` y `tertiaryContainer`, que suelen
 * volverse amarillos o ámbar muy brillantes/pálidos) para garantizar un
 * contraste mínimo de 4.5:1; en caso contrario se aplica la paleta
 * institucional (`BotsoLightColors` / `BotsoDarkColors`). También publica los
 * colores semánticos de dominio mediante `LocalBotsoColors`.
 */
@Composable
fun BotsoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dynamicScheme = if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
            dynamicScheme.withAccessibleContrast()
        }
        darkTheme -> BotsoDarkColors
        else -> BotsoLightColors
    }

    CompositionLocalProvider(
        LocalBotsoColors provides if (darkTheme) DarkSemanticColors else LightSemanticColors,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = BotsoTypography,
            shapes = BotsoShapes,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}

/**
 * Audita las parejas de contenido de un esquema dinámico y reemplaza el color
 * `on*` cuando su contraste contra el contenedor correspondiente es menor a
 * 4.5:1.
 *
 * El color dinámico puede generar, por ejemplo, un `tertiary` amarillo muy
 * brillante o pálido que se pierde sobre una superficie neutra. Esta auditoría
 * garantiza la legibilidad de texto e íconos con cualquier fondo de pantalla.
 */
private fun ColorScheme.withAccessibleContrast(): ColorScheme = copy(
    onPrimary = ensureAccessibleContentColor(primary, onPrimary),
    onPrimaryContainer = ensureAccessibleContentColor(primaryContainer, onPrimaryContainer),
    onSecondary = ensureAccessibleContentColor(secondary, onSecondary),
    onSecondaryContainer = ensureAccessibleContentColor(secondaryContainer, onSecondaryContainer),
    onTertiary = ensureAccessibleContentColor(tertiary, onTertiary),
    onTertiaryContainer = ensureAccessibleContentColor(tertiaryContainer, onTertiaryContainer),
    onError = ensureAccessibleContentColor(error, onError),
    onErrorContainer = ensureAccessibleContentColor(errorContainer, onErrorContainer),
    onSurface = ensureAccessibleContentColor(surfaceContainerHighest, onSurface),
    onSurfaceVariant = ensureAccessibleContentColor(surfaceContainerHighest, onSurfaceVariant),
    onBackground = ensureAccessibleContentColor(background, onBackground),
)

/**
 * Devuelve `preferredForeground` si cumple el contraste mínimo sobre
 * `background`; en caso contrario usa negro o blanco según la luminancia del
 * fondo, que siempre alcanza el mayor contraste posible.
 */
internal fun ensureAccessibleContentColor(
    background: Color,
    preferredForeground: Color,
): Color {
    val bgLuminance = ColorUtils.calculateLuminance(background.toArgb())
    val fgLuminance = ColorUtils.calculateLuminance(preferredForeground.toArgb())
    if (contrastRatio(bgLuminance, fgLuminance) >= MIN_CONTRAST_RATIO) {
        return preferredForeground
    }

    return if (bgLuminance > RELATIVE_LUMINANCE_THRESHOLD) Color.Black else Color.White
}

private fun contrastRatio(luminanceA: Double, luminanceB: Double): Double {
    val lighter = maxOf(luminanceA, luminanceB)
    val darker = minOf(luminanceA, luminanceB)
    return (lighter + 0.05) / (darker + 0.05)
}