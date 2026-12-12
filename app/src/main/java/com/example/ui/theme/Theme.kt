package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StrikeFcDarkColorScheme = darkColorScheme(
    primary = PitchEmerald,
    onPrimary = StadiumMidnight,
    primaryContainer = PitchTurfLight,
    onPrimaryContainer = TextPrimary,
    secondary = ElectricCyan,
    onSecondary = StadiumMidnight,
    secondaryContainer = StadiumCardElevated,
    onSecondaryContainer = ElectricCyan,
    tertiary = ChampionshipGold,
    onTertiary = StadiumMidnight,
    tertiaryContainer = Color(0xFF3B2E0A),
    onTertiaryContainer = ChampionshipGold,
    background = StadiumMidnight,
    onBackground = TextPrimary,
    surface = StadiumSurface,
    onSurface = TextPrimary,
    surfaceVariant = StadiumCard,
    onSurfaceVariant = TextSecondary,
    outline = StadiumBorder,
    error = ErrorCrimson,
    onError = Color.White
)

@Composable
fun StrikeFcTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StrikeFcDarkColorScheme,
        typography = Typography,
        content = content
    )
}
