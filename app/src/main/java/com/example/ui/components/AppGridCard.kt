package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.WbSunny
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
import com.example.data.model.AppCategory
import com.example.data.model.StreamingApp
import com.example.data.model.StreamingIconType

@Composable
fun AppGridCard(
    app: StreamingApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocusChange: ((Boolean) -> Unit)? = null
) {
    val bgColor = Color(app.containerColorHex)
    val fgColor = Color(app.contentColorHex)
    val icon = when (app.iconType) {
        StreamingIconType.MOVIE -> Icons.Rounded.Movie
        StreamingIconType.PLAY -> Icons.Rounded.PlayArrow
        StreamingIconType.FILM -> Icons.Rounded.Theaters
        StreamingIconType.SPARKLE -> Icons.Rounded.AutoAwesome
        StreamingIconType.SPORTS -> Icons.Rounded.SportsSoccer
        StreamingIconType.MUSIC -> Icons.Rounded.MusicNote
        StreamingIconType.ANDROID_APP -> Icons.Rounded.Android
        StreamingIconType.SETTINGS -> Icons.Rounded.Settings
        StreamingIconType.GAME -> Icons.Rounded.SportsEsports
        StreamingIconType.TOOL -> Icons.Rounded.Build
        StreamingIconType.BROWSER -> Icons.Rounded.Language
        StreamingIconType.WEATHER -> Icons.Rounded.WbSunny
        StreamingIconType.THEME -> Icons.Rounded.Palette
        StreamingIconType.SYSTEM_OS -> Icons.Rounded.SettingsApplications
        StreamingIconType.SEARCH -> Icons.Rounded.Mic
        StreamingIconType.STORE -> Icons.Rounded.Shop
        StreamingIconType.SCREENSAVER -> Icons.Rounded.Bedtime
        StreamingIconType.CLOCK -> Icons.Rounded.AccessTime
    }

    val cardBrush = Brush.linearGradient(
        colors = listOf(
            bgColor,
            bgColor.copy(alpha = 0.82f)
        )
    )

    TvFocusableCard(
        onClick = onClick,
        containerBrush = cardBrush,
        unfocusedBorderColor = Color(0x36FFFFFF),
        onFocusChange = onFocusChange,
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .testTag("app_card_${app.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(fgColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = app.name,
                        tint = if (app.id == "youtube") Color(0xFFFF0000) else fgColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                val badgeText = when {
                    app.systemAction != null -> app.category.label.uppercase()
                    app.category == AppCategory.GAMES -> if (app.isInstalled) "GAME" else "WEB GAME"
                    app.isInstalled -> "APP"
                    else -> "WEB"
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = fgColor.copy(alpha = 0.92f),
                    modifier = Modifier
                        .background(
                            color = fgColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Column {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = fgColor.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SettingsShortcutCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocusChange: ((Boolean) -> Unit)? = null
) {
    AppGridCard(
        app = StreamingApp(
            id = "settings_shortcut",
            name = "Setelan TV",
            subtitle = "Channel, Bola & Adzan",
            packageCandidates = emptyList(),
            webUrl = "",
            containerColorHex = 0xFF334155,
            contentColorHex = 0xFFF8FAFC,
            iconType = StreamingIconType.SETTINGS,
            isInstalled = true
        ),
        onClick = onClick,
        onFocusChange = onFocusChange,
        modifier = modifier
    )
}
