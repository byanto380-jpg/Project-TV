package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChannelCategory
import com.example.data.model.TvChannel
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.StreamKind
import com.example.util.UrlValidator

@Composable
fun ChannelGridCard(
    channel: TvChannel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocusChange: ((Boolean) -> Unit)? = null
) {
    val isHaramain = channel.isHaramain
    val isSports = channel.categoryEnum == ChannelCategory.OLAHRAGA
    val streamKind = UrlValidator.classifyStream(channel.streamUrl)
    val streamLabel = when (streamKind) {
        StreamKind.HLS_OR_MEDIA -> "HLS HD"
        StreamKind.YOUTUBE_EMBED -> "YT LIVE"
        StreamKind.WEB_PORTAL -> "PORTAL TV"
    }

    val accent = when {
        isHaramain -> HaramainEmerald
        isSports -> Color(0xFFF59E0B)
        else -> SkyAccent
    }

    val brush = when {
        isHaramain -> Brush.linearGradient(
            colors = listOf(Color(0x4410B981), Color(0x88064E3B), CardSurface)
        )
        isSports -> Brush.linearGradient(
            colors = listOf(Color(0x33F59E0B), CardSurfaceElevated, CardSurface)
        )
        else -> Brush.linearGradient(
            colors = listOf(CardSurfaceElevated.copy(alpha = 0.92f), CardSurface.copy(alpha = 0.90f))
        )
    }

    val categoryIcon = when (channel.categoryEnum) {
        ChannelCategory.HARAMAIN -> Icons.Rounded.Mosque
        ChannelCategory.OLAHRAGA -> Icons.Rounded.SportsSoccer
        else -> Icons.Rounded.LiveTv
    }

    TvFocusableCard(
        onClick = onClick,
        containerBrush = brush,
        unfocusedBorderColor = if (isHaramain) Color(0x5934D399) else Color(0x28FFFFFF),
        focusedBorderColor = if (isHaramain) HaramainEmerald else Color.White,
        onFocusChange = onFocusChange,
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp)
            .testTag("channel_card_${channel.id}")
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(accent.copy(alpha = 0.18f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = channel.categoryEnum.label,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .background(Color(0x24FFFFFF), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        if (streamKind == StreamKind.HLS_OR_MEDIA || isHaramain) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(if (isHaramain) HaramainEmerald else LiveCoral, CircleShape)
                            )
                        }
                        Text(
                            text = streamLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.PlayCircleFilled,
                    contentDescription = "Putar ${channel.name}",
                    tint = if (isFocused) Color.White else accent,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = channel.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isHaramain) Color(0xFFA7F3D0) else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
