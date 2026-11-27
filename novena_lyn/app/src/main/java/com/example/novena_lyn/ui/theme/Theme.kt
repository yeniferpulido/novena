package com.example.novena_lyn.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ChristmasDarkColorScheme = darkColorScheme(
    primary = NavidadRojoClaro,
    onPrimary = BlancoPuro,
    primaryContainer = NavidadRojoOscuro,
    onPrimaryContainer = OroSuave,
    secondary = OroBrillante,
    onSecondary = TextoOscuro,
    secondaryContainer = PinoVerdeOscuro,
    onSecondaryContainer = CremaNavidad,
    tertiary = PinoVerdeClaro,
    onTertiary = BlancoPuro,
    background = NocheNavidena,
    onBackground = TextoClaro,
    surface = NocheNavidenaSuperficie,
    onSurface = TextoClaro,
    surfaceVariant = PinoVerdeOscuro,
    onSurfaceVariant = OroSuave
)

private val ChristmasLightColorScheme = lightColorScheme(
    primary = NavidadRojo,
    onPrimary = BlancoPuro,
    primaryContainer = CremaTarjeta,
    onPrimaryContainer = NavidadRojoOscuro,
    secondary = PinoVerde,
    onSecondary = BlancoPuro,
    secondaryContainer = OroSuave,
    onSecondaryContainer = TextoOscuro,
    tertiary = OroFestivo,
    onTertiary = TextoOscuro,
    background = CremaNavidad,
    onBackground = TextoOscuro,
    surface = BlancoPuro,
    onSurface = TextoOscuro,
    surfaceVariant = CremaTarjeta,
    onSurfaceVariant = TextoSecundario
)

@Composable
fun Novena_LYNTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ChristmasDarkColorScheme else ChristmasLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}