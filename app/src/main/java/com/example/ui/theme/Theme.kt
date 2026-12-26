package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WoodToyColorScheme = lightColorScheme(
    primary = HoneyAmber,
    onPrimary = PureWhite,
    primaryContainer = LionTint,
    onPrimaryContainer = WalnutDark,
    secondary = SageLeaf,
    onSecondary = PureWhite,
    secondaryContainer = SageSoft,
    onSecondaryContainer = SageDeep,
    tertiary = SkyToy,
    onTertiary = PureWhite,
    tertiaryContainer = SkySoft,
    onTertiaryContainer = EspressoText,
    background = BirchCream,
    onBackground = EspressoText,
    surface = BirchLight,
    onSurface = EspressoText,
    surfaceVariant = BirchWarm,
    onSurfaceVariant = CocoaMuted,
    outline = OakDeep,
    outlineVariant = OakRecessed,
    error = BerryCoral,
    onError = PureWhite,
)

private val WoodToyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun WoodPuzzleTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = WoodToyColorScheme,
        typography = AppTypography,
        shapes = WoodToyShapes,
        content = content,
    )
}
