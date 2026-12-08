package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val RetroColorScheme = darkColorScheme(
    primary = RetroPrimary,
    onPrimary = Color(0xFF101820),
    primaryContainer = Color(0xFF304655),
    onPrimaryContainer = RetroText,
    secondary = RetroSecondary,
    onSecondary = Color(0xFF17130D),
    secondaryContainer = Color(0xFF403827),
    onSecondaryContainer = Color(0xFFE9DDC8),
    tertiary = Color(0xFF83B5C9),
    onTertiary = Color(0xFF0D1A20),
    tertiaryContainer = Color(0xFF263F4B),
    onTertiaryContainer = RetroText,
    background = RetroBackground,
    onBackground = RetroText,
    surface = RetroSurface,
    onSurface = RetroText,
    surfaceVariant = RetroSurfaceVariant,
    onSurfaceVariant = RetroMuted,
    outline = RetroOutline,
    outlineVariant = Color(0xFF354656),
    error = RetroError,
    onError = Color(0xFF25100F),
    errorContainer = Color(0xFF4A2928),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val RetroShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(5.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(11.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RetroColorScheme,
        typography = Typography,
        shapes = RetroShapes,
        content = content
    )
}
