package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.WeatherConditionType
import com.example.data.model.WeatherInfo
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HijriGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedWeatherIcon(
    condition: WeatherConditionType,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val transition = rememberInfiniteTransition(label = "weatherAnim")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sunRotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "weatherPulse"
    )
    val rainProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainDrop"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cloudDrift = (pulse - 0.5f) * (w * 0.08f)

        when (condition) {
            WeatherConditionType.CLEAR_DAY -> {
                drawSun(
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.22f,
                    rotation = rotation,
                    pulse = pulse
                )
            }

            WeatherConditionType.CLEAR_NIGHT -> {
                drawMoonAndStars(w, h, pulse)
            }

            WeatherConditionType.PARTLY_CLOUDY -> {
                drawSun(
                    center = Offset(w * 0.36f, h * 0.36f),
                    radius = w * 0.16f,
                    rotation = rotation,
                    pulse = pulse
                )
                drawCloud(
                    offset = Offset(cloudDrift + w * 0.10f, h * 0.14f),
                    width = w * 0.78f,
                    height = h * 0.44f,
                    color = Color(0xFFE2E8F0)
                )
            }

            WeatherConditionType.CLOUDY -> {
                drawCloud(
                    offset = Offset(-cloudDrift + w * 0.14f, h * 0.18f),
                    width = w * 0.68f,
                    height = h * 0.38f,
                    color = Color(0xFF94A3B8)
                )
                drawCloud(
                    offset = Offset(cloudDrift + w * 0.08f, h * 0.32f),
                    width = w * 0.80f,
                    height = h * 0.44f,
                    color = Color(0xFFCBD5E1)
                )
            }

            WeatherConditionType.FOG -> {
                drawCloud(
                    offset = Offset(cloudDrift + w * 0.12f, h * 0.14f),
                    width = w * 0.74f,
                    height = h * 0.40f,
                    color = Color(0xFF94A3B8)
                )
                for (i in 0..2) {
                    val y = h * (0.64f + i * 0.12f)
                    val shift = if (i % 2 == 0) cloudDrift else -cloudDrift
                    drawLine(
                        color = Color(0xFFCBD5E1).copy(alpha = 0.7f),
                        start = Offset(w * 0.18f + shift, y),
                        end = Offset(w * 0.82f + shift, y),
                        strokeWidth = w * 0.07f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherConditionType.RAIN -> {
                drawCloud(
                    offset = Offset(cloudDrift * 0.6f + w * 0.10f, h * 0.12f),
                    width = w * 0.78f,
                    height = h * 0.42f,
                    color = Color(0xFF94A3B8)
                )
                drawRainStreaks(w, h, rainProgress)
            }

            WeatherConditionType.THUNDERSTORM -> {
                drawCloud(
                    offset = Offset(cloudDrift * 0.6f + w * 0.10f, h * 0.10f),
                    width = w * 0.78f,
                    height = h * 0.42f,
                    color = Color(0xFF64748B)
                )
                drawRainStreaks(w, h, rainProgress)
                val boltAlpha = if (pulse > 0.65f) 1f else 0.35f
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.46f)
                    lineTo(w * 0.43f, h * 0.67f)
                    lineTo(w * 0.53f, h * 0.67f)
                    lineTo(w * 0.45f, h * 0.90f)
                    lineTo(w * 0.63f, h * 0.61f)
                    lineTo(w * 0.52f, h * 0.61f)
                    close()
                }
                drawPath(bolt, color = HijriGold.copy(alpha = boltAlpha))
            }
        }
    }
}

private fun DrawScope.drawSun(
    center: Offset,
    radius: Float,
    rotation: Float,
    pulse: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x66FBBF24), Color.Transparent),
            center = center,
            radius = radius * (1.8f + pulse * 0.35f)
        ),
        center = center,
        radius = radius * 2.1f
    )
    rotate(degrees = rotation, pivot = center) {
        for (i in 0 until 8) {
            val angleRad = Math.toRadians(i * 45.0)
            val start = Offset(
                center.x + (radius * 1.25f * cos(angleRad)).toFloat(),
                center.y + (radius * 1.25f * sin(angleRad)).toFloat()
            )
            val end = Offset(
                center.x + (radius * 1.72f * cos(angleRad)).toFloat(),
                center.y + (radius * 1.72f * sin(angleRad)).toFloat()
            )
            drawLine(
                color = Color(0xFFFDE047),
                start = start,
                end = end,
                strokeWidth = radius * 0.22f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(color = Color(0xFFFBBF24), radius = radius, center = center)
}

private fun DrawScope.drawMoonAndStars(w: Float, h: Float, pulse: Float) {
    val center = Offset(w * 0.48f, h * 0.52f)
    val r = w * 0.25f
    drawCircle(color = Color(0xFFFDE68A), radius = r, center = center)
    drawCircle(
        color = Color(0xFF0F172A),
        radius = r * 0.85f,
        center = Offset(center.x + r * 0.42f, center.y - r * 0.25f)
    )
    drawCircle(
        color = Color(0xFFF8FAFC).copy(alpha = 0.4f + pulse * 0.6f),
        radius = w * 0.045f,
        center = Offset(w * 0.78f, h * 0.24f)
    )
    drawCircle(
        color = Color(0xFFF8FAFC).copy(alpha = 0.9f - pulse * 0.5f),
        radius = w * 0.035f,
        center = Offset(w * 0.20f, h * 0.28f)
    )
}

private fun DrawScope.drawCloud(
    offset: Offset,
    width: Float,
    height: Float,
    color: Color
) {
    drawRoundRect(
        color = color,
        topLeft = Offset(offset.x + width * 0.08f, offset.y + height * 0.35f),
        size = Size(width * 0.84f, height * 0.55f),
        cornerRadius = CornerRadius(height * 0.3f, height * 0.3f)
    )
    drawCircle(
        color = color,
        radius = height * 0.34f,
        center = Offset(offset.x + width * 0.36f, offset.y + height * 0.36f)
    )
    drawCircle(
        color = color,
        radius = height * 0.42f,
        center = Offset(offset.x + width * 0.58f, offset.y + height * 0.28f)
    )
}

private fun DrawScope.drawRainStreaks(w: Float, h: Float, progress: Float) {
    val dropPositions = listOf(0.28f, 0.48f, 0.68f)
    dropPositions.forEachIndexed { idx, xRatio ->
        val p = (progress + idx * 0.33f) % 1f
        val startY = h * (0.52f + p * 0.24f)
        val startX = w * xRatio - p * (w * 0.04f)
        drawLine(
            color = SkyAccent.copy(alpha = 1f - p * 0.4f),
            start = Offset(startX, startY),
            end = Offset(startX - w * 0.05f, startY + h * 0.16f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun WeatherHeaderPill(
    weather: WeatherInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        containerColor = CardSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.testTag("btn_weather_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedWeatherIcon(condition = weather.condition, size = 34.dp)
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${weather.temperatureC}°C",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = weather.conditionLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SkyAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = weather.locationName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherForecastDialog(
    weather: WeatherInfo,
    onRefresh: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(min = 320.dp, max = 560.dp)
                .background(CardSurfaceElevated, RoundedCornerShape(20.dp))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedWeatherIcon(condition = weather.condition, size = 54.dp)
                    Column {
                        Text(
                            text = "${weather.temperatureC}°C • ${weather.conditionLabel}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${weather.locationName} • Terasa ${weather.apparentTempC}°C",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyAccent
                        )
                    }
                }
                TvFocusableCard(
                    onClick = onRefresh,
                    containerColor = CardSurface,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Perbarui Cuaca",
                        tint = TextPrimary,
                        modifier = Modifier.padding(10.dp).size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x16FFFFFF), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = SkyAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Kelembaban ${weather.humidityPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Air,
                        contentDescription = null,
                        tint = SkyAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Angin ${weather.windSpeedKmh} km/j",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            if (weather.dailyForecasts.isNotEmpty()) {
                Text(
                    text = "PRAKIRAAN BEBERAPA HARI KE DEPAN",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    weather.dailyForecasts.forEach { day ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(CardSurface, RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = day.dayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            AnimatedWeatherIcon(condition = day.condition, size = 30.dp)
                            Text(
                                text = "${day.tempMaxC}°/${day.tempMinC}°",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvFocusableCard(
                    onClick = onOpenLocationSettings,
                    containerColor = CardSurface,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Ubah Lokasi",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyAccent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
                Box(modifier = Modifier.size(10.dp))
                TvFocusableCard(
                    onClick = onDismiss,
                    containerColor = SkyAccent,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Tutup",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyAccentDark,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
