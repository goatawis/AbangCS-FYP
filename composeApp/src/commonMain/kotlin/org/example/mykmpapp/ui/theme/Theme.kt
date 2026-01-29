package org.example.mykmpapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import org.example.mykmpapp.ui.theme.Black
import org.example.mykmpapp.ui.theme.DarkGray
import org.example.mykmpapp.ui.theme.DarkGreen
import org.example.mykmpapp.ui.theme.GreenPrimary
import org.example.mykmpapp.ui.theme.GreenSecondary
import org.example.mykmpapp.ui.theme.LightGray
import org.example.mykmpapp.ui.theme.White

// Dark color scheme with black and green theme
private val DarkColorScheme = darkColorScheme(
    primary = GreenPrimary,
    onPrimary = Black,
    primaryContainer = GreenSecondary,
    onPrimaryContainer = White,
    secondary = GreenSecondary,
    onSecondary = Black,
    secondaryContainer = DarkGreen,
    onSecondaryContainer = White,
    tertiary = GreenPrimary,
    onTertiary = Black,
    tertiaryContainer = GreenSecondary,
    onTertiaryContainer = White,
    background = Black,
    onBackground = White,
    surface = DarkGray,
    onSurface = White,
    surfaceVariant = LightGray,
    onSurfaceVariant = White,
    outline = GreenSecondary,
    inverseOnSurface = Black,
    inverseSurface = GreenPrimary,
    inversePrimary = Black,
    surfaceTint = GreenPrimary,
    outlineVariant = GreenSecondary,
    scrim = Black,
)

// Light color scheme (fallback - can be adjusted if needed)
private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Black,
    primaryContainer = GreenSecondary,
    onPrimaryContainer = Black,
    secondary = GreenSecondary,
    onSecondary = Black,
    secondaryContainer = LightGray,
    onSecondaryContainer = GreenPrimary,
    tertiary = GreenPrimary,
    onTertiary = Black,
    tertiaryContainer = GreenSecondary,
    onTertiaryContainer = Black,
    background = Black,
    onBackground = GreenPrimary,
    surface = DarkGray,
    onSurface = GreenPrimary,
    surfaceVariant = LightGray,
    onSurfaceVariant = GreenSecondary,
    outline = GreenSecondary,
    inverseOnSurface = Black,
    inverseSurface = GreenPrimary,
    inversePrimary = Black,
    surfaceTint = GreenPrimary,
    outlineVariant = GreenSecondary,
    scrim = Black,
)

@Composable
fun MyKMPApp2025Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}