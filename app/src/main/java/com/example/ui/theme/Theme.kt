package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    secondary = Color(0xFF0061A4),
    tertiary = Color(0xFFBA1A1A),
    background = SlateBlack,
    surface = SlateCarbon,
    onPrimary = Color(0xFF381E72),
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = SlateWhite,
    onSurface = SlateWhite,
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    error = CutColorRed
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    secondary = Color(0xFF0061A4),
    tertiary = Color(0xFFBA1A1A),
    background = SlateWhite,
    surface = Color(0xFFF3EDF7),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1A1C1E),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFFDF8F6),
    onSurfaceVariant = Color(0xFF44474E),
    error = CutColorRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep branded visual identity consistent
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
