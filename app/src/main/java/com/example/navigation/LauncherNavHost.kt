package com.example.navigation

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.model.ScreenSaverTimeout
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.MediaPlayerScreen
import com.example.ui.screens.PlayStoreMenuScreen
import com.example.ui.screens.ScreenSaverScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.viewmodel.LauncherEffect
import com.example.ui.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object SettingsRoute

@Serializable
object PlayStoreRoute

@Serializable
object ScreenSaverRoute

@Serializable
data class PlayerRoute(
    val title: String,
    val subtitle: String,
    val url: String,
    val isHaramain: Boolean = false
)

@Composable
fun LauncherNavHost(viewModel: LauncherViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()

    var lastInteractionMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LauncherEffect.OpenPlayer -> {
                    navController.navigate(
                        PlayerRoute(
                            title = effect.title,
                            subtitle = effect.subtitle,
                            url = effect.url,
                            isHaramain = effect.isHaramain
                        )
                    ) {
                        launchSingleTop = true
                    }
                }

                is LauncherEffect.StartExternalActivity -> {
                    try {
                        context.startActivity(effect.intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            "Aplikasi tidak dapat dibuka di perangkat ini",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // Auto-idle Screen Saver monitor (active only on HomeRoute)
    LaunchedEffect(backStackEntry, uiState.screenSaverTimeout) {
        val timeoutMs = uiState.screenSaverTimeout.timeoutMillis
        val isHome = backStackEntry?.destination?.hasRoute<HomeRoute>() == true
        if (!isHome || uiState.screenSaverTimeout == ScreenSaverTimeout.OFF || timeoutMs <= 0L) {
            return@LaunchedEffect
        }
        while (true) {
            delay(5_000L)
            val elapsed = System.currentTimeMillis() - lastInteractionMillis
            if (elapsed >= timeoutMs) {
                navController.navigate(ScreenSaverRoute) {
                    launchSingleTop = true
                }
                break
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent {
                lastInteractionMillis = System.currentTimeMillis()
                false
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial)
                        lastInteractionMillis = System.currentTimeMillis()
                    }
                }
            }
    ) {
        NavHost(
            navController = navController,
            startDestination = HomeRoute
        ) {
            composable<HomeRoute> {
                LauncherHomeScreen(
                    uiState = uiState,
                    onSelectFilter = viewModel::selectFilter,
                    onSelectAppCategory = viewModel::selectAppCategory,
                    onRecordFocus = viewModel::recordFocus,
                    onMarkHomeFocusInitialized = viewModel::markHomeFocusInitialized,
                    onApplyVoiceSearchQuery = viewModel::applyVoiceSearchQuery,
                    onClearSearchQuery = viewModel::clearSearchQuery,
                    onOpenChannel = viewModel::openChannel,
                    onOpenMatch = viewModel::openMatch,
                    onLaunchApp = viewModel::launchStreamingApp,
                    onOpenPlayStoreItem = viewModel::openPlayStoreItem,
                    onSearchPlayStore = viewModel::searchPlayStore,
                    onRefreshWeather = viewModel::refreshWeatherAndPrayer,
                    onCycleWallpaper = viewModel::cycleWallpaperPreset,
                    onSelectClockStyle = viewModel::setClockStyle,
                    onToggleClock24Hour = viewModel::setClockUse24Hour,
                    onToggleClockSeconds = viewModel::setClockShowSeconds,
                    onToggleClockBlinkColon = viewModel::setClockBlinkColon,
                    onToggleClockTimezoneBadge = viewModel::setClockShowTimezoneBadge,
                    onSelectClockTimeZoneMode = viewModel::setClockTimeZoneMode,
                    onOpenPlayStore = {
                        navController.navigate(PlayStoreRoute) {
                            launchSingleTop = true
                        }
                    },
                    onOpenScreenSaver = {
                        navController.navigate(ScreenSaverRoute) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSettings = {
                        navController.navigate(SettingsRoute) {
                            launchSingleTop = true
                        }
                    },
                    onClearStatus = viewModel::clearStatusMessage
                )
            }

            composable<SettingsRoute> {
                SettingsScreen(
                    uiState = uiState,
                    onAddChannel = viewModel::addChannel,
                    onDeleteChannel = viewModel::deleteChannel,
                    onAddMatch = viewModel::addMatch,
                    onDeleteMatch = viewModel::deleteMatch,
                    onSavePrayerTimes = viewModel::savePrayerTimes,
                    onToggleAutoPrayer = viewModel::setAutoPrayerEnabled,
                    onSelectCalculationMethod = viewModel::setPrayerCalculationMethod,
                    onChangeIhtiyatMinutes = viewModel::setPrayerIhtiyatMinutes,
                    onSearchCities = viewModel::searchCities,
                    onSelectCity = viewModel::selectCity,
                    onDetectGpsLocation = viewModel::detectAndApplyGpsLocation,
                    onSelectClockStyle = viewModel::setClockStyle,
                    onToggleClock24Hour = viewModel::setClockUse24Hour,
                    onToggleClockSeconds = viewModel::setClockShowSeconds,
                    onToggleClockBlinkColon = viewModel::setClockBlinkColon,
                    onToggleClockTimezoneBadge = viewModel::setClockShowTimezoneBadge,
                    onSelectClockTimeZoneMode = viewModel::setClockTimeZoneMode,
                    onSelectWallpaperPreset = viewModel::setWallpaperPreset,
                    onPickCustomWallpaperUri = viewModel::saveCustomWallpaperUri,
                    onSetWallpaperDimAlpha = viewModel::setWallpaperDimAlpha,
                    onSelectScreenSaverTimeout = viewModel::setScreenSaverTimeout,
                    onStartScreenSaverNow = {
                        navController.navigate(ScreenSaverRoute) {
                            launchSingleTop = true
                        }
                    },
                    onSelectGridDensity = viewModel::setGridDensity,
                    onResetDefault = viewModel::resetDefaults,
                    onClose = { navController.popBackStack() }
                )
            }

            composable<PlayStoreRoute> {
                PlayStoreMenuScreen(
                    uiState = uiState,
                    onRefreshCatalog = viewModel::refreshPlayStoreCatalog,
                    onOpenPlayStoreHome = viewModel::openPlayStoreHome,
                    onCheckLatestPlayStore = viewModel::checkPlayStoreLatestVersion,
                    onSearchPlayStore = viewModel::searchPlayStore,
                    onOpenItem = viewModel::openPlayStoreItem,
                    onOpenItemPlayStorePage = { pkg, name ->
                        viewModel.openPlayStorePageOnly(pkg, name)
                    },
                    onClose = { navController.popBackStack() }
                )
            }

            composable<ScreenSaverRoute> {
                ScreenSaverScreen(
                    uiState = uiState,
                    onWakeUp = {
                        lastInteractionMillis = System.currentTimeMillis()
                        navController.popBackStack()
                    }
                )
            }

            composable<PlayerRoute> { backStackEntry ->
                val args = backStackEntry.toRoute<PlayerRoute>()
                MediaPlayerScreen(
                    title = args.title,
                    subtitle = args.subtitle,
                    url = args.url,
                    isHaramain = args.isHaramain,
                    onClose = { navController.popBackStack() }
                )
            }
        }
    }
}
