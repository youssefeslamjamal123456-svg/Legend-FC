package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Sharp architectural UFL-inspired corner geometry
val UflShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

private val StrikeFcDarkColorScheme = darkColorScheme(
    primary = PitchEmerald,
    onPrimary = StadiumMidnight,
    primaryContainer = Color(0xFF1F2B08),
    onPrimaryContainer = PitchEmerald,
    secondary = ElectricCyan,
    onSecondary = StadiumMidnight,
    secondaryContainer = StadiumCardElevated,
    onSecondaryContainer = ElectricCyan,
    tertiary = ChampionshipGold,
    onTertiary = StadiumMidnight,
    tertiaryContainer = Color(0xFF2E2506),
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
        shapes = UflShapes,
        content = content
    )
}
