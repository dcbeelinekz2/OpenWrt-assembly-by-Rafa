package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WrtDarkColorScheme = darkColorScheme(
    primary = WrtCyan,
    onPrimary = Slate950,
    primaryContainer = WrtCyanDeep,
    onPrimaryContainer = WrtCyanBright,
    secondary = WrtEmerald,
    onSecondary = Slate950,
    secondaryContainer = WrtEmeraldContainerDark,
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = WrtAmber,
    onTertiary = Slate950,
    tertiaryContainer = WrtAmberContainerDark,
    onTertiaryContainer = Color(0xFFFCD34D),
    error = WrtRose,
    onError = Color.White,
    errorContainer = WrtRoseContainerDark,
    onErrorContainer = Color(0xFFFDA4AF),
    background = Slate950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate850,
    onSurfaceVariant = Slate300,
    surfaceContainerLowest = Slate950,
    surfaceContainerLow = Slate900,
    surfaceContainer = Slate850,
    surfaceContainerHigh = Slate800,
    surfaceContainerHighest = Slate700,
    outline = Slate700,
    outlineVariant = Color(0xFF23324A),
)

private val WrtLightColorScheme = lightColorScheme(
    primary = WrtCyanDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCEF0FA),
    onPrimaryContainer = Color(0xFF003242),
    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate700,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F8FB),
    surfaceContainer = Slate100,
    surfaceContainerHigh = Color(0xFFE8EEF5),
    surfaceContainerHighest = Slate200,
    outline = Color(0xFF94A3B8),
    outlineVariant = Slate200,
)

val WrtShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun WrtForgeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) WrtDarkColorScheme else WrtLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = WrtTypography,
        shapes = WrtShapes,
        content = content,
    )
}
