package com.example.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.local.DefaultLauncherData
import com.example.data.local.LauncherDatabase
import com.example.data.local.LauncherPreferences
import com.example.data.model.AppCategory
import com.example.data.model.ChannelCategory
import com.example.data.model.CitySearchResult
import com.example.data.model.DigitalClockConfig
import com.example.data.model.FootballMatch
import com.example.data.model.GridDensity
import com.example.data.model.LocationConfig
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.PrayerTimes
import com.example.data.model.ScreenSaverTimeout
import com.example.data.model.StreamingApp
import com.example.data.model.StreamingIconType
import com.example.data.model.TvChannel
import com.example.data.model.WallpaperConfig
import com.example.data.model.WallpaperPreset
import com.example.data.remote.WeatherAndPrayerService
import com.example.data.remote.WeatherSyncResult
import com.example.util.PrayerCalculatorUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class LauncherRepository(
    private val context: Context,
    private val database: LauncherDatabase,
    private val preferences: LauncherPreferences,
    private val remoteService: WeatherAndPrayerService = WeatherAndPrayerService()
) {
    private val channelDao = database.tvChannelDao()
    private val matchDao = database.footballMatchDao()
    private val prayerDao = database.prayerTimesDao()

    val channels: Flow<List<TvChannel>> = channelDao.observeAll()
    val matches: Flow<List<FootballMatch>> = matchDao.observeAll()
    val prayerTimes: Flow<PrayerTimes> = prayerDao.observe().map {
        it ?: DefaultLauncherData.defaultPrayerTimes
    }
    val gridDensity: Flow<GridDensity> = preferences.gridDensity
    val digitalClockConfig: Flow<DigitalClockConfig> = preferences.digitalClockConfig
    val locationConfig: Flow<LocationConfig> = preferences.locationConfig
    val wallpaperConfig: Flow<WallpaperConfig> = preferences.wallpaperConfig
    val screenSaverTimeout: Flow<ScreenSaverTimeout> = preferences.screenSaverTimeout

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (channelDao.count() == 0) {
                channelDao.insertAll(DefaultLauncherData.defaultChannels)
            }
            if (matchDao.count() == 0) {
                matchDao.insertAll(DefaultLauncherData.defaultMatches)
            }
            val loc = preferences.locationConfig.first()
            if (prayerDao.getOnce() == null) {
                val tz = TimeZone.getTimeZone(loc.timeZoneId)
                val initialTimes = if (loc.autoPrayerEnabled) {
                    PrayerCalculatorUtil.calculate(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        calendar = Calendar.getInstance(tz),
                        timeZone = tz,
                        method = loc.calculationMethod,
                        ihtiyatMinutes = loc.ihtiyatMinutes
                    )
                } else {
                    DefaultLauncherData.defaultPrayerTimes
                }
                prayerDao.upsert(initialTimes)
            }
        }
    }

    suspend fun syncPrayerTimesForLocation(location: LocationConfig): PrayerTimes {
        val computed = remoteService.fetchAutoPrayerTimes(
            latitude = location.latitude,
            longitude = location.longitude,
            timeZoneId = location.timeZoneId,
            method = location.calculationMethod,
            ihtiyatMinutes = location.ihtiyatMinutes
        )
        prayerDao.upsert(computed)
        return computed
    }

    suspend fun fetchWeatherForLocation(location: LocationConfig): WeatherSyncResult {
        return remoteService.fetchWeather(
            latitude = location.latitude,
            longitude = location.longitude,
            locationName = location.cityName
        )
    }

    suspend fun searchCities(query: String): List<CitySearchResult> {
        val remote = runCatching { remoteService.searchCities(query) }.getOrDefault(emptyList())
        if (remote.isNotEmpty()) return remote
        return DefaultLauncherData.cityPresets.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.region.contains(query, ignoreCase = true)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(): LocationConfig? = withContext(Dispatchers.IO) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
        val providers = lm.getProviders(true)
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }
        val found = bestLocation ?: return@withContext null
        val (city, country) = reverseGeocodeCity(found.latitude, found.longitude)
        val currentLoc = preferences.locationConfig.first()
        LocationConfig(
            cityName = city,
            country = country,
            latitude = found.latitude,
            longitude = found.longitude,
            timeZoneId = guessIndonesianOrSystemTimeZone(found.longitude),
            autoPrayerEnabled = true,
            calculationMethod = currentLoc.calculationMethod,
            ihtiyatMinutes = currentLoc.ihtiyatMinutes
        )
    }

    private fun guessIndonesianOrSystemTimeZone(longitude: Double): String {
        return when {
            longitude in 95.0..115.0 -> "Asia/Jakarta"
            longitude in 115.0..126.0 -> "Asia/Makassar"
            longitude in 126.0..141.5 -> "Asia/Jayapura"
            else -> TimeZone.getDefault().id
        }
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocodeCity(lat: Double, lon: Double): Pair<String, String> {
        return runCatching {
            val geocoder = Geocoder(context, Locale.forLanguageTag("id-ID"))
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lon, 1)
            } else {
                geocoder.getFromLocation(lat, lon, 1)
            }
            val addr = addresses?.firstOrNull()
            val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea ?: "Lokasi GPS"
            val country = addr?.countryName ?: "Indonesia"
            city to country
        }.getOrElse {
            String.format(Locale.US, "GPS (%.2f, %.2f)", lat, lon) to "Indonesia"
        }
    }

    suspend fun setLocationConfig(config: LocationConfig) {
        preferences.setLocationConfig(config)
    }

    suspend fun setAutoPrayerEnabled(enabled: Boolean) {
        preferences.setAutoPrayerEnabled(enabled)
    }

    suspend fun updateDigitalClockConfig(transform: (DigitalClockConfig) -> DigitalClockConfig) {
        preferences.updateDigitalClockConfig(transform)
    }

    suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        preferences.setWallpaperPreset(preset)
    }

    suspend fun saveCustomWallpaperFromUri(pickedUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val targetFile = File(context.filesDir, "custom_wallpaper.jpg")
            context.contentResolver.openInputStream(pickedUri)?.use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val localUri = Uri.fromFile(targetFile).toString()
            preferences.setCustomWallpaperUri(localUri)
            localUri
        }.getOrNull()
    }

    suspend fun setWallpaperDimAlpha(alpha: Float) {
        preferences.setWallpaperDimAlpha(alpha)
    }

    suspend fun setScreenSaverTimeout(timeout: ScreenSaverTimeout) {
        preferences.setScreenSaverTimeout(timeout)
    }

    suspend fun addChannel(name: String, category: ChannelCategory, url: String) {
        val subtitle = when {
            category == ChannelCategory.HARAMAIN -> "Live Haramain"
            url.contains(".m3u8", ignoreCase = true) -> "HLS Live TV"
            url.contains("youtube", ignoreCase = true) || url.contains("youtu.be", ignoreCase = true) -> "YouTube Live"
            else -> "Portal Live TV"
        }
        channelDao.insert(
            TvChannel(
                name = name.trim(),
                category = category.name,
                streamUrl = url.trim(),
                subtitle = subtitle,
                sortOrder = 99
            )
        )
    }

    suspend fun deleteChannel(id: Long) {
        channelDao.deleteById(id)
    }

    suspend fun addMatch(
        teams: String,
        scheduleTime: String,
        channelName: String,
        isLive: Boolean,
        streamUrl: String
    ) {
        matchDao.insert(
            FootballMatch(
                teams = teams.trim(),
                scheduleTime = scheduleTime.trim(),
                channelName = channelName.trim().ifEmpty { "TV Live" },
                isLive = isLive,
                streamUrl = streamUrl.trim()
            )
        )
    }

    suspend fun deleteMatch(id: Long) {
        matchDao.deleteById(id)
    }

    suspend fun savePrayerTimes(times: PrayerTimes) {
        prayerDao.upsert(times.copy(id = 1))
    }

    suspend fun setGridDensity(density: GridDensity) {
        preferences.setGridDensity(density)
    }

    suspend fun resetToDefault() {
        withContext(Dispatchers.IO) {
            channelDao.deleteAll()
            matchDao.deleteAll()
            channelDao.insertAll(DefaultLauncherData.defaultChannels)
            matchDao.insertAll(DefaultLauncherData.defaultMatches)
            val defaultLoc = LocationConfig()
            preferences.setLocationConfig(defaultLoc)
            preferences.updateDigitalClockConfig { DigitalClockConfig() }
            preferences.setWallpaperPreset(WallpaperPreset.MIDNIGHT_AURORA)
            preferences.setWallpaperDimAlpha(0.45f)
            preferences.setScreenSaverTimeout(ScreenSaverTimeout.THREE_MIN)
            val tz = TimeZone.getTimeZone(defaultLoc.timeZoneId)
            prayerDao.upsert(
                PrayerCalculatorUtil.calculate(
                    latitude = defaultLoc.latitude,
                    longitude = defaultLoc.longitude,
                    calendar = Calendar.getInstance(tz),
                    timeZone = tz,
                    method = defaultLoc.calculationMethod,
                    ihtiyatMinutes = defaultLoc.ihtiyatMinutes
                )
            )
        }
    }

    suspend fun loadStreamingAndInstalledApps(): List<StreamingApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val curated = DefaultLauncherData.curatedStreamingApps.map { app ->
            val matchedPkg = app.packageCandidates.firstOrNull { pkg ->
                getTvOrMainLaunchIntent(pm, pkg) != null
            }
            app.copy(
                isInstalled = app.isInstalled || matchedPkg != null,
                installedPackage = matchedPkg
            )
        }

        val curatedPackages = curated.flatMap { it.packageCandidates }.toSet()
        val extraTvApps = discoverLeanbackApps(pm, curatedPackages)
        curated + extraTvApps
    }

    suspend fun loadPlayStoreCatalog(): List<PlayStoreCatalogItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        DefaultLauncherData.playStoreCatalog.map { item ->
            val pkgInfo = runCatching { pm.getPackageInfo(item.packageName, 0) }.getOrNull()
            val launchable = getTvOrMainLaunchIntent(pm, item.packageName) != null || pkgInfo != null
            item.copy(
                isInstalled = launchable,
                installedVersion = pkgInfo?.versionName
            )
        }
    }

    fun buildAppLaunchIntent(app: StreamingApp): Intent? {
        val pm = context.packageManager
        val pkg = app.installedPackage ?: app.packageCandidates.firstOrNull {
            getTvOrMainLaunchIntent(pm, it) != null
        }
        if (pkg != null) {
            getTvOrMainLaunchIntent(pm, pkg)?.let { intent ->
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return intent
            }
        }
        return null
    }

    fun buildPackageLaunchIntent(packageName: String): Intent? {
        val pm = context.packageManager
        return getTvOrMainLaunchIntent(pm, packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildPlayStoreDetailsIntent(packageName: String): Intent {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val canHandleMarket = marketIntent.resolveActivity(context.packageManager) != null
        return if (canHandleMarket) {
            marketIntent
        } else {
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName&hl=id")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun buildPlayStoreSearchIntent(query: String): Intent {
        val encoded = Uri.encode(query.trim())
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=$encoded&c=apps")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val canHandleMarket = marketIntent.resolveActivity(context.packageManager) != null
        return if (canHandleMarket) {
            marketIntent
        } else {
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/search?q=$encoded&c=apps&hl=id")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun buildOpenPlayStoreHomeIntent(): Intent {
        val pm = context.packageManager
        getTvOrMainLaunchIntent(pm, "com.android.vending")?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return intent
        }
        return Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps?hl=id")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildAndroidSystemSettingsIntent(): Intent {
        return Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun getTvOrMainLaunchIntent(pm: PackageManager, packageName: String): Intent? {
        return pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
    }

    @Suppress("DEPRECATION")
    private fun discoverLeanbackApps(
        pm: PackageManager,
        excludedPackages: Set<String>
    ): List<StreamingApp> {
        val selfPkg = context.packageName
        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(leanbackIntent, 0)
        return resolved
            .asSequence()
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == selfPkg || pkg in excludedPackages) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val appInfo = info.activityInfo?.applicationInfo
                val detectedCategory = classifyDiscoveredApp(pkg, label, appInfo)
                val (bgHex, iconType) = when (detectedCategory) {
                    AppCategory.GAMES -> 0xFF14532D to StreamingIconType.GAME
                    AppCategory.SYSTEM -> 0xFF1E293B to StreamingIconType.SYSTEM_OS
                    AppCategory.TOOLS -> 0xFF1E3A8A to StreamingIconType.TOOL
                    else -> 0xFF1E293B to StreamingIconType.ANDROID_APP
                }
                StreamingApp(
                    id = "pkg_$pkg",
                    name = label,
                    subtitle = "Aplikasi ${detectedCategory.label}",
                    packageCandidates = listOf(pkg),
                    webUrl = "",
                    containerColorHex = bgHex,
                    contentColorHex = 0xFFF8FAFC,
                    iconType = iconType,
                    category = detectedCategory,
                    isInstalled = true,
                    installedPackage = pkg
                )
            }
            .distinctBy { it.id }
            .take(12)
            .toList()
    }

    @Suppress("DEPRECATION")
    private fun classifyDiscoveredApp(
        packageName: String,
        label: String,
        appInfo: ApplicationInfo?
    ): AppCategory {
        if (appInfo != null) {
            if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
                return AppCategory.GAMES
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                when (appInfo.category) {
                    ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                    ApplicationInfo.CATEGORY_VIDEO,
                    ApplicationInfo.CATEGORY_AUDIO -> return AppCategory.ENTERTAINMENT
                    ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.TOOLS
                }
            }
            if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                (packageName.contains("settings", ignoreCase = true) ||
                    label.contains("setting", ignoreCase = true) ||
                    label.contains("setelan", ignoreCase = true))
            ) {
                return AppCategory.SYSTEM
            }
        }
        val lower = "$packageName $label".lowercase()
        return when {
            lower.contains("game") || lower.contains("arcade") -> AppCategory.GAMES
            lower.contains("setting") || lower.contains("system") || lower.contains("updater") -> AppCategory.SYSTEM
            lower.contains("browser") || lower.contains("file") || lower.contains("explorer") ||
                lower.contains("player") || lower.contains("vlc") || lower.contains("speed") -> AppCategory.TOOLS
            else -> AppCategory.ENTERTAINMENT
        }
    }
}
