package io.github.lkboto.notarea.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Claro = lightColorScheme(
    primary = Color(0xFF1B6B5A),
    onPrimary = Color.White,
    background = Color(0xFFFBFDF9),
    surface = Color(0xFFFBFDF9),
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFF85D6C0),
    onPrimary = Color(0xFF00382D),
    background = Color(0xFF191C1B),
    surface = Color(0xFF191C1B),
)

/**
 * Tema de la app. En Android 12+ usa los colores del fondo de pantalla del usuario
 * (color dinámico); en versiones anteriores, los colores propios de arriba.
 */
@Composable
fun NotareaTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colores = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (oscuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        oscuro -> Oscuro
        else -> Claro
    }
    MaterialTheme(colorScheme = colores, content = content)
}
