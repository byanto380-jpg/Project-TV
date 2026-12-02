package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.DigitalClockConfig
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HijriGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.ClockParts

@Composable
fun AdvancedDigitalClock(
    clockParts: ClockParts,
    config: DigitalClockConfig,
    isColonVisible: Boolean,
    isHeroSize: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colonAlpha by animateFloatAsState(
        targetValue = if (isColonVisible) 1f else 0.22f,
        animationSpec = tween(durationMillis = 180),
        label = "colonBlink"
    )

    when (config.style) {
        ClockStyle.MODERN -> ModernDigitalClock(
            clockParts = clockParts,
            config = config,
            colonAlpha = colonAlpha,
            isHeroSize = isHeroSize,
            modifier = modifier
        )

        ClockStyle.NEON -> NeonDigitalClock(
            clockParts = clockParts,
            config = config,
            colonAlpha = colonAlpha,
            isHeroSize = isHeroSize,
            modifier = modifier
        )

        ClockStyle.FLIP -> FlipRetroClock(
            clockParts = clockParts,
            config = config,
            colonAlpha = colonAlpha,
            isHeroSize = isHeroSize,
            modifier = modifier
        )

        ClockStyle.MINIMAL -> MinimalDigitalClock(
            clockParts = clockParts,
            config = config,
            colonAlpha = colonAlpha,
            isHeroSize = isHeroSize,
            modifier = modifier
        )
    }
}

@Composable
private fun ModernDigitalClock(
    clockParts: ClockParts,
    config: DigitalClockConfig,
    colonAlpha: Float,
    isHeroSize: Boolean,
    modifier: Modifier
) {
    val digitSize = if (isHeroSize) 82.sp else 34.sp
    val secSize = if (isHeroSize) 40.sp else 20.sp

    Row(
        modifier = modifier.testTag("clock_text"),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(if (isHeroSize) 8.dp else 4.dp)
    ) {
        Text(
            text = clockParts.hours,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary
        )
        Text(
            text = ":",
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Bold
            ),
            color = SkyAccent,
            modifier = Modifier.alpha(colonAlpha)
        )
        Text(
            text = clockParts.minutes,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary
        )
        if (config.showSeconds) {
            Text(
                text = ":${clockParts.seconds}",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = secSize,
                    fontWeight = FontWeight.SemiBold
                ),
                color = SkyAccent,
                modifier = Modifier.padding(bottom = if (isHeroSize) 10.dp else 3.dp)
            )
        }
        ClockSideBadges(
            amPm = clockParts.amPm,
            timeZoneBadge = if (config.showTimezoneBadge) clockParts.timeZoneBadge else null,
            isHeroSize = isHeroSize
        )
    }
}

@Composable
private fun NeonDigitalClock(
    clockParts: ClockParts,
    config: DigitalClockConfig,
    colonAlpha: Float,
    isHeroSize: Boolean,
    modifier: Modifier
) {
    val digitSize = if (isHeroSize) 80.sp else 33.sp
    val secSize = if (isHeroSize) 36.sp else 19.sp
    val neonCyan = Color(0xFF38BDF8)
    val neonShadow = Shadow(
        color = neonCyan.copy(alpha = 0.85f),
        offset = Offset.Zero,
        blurRadius = if (isHeroSize) 28f else 14f
    )

    Row(
        modifier = modifier
            .background(
                brush = Brush.horizontalGradient(
                    listOf(Color(0x220EA5E9), Color(0x286366F1))
                ),
                shape = RoundedCornerShape(if (isHeroSize) 20.dp else 12.dp)
            )
            .border(
                width = 1.dp,
                color = neonCyan.copy(alpha = 0.55f),
                shape = RoundedCornerShape(if (isHeroSize) 20.dp else 12.dp)
            )
            .padding(
                horizontal = if (isHeroSize) 24.dp else 12.dp,
                vertical = if (isHeroSize) 10.dp else 4.dp
            )
            .testTag("clock_text"),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(if (isHeroSize) 8.dp else 4.dp)
    ) {
        Text(
            text = clockParts.hours,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Bold,
                shadow = neonShadow
            ),
            color = Color(0xFFE0F2FE)
        )
        Text(
            text = ":",
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Bold,
                shadow = neonShadow
            ),
            color = HijriGold,
            modifier = Modifier.alpha(colonAlpha)
        )
        Text(
            text = clockParts.minutes,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Bold,
                shadow = neonShadow
            ),
            color = Color(0xFFE0F2FE)
        )
        if (config.showSeconds) {
            Text(
                text = clockParts.seconds,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = secSize,
                    fontWeight = FontWeight.Bold,
                    shadow = neonShadow
                ),
                color = HijriGold,
                modifier = Modifier.padding(bottom = if (isHeroSize) 10.dp else 3.dp)
            )
        }
        ClockSideBadges(
            amPm = clockParts.amPm,
            timeZoneBadge = if (config.showTimezoneBadge) clockParts.timeZoneBadge else null,
            isHeroSize = isHeroSize
        )
    }
}

@Composable
private fun FlipRetroClock(
    clockParts: ClockParts,
    config: DigitalClockConfig,
    colonAlpha: Float,
    isHeroSize: Boolean,
    modifier: Modifier
) {
    val digitSize = if (isHeroSize) 68.sp else 28.sp
    val secSize = if (isHeroSize) 42.sp else 20.sp

    Row(
        modifier = modifier.testTag("clock_text"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isHeroSize) 10.dp else 5.dp)
    ) {
        FlipTile(text = clockParts.hours, fontSize = digitSize, isHeroSize = isHeroSize)
        Text(
            text = ":",
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = digitSize
            ),
            color = HijriGold,
            modifier = Modifier.alpha(colonAlpha)
        )
        FlipTile(text = clockParts.minutes, fontSize = digitSize, isHeroSize = isHeroSize)
        if (config.showSeconds) {
            FlipTile(
                text = clockParts.seconds,
                fontSize = secSize,
                isHeroSize = isHeroSize,
                accentColor = SkyAccent
            )
        }
        ClockSideBadges(
            amPm = clockParts.amPm,
            timeZoneBadge = if (config.showTimezoneBadge) clockParts.timeZoneBadge else null,
            isHeroSize = isHeroSize
        )
    }
}

@Composable
private fun FlipTile(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    isHeroSize: Boolean,
    accentColor: Color = TextPrimary
) {
    Box(
        modifier = Modifier
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                ),
                shape = RoundedCornerShape(if (isHeroSize) 16.dp else 9.dp)
            )
            .border(
                width = 1.dp,
                color = Color(0x33FFFFFF),
                shape = RoundedCornerShape(if (isHeroSize) 16.dp else 9.dp)
            )
            .padding(
                horizontal = if (isHeroSize) 18.dp else 9.dp,
                vertical = if (isHeroSize) 10.dp else 4.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold
            ),
            color = accentColor
        )
        HorizontalDivider(
            color = Color(0x55000000),
            thickness = 1.5.dp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun MinimalDigitalClock(
    clockParts: ClockParts,
    config: DigitalClockConfig,
    colonAlpha: Float,
    isHeroSize: Boolean,
    modifier: Modifier
) {
    val digitSize = if (isHeroSize) 84.sp else 33.sp
    val secSize = if (isHeroSize) 32.sp else 17.sp

    Row(
        modifier = modifier.testTag("clock_text"),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(if (isHeroSize) 6.dp else 3.dp)
    ) {
        Text(
            text = clockParts.hours,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = PlusJakartaSansFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Medium
            ),
            color = TextPrimary
        )
        Text(
            text = ":",
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = PlusJakartaSansFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Normal
            ),
            color = TextMuted,
            modifier = Modifier.alpha(colonAlpha)
        )
        Text(
            text = clockParts.minutes,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = PlusJakartaSansFamily,
                fontSize = digitSize,
                fontWeight = FontWeight.Medium
            ),
            color = TextPrimary
        )
        if (config.showSeconds) {
            Text(
                text = clockParts.seconds,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = secSize,
                    fontWeight = FontWeight.Medium
                ),
                color = TextMuted,
                modifier = Modifier.padding(
                    start = if (isHeroSize) 6.dp else 2.dp,
                    bottom = if (isHeroSize) 12.dp else 4.dp
                )
            )
        }
        ClockSideBadges(
            amPm = clockParts.amPm,
            timeZoneBadge = if (config.showTimezoneBadge) clockParts.timeZoneBadge else null,
            isHeroSize = isHeroSize
        )
    }
}

@Composable
private fun ClockSideBadges(
    amPm: String?,
    timeZoneBadge: String?,
    isHeroSize: Boolean
) {
    if (amPm == null && timeZoneBadge == null) return

    Column(
        modifier = Modifier.padding(
            start = if (isHeroSize) 6.dp else 3.dp,
            bottom = if (isHeroSize) 10.dp else 2.dp
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (amPm != null) {
            Text(
                text = amPm,
                style = if (isHeroSize) {
                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                },
                color = HijriGold
            )
        }
        if (timeZoneBadge != null) {
            Text(
                text = timeZoneBadge,
                style = if (isHeroSize) {
                    MaterialTheme.typography.labelLarge
                } else {
                    MaterialTheme.typography.labelSmall
                },
                color = SkyAccent,
                modifier = Modifier
                    .background(Color(0x2438BDF8), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockQuickSettingsDialog(
    clockParts: ClockParts,
    clockConfig: DigitalClockConfig,
    isColonVisible: Boolean,
    locationLabel: String,
    onSelectStyle: (ClockStyle) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleSeconds: (Boolean) -> Unit,
    onToggleBlinkColon: (Boolean) -> Unit,
    onToggleTimezoneBadge: (Boolean) -> Unit,
    onSelectTimeZoneMode: (ClockTimeZoneMode) -> Unit,
    onOpenFullSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { closeFocus.requestFocus() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = CardSurfaceElevated,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = SkyAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Setelan Cepat Jam Digital",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Lokasi aktif: $locationLabel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                    TvFocusableCard(
                        onClick = onDismiss,
                        containerColor = SkyAccent,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .focusRequester(closeFocus)
                            .testTag("btn_close_clock_dialog")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup",
                                tint = SkyAccentDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Tutup",
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyAccentDark
                            )
                        }
                    }
                }

                // Live Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x550F172A), RoundedCornerShape(14.dp))
                        .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                        .padding(vertical = 14.dp, horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AdvancedDigitalClock(
                        clockParts = clockParts,
                        config = clockConfig,
                        isColonVisible = isColonVisible,
                        isHeroSize = false
                    )
                }

                Text(
                    text = "Gaya Tampilan Jam",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccent
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClockStyle.entries.forEach { style ->
                        val selected = clockConfig.style == style
                        TvFocusableCard(
                            onClick = { onSelectStyle(style) },
                            containerColor = if (selected) SkyAccent else CardSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("quick_clock_style_${style.name.lowercase()}")
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SkyAccentDark else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Opsi Tampilan",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccent
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickClockToggleChip(
                        label = if (clockConfig.use24Hour) "Format: 24 Jam" else "Format: 12 Jam",
                        active = clockConfig.use24Hour,
                        testTag = "quick_clock_24h",
                        onClick = { onToggle24Hour(!clockConfig.use24Hour) }
                    )
                    QuickClockToggleChip(
                        label = if (clockConfig.showSeconds) "Detik: Aktif" else "Detik: Sembunyi",
                        active = clockConfig.showSeconds,
                        testTag = "quick_clock_seconds",
                        onClick = { onToggleSeconds(!clockConfig.showSeconds) }
                    )
                    QuickClockToggleChip(
                        label = if (clockConfig.blinkColon) "Kedip (:): Aktif" else "Kedip (:): Diam",
                        active = clockConfig.blinkColon,
                        testTag = "quick_clock_blink",
                        onClick = { onToggleBlinkColon(!clockConfig.blinkColon) }
                    )
                    QuickClockToggleChip(
                        label = if (clockConfig.showTimezoneBadge) "Badge Zona: Tampil" else "Badge Zona: Sembunyi",
                        active = clockConfig.showTimezoneBadge,
                        testTag = "quick_clock_tz_badge",
                        onClick = { onToggleTimezoneBadge(!clockConfig.showTimezoneBadge) }
                    )
                }

                Text(
                    text = "Zona Waktu Jam",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccent
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClockTimeZoneMode.entries.forEach { mode ->
                        val selected = clockConfig.timeZoneMode == mode
                        TvFocusableCard(
                            onClick = { onSelectTimeZoneMode(mode) },
                            containerColor = if (selected) HijriGold else CardSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("quick_clock_tz_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) SkyAccentDark else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                TvFocusableCard(
                    onClick = onOpenFullSettings,
                    containerColor = CardSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_open_full_clock_settings")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = SkyAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Buka Setelan Lokasi & Hisab Lengkap",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickClockToggleChip(
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        containerColor = if (active) SkyAccent else CardSurface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) SkyAccentDark else TextPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}
