package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HangulMateLightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = PureWhite,
    primaryContainer = SoftSkyContainer,
    onPrimaryContainer = PrimaryBlueDeep,
    secondary = WarmAmber,
    onSecondary = PureWhite,
    secondaryContainer = SoftAmberContainer,
    onSecondaryContainer = InkPrimary,
    tertiary = RoyalViolet,
    onTertiary = PureWhite,
    tertiaryContainer = SoftVioletContainer,
    onTertiaryContainer = RoyalViolet,
    background = PureWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfacePorcelain,
    onSurfaceVariant = InkSecondary,
    outline = BorderHairline,
    outlineVariant = SurfaceSubtle,
    error = CrimsonRose,
    onError = PureWhite,
    errorContainer = SoftRoseContainer,
    onErrorContainer = CrimsonRose,
)

val HangulMateShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HangulMateTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = HangulMateLightColorScheme,
        typography = HangulMateTypography,
        shapes = HangulMateShapes,
        content = content,
    )
}
