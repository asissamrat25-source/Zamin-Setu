package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = NavyLightAccent,
    onPrimary = DeepNavy,
    primaryContainer = RoyalNavy,
    onPrimaryContainer = SoftNavyContainer,
    secondary = EmeraldLightAccent,
    onSecondary = DeepEmerald,
    secondaryContainer = BiharEmerald,
    onSecondaryContainer = SoftEmeraldContainer,
    tertiary = SaffronLightAccent,
    onTertiary = OnWarmGoldContainer,
    tertiaryContainer = SaffronOrange,
    onTertiaryContainer = WarmGoldContainer,
    background = MidnightBackground,
    onBackground = WarmTextLight,
    surface = MidnightSurface,
    onSurface = WarmTextLight,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = WarmTextMuted,
    outline = MidnightOutline,
    outlineVariant = Color(0xFF233252)
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = Color.White,
    primaryContainer = SoftNavyContainer,
    onPrimaryContainer = OnSoftNavyContainer,
    secondary = BiharEmerald,
    onSecondary = Color.White,
    secondaryContainer = SoftEmeraldContainer,
    onSecondaryContainer = OnSoftEmeraldContainer,
    tertiary = SaffronOrange,
    onTertiary = Color.White,
    tertiaryContainer = WarmGoldContainer,
    onTertiaryContainer = OnWarmGoldContainer,
    background = ParchmentBackground,
    onBackground = InkPrimary,
    surface = ParchmentSurface,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BiharZameenSetuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
