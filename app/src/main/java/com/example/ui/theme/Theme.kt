package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkLuxuryColorScheme = darkColorScheme(
    primary = AccentIce,
    onPrimary = LuxuryBg,
    primaryContainer = AccentIceContainer,
    onPrimaryContainer = AccentIce,
    secondary = AccentGold,
    onSecondary = LuxuryBg,
    secondaryContainer = AccentGoldContainer,
    onSecondaryContainer = AccentGoldBright,
    tertiary = AccentGoldBright,
    onTertiary = LuxuryBg,
    background = LuxuryBg,
    onBackground = TextPrimary,
    surface = LuxuryBgSecondary,
    onSurface = TextPrimary,
    surfaceVariant = LuxuryCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = LuxuryBg,
    surfaceContainerLow = LuxuryBgSecondary,
    surfaceContainer = LuxuryCard,
    surfaceContainerHigh = LuxuryCardElevated,
    surfaceContainerHighest = LuxuryCardElevated,
    outline = LuxuryBorder,
    outlineVariant = LuxuryBorderGold,
    error = StatusError,
    onError = LuxuryBg,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

private val KutubxonaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KutubxonaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkLuxuryColorScheme,
        typography = KutubxonaTypography,
        shapes = KutubxonaShapes,
        content = content
    )
}
