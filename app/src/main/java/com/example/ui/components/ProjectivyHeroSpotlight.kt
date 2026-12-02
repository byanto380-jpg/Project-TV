package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PrayerTimes
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.PrayerActiveGreen
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.NextPrayerInfo

data class FocusedSpotlightItem(
    val badge: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val icon: ImageVector,
    val isLive: Boolean = false,
    val actionLabel: String = "Buka Sekarang",
    val onAction: (() -> Unit)? = null
)

@Composable
fun ProjectivyHeroSpotlight(
    spotlight: FocusedSpotlightItem,
    modifier: Modifier = Modifier
) {
    val animatedAccent by animateColorAsState(
        targetValue = spotlight.accentColor,
        animationSpec = tween(durationMillis = 280),
        label = "spotlightAccent"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = 0.20f),
                        CardSurfaceElevated.copy(alpha = 0.86f),
                        CardSurface.copy(alpha = 0.82f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = 0.50f),
                        Color(0x20FFFFFF)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("projectivy_hero_spotlight")
    ) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpotlightMainContent(
                    spotlight = spotlight,
                    accent = animatedAccent,
                    modifier = Modifier.weight(1f)
                )

                if (spotlight.onAction != null) {
                    Spacer(modifier = Modifier.width(16.dp))
                    SpotlightActionButton(
                        label = spotlight.actionLabel,
                        accent = animatedAccent,
                        onClick = spotlight.onAction
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SpotlightMainContent(
                    spotlight = spotlight,
                    accent = animatedAccent
                )
                if (spotlight.onAction != null) {
                    SpotlightActionButton(
                        label = spotlight.actionLabel,
                        accent = animatedAccent,
                        onClick = spotlight.onAction
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotlightMainContent(
    spotlight: FocusedSpotlightItem,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(accent.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = spotlight.icon,
                contentDescription = spotlight.title,
                tint = accent,
                modifier = Modifier.size(26.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (spotlight.isLive) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(LiveCoral, CircleShape)
                    )
                }
                Text(
                    text = spotlight.badge.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier
                        .background(accent.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    text = "SOROTAN BERANDA",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            Text(
                text = spotlight.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = spotlight.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SpotlightActionButton(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        containerColor = accent,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("btn_spotlight_action")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = label,
                tint = SkyAccentDark,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = SkyAccentDark
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartHomePrayerStrip(
    locationLabel: String,
    timeZoneLabel: String,
    prayerMethodLabel: String,
    autoPrayerEnabled: Boolean,
    prayerTimes: PrayerTimes,
    nextPrayer: NextPrayerInfo,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onOpenSettings,
        containerColor = Color(0xAD0F172A),
        unfocusedBorderColor = Color(0x22FFFFFF),
        shape = RoundedCornerShape(16.dp),
        focusedScale = 1.015f,
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_home_prayer_strip")
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(PrayerActiveGreen.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mosque,
                        contentDescription = "Jadwal Shalat",
                        tint = PrayerActiveGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    val modeText = if (autoPrayerEnabled) {
                        "$locationLabel ($timeZoneLabel) • $prayerMethodLabel"
                    } else {
                        "Jadwal Manual ($timeZoneLabel)"
                    }
                    Text(
                        text = modeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    val countdown = nextPrayer.remainingHhMmSs.ifEmpty { nextPrayer.remainingLabel }
                    Text(
                        text = "Menuju ${nextPrayer.name} • $countdown",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PrayerActiveGreen
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                prayerTimes.asOrderedList().forEach { (name, time) ->
                    val isNext = name.equals(nextPrayer.name, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .background(
                                color = if (isNext) Color(0x2C22C55E) else Color(0x12FFFFFF),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isNext) PrayerActiveGreen.copy(alpha = 0.55f) else Color(0x14FFFFFF),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isNext) PrayerActiveGreen else TextMuted
                        )
                        Text(
                            text = time,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isNext) PrayerActiveGreen else TextPrimary
                        )
                    }
                }
            }
        }
    }
}

fun defaultSmartHomeSpotlight(
    locationLabel: String,
    nextPrayer: NextPrayerInfo,
    onOpenSettings: () -> Unit
): FocusedSpotlightItem {
    val countdown = nextPrayer.remainingHhMmSs.ifEmpty { nextPrayer.remainingLabel }
    return FocusedSpotlightItem(
        badge = "Smart Home TV",
        title = "Selamat Datang di Projectivy TV",
        subtitle = "Lokasi $locationLabel • Berikutnya ${nextPrayer.name} ($countdown)",
        accentColor = SkyAccent,
        icon = Icons.Rounded.AutoAwesome,
        isLive = false,
        actionLabel = "Atur Beranda",
        onAction = onOpenSettings
    )
}
