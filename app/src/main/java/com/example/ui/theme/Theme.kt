package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TvDarkColorScheme = darkColorScheme(
    primary = SkyAccent,
    onPrimary = SkyAccentDark,
    primaryContainer = CardSurfaceElevated,
    onPrimaryContainer = TextPrimary,
    secondary = HaramainEmerald,
    onSecondary = TextPrimary,
    secondaryContainer = HaramainContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = HijriGold,
    background = DeepSpaceBg,
    onBackground = TextPrimary,
    surface = MidnightBg,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextMuted,
    outline = CardBorderDefault,
    error = ErrorRed,
    onError = DeepSpaceBg
)

private val TvShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ProjectivyTvTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TvDarkColorScheme,
        typography = Typography,
        shapes = TvShapes,
        content = content
    )
}
