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
 * 12+, se usan los colores del sistema asegurando por luminancia que los roles
 * `tertiary` y `tertiaryContainer` mantengan contraste legible con su contenido;
 * en caso contrario se aplica la paleta institucional (`BotsoLightColors` /
 * `BotsoDarkColors`). También publica los colores semánticos de dominio
 * mediante `LocalBotsoColors`.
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
            dynamicScheme.withAccessibleTertiaryContrast()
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
 * Ajusta `onTertiary` y `onTertiaryContainer` cuando el esquema dinámico
 * genera tonos (p. ej. amarillo o ámbar brillante/pálido) con contraste menor
 * a 4.5:1 sobre su contenedor correspondiente.
 */
private fun ColorScheme.withAccessibleTertiaryContrast(): ColorScheme = copy(
    onTertiary = ensureAccessibleContentColor(
        background = tertiary,
        preferredForeground = onTertiary,
    ),
    onTertiaryContainer = ensureAccessibleContentColor(
        background = tertiaryContainer,
        preferredForeground = onTertiaryContainer,
    ),
)

internal fun ensureAccessibleContentColor(
    background: Color,
    preferredForeground: Color,
): Color {
    val bgLuminance = ColorUtils.calculateLuminance(background.toArgb())
    val fgLuminance = ColorUtils.calculateLuminance(preferredForeground.toArgb())
    if (contrastRatio(bgLuminance, fgLuminance) >= MIN_CONTRAST_RATIO) {
        return preferredForeground
    }

    val preferredFallback = if (bgLuminance > RELATIVE_LUMINANCE_THRESHOLD) {
        BotsoLightColors.onTertiaryContainer
    } else {
        BotsoDarkColors.onTertiaryContainer
    }
    val fallbackLuminance = ColorUtils.calculateLuminance(preferredFallback.toArgb())
    if (contrastRatio(bgLuminance, fallbackLuminance) >= MIN_CONTRAST_RATIO) {
        return preferredFallback
    }

    return if (bgLuminance > RELATIVE_LUMINANCE_THRESHOLD) Color.Black else Color.White
}

private fun contrastRatio(luminanceA: Double, luminanceB: Double): Double {
    val lighter = maxOf(luminanceA, luminanceB)
    val darker = minOf(luminanceA, luminanceB)
    return (lighter + 0.05) / (darker + 0.05)
}