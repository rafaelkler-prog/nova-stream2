package com.novastream.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Purple,
    secondary = Cyan,
    tertiary = Magenta,
    background = Ink,
    surface = Panel,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF6A43E0),
    secondary = Color(0xFF0A8CA6),
    tertiary = Color(0xFFB3389F)
)

/** Dark is the default; pass useDark = false for the optional light theme. */
@Composable
fun NovaTheme(useDark: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (useDark) DarkScheme else LightScheme, content = content)
}
