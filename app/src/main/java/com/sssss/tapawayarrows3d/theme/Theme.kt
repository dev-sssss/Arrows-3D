package com.sssss.tapawayarrows3d.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VibrantDarkColorScheme = darkColorScheme(
    background = Slate900,
    surface = Slate800,
    onBackground = White,
    onSurface = White,
    primary = Indigo600,
    onPrimary = White,
    secondary = Emerald500,
    tertiary = Rose500
)

@Composable
fun ArrowEscapeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VibrantDarkColorScheme,
        content = content
    )
}
