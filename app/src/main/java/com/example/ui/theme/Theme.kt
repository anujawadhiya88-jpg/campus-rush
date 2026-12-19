package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CampusLightColorScheme = lightColorScheme(
    primary = SunsetOrange,
    onPrimary = Color.White,
    primaryContainer = MangoYellow,
    onPrimaryContainer = ComicInk,
    secondary = TealPop,
    onSecondary = ComicInk,
    secondaryContainer = Color(0xFFCFFAF0),
    onSecondaryContainer = ComicInk,
    tertiary = CoralRush,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD6DF),
    onTertiaryContainer = ComicInk,
    background = CreamCanvas,
    onBackground = ComicInk,
    surface = WarmWhite,
    onSurface = ComicInk,
    surfaceVariant = Color(0xFFFFEFC9),
    onSurfaceVariant = DeepSlate,
    outline = ComicInk,
    outlineVariant = Color(0x331E1B2E)
)

val CampusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CampusRushTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CampusLightColorScheme,
        typography = AppTypography,
        shapes = CampusShapes,
        content = content
    )
}
