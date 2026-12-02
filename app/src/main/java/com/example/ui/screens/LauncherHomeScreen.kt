package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppCategory
import com.example.data.model.AppSystemAction
import com.example.data.model.ChannelCategory
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.FootballMatch
import com.example.data.model.GridDensity
import com.example.data.model.HomeFilter
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.StreamingApp
import com.example.data.model.TvChannel
import com.example.ui.components.AppCategoryTabBar
import com.example.ui.components.AppGridCard
import com.example.ui.components.ChannelGridCard
import com.example.ui.components.ClockQuickSettingsDialog
import com.example.ui.components.EmptySectionCard
import com.example.ui.components.FocusedSpotlightItem
import com.example.ui.components.LauncherHeader
import com.example.ui.components.MatchGridCard
import com.example.ui.components.ProjectivyHeroSpotlight
import com.example.ui.components.SettingsShortcutCard
import com.example.ui.components.SmartHomePrayerStrip
import com.example.ui.components.TvFocusableCard
import com.example.ui.components.VoiceSearchDialog
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.components.WeatherForecastDialog
import com.example.ui.components.defaultSmartHomeSpotlight
import com.example.ui.focus.rememberTvCategoryFocusManager
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.HijriGold
import com.example.ui.theme.LiveCoral
import com.example.ui.theme.PrayerActiveGreen
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.LauncherUiState
import com.example.util.CategoryFocusContext
import com.example.util.FocusMemoryEntry
import com.example.util.LauncherSearchResults
import com.example.util.VoiceShortcutType
import kotlinx.coroutines.delay

@Composable
fun LauncherHomeScreen(
    uiState: LauncherUiState,
    onSelectFilter: (HomeFilter) -> Unit,
    onSelectAppCategory: (AppCategory) -> Unit,
    onRecordFocus: (contextKey: String, entry: FocusMemoryEntry, shelfKey: String?) -> Unit,
    onMarkHomeFocusInitialized: () -> Unit,
    onApplyVoiceSearchQuery: (String) -> Unit,
    onClearSearchQuery: () -> Unit,
    onOpenChannel: (TvChannel) -> Unit,
    onOpenMatch: (FootballMatch) -> Unit,
    onLaunchApp: (StreamingApp) -> Unit,
    onOpenPlayStoreItem: (PlayStoreCatalogItem) -> Unit,
    onSearchPlayStore: (String) -> Unit,
    onRefreshWeather: () -> Unit,
    onCycleWallpaper: () -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onToggleClock24Hour: (Boolean) -> Unit,
    onToggleClockSeconds: (Boolean) -> Unit,
    onToggleClockBlinkColon: (Boolean) -> Unit,
    onToggleClockTimezoneBadge: (Boolean) -> Unit,
    onSelectClockTimeZoneMode: (ClockTimeZoneMode) -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenScreenSaver: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearStatus: () -> Unit
) {
    val focusManager = rememberTvCategoryFocusManager(
        persistedFocusState = uiState.focusMemory,
        onPersistFocus = onRecordFocus
    )
    val tabFocusRequesters = remember {
        AppCategory.entries.associateWith { FocusRequester() }
    }
    val filterFocusRequesters = remember {
        HomeFilter.entries.associateWith { FocusRequester() }
    }

    var showWeatherDialog by remember { mutableStateOf(false) }
    var showClockDialog by remember { mutableStateOf(false) }
    var showVoiceSearchDialog by remember { mutableStateOf(false) }
    var focusedSpotlight by remember { mutableStateOf<FocusedSpotlightItem?>(null) }
    var pendingContentRestore by remember { mutableStateOf<Pair<AppCategory, Int>?>(null) }
    var pendingFilterContentRestore by remember { mutableStateOf<Pair<HomeFilter, Int>?>(null) }
    var restoreNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(3_500L)
            onClearStatus()
        }
    }

    val activeSpotlight = focusedSpotlight ?: defaultSmartHomeSpotlight(
        locationLabel = "${uiState.locationConfig.cityName} (${uiState.locationTimeZoneLabel})",
        nextPrayer = uiState.nextPrayer,
        onOpenSettings = onOpenSettings
    )

    val shelfScale = when (uiState.gridDensity) {
        GridDensity.COMPACT -> 0.88f
        GridDensity.COMFORTABLE -> 1.0f
        GridDensity.LARGE -> 1.16f
    }

    fun channelToSpotlight(channel: TvChannel): FocusedSpotlightItem {
        val accent = when {
            channel.isHaramain -> HaramainEmerald
            channel.categoryEnum == ChannelCategory.OLAHRAGA -> Color(0xFFF59E0B)
            else -> SkyAccent
        }
        return FocusedSpotlightItem(
            badge = channel.categoryEnum.label,
            title = channel.name,
            subtitle = "${channel.subtitle} • Siap diputar via Projectivy Player",
            accentColor = accent,
            icon = if (channel.isHaramain) Icons.Rounded.Mosque else Icons.Rounded.LiveTv,
            isLive = true,
            actionLabel = "Putar Channel",
            onAction = { onOpenChannel(channel) }
        )
    }

    fun matchToSpotlight(match: FootballMatch): FocusedSpotlightItem {
        return FocusedSpotlightItem(
            badge = if (match.isLive) "LIVE MATCH" else "JADWAL BOLA",
            title = match.teams,
            subtitle = "${match.scheduleTime} • Saluran ${match.channelName}",
            accentColor = if (match.isLive) LiveCoral else SkyAccent,
            icon = Icons.Rounded.SportsSoccer,
            isLive = match.isLive,
            actionLabel = "Tonton Laga",
            onAction = { onOpenMatch(match) }
        )
    }

    fun handleAppClick(app: StreamingApp) {
        when (app.systemAction) {
            AppSystemAction.OPEN_LAUNCHER_SETTINGS -> onOpenSettings()
            AppSystemAction.OPEN_PLAY_STORE -> onOpenPlayStore()
            AppSystemAction.OPEN_SCREEN_SAVER -> onOpenScreenSaver()
            AppSystemAction.OPEN_WEATHER -> showWeatherDialog = true
            AppSystemAction.OPEN_VOICE_SEARCH -> showVoiceSearchDialog = true
            AppSystemAction.OPEN_CLOCK_SETTINGS -> showClockDialog = true
            AppSystemAction.CYCLE_WALLPAPER -> onCycleWallpaper()
            AppSystemAction.OPEN_ANDROID_SETTINGS,
            null -> onLaunchApp(app)
        }
    }

    fun appToSpotlight(app: StreamingApp): FocusedSpotlightItem {
        return FocusedSpotlightItem(
            badge = "${app.category.label.uppercase()} • ${if (app.isInstalled) "TERPASANG" else "MODE WEB TV"}",
            title = app.name,
            subtitle = app.subtitle,
            accentColor = Color(app.containerColorHex).takeIf { it != Color(0xFFF8FAFC) } ?: SkyAccent,
            icon = Icons.Rounded.Apps,
            isLive = false,
            actionLabel = "Buka ${app.name}",
            onAction = { handleAppClick(app) }
        )
    }

    fun playStoreTileSpotlight(): FocusedSpotlightItem = FocusedSpotlightItem(
        badge = "GOOGLE PLAY STORE TV",
        title = "Play Store TV Hub",
        subtitle = "Jelajahi aplikasi Android TV terbaru, status versi & pencarian langsung",
        accentColor = HaramainEmerald,
        icon = Icons.Rounded.Shop,
        actionLabel = "Buka Store",
        onAction = onOpenPlayStore
    )

    fun screenSaverTileSpotlight(): FocusedSpotlightItem = FocusedSpotlightItem(
        badge = "AMBIENT SCREEN SAVER",
        title = "Screen Saver OLED",
        subtitle = "Jam digital besar, cuaca & jadwal shalat dengan proteksi anti burn-in",
        accentColor = HijriGold,
        icon = Icons.Rounded.Bedtime,
        actionLabel = "Jalankan",
        onAction = onOpenScreenSaver
    )

    fun settingsTileSpotlight(): FocusedSpotlightItem = FocusedSpotlightItem(
        badge = "SISTEM LAUNCHER",
        title = "Setelan Smart Home TV",
        subtitle = "Atur jam digital canggih, lokasi adzan, wallpaper, channel & jadwal bola",
        accentColor = SkyAccent,
        icon = Icons.Rounded.Dashboard,
        actionLabel = "Buka Setelan",
        onAction = onOpenSettings
    )

    val shelfApps = remember(uiState.apps) {
        val duplicateShortcutIds = setOf("tool_playstore", "sys_screensaver", "sys_launcher_settings")
        uiState.apps.filterNot { it.id in duplicateShortcutIds }
    }

    val activeCategoryApps = remember(uiState.apps, uiState.selectedAppCategory) {
        if (uiState.selectedAppCategory == AppCategory.ALL) {
            uiState.apps
        } else {
            uiState.apps.filter { it.category == uiState.selectedAppCategory }
        }
    }

    val appsShelfKeys = remember(shelfApps) {
        listOf("app_playstore_hub") +
            shelfApps.map { "app_${it.id}" } +
            listOf("app_screensaver_tile", "app_settings_shortcut")
    }
    val channelsShelfKeys = remember(uiState.channels) {
        uiState.channels.map { "channel_${it.id}" }
    }
    val matchesShelfKeys = remember(uiState.matches) {
        uiState.matches.map { "match_${it.id}" }
    }
    val allHomeKeys = remember(appsShelfKeys, channelsShelfKeys, matchesShelfKeys) {
        appsShelfKeys + channelsShelfKeys + matchesShelfKeys
    }

    fun availableKeysFor(category: AppCategory, filter: HomeFilter): List<String> {
        return if (category != AppCategory.ALL) {
            uiState.apps.filter { it.category == category }.map { "cat_app_${it.id}" }
        } else {
            when (filter) {
                HomeFilter.ALL -> allHomeKeys
                HomeFilter.CHANNELS -> channelsShelfKeys
                HomeFilter.MATCHES -> matchesShelfKeys
                HomeFilter.APPS -> appsShelfKeys
            }
        }
    }

    fun shelfKeyForItem(itemKey: String): String = when {
        itemKey.startsWith("channel_") -> CategoryFocusContext.SHELF_CHANNELS
        itemKey.startsWith("match_") -> CategoryFocusContext.SHELF_MATCHES
        else -> CategoryFocusContext.SHELF_APPS
    }

    fun spotlightForItemKey(itemKey: String): FocusedSpotlightItem? = when {
        itemKey == "app_playstore_hub" -> playStoreTileSpotlight()
        itemKey == "app_screensaver_tile" -> screenSaverTileSpotlight()
        itemKey == "app_settings_shortcut" -> settingsTileSpotlight()
        itemKey.startsWith("cat_app_") -> {
            val id = itemKey.removePrefix("cat_app_")
            uiState.apps.firstOrNull { it.id == id }?.let(::appToSpotlight)
        }
        itemKey.startsWith("app_") -> {
            val id = itemKey.removePrefix("app_")
            uiState.apps.firstOrNull { it.id == id }?.let(::appToSpotlight)
        }
        itemKey.startsWith("channel_") -> {
            val id = itemKey.removePrefix("channel_").toLongOrNull()
            uiState.channels.firstOrNull { it.id == id }?.let(::channelToSpotlight)
        }
        itemKey.startsWith("match_") -> {
            val id = itemKey.removePrefix("match_").toLongOrNull()
            uiState.matches.firstOrNull { it.id == id }?.let(::matchToSpotlight)
        }
        else -> null
    }

    fun restoreCategoryContent(category: AppCategory, filter: HomeFilter) {
        val contextKey = CategoryFocusContext.forAppCategory(category, filter)
        val keys = availableKeysFor(category, filter)
        focusManager.restoreContextFocus(
            contextKey = contextKey,
            availableKeys = keys,
            shelfKeyForItem = if (category == AppCategory.ALL && filter == HomeFilter.ALL) ::shelfKeyForItem else null,
            onTargetUnavailable = {
                runCatching { tabFocusRequesters[category]?.requestFocus() }
            }
        )
    }

    // Update Hero Spotlight immediately when switching categories/filters to preview saved focus context.
    LaunchedEffect(uiState.selectedAppCategory, uiState.selectedFilter) {
        val activeContextKey = CategoryFocusContext.forAppCategory(
            uiState.selectedAppCategory,
            uiState.selectedFilter
        )
        val savedEntry = focusManager.getLastFocusedEntry(activeContextKey)
        focusedSpotlight = savedEntry?.itemKey?.let(::spotlightForItemKey)
    }

    // Complete deferred focus restoration once target category/filter composables settle.
    LaunchedEffect(pendingContentRestore, uiState.selectedAppCategory, uiState.selectedFilter) {
        val request = pendingContentRestore ?: return@LaunchedEffect
        val targetCategory = request.first
        if (uiState.selectedAppCategory == targetCategory) {
            pendingContentRestore = null
            restoreCategoryContent(targetCategory, uiState.selectedFilter)
        }
    }

    LaunchedEffect(pendingFilterContentRestore, uiState.selectedFilter, uiState.selectedAppCategory) {
        val request = pendingFilterContentRestore ?: return@LaunchedEffect
        val targetFilter = request.first
        if (uiState.selectedAppCategory == AppCategory.ALL && uiState.selectedFilter == targetFilter) {
            pendingFilterContentRestore = null
            restoreCategoryContent(AppCategory.ALL, targetFilter)
        }
    }

    // Initial launch focus vs seamless restoration when returning from secondary screens.
    LaunchedEffect(Unit) {
        if (!uiState.hasInitializedHomeFocus) {
            onMarkHomeFocusInitialized()
            runCatching { tabFocusRequesters[uiState.selectedAppCategory]?.requestFocus() }
        } else if (uiState.searchQuery.isBlank()) {
            val activeContextKey = CategoryFocusContext.forAppCategory(
                uiState.selectedAppCategory,
                uiState.selectedFilter
            )
            if (focusManager.hasSavedFocus(activeContextKey)) {
                restoreCategoryContent(uiState.selectedAppCategory, uiState.selectedFilter)
            } else {
                runCatching { tabFocusRequesters[uiState.selectedAppCategory]?.requestFocus() }
            }
        }
    }

    BackHandler(enabled = uiState.searchQuery.isNotBlank()) {
        onClearSearchQuery()
        runCatching { tabFocusRequesters[uiState.selectedAppCategory]?.requestFocus() }
    }

    BackHandler(enabled = uiState.searchQuery.isBlank() && uiState.selectedAppCategory != AppCategory.ALL) {
        onSelectAppCategory(AppCategory.ALL)
        runCatching { tabFocusRequesters[AppCategory.ALL]?.requestFocus() }
    }

    val savedContextCategories = remember(uiState.focusMemory, uiState.selectedFilter) {
        AppCategory.entries.filterTo(mutableSetOf()) { cat ->
            val key = CategoryFocusContext.forAppCategory(cat, uiState.selectedFilter)
            uiState.focusMemory.entryFor(key) != null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackdrop(config = uiState.wallpaperConfig)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            LauncherHeader(
                clockParts = uiState.clockParts,
                clockConfig = uiState.clockConfig,
                isColonVisible = uiState.isColonVisible,
                gregorianDate = uiState.gregorianDate,
                hijriDate = uiState.hijriDate,
                weatherInfo = uiState.weatherInfo,
                onOpenClockSettings = { showClockDialog = true },
                onOpenWeather = { showWeatherDialog = true },
                onCycleWallpaper = onCycleWallpaper,
                onOpenPlayStore = onOpenPlayStore,
                onOpenScreenSaver = onOpenScreenSaver,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(10.dp))

            TopNavigationAndVoiceBar(
                selectedCategory = uiState.selectedAppCategory,
                apps = uiState.apps,
                searchQuery = uiState.searchQuery,
                tabFocusRequesters = tabFocusRequesters,
                savedContextCategories = savedContextCategories,
                onSelectCategory = { category ->
                    if (uiState.searchQuery.isNotBlank()) onClearSearchQuery()
                    onSelectAppCategory(category)
                },
                onEnterCategoryContent = { category ->
                    restoreNonce++
                    pendingContentRestore = category to restoreNonce
                },
                onOpenVoiceSearch = { showVoiceSearchDialog = true },
                onClearSearch = onClearSearchQuery
            )

            Spacer(modifier = Modifier.height(10.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val appTileWidth = (168.dp * shelfScale)
                val channelCardWidth = (228.dp * shelfScale)
                val matchCardWidth = (288.dp * shelfScale)

                if (uiState.searchQuery.isNotBlank()) {
                    SearchResultsView(
                        results = uiState.searchResults,
                        appTileWidth = appTileWidth,
                        channelCardWidth = channelCardWidth,
                        matchCardWidth = matchCardWidth,
                        onOpenVoiceSearch = { showVoiceSearchDialog = true },
                        onClearSearch = onClearSearchQuery,
                        onSearchPlayStore = { onSearchPlayStore(uiState.searchResults.normalizedQuery) },
                        onLaunchApp = ::handleAppClick,
                        onOpenChannel = onOpenChannel,
                        onOpenMatch = onOpenMatch,
                        onOpenPlayStoreItem = onOpenPlayStoreItem,
                        onTriggerShortcut = { shortcut ->
                            when (shortcut) {
                                VoiceShortcutType.OPEN_PLAY_STORE -> onOpenPlayStore()
                                VoiceShortcutType.OPEN_SETTINGS -> onOpenSettings()
                                VoiceShortcutType.OPEN_SCREEN_SAVER -> onOpenScreenSaver()
                                VoiceShortcutType.OPEN_WEATHER -> showWeatherDialog = true
                                VoiceShortcutType.CYCLE_THEME -> onCycleWallpaper()
                            }
                        }
                    )
                } else if (uiState.selectedAppCategory != AppCategory.ALL) {
                    val minColWidth = uiState.gridDensity.appMinWidth
                    val columnCount = (maxWidth / minColWidth).toInt().coerceIn(2, 6)
                    val categoryContextKey = CategoryFocusContext.forAppCategory(
                        uiState.selectedAppCategory,
                        uiState.selectedFilter
                    )
                    val categoryGridState = rememberLazyGridState()
                    SideEffect {
                        focusManager.registerGridState(
                            contextKey = categoryContextKey,
                            gridState = categoryGridState,
                            headerItemCount = 2
                        )
                    }

                    LazyVerticalGrid(
                        state = categoryGridState,
                        columns = GridCells.Fixed(columnCount),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("launcher_grid"),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ProjectivyHeroSpotlight(spotlight = activeSpotlight)
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionTitleHeader(
                                    title = "${uiState.selectedAppCategory.label} Apps",
                                    count = activeCategoryApps.size,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                TvFocusableCard(
                                    onClick = {
                                        onSelectAppCategory(AppCategory.ALL)
                                        runCatching { tabFocusRequesters[AppCategory.ALL]?.requestFocus() }
                                    },
                                    containerColor = CardSurfaceElevated,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.testTag("btn_reset_app_category")
                                ) {
                                    Text(
                                        text = "Semua Kategori",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (activeCategoryApps.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                EmptySectionCard(
                                    message = "Belum ada aplikasi di kategori ${uiState.selectedAppCategory.label}.",
                                    actionLabel = "Buka Play Store",
                                    onAction = onOpenPlayStore
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = activeCategoryApps,
                                key = { _, app -> "cat_app_${app.id}" }
                            ) { index, app ->
                                val itemKey = "cat_app_${app.id}"
                                AppGridCard(
                                    app = app,
                                    onClick = { handleAppClick(app) },
                                    onFocusChange = { focused ->
                                        if (focused) {
                                            focusedSpotlight = appToSpotlight(app)
                                            focusManager.recordFocus(
                                                contextKey = categoryContextKey,
                                                itemKey = itemKey,
                                                scrollIndex = index,
                                                label = app.name
                                            )
                                        }
                                    },
                                    modifier = Modifier.focusRequester(
                                        focusManager.requesterFor(categoryContextKey, itemKey)
                                    )
                                )
                            }
                        }
                    }
                } else if (uiState.selectedFilter == HomeFilter.ALL) {
                    val allContextKey = CategoryFocusContext.forAppCategory(AppCategory.ALL, HomeFilter.ALL)
                    val homeColumnState = rememberLazyListState()
                    val appsRowState = rememberLazyListState()
                    val channelsRowState = rememberLazyListState()
                    val matchesRowState = rememberLazyListState()

                    var appsShelfHasFocus by remember { mutableStateOf(false) }
                    var channelsShelfHasFocus by remember { mutableStateOf(false) }
                    var matchesShelfHasFocus by remember { mutableStateOf(false) }

                    SideEffect {
                        focusManager.registerColumnState(allContextKey, homeColumnState)
                        focusManager.registerShelfState(
                            shelfKey = CategoryFocusContext.SHELF_APPS,
                            parentColumnContextKey = allContextKey,
                            parentColumnIndex = 4,
                            rowState = appsRowState
                        )
                        focusManager.registerShelfState(
                            shelfKey = CategoryFocusContext.SHELF_CHANNELS,
                            parentColumnContextKey = allContextKey,
                            parentColumnIndex = 6,
                            rowState = channelsRowState
                        )
                        focusManager.registerShelfState(
                            shelfKey = CategoryFocusContext.SHELF_MATCHES,
                            parentColumnContextKey = allContextKey,
                            parentColumnIndex = 8,
                            rowState = matchesRowState
                        )
                    }

                    LazyColumn(
                        state = homeColumnState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("launcher_grid"),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item(key = "hero_spotlight") {
                            ProjectivyHeroSpotlight(spotlight = activeSpotlight)
                        }

                        item(key = "smart_home_prayer_strip") {
                            SmartHomePrayerStrip(
                                locationLabel = uiState.locationConfig.cityName,
                                timeZoneLabel = uiState.locationTimeZoneLabel,
                                prayerMethodLabel = uiState.locationConfig.calculationMethod.label,
                                autoPrayerEnabled = uiState.locationConfig.autoPrayerEnabled,
                                prayerTimes = uiState.prayerTimes,
                                nextPrayer = uiState.nextPrayer,
                                onOpenSettings = onOpenSettings
                            )
                        }

                        item(key = "content_filter_strip") {
                            FilterBar(
                                selectedFilter = uiState.selectedFilter,
                                filterFocusRequesters = filterFocusRequesters,
                                onSelectFilter = onSelectFilter,
                                onEnterFilterContent = { filter ->
                                    restoreNonce++
                                    pendingFilterContentRestore = filter to restoreNonce
                                }
                            )
                        }

                        // Shelf 1: Apps & Smart TV Tools
                        item(key = "shelf_apps_header") {
                            SectionTitleHeader(
                                title = stringResource(R.string.section_apps),
                                count = shelfApps.size + 3
                            )
                        }
                        item(key = "shelf_apps_row") {
                            LazyRow(
                                state = appsRowState,
                                modifier = Modifier.onFocusChanged { appsShelfHasFocus = it.hasFocus },
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                item(key = "app_playstore_hub") {
                                    val itemKey = "app_playstore_hub"
                                    QuickToolTile(
                                        title = "Play Store",
                                        subtitle = "Aplikasi TV Terbaru",
                                        icon = Icons.Rounded.Shop,
                                        containerColor = Color(0xFF065F46),
                                        accentColor = HaramainEmerald,
                                        badgeText = "STORE",
                                        testTag = "app_card_playstore",
                                        modifier = Modifier
                                            .width(appTileWidth)
                                            .focusRequester(focusManager.requesterFor(allContextKey, itemKey)),
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                val savedShelfItem = focusManager.getLastFocusedEntry(CategoryFocusContext.SHELF_APPS)?.itemKey
                                                if (!appsShelfHasFocus && savedShelfItem != null && savedShelfItem != itemKey && savedShelfItem in appsShelfKeys) {
                                                    focusManager.restoreShelfFocus(CategoryFocusContext.SHELF_APPS, appsShelfKeys)
                                                } else {
                                                    focusedSpotlight = playStoreTileSpotlight()
                                                    focusManager.recordFocus(
                                                        contextKey = allContextKey,
                                                        itemKey = itemKey,
                                                        scrollIndex = 0,
                                                        parentScrollIndex = 4,
                                                        label = "Play Store",
                                                        shelfKey = CategoryFocusContext.SHELF_APPS
                                                    )
                                                }
                                            }
                                        },
                                        onClick = onOpenPlayStore
                                    )
                                }
                                itemsIndexed(
                                    items = shelfApps,
                                    key = { _, app -> "app_${app.id}" }
                                ) { index, app ->
                                    val itemKey = "app_${app.id}"
                                    val rowIndex = index + 1
                                    AppGridCard(
                                        app = app,
                                        onClick = { handleAppClick(app) },
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                val savedShelfItem = focusManager.getLastFocusedEntry(CategoryFocusContext.SHELF_APPS)?.itemKey
                                                if (!appsShelfHasFocus && savedShelfItem != null && savedShelfItem != itemKey && savedShelfItem in appsShelfKeys) {
                                                    focusManager.restoreShelfFocus(CategoryFocusContext.SHELF_APPS, appsShelfKeys)
                                                } else {
                                                    focusedSpotlight = appToSpotlight(app)
                                                    focusManager.recordFocus(
                                                        contextKey = allContextKey,
                                                        itemKey = itemKey,
                                                        scrollIndex = rowIndex,
                                                        parentScrollIndex = 4,
                                                        label = app.name,
                                                        shelfKey = CategoryFocusContext.SHELF_APPS
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .width(appTileWidth)
                                            .focusRequester(focusManager.requesterFor(allContextKey, itemKey))
                                    )
                                }
                                item(key = "app_screensaver_tile") {
                                    val itemKey = "app_screensaver_tile"
                                    val rowIndex = shelfApps.size + 1
                                    QuickToolTile(
                                        title = "Screen Saver",
                                        subtitle = uiState.screenSaverTimeout.label,
                                        icon = Icons.Rounded.Bedtime,
                                        containerColor = Color(0xFF1E1B4B),
                                        accentColor = HijriGold,
                                        badgeText = "IDLE",
                                        testTag = "app_card_screensaver",
                                        modifier = Modifier
                                            .width(appTileWidth)
                                            .focusRequester(focusManager.requesterFor(allContextKey, itemKey)),
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                val savedShelfItem = focusManager.getLastFocusedEntry(CategoryFocusContext.SHELF_APPS)?.itemKey
                                                if (!appsShelfHasFocus && savedShelfItem != null && savedShelfItem != itemKey && savedShelfItem in appsShelfKeys) {
                                                    focusManager.restoreShelfFocus(CategoryFocusContext.SHELF_APPS, appsShelfKeys)
                                                } else {
                                                    focusedSpotlight = screenSaverTileSpotlight()
                                                    focusManager.recordFocus(
                                                        contextKey = allContextKey,
                                                        itemKey = itemKey,
                                                        scrollIndex = rowIndex,
                                                        parentScrollIndex = 4,
                                                        label = "Screen Saver",
                                                        shelfKey = CategoryFocusContext.SHELF_APPS
                                                    )
                                                }
                                            }
                                        },
                                        onClick = onOpenScreenSaver
                                    )
                                }
                                item(key = "app_settings_shortcut") {
                                    val itemKey = "app_settings_shortcut"
                                    val rowIndex = shelfApps.size + 2
                                    SettingsShortcutCard(
                                        onClick = onOpenSettings,
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                val savedShelfItem = focusManager.getLastFocusedEntry(CategoryFocusContext.SHELF_APPS)?.itemKey
                                                if (!appsShelfHasFocus && savedShelfItem != null && savedShelfItem != itemKey && savedShelfItem in appsShelfKeys) {
                                                    focusManager.restoreShelfFocus(CategoryFocusContext.SHELF_APPS, appsShelfKeys)
                                                } else {
                                                    focusedSpotlight = settingsTileSpotlight()
                                                    focusManager.recordFocus(
                                                        contextKey = allContextKey,
                                                        itemKey = itemKey,
                                                        scrollIndex = rowIndex,
                                                        parentScrollIndex = 4,
                                                        label = "Setelan TV",
                                                        shelfKey = CategoryFocusContext.SHELF_APPS
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .width(appTileWidth)
                                            .focusRequester(focusManager.requesterFor(allContextKey, itemKey))
                                    )
                                }
                            }
                        }

                        // Shelf 2: TV Channels & Haramain
                        item(key = "shelf_channels_header") {
                            SectionTitleHeader(
                                title = stringResource(R.string.section_channels),
                                count = uiState.channels.size
                            )
                        }
                        if (uiState.channels.isEmpty()) {
                            item(key = "shelf_channels_empty") {
                                EmptySectionCard(
                                    message = "Belum ada channel TV tersimpan.",
                                    actionLabel = "Tambah Channel",
                                    onAction = onOpenSettings
                                )
                            }
                        } else {
                            item(key = "shelf_channels_row") {
                                LazyRow(
                                    state = channelsRowState,
                                    modifier = Modifier.onFocusChanged { channelsShelfHasFocus = it.hasFocus },
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                                ) {
                                    itemsIndexed(
                                        items = uiState.channels,
                                        key = { _, channel -> "channel_${channel.id}" }
                                    ) { index, channel ->
                                        val itemKey = "channel_${channel.id}"
                                        ChannelGridCard(
                                            channel = channel,
                                            onClick = { onOpenChannel(channel) },
                                            onFocusChange = { focused ->
                                                if (focused) {
                                                    val savedShelfItem = focusManager.getLastFocusedEntry(CategoryFocusContext.SHELF_CHANNELS)?.itemKey
                                                    if (!channelsShelfHasFocus && savedShelfItem != null && savedShelfItem != itemKey && savedShelfItem in channelsShelfKeys) {
                                                        focusManager.restoreShelfFocus(CategoryFocusContext.SHELF_CHANNELS, channelsShelfKeys)
                                                    } else {
                                                        focusedSpotlight = channelToSpotlight(channel)
                                                        focusManager.recordFocus(
                                                            contextKey = allContextKey,
                                                            itemKey = itemKey,
                                                            scrollIndex = index,
                                                            parentScrollIndex = 6,
                                                            label = channel.name,
                                                            shelfKey = CategoryFocusContext.SHELF_CHANNELS
                                                        )
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .width(channelCardWidth)
                                                .focusRequester(focusManager.requesterFor(allContextKey, itemKey))
                                        )
                                    }
                                }
                            }
                        }

                        // Shelf 3: Football Matches
                        item(key = "shelf_matches_header") {
                            SectionTitleHeader(
                                title = stringResource(R.string.section_matches),
                                count = uiState.matches.size
                            )
                        }
                        if (uiState.matches.isEmpty()) {
                            item(key = "shelf_matches_empty") {
                                EmptySectionCard(
                                    message = "Belum ada jadwal pertandingan sepak bola.",
                                    actionLabel = "Tambah Jadwal",
                                    onAction = onOpenSettings
                                )
                            }
                        } else {
                            item(key = "shelf_matches_row") {
                                LazyRow(
                                    state = matchesRowState,
                                    modifier = Modifier.onFocusChanged { matchesShelfHasFocus = it.hasFocus },
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                                ) {
                                    itemsIndexed(
                                        items = uiState.matches,
                                        key = { _, match -> "match_${match.id}" }
                                    ) { index, match ->
                                        val itemKey = "match_${match.id}"
                                        MatchGridCard(
                                            match = match,
                                            onClick = { onOpenMatch(match) },
                                            onFocusChange = { focused ->
                                                if (focused) {
                                                    val savedShelfItem = focusManager.getLastFocusedEntry(CategoryFocusContext.SHELF_MATCHES)?.itemKey
                                                    if (!matchesShelfHasFocus && savedShelfItem != null && savedShelfItem != itemKey && savedShelfItem in matchesShelfKeys) {
                                                        focusManager.restoreShelfFocus(CategoryFocusContext.SHELF_MATCHES, matchesShelfKeys)
                                                    } else {
                                                        focusedSpotlight = matchToSpotlight(match)
                                                        focusManager.recordFocus(
                                                            contextKey = allContextKey,
                                                            itemKey = itemKey,
                                                            scrollIndex = index,
                                                            parentScrollIndex = 8,
                                                            label = match.teams,
                                                            shelfKey = CategoryFocusContext.SHELF_MATCHES
                                                        )
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .width(matchCardWidth)
                                                .focusRequester(focusManager.requesterFor(allContextKey, itemKey))
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Filtered Category Multi-Column Grid View
                    val minColWidth = uiState.gridDensity.channelMinWidth
                    val columnCount = (maxWidth / minColWidth).toInt().coerceIn(2, 6)
                    val filterContextKey = CategoryFocusContext.forAppCategory(AppCategory.ALL, uiState.selectedFilter)
                    val filterGridState = rememberLazyGridState()
                    SideEffect {
                        focusManager.registerGridState(
                            contextKey = filterContextKey,
                            gridState = filterGridState,
                            headerItemCount = 3
                        )
                    }

                    LazyVerticalGrid(
                        state = filterGridState,
                        columns = GridCells.Fixed(columnCount),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("launcher_grid"),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ProjectivyHeroSpotlight(spotlight = activeSpotlight)
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            FilterBar(
                                selectedFilter = uiState.selectedFilter,
                                filterFocusRequesters = filterFocusRequesters,
                                onSelectFilter = onSelectFilter,
                                onEnterFilterContent = { filter ->
                                    restoreNonce++
                                    pendingFilterContentRestore = filter to restoreNonce
                                }
                            )
                        }

                        when (uiState.selectedFilter) {
                            HomeFilter.CHANNELS -> {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    SectionTitleHeader(
                                        title = stringResource(R.string.section_channels),
                                        count = uiState.channels.size
                                    )
                                }
                                if (uiState.channels.isEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        EmptySectionCard(
                                            message = "Belum ada channel TV tersimpan.",
                                            actionLabel = "Tambah Channel",
                                            onAction = onOpenSettings
                                        )
                                    }
                                } else {
                                    itemsIndexed(
                                        items = uiState.channels,
                                        key = { _, channel -> "channel_${channel.id}" }
                                    ) { index, channel ->
                                        val itemKey = "channel_${channel.id}"
                                        ChannelGridCard(
                                            channel = channel,
                                            onClick = { onOpenChannel(channel) },
                                            onFocusChange = { focused ->
                                                if (focused) {
                                                    focusedSpotlight = channelToSpotlight(channel)
                                                    focusManager.recordFocus(
                                                        contextKey = filterContextKey,
                                                        itemKey = itemKey,
                                                        scrollIndex = index,
                                                        label = channel.name
                                                    )
                                                }
                                            },
                                            modifier = Modifier.focusRequester(
                                                focusManager.requesterFor(filterContextKey, itemKey)
                                            )
                                        )
                                    }
                                }
                            }

                            HomeFilter.MATCHES -> {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    SectionTitleHeader(
                                        title = stringResource(R.string.section_matches),
                                        count = uiState.matches.size
                                    )
                                }
                                if (uiState.matches.isEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        EmptySectionCard(
                                            message = "Belum ada jadwal pertandingan sepak bola.",
                                            actionLabel = "Tambah Jadwal",
                                            onAction = onOpenSettings
                                        )
                                    }
                                } else {
                                    val matchSpan = if (columnCount >= 4) 2 else 1
                                    itemsIndexed(
                                        items = uiState.matches,
                                        key = { _, match -> "match_${match.id}" },
                                        span = { _, _ -> GridItemSpan(matchSpan.coerceAtMost(maxLineSpan)) }
                                    ) { index, match ->
                                        val itemKey = "match_${match.id}"
                                        MatchGridCard(
                                            match = match,
                                            onClick = { onOpenMatch(match) },
                                            onFocusChange = { focused ->
                                                if (focused) {
                                                    focusedSpotlight = matchToSpotlight(match)
                                                    focusManager.recordFocus(
                                                        contextKey = filterContextKey,
                                                        itemKey = itemKey,
                                                        scrollIndex = index,
                                                        label = match.teams
                                                    )
                                                }
                                            },
                                            modifier = Modifier.focusRequester(
                                                focusManager.requesterFor(filterContextKey, itemKey)
                                            )
                                        )
                                    }
                                }
                            }

                            HomeFilter.APPS -> {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    SectionTitleHeader(
                                        title = stringResource(R.string.section_apps),
                                        count = shelfApps.size + 3
                                    )
                                }
                                item(key = "app_playstore_hub") {
                                    val itemKey = "app_playstore_hub"
                                    QuickToolTile(
                                        title = "Play Store",
                                        subtitle = "Aplikasi TV Terbaru",
                                        icon = Icons.Rounded.Shop,
                                        containerColor = Color(0xFF065F46),
                                        accentColor = HaramainEmerald,
                                        badgeText = "STORE",
                                        testTag = "app_card_playstore",
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                focusedSpotlight = playStoreTileSpotlight()
                                                focusManager.recordFocus(
                                                    contextKey = filterContextKey,
                                                    itemKey = itemKey,
                                                    scrollIndex = 0,
                                                    label = "Play Store"
                                                )
                                            }
                                        },
                                        onClick = onOpenPlayStore,
                                        modifier = Modifier.focusRequester(
                                            focusManager.requesterFor(filterContextKey, itemKey)
                                        )
                                    )
                                }
                                itemsIndexed(
                                    items = shelfApps,
                                    key = { _, app -> "app_${app.id}" }
                                ) { index, app ->
                                    val itemKey = "app_${app.id}"
                                    AppGridCard(
                                        app = app,
                                        onClick = { handleAppClick(app) },
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                focusedSpotlight = appToSpotlight(app)
                                                focusManager.recordFocus(
                                                    contextKey = filterContextKey,
                                                    itemKey = itemKey,
                                                    scrollIndex = index + 1,
                                                    label = app.name
                                                )
                                            }
                                        },
                                        modifier = Modifier.focusRequester(
                                            focusManager.requesterFor(filterContextKey, itemKey)
                                        )
                                    )
                                }
                                item(key = "app_screensaver_tile") {
                                    val itemKey = "app_screensaver_tile"
                                    QuickToolTile(
                                        title = "Screen Saver",
                                        subtitle = uiState.screenSaverTimeout.label,
                                        icon = Icons.Rounded.Bedtime,
                                        containerColor = Color(0xFF1E1B4B),
                                        accentColor = HijriGold,
                                        badgeText = "IDLE",
                                        testTag = "app_card_screensaver",
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                focusedSpotlight = screenSaverTileSpotlight()
                                                focusManager.recordFocus(
                                                    contextKey = filterContextKey,
                                                    itemKey = itemKey,
                                                    scrollIndex = shelfApps.size + 1,
                                                    label = "Screen Saver"
                                                )
                                            }
                                        },
                                        onClick = onOpenScreenSaver,
                                        modifier = Modifier.focusRequester(
                                            focusManager.requesterFor(filterContextKey, itemKey)
                                        )
                                    )
                                }
                                item(key = "app_settings_shortcut") {
                                    val itemKey = "app_settings_shortcut"
                                    SettingsShortcutCard(
                                        onClick = onOpenSettings,
                                        onFocusChange = { focused ->
                                            if (focused) {
                                                focusedSpotlight = settingsTileSpotlight()
                                                focusManager.recordFocus(
                                                    contextKey = filterContextKey,
                                                    itemKey = itemKey,
                                                    scrollIndex = shelfApps.size + 2,
                                                    label = "Setelan TV"
                                                )
                                            }
                                        },
                                        modifier = Modifier.focusRequester(
                                            focusManager.requesterFor(filterContextKey, itemKey)
                                        )
                                    )
                                }
                            }

                            HomeFilter.ALL -> Unit
                        }
                    }
                }
            }

            FooterBar(statusMessage = uiState.statusMessage)
        }

        if (showWeatherDialog) {
            WeatherForecastDialog(
                weather = uiState.weatherInfo,
                onRefresh = onRefreshWeather,
                onOpenLocationSettings = {
                    showWeatherDialog = false
                    onOpenSettings()
                },
                onDismiss = { showWeatherDialog = false }
            )
        }

        if (showClockDialog) {
            ClockQuickSettingsDialog(
                clockParts = uiState.clockParts,
                clockConfig = uiState.clockConfig,
                isColonVisible = uiState.isColonVisible,
                locationLabel = "${uiState.locationConfig.cityName} (${uiState.locationTimeZoneLabel})",
                onSelectStyle = onSelectClockStyle,
                onToggle24Hour = onToggleClock24Hour,
                onToggleSeconds = onToggleClockSeconds,
                onToggleBlinkColon = onToggleClockBlinkColon,
                onToggleTimezoneBadge = onToggleClockTimezoneBadge,
                onSelectTimeZoneMode = onSelectClockTimeZoneMode,
                onOpenFullSettings = {
                    showClockDialog = false
                    onOpenSettings()
                },
                onDismiss = { showClockDialog = false }
            )
        }

        if (showVoiceSearchDialog) {
            VoiceSearchDialog(
                initialQuery = uiState.searchQuery,
                apps = uiState.apps,
                channels = uiState.channels,
                matches = uiState.matches,
                playStoreCatalog = uiState.playStoreCatalog,
                onApplyVoiceQuery = onApplyVoiceSearchQuery,
                onLaunchApp = ::handleAppClick,
                onOpenChannel = onOpenChannel,
                onOpenMatch = onOpenMatch,
                onOpenPlayStoreItem = onOpenPlayStoreItem,
                onTriggerShortcut = { shortcut ->
                    when (shortcut) {
                        VoiceShortcutType.OPEN_PLAY_STORE -> onOpenPlayStore()
                        VoiceShortcutType.OPEN_SETTINGS -> onOpenSettings()
                        VoiceShortcutType.OPEN_SCREEN_SAVER -> onOpenScreenSaver()
                        VoiceShortcutType.OPEN_WEATHER -> showWeatherDialog = true
                        VoiceShortcutType.CYCLE_THEME -> onCycleWallpaper()
                    }
                },
                onDismiss = { showVoiceSearchDialog = false }
            )
        }
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    accentColor: Color,
    badgeText: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onFocusChange: ((Boolean) -> Unit)? = null,
    onClick: () -> Unit
) {
    val brush = Brush.linearGradient(
        colors = listOf(containerColor, containerColor.copy(alpha = 0.78f))
    )

    TvFocusableCard(
        onClick = onClick,
        containerBrush = brush,
        unfocusedBorderColor = Color(0x38FFFFFF),
        onFocusChange = onFocusChange,
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .testTag(testTag)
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
                        .background(accentColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier
                        .background(Color(0x22FFFFFF), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TopNavigationAndVoiceBar(
    selectedCategory: AppCategory,
    apps: List<StreamingApp>,
    searchQuery: String,
    tabFocusRequesters: Map<AppCategory, FocusRequester>,
    savedContextCategories: Set<AppCategory>,
    onSelectCategory: (AppCategory) -> Unit,
    onEnterCategoryContent: (AppCategory) -> Unit,
    onOpenVoiceSearch: () -> Unit,
    onClearSearch: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 880.dp
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppCategoryTabBar(
                    selectedCategory = selectedCategory,
                    apps = apps,
                    onSelectCategory = onSelectCategory,
                    tabFocusRequesters = tabFocusRequesters,
                    savedContextCategories = savedContextCategories,
                    onEnterCategoryContent = onEnterCategoryContent,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(12.dp))
                SmartHomeVoiceSearchBar(
                    searchQuery = searchQuery,
                    onOpenVoiceSearch = onOpenVoiceSearch,
                    onClearSearch = onClearSearch
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppCategoryTabBar(
                    selectedCategory = selectedCategory,
                    apps = apps,
                    onSelectCategory = onSelectCategory,
                    tabFocusRequesters = tabFocusRequesters,
                    savedContextCategories = savedContextCategories,
                    onEnterCategoryContent = onEnterCategoryContent,
                    modifier = Modifier.fillMaxWidth()
                )
                SmartHomeVoiceSearchBar(
                    searchQuery = searchQuery,
                    onOpenVoiceSearch = onOpenVoiceSearch,
                    onClearSearch = onClearSearch,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SmartHomeVoiceSearchBar(
    searchQuery: String,
    onOpenVoiceSearch: () -> Unit,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TvFocusableCard(
            onClick = onOpenVoiceSearch,
            shape = RoundedCornerShape(999.dp),
            containerColor = if (searchQuery.isNotBlank()) SkyAccent.copy(alpha = 0.22f) else CardSurface.copy(alpha = 0.72f),
            unfocusedBorderColor = if (searchQuery.isNotBlank()) SkyAccent.copy(alpha = 0.65f) else Color(0x28FFFFFF),
            focusedScale = 1.03f,
            modifier = Modifier
                .defaultMinSize(minHeight = 46.dp)
                .testTag("btn_mic_search")
        ) { isFocused ->
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(SkyAccent.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = stringResource(R.string.voice_search_button),
                        tint = if (isFocused) Color.White else SkyAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = if (searchQuery.isNotBlank()) "\"$searchQuery\"" else stringResource(R.string.voice_search_placeholder),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(min = 140.dp, max = 230.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            TvFocusableCard(
                onClick = onClearSearch,
                shape = RoundedCornerShape(999.dp),
                containerColor = CardSurfaceElevated,
                unfocusedBorderColor = Color(0x38FFFFFF),
                modifier = Modifier
                    .defaultMinSize(minHeight = 46.dp)
                    .testTag("btn_clear_search")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus Pencarian",
                        tint = LiveCoral,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchResultsView(
    results: LauncherSearchResults,
    appTileWidth: androidx.compose.ui.unit.Dp,
    channelCardWidth: androidx.compose.ui.unit.Dp,
    matchCardWidth: androidx.compose.ui.unit.Dp,
    onOpenVoiceSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onSearchPlayStore: () -> Unit,
    onLaunchApp: (StreamingApp) -> Unit,
    onOpenChannel: (TvChannel) -> Unit,
    onOpenMatch: (FootballMatch) -> Unit,
    onOpenPlayStoreItem: (PlayStoreCatalogItem) -> Unit,
    onTriggerShortcut: (VoiceShortcutType) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("launcher_grid"),
        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "search_summary_banner") {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xD90F172A), Color(0xC81E293B))
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .border(1.dp, SkyAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.widthIn(min = 220.dp)) {
                    Text(
                        text = "HASIL PENCARIAN SUARA & TEKS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SkyAccent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "\"${results.normalizedQuery}\" • ${results.totalCount} hasil ditemukan",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TvFocusableCard(
                        onClick = onOpenVoiceSearch,
                        containerColor = SkyAccent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("btn_voice_retry_results")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Bicara Lagi",
                                tint = SkyAccentDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Bicara Lagi",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = SkyAccentDark
                            )
                        }
                    }
                    TvFocusableCard(
                        onClick = onSearchPlayStore,
                        containerColor = CardSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("btn_search_in_playstore")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shop,
                                contentDescription = "Cari di Play Store",
                                tint = HaramainEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Cari di Play Store",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                    TvFocusableCard(
                        onClick = onClearSearch,
                        containerColor = CardSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("btn_clear_search_results")
                    ) {
                        Text(
                            text = "Tutup Hasil",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (results.isEmpty) {
            item(key = "search_empty_state") {
                EmptySectionCard(
                    message = "Tidak ada aplikasi, channel TV, atau jadwal pertandingan untuk \"${results.normalizedQuery}\".",
                    actionLabel = "Cari di Play Store",
                    onAction = onSearchPlayStore
                )
            }
        }

        if (results.shortcutActions.isNotEmpty()) {
            item(key = "search_shortcuts_header") {
                SectionTitleHeader(title = "Aksi Cepat Smart Home", count = results.shortcutActions.size)
            }
            item(key = "search_shortcuts_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                ) {
                    items(results.shortcutActions, key = { "shortcut_${it.name}" }) { shortcut ->
                        val icon = when (shortcut) {
                            VoiceShortcutType.OPEN_PLAY_STORE -> Icons.Rounded.Shop
                            VoiceShortcutType.OPEN_SETTINGS -> Icons.Rounded.Settings
                            VoiceShortcutType.OPEN_SCREEN_SAVER -> Icons.Rounded.Bedtime
                            VoiceShortcutType.OPEN_WEATHER -> Icons.Rounded.WbSunny
                            VoiceShortcutType.CYCLE_THEME -> Icons.Rounded.Palette
                        }
                        QuickToolTile(
                            title = shortcut.title,
                            subtitle = shortcut.subtitle,
                            icon = icon,
                            containerColor = Color(0xFF0F2942),
                            accentColor = SkyAccent,
                            badgeText = "PERINTAH",
                            testTag = "shortcut_${shortcut.name.lowercase()}",
                            modifier = Modifier.width(220.dp),
                            onClick = { onTriggerShortcut(shortcut) }
                        )
                    }
                }
            }
        }

        if (results.apps.isNotEmpty()) {
            item(key = "search_apps_header") {
                SectionTitleHeader(title = "Aplikasi TV Cocok", count = results.apps.size)
            }
            item(key = "search_apps_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                ) {
                    items(results.apps, key = { "search_app_${it.id}" }) { app ->
                        AppGridCard(
                            app = app,
                            onClick = { onLaunchApp(app) },
                            modifier = Modifier.width(appTileWidth)
                        )
                    }
                }
            }
        }

        if (results.channels.isNotEmpty()) {
            item(key = "search_channels_header") {
                SectionTitleHeader(title = "Siaran TV & Haramain Cocok", count = results.channels.size)
            }
            item(key = "search_channels_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                ) {
                    items(results.channels, key = { "search_channel_${it.id}" }) { channel ->
                        ChannelGridCard(
                            channel = channel,
                            onClick = { onOpenChannel(channel) },
                            modifier = Modifier.width(channelCardWidth)
                        )
                    }
                }
            }
        }

        if (results.matches.isNotEmpty()) {
            item(key = "search_matches_header") {
                SectionTitleHeader(title = "Pertandingan Sepak Bola Cocok", count = results.matches.size)
            }
            item(key = "search_matches_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                ) {
                    items(results.matches, key = { "search_match_${it.id}" }) { match ->
                        MatchGridCard(
                            match = match,
                            onClick = { onOpenMatch(match) },
                            modifier = Modifier.width(matchCardWidth)
                        )
                    }
                }
            }
        }

        if (results.playStoreItems.isNotEmpty()) {
            item(key = "search_store_header") {
                SectionTitleHeader(title = "Katalog Google Play Store TV", count = results.playStoreItems.size)
            }
            item(key = "search_store_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                ) {
                    items(results.playStoreItems, key = { "search_store_${it.packageName}" }) { item ->
                        QuickToolTile(
                            title = item.name,
                            subtitle = if (item.isInstalled) "Terpasang • Buka" else "${item.category.label} • Pasang di Store",
                            icon = Icons.Rounded.Shop,
                            containerColor = Color(0xFF064E3B),
                            accentColor = HaramainEmerald,
                            badgeText = if (item.isInstalled) "BUKA" else "PLAY STORE",
                            testTag = "search_store_${item.packageName}",
                            modifier = Modifier.width(220.dp),
                            onClick = { onOpenPlayStoreItem(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterBar(
    selectedFilter: HomeFilter,
    filterFocusRequesters: Map<HomeFilter, FocusRequester>,
    onSelectFilter: (HomeFilter) -> Unit,
    onEnterFilterContent: (HomeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterBarHasFocus by remember { mutableStateOf(false) }

    LazyRow(
        modifier = modifier.onFocusChanged { filterBarHasFocus = it.hasFocus },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(HomeFilter.entries, key = { it.name }) { filter ->
            val isSelected = filter == selectedFilter
            val icon = when (filter) {
                HomeFilter.ALL -> Icons.Rounded.Dashboard
                HomeFilter.CHANNELS -> Icons.Rounded.LiveTv
                HomeFilter.MATCHES -> Icons.Rounded.SportsSoccer
                HomeFilter.APPS -> Icons.Rounded.Apps
            }
            val requester = filterFocusRequesters[filter]
            val itemModifier = Modifier
                .let { base -> if (requester != null) base.focusRequester(requester) else base }
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.DirectionDown) {
                        if (filter != selectedFilter) {
                            onSelectFilter(filter)
                        }
                        onEnterFilterContent(filter)
                        true
                    } else {
                        false
                    }
                }
                .testTag("filter_${filter.name.lowercase()}")

            TvFocusableCard(
                onClick = {
                    if (filter != selectedFilter) {
                        onSelectFilter(filter)
                    } else {
                        onEnterFilterContent(filter)
                    }
                },
                shape = RoundedCornerShape(999.dp),
                containerColor = if (isSelected) SkyAccent else CardSurface.copy(alpha = 0.80f),
                unfocusedBorderColor = if (isSelected) SkyAccent else Color(0x24FFFFFF),
                focusedScale = 1.04f,
                onFocusChange = { isNowFocused ->
                    if (isNowFocused && !filterBarHasFocus && filter != selectedFilter) {
                        filterFocusRequesters[selectedFilter]?.let { runCatching { it.requestFocus() } }
                    }
                },
                modifier = itemModifier
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = filter.label,
                        tint = if (isSelected) SkyAccentDark else TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) SkyAccentDark else TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitleHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(14.dp)
                    .background(SkyAccent, RoundedCornerShape(2.dp))
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "$count item",
            style = MaterialTheme.typography.labelSmall,
            color = SkyAccent
        )
    }
}

@Composable
private fun FooterBar(statusMessage: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.dpad_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        AnimatedVisibility(
            visible = statusMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = statusMessage.orEmpty(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = PrayerActiveGreen,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .background(Color(0x2222C55E), RoundedCornerShape(8.dp))
                    .border(1.dp, PrayerActiveGreen.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
