package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LeggioLightColorScheme = lightColorScheme(
    primary = BluArdesia,
    onPrimary = Avorio,
    primaryContainer = BluArdesiaContainer,
    onPrimaryContainer = BluArdesiaDeep,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaDeep,
    tertiary = VerdeSalvia,
    onTertiary = Color.White,
    tertiaryContainer = VerdeSalviaContainer,
    onTertiaryContainer = VerdeSalvia,
    background = Avorio,
    onBackground = TestoScuro,
    surface = AvorioCard,
    onSurface = TestoScuro,
    surfaceVariant = AvorioWarm,
    onSurfaceVariant = TestoSecondario,
    outline = AvorioBorder,
    outlineVariant = AvorioBorder.copy(alpha = 0.65f),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = AvorioCard,
    surfaceContainer = AvorioWarm,
    surfaceContainerHigh = Color(0xFFE9E2D4),
    surfaceContainerHighest = Color(0xFFE2D9C8)
)

val LeggioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LeggioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LeggioLightColorScheme,
        typography = LeggioTypography,
        shapes = LeggioShapes,
        content = content
    )
}
