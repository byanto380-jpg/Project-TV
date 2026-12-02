package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.components.AdvancedDigitalClock
import com.example.ui.components.AnimatedWeatherIcon
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.HijriGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PrayerActiveGreen
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.LauncherUiState
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ScreenSaverScreen(
    uiState: LauncherUiState,
    onWakeUp: () -> Unit
) {
    BackHandler(onBack = onWakeUp)

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "screenSaverDrift")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 42_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "burnInShift"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    onWakeUp()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onWakeUp
            )
            .testTag("screen_saver_root")
    ) {
        val maxShiftX = (maxWidth.value * 0.08f).coerceAtMost(70f)
        val maxShiftY = (maxHeight.value * 0.08f).coerceAtMost(50f)

        WallpaperBackdrop(config = uiState.wallpaperConfig)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val offsetX = (cos(driftPhase) * maxShiftX).roundToInt()
            val offsetY = (sin(driftPhase * 0.7f) * maxShiftY).roundToInt()

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(offsetX, offsetY) }
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AdvancedDigitalClock(
                    clockParts = uiState.clockParts,
                    config = uiState.clockConfig,
                    isColonVisible = uiState.isColonVisible,
                    isHeroSize = true,
                    modifier = Modifier.testTag("screensaver_clock")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.gregorianDate,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary.copy(alpha = 0.88f)
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextMuted
                    )
                    Text(
                        text = uiState.hijriDate,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = HijriGold
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Color(0x550F172A), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnimatedWeatherIcon(condition = uiState.weatherInfo.condition, size = 44.dp)
                        Column {
                            Text(
                                text = "${uiState.weatherInfo.temperatureC}°C • ${uiState.weatherInfo.conditionLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${uiState.weatherInfo.locationName} (${uiState.locationTimeZoneLabel})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SkyAccent
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = null,
                            tint = PrayerActiveGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "${uiState.nextPrayer.name} • ${uiState.nextPrayer.time}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = PrayerActiveGreen
                            )
                            val countdown = uiState.nextPrayer.remainingHhMmSs.ifEmpty {
                                uiState.nextPrayer.remainingLabel.ifEmpty { "Jadwal Berikutnya" }
                            }
                            Text(
                                text = "$countdown • ${uiState.locationConfig.calculationMethod.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            Text(
                text = "Screen Saver Aktif • Tekan tombol apa saja pada remote atau sentuh layar untuk kembali",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            )
        }
    }
}
