package com.example.ui.viewmodel

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DefaultLauncherData
import com.example.data.model.AppCategory
import com.example.data.model.AppSystemAction
import com.example.data.model.ChannelCategory
import com.example.data.model.CitySearchResult
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.DigitalClockConfig
import com.example.data.model.FootballMatch
import com.example.data.model.GridDensity
import com.example.data.model.HomeFilter
import com.example.data.model.LocationConfig
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerTimes
import com.example.data.model.ScreenSaverTimeout
import com.example.data.model.StreamingApp
import com.example.data.model.TvChannel
import com.example.data.model.WallpaperConfig
import com.example.data.model.WallpaperPreset
import com.example.data.model.WeatherInfo
import com.example.data.repository.LauncherRepository
import com.example.util.CategoryFocusState
import com.example.util.ClockParts
import com.example.util.FocusMemoryEntry
import com.example.util.HijriDateUtil
import com.example.util.LauncherSearchResults
import com.example.util.LauncherSearchUtil
import com.example.util.NextPrayerInfo
import com.example.util.PrayerCalculatorUtil
import com.example.util.PrayerScheduleUtil
import com.example.util.UrlValidator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class LauncherUiState(
    val isLoading: Boolean = true,
    val channels: List<TvChannel> = emptyList(),
    val matches: List<FootballMatch> = emptyList(),
    val prayerTimes: PrayerTimes = DefaultLauncherData.defaultPrayerTimes,
    val apps: List<StreamingApp> = emptyList(),
    val playStoreCatalog: List<PlayStoreCatalogItem> = emptyList(),
    val gridDensity: GridDensity = GridDensity.COMFORTABLE,
    val clockConfig: DigitalClockConfig = DigitalClockConfig(),
    val clockParts: ClockParts = ClockParts("00", "00", "00", null, "00:00:00", "WIB"),
    val isColonVisible: Boolean = true,
    val selectedFilter: HomeFilter = HomeFilter.ALL,
    val selectedAppCategory: AppCategory = AppCategory.ALL,
    val locationConfig: LocationConfig = LocationConfig(),
    val locationTimeZoneLabel: String = "WIB",
    val citySearchResults: List<CitySearchResult> = DefaultLauncherData.cityPresets,
    val isSearchingCities: Boolean = false,
    val weatherInfo: WeatherInfo = WeatherInfo(),
    val wallpaperConfig: WallpaperConfig = WallpaperConfig(),
    val screenSaverTimeout: ScreenSaverTimeout = ScreenSaverTimeout.THREE_MIN,
    val clockText: String = "00:00",
    val gregorianDate: String = "",
    val hijriDate: String = "",
    val nextPrayer: NextPrayerInfo = NextPrayerInfo("Subuh", "04:12", "", "00:00:00"),
    val searchQuery: String = "",
    val searchResults: LauncherSearchResults = LauncherSearchResults(),
    val focusMemory: CategoryFocusState = CategoryFocusState(),
    val hasInitializedHomeFocus: Boolean = false,
    val statusMessage: String? = null
)

sealed interface LauncherEffect {
    data class OpenPlayer(
        val title: String,
        val subtitle: String,
        val url: String,
        val isHaramain: Boolean = false
    ) : LauncherEffect

    data class StartExternalActivity(val intent: Intent) : LauncherEffect
}

class LauncherViewModel(
    private val repository: LauncherRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(HomeFilter.ALL)
    private val _selectedAppCategory = MutableStateFlow(AppCategory.ALL)
    private val _apps = MutableStateFlow<List<StreamingApp>>(DefaultLauncherData.curatedStreamingApps)
    private val _playStoreCatalog = MutableStateFlow<List<PlayStoreCatalogItem>>(DefaultLauncherData.playStoreCatalog)
    private val _weatherInfo = MutableStateFlow(WeatherInfo(isLoading = true))
    private val _citySearchResults = MutableStateFlow(DefaultLauncherData.cityPresets)
    private val _isSearchingCities = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _focusMemory = MutableStateFlow(CategoryFocusState())
    private val _hasInitializedHomeFocus = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val _effects = MutableSharedFlow<LauncherEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<LauncherEffect> = _effects.asSharedFlow()

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    private data class CorePrefs(
        val density: GridDensity,
        val clockConfig: DigitalClockConfig,
        val location: LocationConfig,
        val wallpaper: WallpaperConfig,
        val screenSaverTimeout: ScreenSaverTimeout
    )

    private val corePrefsFlow = combine(
        repository.gridDensity,
        repository.digitalClockConfig,
        repository.locationConfig,
        repository.wallpaperConfig,
        repository.screenSaverTimeout
    ) { density, clockConfig, location, wallpaper, timeout ->
        CorePrefs(density, clockConfig, location, wallpaper, timeout)
    }

    private data class DynamicExtras(
        val filter: HomeFilter,
        val appCategory: AppCategory,
        val apps: List<StreamingApp>,
        val catalog: List<PlayStoreCatalogItem>,
        val weather: WeatherInfo,
        val status: String?
    )

    private val dynamicExtrasFlow = combine(
        combine(_selectedFilter, _selectedAppCategory) { filter, category -> filter to category },
        _apps,
        _playStoreCatalog,
        _weatherInfo,
        _statusMessage
    ) { filterAndCat, apps, catalog, weather, status ->
        DynamicExtras(filterAndCat.first, filterAndCat.second, apps, catalog, weather, status)
    }

    private data class FocusAndSearchState(
        val cities: List<CitySearchResult>,
        val isSearchingCities: Boolean,
        val launcherQuery: String,
        val focusMemory: CategoryFocusState,
        val hasInitializedHomeFocus: Boolean
    )

    private val searchStateFlow = combine(
        _citySearchResults,
        _isSearchingCities,
        _searchQuery,
        _focusMemory,
        _hasInitializedHomeFocus
    ) { cities, searching, launcherQuery, focusMem, hasInitFocus ->
        FocusAndSearchState(cities, searching, launcherQuery, focusMem, hasInitFocus)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        combine(repository.channels, repository.matches, repository.prayerTimes) { ch, ma, pr ->
            Triple(ch, ma, pr)
        },
        tickerFlow,
        corePrefsFlow,
        dynamicExtrasFlow,
        searchStateFlow
    ) { roomData, nowMillis, prefs, extras, search ->
        val (channels, matches, prayers) = roomData

        val clockTz = HijriDateUtil.resolveTimeZone(prefs.clockConfig, prefs.location)
        val clockCalendar = Calendar.getInstance(clockTz).apply { timeInMillis = nowMillis }
        val clockParts = HijriDateUtil.formatClockParts(clockCalendar, prefs.clockConfig, clockTz)
        val isColonVisible = !prefs.clockConfig.blinkColon || ((nowMillis / 1_000L) % 2L == 0L)

        val prayerTz = TimeZone.getTimeZone(prefs.location.timeZoneId)
        val prayerCalendar = Calendar.getInstance(prayerTz).apply { timeInMillis = nowMillis }

        val activeQuery = search.launcherQuery
        val launcherResults = LauncherSearchUtil.search(
            query = activeQuery,
            apps = extras.apps,
            channels = channels,
            matches = matches,
            playStoreCatalog = extras.catalog
        )

        LauncherUiState(
            isLoading = false,
            channels = channels,
            matches = matches,
            prayerTimes = prayers,
            apps = extras.apps,
            playStoreCatalog = extras.catalog,
            gridDensity = prefs.density,
            clockConfig = prefs.clockConfig,
            clockParts = clockParts,
            isColonVisible = isColonVisible,
            selectedFilter = extras.filter,
            selectedAppCategory = extras.appCategory,
            locationConfig = prefs.location,
            locationTimeZoneLabel = HijriDateUtil.shortTimeZoneLabel(prayerTz),
            citySearchResults = search.cities,
            isSearchingCities = search.isSearchingCities,
            weatherInfo = extras.weather,
            wallpaperConfig = prefs.wallpaper,
            screenSaverTimeout = prefs.screenSaverTimeout,
            clockText = clockParts.formattedFull,
            gregorianDate = HijriDateUtil.formatGregorianDate(clockCalendar),
            hijriDate = HijriDateUtil.formatHijriDate(nowMillis),
            nextPrayer = PrayerScheduleUtil.findNextPrayer(prayers, prayerCalendar),
            searchQuery = activeQuery,
            searchResults = launcherResults,
            focusMemory = search.focusMemory,
            hasInitializedHomeFocus = search.hasInitializedHomeFocus,
            statusMessage = extras.status
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LauncherUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _apps.value = repository.loadStreamingAndInstalledApps()
            _playStoreCatalog.value = repository.loadPlayStoreCatalog()
            val location = repository.locationConfig.first()
            syncLocationServices(location, syncPrayer = location.autoPrayerEnabled)
        }
    }

    fun selectFilter(filter: HomeFilter) {
        _selectedFilter.value = filter
    }

    fun selectAppCategory(category: AppCategory) {
        _selectedAppCategory.value = category
    }

    fun recordFocus(
        contextKey: String,
        entry: FocusMemoryEntry,
        shelfKey: String? = null
    ) {
        _focusMemory.value = _focusMemory.value.record(
            contextKey = contextKey,
            entry = entry,
            additionalContextKey = shelfKey
        )
    }

    fun markHomeFocusInitialized() {
        _hasInitializedHomeFocus.value = true
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun applyVoiceSearchQuery(spokenText: String) {
        val clean = spokenText.trim()
        _searchQuery.value = clean
        if (clean.isNotEmpty()) {
            val keywords = LauncherSearchUtil.extractSearchKeywords(clean)
            postStatus("Pencarian suara: \"$keywords\"")
        }
    }

    fun clearSearchQuery() {
        _searchQuery.value = ""
    }

    fun refreshWeatherAndPrayer() {
        viewModelScope.launch {
            val loc = uiState.value.locationConfig
            syncLocationServices(loc, syncPrayer = loc.autoPrayerEnabled)
            postStatus("Cuaca & jadwal adzan untuk ${loc.cityName} diperbarui")
        }
    }

    fun searchCities(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            _citySearchResults.value = DefaultLauncherData.cityPresets
            return
        }
        viewModelScope.launch {
            _isSearchingCities.value = true
            _citySearchResults.value = repository.searchCities(clean)
            _isSearchingCities.value = false
        }
    }

    fun selectCity(city: CitySearchResult) {
        viewModelScope.launch {
            val current = repository.locationConfig.first()
            val updated = current.copy(
                cityName = city.name,
                country = city.country,
                latitude = city.latitude,
                longitude = city.longitude,
                timeZoneId = city.timeZoneId.ifBlank { current.timeZoneId },
                autoPrayerEnabled = true
            )
            repository.setLocationConfig(updated)
            saveOfflinePrayerEstimate(updated)
            syncLocationServices(updated, syncPrayer = true)
            val tzLabel = HijriDateUtil.shortTimeZoneLabel(TimeZone.getTimeZone(updated.timeZoneId))
            postStatus("Lokasi: ${city.name} ($tzLabel). Jadwal shalat & cuaca disesuaikan.")
        }
    }

    fun detectAndApplyGpsLocation() {
        viewModelScope.launch {
            postStatus("Mendeteksi lokasi perangkat...")
            val detected = repository.detectCurrentLocation()
            if (detected != null) {
                repository.setLocationConfig(detected)
                saveOfflinePrayerEstimate(detected)
                syncLocationServices(detected, syncPrayer = true)
                postStatus("Lokasi GPS terdeteksi: ${detected.cityName}")
            } else {
                postStatus("Lokasi GPS belum tersedia. Pilih kota dari daftar di bawah.")
            }
        }
    }

    fun setAutoPrayerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoPrayerEnabled(enabled)
            if (enabled) {
                val loc = repository.locationConfig.first().copy(autoPrayerEnabled = true)
                saveOfflinePrayerEstimate(loc)
                syncLocationServices(loc, syncPrayer = true)
                postStatus("Jadwal shalat otomatis aktif untuk ${loc.cityName}")
            } else {
                postStatus("Mode jadwal shalat manual aktif")
            }
        }
    }

    fun setPrayerCalculationMethod(method: PrayerCalculationMethod) {
        viewModelScope.launch {
            val updated = repository.locationConfig.first().copy(
                calculationMethod = method,
                autoPrayerEnabled = true
            )
            repository.setLocationConfig(updated)
            saveOfflinePrayerEstimate(updated)
            syncLocationServices(updated, syncPrayer = true)
            postStatus("Metode hisab diubah ke ${method.label}")
        }
    }

    fun setPrayerIhtiyatMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(-5, 5)
        viewModelScope.launch {
            val updated = repository.locationConfig.first().copy(
                ihtiyatMinutes = clamped,
                autoPrayerEnabled = true
            )
            repository.setLocationConfig(updated)
            saveOfflinePrayerEstimate(updated)
            syncLocationServices(updated, syncPrayer = true)
            val sign = if (clamped >= 0) "+$clamped" else "$clamped"
            postStatus("Koreksi ihtiyat shalat: $sign menit")
        }
    }

    private suspend fun saveOfflinePrayerEstimate(location: LocationConfig) {
        val tz = TimeZone.getTimeZone(location.timeZoneId)
        val offlineEstimate = PrayerCalculatorUtil.calculate(
            latitude = location.latitude,
            longitude = location.longitude,
            calendar = Calendar.getInstance(tz),
            timeZone = tz,
            method = location.calculationMethod,
            ihtiyatMinutes = location.ihtiyatMinutes
        )
        repository.savePrayerTimes(offlineEstimate)
    }

    private suspend fun syncLocationServices(location: LocationConfig, syncPrayer: Boolean) {
        _weatherInfo.value = _weatherInfo.value.copy(
            isLoading = true,
            locationName = location.cityName,
            errorMessage = null
        )

        var activeLocation = location
        if (syncPrayer) {
            runCatching {
                repository.syncPrayerTimesForLocation(activeLocation)
            }
        }

        runCatching {
            repository.fetchWeatherForLocation(activeLocation)
        }.onSuccess { result ->
            _weatherInfo.value = result.weatherInfo
            val resolvedTz = result.resolvedTimeZoneId
            if (!resolvedTz.isNullOrBlank() && resolvedTz != activeLocation.timeZoneId) {
                activeLocation = activeLocation.copy(timeZoneId = resolvedTz)
                repository.setLocationConfig(activeLocation)
                if (syncPrayer && activeLocation.autoPrayerEnabled) {
                    saveOfflinePrayerEstimate(activeLocation)
                    runCatching { repository.syncPrayerTimesForLocation(activeLocation) }
                }
            }
        }.onFailure { err ->
            _weatherInfo.value = _weatherInfo.value.copy(
                isLoading = false,
                isLiveSynced = false,
                locationName = activeLocation.cityName,
                errorMessage = err.localizedMessage ?: "Cuaca offline"
            )
        }
    }

    fun setClockStyle(style: ClockStyle) {
        viewModelScope.launch {
            repository.updateDigitalClockConfig { it.copy(style = style) }
            postStatus("Gaya jam diubah ke ${style.label}")
        }
    }

    fun setClockUse24Hour(use24Hour: Boolean) {
        viewModelScope.launch {
            repository.updateDigitalClockConfig { it.copy(use24Hour = use24Hour) }
            postStatus(if (use24Hour) "Format jam 24 Jam" else "Format jam 12 Jam (AM/PM)")
        }
    }

    fun setClockShowSeconds(showSeconds: Boolean) {
        viewModelScope.launch {
            repository.updateDigitalClockConfig { it.copy(showSeconds = showSeconds) }
        }
    }

    fun setClockBlinkColon(blink: Boolean) {
        viewModelScope.launch {
            repository.updateDigitalClockConfig { it.copy(blinkColon = blink) }
        }
    }

    fun setClockShowTimezoneBadge(showBadge: Boolean) {
        viewModelScope.launch {
            repository.updateDigitalClockConfig { it.copy(showTimezoneBadge = showBadge) }
        }
    }

    fun setClockTimeZoneMode(mode: ClockTimeZoneMode) {
        viewModelScope.launch {
            repository.updateDigitalClockConfig { it.copy(timeZoneMode = mode) }
            postStatus("Zona waktu jam: ${mode.label}")
        }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch {
            repository.setWallpaperPreset(preset)
            postStatus("Wallpaper diubah ke ${preset.label}")
        }
    }

    fun cycleWallpaperPreset() {
        val presets = WallpaperPreset.entries.filter { it != WallpaperPreset.CUSTOM_PHOTO }
        val current = uiState.value.wallpaperConfig.preset
        val currentIndex = presets.indexOf(current)
        val next = presets[(currentIndex + 1) % presets.size]
        setWallpaperPreset(next)
    }

    fun saveCustomWallpaperUri(uri: Uri) {
        viewModelScope.launch {
            val saved = repository.saveCustomWallpaperFromUri(uri)
            if (saved != null) {
                postStatus("Wallpaper foto galeri diterapkan")
            } else {
                postStatus("Gagal membaca gambar yang dipilih")
            }
        }
    }

    fun setWallpaperDimAlpha(alpha: Float) {
        viewModelScope.launch {
            repository.setWallpaperDimAlpha(alpha)
        }
    }

    fun setScreenSaverTimeout(timeout: ScreenSaverTimeout) {
        viewModelScope.launch {
            repository.setScreenSaverTimeout(timeout)
            postStatus("Timer Screen Saver: ${timeout.label}")
        }
    }

    fun refreshPlayStoreCatalog() {
        viewModelScope.launch {
            _apps.value = repository.loadStreamingAndInstalledApps()
            _playStoreCatalog.value = repository.loadPlayStoreCatalog()
        }
    }

    fun openPlayStoreHome() {
        viewModelScope.launch {
            _effects.emit(LauncherEffect.StartExternalActivity(repository.buildOpenPlayStoreHomeIntent()))
        }
    }

    fun checkPlayStoreLatestVersion() {
        viewModelScope.launch {
            _effects.emit(
                LauncherEffect.StartExternalActivity(
                    repository.buildPlayStoreDetailsIntent("com.android.vending")
                )
            )
        }
    }

    fun openPlayStoreItem(item: PlayStoreCatalogItem) {
        viewModelScope.launch {
            val launchIntent = if (item.isInstalled) {
                repository.buildPackageLaunchIntent(item.packageName)
            } else {
                null
            }
            if (launchIntent != null) {
                postStatus("Membuka ${item.name}...")
                _effects.emit(LauncherEffect.StartExternalActivity(launchIntent))
            } else {
                postStatus("Membuka ${item.name} di Play Store...")
                _effects.emit(
                    LauncherEffect.StartExternalActivity(
                        repository.buildPlayStoreDetailsIntent(item.packageName)
                    )
                )
            }
        }
    }

    fun openPlayStorePageOnly(packageName: String, appName: String) {
        viewModelScope.launch {
            postStatus("Membuka halaman Play Store $appName...")
            _effects.emit(
                LauncherEffect.StartExternalActivity(
                    repository.buildPlayStoreDetailsIntent(packageName)
                )
            )
        }
    }

    fun searchPlayStore(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            postStatus("Masukkan nama aplikasi yang ingin dicari di Play Store")
            return
        }
        viewModelScope.launch {
            _effects.emit(
                LauncherEffect.StartExternalActivity(
                    repository.buildPlayStoreSearchIntent(clean)
                )
            )
        }
    }

    fun openChannel(channel: TvChannel) {
        if (!UrlValidator.isValidHttpUrl(channel.streamUrl)) {
            postStatus("URL channel ${channel.name} tidak valid")
            return
        }
        viewModelScope.launch {
            _effects.emit(
                LauncherEffect.OpenPlayer(
                    title = channel.name,
                    subtitle = "${channel.categoryEnum.label} • ${channel.subtitle}",
                    url = channel.streamUrl,
                    isHaramain = channel.isHaramain
                )
            )
        }
    }

    fun openMatch(match: FootballMatch) {
        val candidateUrl = match.streamUrl.trim()
        if (UrlValidator.isValidHttpUrl(candidateUrl)) {
            viewModelScope.launch {
                _effects.emit(
                    LauncherEffect.OpenPlayer(
                        title = match.teams,
                        subtitle = "${match.scheduleTime} • ${match.channelName}",
                        url = candidateUrl,
                        isHaramain = false
                    )
                )
            }
            return
        }

        val matchingChannel = uiState.value.channels.firstOrNull { ch ->
            ch.name.contains(match.channelName, ignoreCase = true) ||
                match.channelName.contains(ch.name, ignoreCase = true)
        }
        if (matchingChannel != null && UrlValidator.isValidHttpUrl(matchingChannel.streamUrl)) {
            openChannel(matchingChannel)
        } else {
            postStatus("Jadwal: ${match.teams} (${match.scheduleTime} di ${match.channelName})")
        }
    }

    fun launchStreamingApp(app: StreamingApp) {
        if (app.systemAction == AppSystemAction.OPEN_ANDROID_SETTINGS) {
            val intent = repository.buildAppLaunchIntent(app)
                ?: repository.buildAndroidSystemSettingsIntent()
            postStatus("Membuka ${app.name}...")
            viewModelScope.launch {
                _effects.emit(LauncherEffect.StartExternalActivity(intent))
            }
            return
        }

        val launchIntent = repository.buildAppLaunchIntent(app)
        if (launchIntent != null) {
            postStatus("Membuka ${app.name}...")
            viewModelScope.launch {
                _effects.emit(LauncherEffect.StartExternalActivity(launchIntent))
            }
            return
        }

        if (UrlValidator.isValidHttpUrl(app.webUrl)) {
            viewModelScope.launch {
                _effects.emit(
                    LauncherEffect.OpenPlayer(
                        title = app.name,
                        subtitle = "${app.subtitle} • Mode Web TV",
                        url = app.webUrl,
                        isHaramain = false
                    )
                )
            }
        } else {
            postStatus("Aplikasi ${app.name} tidak terpasang di perangkat")
        }
    }

    fun addChannel(name: String, category: ChannelCategory, rawUrl: String): Boolean {
        val cleanName = name.trim()
        val cleanUrl = rawUrl.trim()
        if (cleanName.isEmpty() || cleanUrl.isEmpty()) {
            postStatus("Nama channel dan URL wajib diisi")
            return false
        }
        if (!UrlValidator.isValidHttpUrl(cleanUrl)) {
            postStatus("URL tidak valid. Harus diawali http:// atau https://")
            return false
        }
        viewModelScope.launch {
            repository.addChannel(cleanName, category, cleanUrl)
            postStatus("Channel '$cleanName' berhasil ditambahkan")
        }
        return true
    }

    fun deleteChannel(channel: TvChannel) {
        viewModelScope.launch {
            repository.deleteChannel(channel.id)
            postStatus("Channel '${channel.name}' dihapus")
        }
    }

    fun addMatch(
        teams: String,
        scheduleTime: String,
        channelName: String,
        isLive: Boolean,
        streamUrl: String
    ): Boolean {
        val cleanTeams = teams.trim()
        val cleanTime = scheduleTime.trim()
        val cleanChannel = channelName.trim()
        val cleanUrl = streamUrl.trim()

        if (cleanTeams.isEmpty() || cleanTime.isEmpty()) {
            postStatus("Nama pertandingan dan jam tayang wajib diisi")
            return false
        }
        if (cleanUrl.isNotEmpty() && !UrlValidator.isValidHttpUrl(cleanUrl)) {
            postStatus("URL stream pertandingan tidak valid")
            return false
        }
        viewModelScope.launch {
            repository.addMatch(cleanTeams, cleanTime, cleanChannel, isLive, cleanUrl)
            postStatus("Jadwal '$cleanTeams' ditambahkan")
        }
        return true
    }

    fun deleteMatch(match: FootballMatch) {
        viewModelScope.launch {
            repository.deleteMatch(match.id)
            postStatus("Jadwal '${match.teams}' dihapus")
        }
    }

    fun savePrayerTimes(
        subuh: String,
        dzuhur: String,
        ashar: String,
        maghrib: String,
        isya: String
    ): Boolean {
        val inputs = listOf(
            "Subuh" to subuh.trim(),
            "Dzuhur" to dzuhur.trim(),
            "Ashar" to ashar.trim(),
            "Maghrib" to maghrib.trim(),
            "Isya" to isya.trim()
        )
        val invalid = inputs.firstOrNull { !PrayerScheduleUtil.isValidTimeHHMM(it.second) }
        if (invalid != null) {
            postStatus("Format waktu ${invalid.first} salah. Gunakan HH:MM (contoh 04:12)")
            return false
        }
        viewModelScope.launch {
            repository.setAutoPrayerEnabled(false)
            repository.savePrayerTimes(
                PrayerTimes(
                    id = 1,
                    subuh = inputs[0].second,
                    dzuhur = inputs[1].second,
                    ashar = inputs[2].second,
                    maghrib = inputs[3].second,
                    isya = inputs[4].second
                )
            )
            postStatus("Jadwal adzan manual berhasil disimpan")
        }
        return true
    }

    fun setGridDensity(density: GridDensity) {
        viewModelScope.launch {
            repository.setGridDensity(density)
            postStatus("Ukuran grid diubah ke ${density.label}")
        }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            repository.resetToDefault()
            val defaultLoc = LocationConfig()
            syncLocationServices(defaultLoc, syncPrayer = true)
            postStatus("Seluruh setelan dikembalikan ke default")
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun postStatus(message: String) {
        _statusMessage.value = message
    }
}

class LauncherViewModelFactory(
    private val repository: LauncherRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LauncherViewModel::class.java)) {
            return LauncherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
