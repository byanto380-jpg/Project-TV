package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChannelCategory
import com.example.data.model.CitySearchResult
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.FootballMatch
import com.example.data.model.GridDensity
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.ScreenSaverTimeout
import com.example.data.model.TvChannel
import com.example.data.model.WallpaperPreset
import com.example.ui.components.DigitalClockSettingsCard
import com.example.ui.components.LocationAndPrayerSettingsCard
import com.example.ui.components.SettingsSectionBox
import com.example.ui.components.TvFocusableCard
import com.example.ui.components.TvTextField
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HijriGold
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.PrayerActiveGreen
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.LauncherUiState

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onAddChannel: (name: String, category: ChannelCategory, url: String) -> Boolean,
    onDeleteChannel: (TvChannel) -> Unit,
    onAddMatch: (teams: String, time: String, channelName: String, isLive: Boolean, url: String) -> Boolean,
    onDeleteMatch: (FootballMatch) -> Unit,
    onSavePrayerTimes: (subuh: String, dzuhur: String, ashar: String, maghrib: String, isya: String) -> Boolean,
    onToggleAutoPrayer: (Boolean) -> Unit,
    onSelectCalculationMethod: (PrayerCalculationMethod) -> Unit,
    onChangeIhtiyatMinutes: (Int) -> Unit,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onToggleClock24Hour: (Boolean) -> Unit,
    onToggleClockSeconds: (Boolean) -> Unit,
    onToggleClockBlinkColon: (Boolean) -> Unit,
    onToggleClockTimezoneBadge: (Boolean) -> Unit,
    onSelectClockTimeZoneMode: (ClockTimeZoneMode) -> Unit,
    onSelectWallpaperPreset: (WallpaperPreset) -> Unit,
    onPickCustomWallpaperUri: (Uri) -> Unit,
    onSetWallpaperDimAlpha: (Float) -> Unit,
    onSelectScreenSaverTimeout: (ScreenSaverTimeout) -> Unit,
    onStartScreenSaverNow: () -> Unit,
    onSelectGridDensity: (GridDensity) -> Unit,
    onResetDefault: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { closeFocusRequester.requestFocus() }
    }

    var showResetDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackdrop(config = uiState.wallpaperConfig)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Setelan TV Launcher",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Jam Digital Canggih, Jadwal Adzan & Cuaca per Lokasi, Wallpaper, Screen Saver & Channel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }

                TvFocusableCard(
                    onClick = onClose,
                    containerColor = SkyAccent,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .focusRequester(closeFocusRequester)
                        .testTag("btn_close_settings")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.save_and_close),
                            tint = SkyAccentDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.save_and_close),
                            style = MaterialTheme.typography.labelLarge,
                            color = SkyAccentDark
                        )
                    }
                }
            }

            if (uiState.statusMessage != null) {
                Text(
                    text = uiState.statusMessage,
                    style = MaterialTheme.typography.labelLarge,
                    color = PrayerActiveGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(Color(0x2222C55E), RoundedCornerShape(10.dp))
                        .border(1.dp, PrayerActiveGreen.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isTwoColumn = maxWidth >= 800.dp
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isTwoColumn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                DigitalClockSettingsCard(
                                    uiState = uiState,
                                    onSelectStyle = onSelectClockStyle,
                                    onToggle24Hour = onToggleClock24Hour,
                                    onToggleSeconds = onToggleClockSeconds,
                                    onToggleBlinkColon = onToggleClockBlinkColon,
                                    onToggleTimezoneBadge = onToggleClockTimezoneBadge,
                                    onSelectTimeZoneMode = onSelectClockTimeZoneMode
                                )
                                LocationAndPrayerSettingsCard(
                                    uiState = uiState,
                                    onToggleAutoPrayer = onToggleAutoPrayer,
                                    onSelectCalculationMethod = onSelectCalculationMethod,
                                    onChangeIhtiyatMinutes = onChangeIhtiyatMinutes,
                                    onSearchCities = onSearchCities,
                                    onSelectCity = onSelectCity,
                                    onDetectGpsLocation = onDetectGpsLocation,
                                    onSavePrayerTimes = onSavePrayerTimes
                                )
                                ChannelsSettingsCard(
                                    channels = uiState.channels,
                                    onAddChannel = onAddChannel,
                                    onDeleteChannel = onDeleteChannel
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                WallpaperAndScreenSaverCard(
                                    uiState = uiState,
                                    onSelectWallpaperPreset = onSelectWallpaperPreset,
                                    onPickCustomWallpaperUri = onPickCustomWallpaperUri,
                                    onSetWallpaperDimAlpha = onSetWallpaperDimAlpha,
                                    onSelectScreenSaverTimeout = onSelectScreenSaverTimeout,
                                    onStartScreenSaverNow = onStartScreenSaverNow
                                )
                                MatchesSettingsCard(
                                    matches = uiState.matches,
                                    onAddMatch = onAddMatch,
                                    onDeleteMatch = onDeleteMatch
                                )
                                GridAndSystemSettingsCard(
                                    gridDensity = uiState.gridDensity,
                                    onSelectGridDensity = onSelectGridDensity,
                                    onRequestReset = { showResetDialog = true }
                                )
                            }
                        }
                    } else {
                        DigitalClockSettingsCard(
                            uiState = uiState,
                            onSelectStyle = onSelectClockStyle,
                            onToggle24Hour = onToggleClock24Hour,
                            onToggleSeconds = onToggleClockSeconds,
                            onToggleBlinkColon = onToggleClockBlinkColon,
                            onToggleTimezoneBadge = onToggleClockTimezoneBadge,
                            onSelectTimeZoneMode = onSelectClockTimeZoneMode
                        )
                        LocationAndPrayerSettingsCard(
                            uiState = uiState,
                            onToggleAutoPrayer = onToggleAutoPrayer,
                            onSelectCalculationMethod = onSelectCalculationMethod,
                            onChangeIhtiyatMinutes = onChangeIhtiyatMinutes,
                            onSearchCities = onSearchCities,
                            onSelectCity = onSelectCity,
                            onDetectGpsLocation = onDetectGpsLocation,
                            onSavePrayerTimes = onSavePrayerTimes
                        )
                        WallpaperAndScreenSaverCard(
                            uiState = uiState,
                            onSelectWallpaperPreset = onSelectWallpaperPreset,
                            onPickCustomWallpaperUri = onPickCustomWallpaperUri,
                            onSetWallpaperDimAlpha = onSetWallpaperDimAlpha,
                            onSelectScreenSaverTimeout = onSelectScreenSaverTimeout,
                            onStartScreenSaverNow = onStartScreenSaverNow
                        )
                        ChannelsSettingsCard(
                            channels = uiState.channels,
                            onAddChannel = onAddChannel,
                            onDeleteChannel = onDeleteChannel
                        )
                        MatchesSettingsCard(
                            matches = uiState.matches,
                            onAddMatch = onAddMatch,
                            onDeleteMatch = onDeleteMatch
                        )
                        GridAndSystemSettingsCard(
                            gridDensity = uiState.gridDensity,
                            onSelectGridDensity = onSelectGridDensity,
                            onRequestReset = { showResetDialog = true }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                containerColor = CardSurfaceElevated,
                titleContentColor = TextPrimary,
                textContentColor = TextMuted,
                title = { Text("Reset ke Setelan Default?") },
                text = { Text("Semua channel tambahan, jadwal bola, lokasi, jam digital, wallpaper, dan jadwal adzan akan dikembalikan ke bawaan awal.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onResetDefault()
                            showResetDialog = false
                        }
                    ) {
                        Text("Reset", color = LiveCoral, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("Batal", color = SkyAccent)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WallpaperAndScreenSaverCard(
    uiState: LauncherUiState,
    onSelectWallpaperPreset: (WallpaperPreset) -> Unit,
    onPickCustomWallpaperUri: (Uri) -> Unit,
    onSetWallpaperDimAlpha: (Float) -> Unit,
    onSelectScreenSaverTimeout: (ScreenSaverTimeout) -> Unit,
    onStartScreenSaverNow: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomWallpaperUri(uri)
        }
    }

    SettingsSectionBox(
        title = "Wallpaper & Screen Saver TV",
        icon = Icons.Rounded.Wallpaper
    ) {
        Text(
            text = "Pilih Tema Wallpaper Animasi",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WallpaperPreset.entries.filter { it != WallpaperPreset.CUSTOM_PHOTO }.forEach { preset ->
                val selected = uiState.wallpaperConfig.preset == preset
                TvFocusableCard(
                    onClick = { onSelectWallpaperPreset(preset) },
                    containerColor = if (selected) SkyAccent else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_wallpaper_${preset.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(Color(preset.accentHex), CircleShape)
                                .border(1.dp, Color.White, CircleShape)
                        )
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) SkyAccentDark else TextPrimary
                        )
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvFocusableCard(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                containerColor = CardSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_pick_wallpaper_photo")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = "Pilih Foto Galeri",
                        tint = SkyAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Pilih Foto dari Galeri",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
            }

            listOf("Terang" to 0.25f, "Sedang" to 0.45f, "Gelap" to 0.70f).forEach { (label, alpha) ->
                val active = kotlin.math.abs(uiState.wallpaperConfig.dimAlpha - alpha) < 0.08f
                TvFocusableCard(
                    onClick = { onSetWallpaperDimAlpha(alpha) },
                    containerColor = if (active) SkyAccent else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bedtime,
                contentDescription = null,
                tint = HijriGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Timer Otomatis Screen Saver (Saat Idle)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScreenSaverTimeout.entries.forEach { timeout ->
                val selected = uiState.screenSaverTimeout == timeout
                TvFocusableCard(
                    onClick = { onSelectScreenSaverTimeout(timeout) },
                    containerColor = if (selected) HijriGold else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_screensaver_timeout_${timeout.name.lowercase()}")
                ) {
                    Text(
                        text = timeout.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        TvFocusableCard(
            onClick = onStartScreenSaverNow,
            containerColor = SkyAccent,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("btn_preview_screensaver")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bedtime,
                    contentDescription = null,
                    tint = SkyAccentDark,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Jalankan Screen Saver Sekarang",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccentDark
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChannelsSettingsCard(
    channels: List<TvChannel>,
    onAddChannel: (name: String, category: ChannelCategory, url: String) -> Boolean,
    onDeleteChannel: (TvChannel) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ChannelCategory.NASIONAL) }

    SettingsSectionBox(
        title = "Channel TV Nasional & Live Haramain",
        icon = Icons.Rounded.LiveTv
    ) {
        TvTextField(
            value = name,
            onValueChange = { name = it },
            label = "Nama Channel (mis. TVRI Nasional / Live Mekkah)",
            testTag = "input_channel_name"
        )

        Text(
            text = "Kategori",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                ChannelCategory.NASIONAL,
                ChannelCategory.HARAMAIN,
                ChannelCategory.OLAHRAGA
            ).forEach { cat ->
                val selected = category == cat
                TvFocusableCard(
                    onClick = { category = cat },
                    containerColor = if (selected) SkyAccent else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = cat.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        TvTextField(
            value = url,
            onValueChange = { url = it },
            label = "URL Streaming (.m3u8 / YouTube / Portal)",
            testTag = "input_channel_url"
        )

        TvFocusableCard(
            onClick = {
                if (onAddChannel(name, category, url)) {
                    name = ""
                    url = ""
                }
            },
            containerColor = SkyAccent,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("btn_add_channel")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = SkyAccentDark,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Tambah Channel",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccentDark
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Daftar Channel (${channels.size})",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )

        channels.forEach { channel ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = channel.categoryEnum.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
                TvFocusableCard(
                    onClick = { onDeleteChannel(channel) },
                    containerColor = LiveCoral,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("btn_delete_channel_${channel.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Hapus ${channel.name}",
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp).size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchesSettingsCard(
    matches: List<FootballMatch>,
    onAddMatch: (teams: String, time: String, channelName: String, isLive: Boolean, url: String) -> Boolean,
    onDeleteMatch: (FootballMatch) -> Unit
) {
    var teams by remember { mutableStateOf("") }
    var scheduleTime by remember { mutableStateOf("") }
    var channelName by remember { mutableStateOf("") }
    var streamUrl by remember { mutableStateOf("") }
    var isLive by remember { mutableStateOf(false) }

    SettingsSectionBox(
        title = "Jadwal Pertandingan Sepak Bola",
        icon = Icons.Rounded.SportsSoccer
    ) {
        TvTextField(
            value = teams,
            onValueChange = { teams = it },
            label = "Pertandingan (mis. Indonesia vs Jepang)",
            testTag = "input_match_teams"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(
                    value = scheduleTime,
                    onValueChange = { scheduleTime = it },
                    label = "Jam (mis. 19:30 WIB)",
                    testTag = "input_match_time"
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                TvTextField(
                    value = channelName,
                    onValueChange = { channelName = it },
                    label = "Saluran (mis. RCTI)",
                    testTag = "input_match_channel"
                )
            }
        }
        TvTextField(
            value = streamUrl,
            onValueChange = { streamUrl = it },
            label = "URL Stream Opsional (https://...)",
            testTag = "input_match_url"
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = isLive,
                onCheckedChange = { isLive = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = LiveCoral,
                    uncheckedColor = TextMuted
                )
            )
            Text(
                text = "Tandai sedang LIVE sekarang",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
        }

        TvFocusableCard(
            onClick = {
                if (onAddMatch(teams, scheduleTime, channelName, isLive, streamUrl)) {
                    teams = ""
                    scheduleTime = ""
                    channelName = ""
                    streamUrl = ""
                    isLive = false
                }
            },
            containerColor = SkyAccent,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("btn_add_match")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = SkyAccentDark,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Tambah Jadwal Bola",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccentDark
                )
            }
        }

        matches.forEach { match ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.teams,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "${match.scheduleTime} • ${match.channelName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
                TvFocusableCard(
                    onClick = { onDeleteMatch(match) },
                    containerColor = LiveCoral,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("btn_delete_match_${match.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Hapus ${match.teams}",
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp).size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GridAndSystemSettingsCard(
    gridDensity: GridDensity,
    onSelectGridDensity: (GridDensity) -> Unit,
    onRequestReset: () -> Unit
) {
    SettingsSectionBox(
        title = "Tampilan Grid & Sistem",
        icon = Icons.Rounded.GridView
    ) {
        Text(
            text = "Kepadatan Tata Letak Grid",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GridDensity.entries.forEach { density ->
                val selected = density == gridDensity
                TvFocusableCard(
                    onClick = { onSelectGridDensity(density) },
                    containerColor = if (selected) SkyAccent else CardSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_density_${density.name.lowercase()}")
                ) {
                    Text(
                        text = density.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        TvFocusableCard(
            onClick = onRequestReset,
            containerColor = LiveCoral,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("btn_reset_default")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Reset Default",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}
