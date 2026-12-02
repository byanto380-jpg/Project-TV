package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DigitalClockConfig
import com.example.data.model.WeatherInfo
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.HijriGold
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.ClockParts

@Composable
fun LauncherHeader(
    clockParts: ClockParts,
    clockConfig: DigitalClockConfig,
    isColonVisible: Boolean,
    gregorianDate: String,
    hijriDate: String,
    weatherInfo: WeatherInfo,
    onOpenClockSettings: () -> Unit,
    onOpenWeather: () -> Unit,
    onCycleWallpaper: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenScreenSaver: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 900.dp
        val showWeatherNextToClock = maxWidth >= 600.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandLogo()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeaderActionRow(
                        onOpenPlayStore = onOpenPlayStore,
                        onCycleWallpaper = onCycleWallpaper,
                        onOpenScreenSaver = onOpenScreenSaver,
                        onOpenSettings = onOpenSettings
                    )
                    ClockAndWeatherCluster(
                        clockParts = clockParts,
                        clockConfig = clockConfig,
                        isColonVisible = isColonVisible,
                        gregorianDate = gregorianDate,
                        hijriDate = hijriDate,
                        weatherInfo = weatherInfo,
                        onOpenClockSettings = onOpenClockSettings,
                        onOpenWeather = onOpenWeather,
                        horizontalAlignment = Alignment.End
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandLogo()
                    ClockAndWeatherCluster(
                        clockParts = clockParts,
                        clockConfig = clockConfig,
                        isColonVisible = isColonVisible,
                        gregorianDate = gregorianDate,
                        hijriDate = hijriDate,
                        weatherInfo = weatherInfo,
                        onOpenClockSettings = onOpenClockSettings,
                        onOpenWeather = onOpenWeather,
                        showWeatherPill = showWeatherNextToClock,
                        horizontalAlignment = Alignment.End
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderActionRow(
                        onOpenPlayStore = onOpenPlayStore,
                        onCycleWallpaper = onCycleWallpaper,
                        onOpenScreenSaver = onOpenScreenSaver,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.weight(1f)
                    )
                    if (!showWeatherNextToClock) {
                        WeatherHeaderPill(weather = weatherInfo, onClick = onOpenWeather)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeaderActionRow(
    onOpenPlayStore: () -> Unit,
    onCycleWallpaper: () -> Unit,
    onOpenScreenSaver: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HeaderPillButton(
            label = stringResource(R.string.playstore_button),
            icon = Icons.Rounded.Shop,
            iconTint = HaramainEmerald,
            testTag = "btn_playstore_header",
            onClick = onOpenPlayStore
        )
        HeaderPillButton(
            label = "Tema",
            icon = Icons.Rounded.Palette,
            iconTint = Color(0xFFA78BFA),
            testTag = "btn_cycle_wallpaper_header",
            onClick = onCycleWallpaper
        )
        HeaderPillButton(
            label = stringResource(R.string.screensaver_button),
            icon = Icons.Rounded.Bedtime,
            iconTint = HijriGold,
            testTag = "btn_screensaver_header",
            onClick = onOpenScreenSaver
        )
        HeaderPillButton(
            label = stringResource(R.string.settings_button),
            icon = Icons.Rounded.Settings,
            iconTint = SkyAccent,
            testTag = "btn_settings",
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun HeaderPillButton(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        containerColor = CardSurface.copy(alpha = 0.76f),
        unfocusedBorderColor = Color(0x26FFFFFF),
        modifier = Modifier
            .defaultMinSize(minHeight = 44.dp)
            .testTag(testTag)
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) SkyAccent else iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BrandLogo() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .rotate(45f)
                .background(
                    color = CardSurfaceElevated,
                    shape = RoundedCornerShape(7.dp)
                )
                .border(
                    width = 2.5.dp,
                    color = SkyAccent,
                    shape = RoundedCornerShape(7.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
        }
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Projectivy TV",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "SMART HOME",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SkyAccent,
                    modifier = Modifier
                        .background(SkyAccent.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                        .border(1.dp, SkyAccent.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun ClockAndWeatherCluster(
    clockParts: ClockParts,
    clockConfig: DigitalClockConfig,
    isColonVisible: Boolean,
    gregorianDate: String,
    hijriDate: String,
    weatherInfo: WeatherInfo,
    onOpenClockSettings: () -> Unit,
    onOpenWeather: () -> Unit,
    showWeatherPill: Boolean = true,
    horizontalAlignment: Alignment.Horizontal
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showWeatherPill) {
            WeatherHeaderPill(weather = weatherInfo, onClick = onOpenWeather)
        }
        TvFocusableCard(
            onClick = onOpenClockSettings,
            containerColor = Color(0x550F172A),
            unfocusedBorderColor = Color(0x22FFFFFF),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_clock_widget")
        ) {
            Column(
                horizontalAlignment = horizontalAlignment,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                AdvancedDigitalClock(
                    clockParts = clockParts,
                    config = clockConfig,
                    isColonVisible = isColonVisible,
                    isHeroSize = false
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = gregorianDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Text(
                        text = hijriDate,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = HijriGold,
                        maxLines = 1,
                        modifier = Modifier.testTag("hijri_date_text")
                    )
                }
            }
        }
    }
}
