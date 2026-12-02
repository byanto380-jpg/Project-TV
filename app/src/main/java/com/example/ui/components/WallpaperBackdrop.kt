package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.model.WallpaperConfig
import com.example.data.model.WallpaperPreset
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WallpaperBackdrop(
    config: WallpaperConfig,
    modifier: Modifier = Modifier
) {
    val preset = config.preset
    val primary = Color(preset.primaryHex)
    val secondary = Color(preset.secondaryHex)
    val accent = Color(preset.accentHex)

    val transition = rememberInfiniteTransition(label = "wallpaperDrift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wallpaperPhase"
    )

    Box(modifier = modifier.fillMaxSize().background(secondary)) {
        if (preset == WallpaperPreset.CUSTOM_PHOTO && !config.customImageUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(config.customImageUri),
                contentDescription = "Wallpaper Kustom",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = config.dimAlpha))
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(primary.copy(alpha = 0.72f), secondary)
                    )
                )

                if (preset != WallpaperPreset.MINIMAL_OBSIDIAN) {
                    val cx1 = size.width * (0.28f + 0.12f * cos(phase))
                    val cy1 = size.height * (0.25f + 0.08f * sin(phase))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.28f),
                                accent.copy(alpha = 0.06f),
                                Color.Transparent
                            ),
                            center = Offset(cx1, cy1),
                            radius = size.maxDimension * 0.55f
                        ),
                        center = Offset(cx1, cy1),
                        radius = size.maxDimension * 0.55f
                    )

                    val cx2 = size.width * (0.76f + 0.10f * sin(phase * 0.8f))
                    val cy2 = size.height * (0.74f + 0.10f * cos(phase * 0.8f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primary.copy(alpha = 0.55f),
                                accent.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(cx2, cy2),
                            radius = size.maxDimension * 0.50f
                        ),
                        center = Offset(cx2, cy2),
                        radius = size.maxDimension * 0.50f
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (config.dimAlpha - 0.25f).coerceAtLeast(0f)))
            )
        }
    }
}
