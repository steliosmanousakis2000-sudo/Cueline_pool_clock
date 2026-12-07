package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CueLineDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DeepCarbon,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = TournamentGold,
    onSecondary = DeepCarbon,
    secondaryContainer = TournamentGoldContainer,
    onSecondaryContainer = TournamentGold,
    tertiary = BroadcastAmber,
    onTertiary = DeepCarbon,
    tertiaryContainer = BroadcastAmberContainer,
    onTertiaryContainer = BroadcastAmber,
    error = BroadcastCrimson,
    onError = BroadcastTextPrimary,
    errorContainer = BroadcastCrimsonContainer,
    onErrorContainer = BroadcastCrimsonBright,
    background = DeepCarbon,
    onBackground = BroadcastTextPrimary,
    surface = CarbonSurface,
    onSurface = BroadcastTextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = BroadcastTextSecondary,
    surfaceContainerLowest = DeepCarbon,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    outline = SlateBorder,
    outlineVariant = SlateBorder.copy(alpha = 0.6f)
)

private val CueLineShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CueLineTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CueLineDarkColorScheme,
        typography = CueLineTypography,
        shapes = CueLineShapes,
        content = content
    )
}
