package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.PlayStoreCategory
import com.example.ui.components.TvFocusableCard
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.HijriGold
import com.example.ui.theme.PrayerActiveGreen
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.LauncherUiState

@Composable
fun PlayStoreMenuScreen(
    uiState: LauncherUiState,
    onRefreshCatalog: () -> Unit,
    onOpenPlayStoreHome: () -> Unit,
    onCheckLatestPlayStore: () -> Unit,
    onSearchPlayStore: (String) -> Unit,
    onOpenItem: (PlayStoreCatalogItem) -> Unit,
    onOpenItemPlayStorePage: (packageName: String, appName: String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var selectedCategory by remember { mutableStateOf(PlayStoreCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    val initialFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        onRefreshCatalog()
        runCatching { initialFocus.requestFocus() }
    }

    val filteredItems = remember(uiState.playStoreCatalog, selectedCategory, searchQuery) {
        uiState.playStoreCatalog.filter { item ->
            val catMatch = selectedCategory == PlayStoreCategory.ALL || item.category == selectedCategory
            val qMatch = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true) ||
                item.developer.contains(searchQuery, ignoreCase = true)
            catMatch && qMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackdrop(config = uiState.wallpaperConfig)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TvFocusableCard(
                        onClick = onClose,
                        containerColor = CardSurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .focusRequester(initialFocus)
                            .testTag("btn_back_playstore")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Kembali",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shop,
                                contentDescription = null,
                                tint = HaramainEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Google Play Store TV",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Katalog aplikasi TV terbaru, status versi terpasang & pencarian langsung Play Store",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvFocusableCard(
                        onClick = onCheckLatestPlayStore,
                        containerColor = CardSurface,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("btn_update_playstore")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "Update Play Store",
                                tint = SkyAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Cek Versi Terbaru",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }

                    TvFocusableCard(
                        onClick = onOpenPlayStoreHome,
                        containerColor = HaramainEmerald,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("btn_launch_playstore")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Buka Play Store",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Buka Play Store",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search bar + Play Store search action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Cari aplikasi TV (mis. VLC, Kodi, Vidio, RCTI+)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = SkyAccent
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyAccent,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = SkyAccent,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_playstore_search")
                )

                TvFocusableCard(
                    onClick = { onSearchPlayStore(searchQuery) },
                    containerColor = SkyAccent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_playstore_search")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari di Play Store",
                            tint = SkyAccentDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Cari di Play Store",
                            style = MaterialTheme.typography.labelLarge,
                            color = SkyAccentDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(PlayStoreCategory.entries, key = { it.name }) { cat ->
                    val selected = cat == selectedCategory
                    TvFocusableCard(
                        onClick = { selectedCategory = cat },
                        containerColor = if (selected) SkyAccent else CardSurface,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) SkyAccentDark else TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Grid of Play Store apps
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val cols = (maxWidth / 290.dp).toInt().coerceIn(1, 4)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    modifier = Modifier.fillMaxSize().testTag("playstore_grid"),
                    contentPadding = PaddingValues(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        PlayStoreAppCard(
                            item = item,
                            onPrimaryClick = { onOpenItem(item) },
                            onStorePageClick = {
                                onOpenItemPlayStorePage(item.packageName, item.name)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayStoreAppCard(
    item: PlayStoreCatalogItem,
    onPrimaryClick: () -> Unit,
    onStorePageClick: () -> Unit
) {
    val accent = Color(item.accentColorHex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurfaceElevated.copy(alpha = 0.92f), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(accent.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                        .border(1.5.dp, accent, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shop,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.developer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .background(Color(0x1FFFFFFF), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = HijriGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = item.rating,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }
        }

        Text(
            text = item.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusLabel = when {
                item.isInstalled && !item.installedVersion.isNullOrBlank() -> "Terpasang v${item.installedVersion}"
                item.isInstalled -> "Terpasang"
                else -> item.category.label
            }
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (item.isInstalled) PrayerActiveGreen else SkyAccent
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvFocusableCard(
                    onClick = onStorePageClick,
                    containerColor = CardSurface,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Detail Play Store ${item.name}",
                        tint = TextPrimary,
                        modifier = Modifier.padding(9.dp).size(16.dp)
                    )
                }

                TvFocusableCard(
                    onClick = onPrimaryClick,
                    containerColor = if (item.isInstalled) PrayerActiveGreen else SkyAccent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_playstore_action_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (!item.isInstalled) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = SkyAccentDark,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = if (item.isInstalled) "Buka" else "Unduh",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyAccentDark
                        )
                    }
                }
            }
        }
    }
}
