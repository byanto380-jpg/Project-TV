package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.DigitalClockConfig
import com.example.data.model.GridDensity
import com.example.data.model.LocationConfig
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.ScreenSaverTimeout
import com.example.data.model.WallpaperConfig
import com.example.data.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "launcher_preferences"
)

class LauncherPreferences(private val context: Context) {

    private object Keys {
        val GRID_DENSITY = stringPreferencesKey("grid_density")

        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_USE_24H = booleanPreferencesKey("clock_use_24h")
        val CLOCK_SHOW_SECONDS = booleanPreferencesKey("show_clock_seconds")
        val CLOCK_SHOW_TZ_BADGE = booleanPreferencesKey("clock_show_tz_badge")
        val CLOCK_BLINK_COLON = booleanPreferencesKey("clock_blink_colon")
        val CLOCK_TZ_MODE = stringPreferencesKey("clock_tz_mode")

        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val AUTO_PRAYER_ENABLED = booleanPreferencesKey("auto_prayer_enabled")
        val PRAYER_METHOD = stringPreferencesKey("prayer_method")
        val PRAYER_IHTIYAT_MIN = intPreferencesKey("prayer_ihtiyat_min")

        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIM_ALPHA = floatPreferencesKey("wallpaper_dim_alpha")

        val SCREENSAVER_TIMEOUT = stringPreferencesKey("screensaver_timeout")
    }

    val gridDensity: Flow<GridDensity> = context.launcherDataStore.data.map { prefs ->
        GridDensity.fromName(prefs[Keys.GRID_DENSITY])
    }

    val digitalClockConfig: Flow<DigitalClockConfig> = context.launcherDataStore.data.map { prefs ->
        DigitalClockConfig(
            style = ClockStyle.fromName(prefs[Keys.CLOCK_STYLE]),
            use24Hour = prefs[Keys.CLOCK_USE_24H] ?: true,
            showSeconds = prefs[Keys.CLOCK_SHOW_SECONDS] ?: true,
            showTimezoneBadge = prefs[Keys.CLOCK_SHOW_TZ_BADGE] ?: true,
            blinkColon = prefs[Keys.CLOCK_BLINK_COLON] ?: true,
            timeZoneMode = ClockTimeZoneMode.fromName(prefs[Keys.CLOCK_TZ_MODE])
        )
    }

    val locationConfig: Flow<LocationConfig> = context.launcherDataStore.data.map { prefs ->
        LocationConfig(
            cityName = prefs[Keys.CITY_NAME] ?: "Jakarta",
            country = prefs[Keys.COUNTRY_NAME] ?: "Indonesia",
            latitude = prefs[Keys.LATITUDE] ?: -6.2088,
            longitude = prefs[Keys.LONGITUDE] ?: 106.8456,
            timeZoneId = prefs[Keys.TIMEZONE_ID] ?: "Asia/Jakarta",
            autoPrayerEnabled = prefs[Keys.AUTO_PRAYER_ENABLED] ?: true,
            calculationMethod = PrayerCalculationMethod.fromName(prefs[Keys.PRAYER_METHOD]),
            ihtiyatMinutes = prefs[Keys.PRAYER_IHTIYAT_MIN] ?: 2
        )
    }

    val wallpaperConfig: Flow<WallpaperConfig> = context.launcherDataStore.data.map { prefs ->
        WallpaperConfig(
            preset = WallpaperPreset.fromName(prefs[Keys.WALLPAPER_PRESET]),
            customImageUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            dimAlpha = prefs[Keys.WALLPAPER_DIM_ALPHA] ?: 0.45f
        )
    }

    val screenSaverTimeout: Flow<ScreenSaverTimeout> = context.launcherDataStore.data.map { prefs ->
        ScreenSaverTimeout.fromName(prefs[Keys.SCREENSAVER_TIMEOUT])
    }

    suspend fun setGridDensity(density: GridDensity) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.GRID_DENSITY] = density.name
        }
    }

    suspend fun updateDigitalClockConfig(transform: (DigitalClockConfig) -> DigitalClockConfig) {
        context.launcherDataStore.edit { prefs ->
            val current = DigitalClockConfig(
                style = ClockStyle.fromName(prefs[Keys.CLOCK_STYLE]),
                use24Hour = prefs[Keys.CLOCK_USE_24H] ?: true,
                showSeconds = prefs[Keys.CLOCK_SHOW_SECONDS] ?: true,
                showTimezoneBadge = prefs[Keys.CLOCK_SHOW_TZ_BADGE] ?: true,
                blinkColon = prefs[Keys.CLOCK_BLINK_COLON] ?: true,
                timeZoneMode = ClockTimeZoneMode.fromName(prefs[Keys.CLOCK_TZ_MODE])
            )
            val updated = transform(current)
            prefs[Keys.CLOCK_STYLE] = updated.style.name
            prefs[Keys.CLOCK_USE_24H] = updated.use24Hour
            prefs[Keys.CLOCK_SHOW_SECONDS] = updated.showSeconds
            prefs[Keys.CLOCK_SHOW_TZ_BADGE] = updated.showTimezoneBadge
            prefs[Keys.CLOCK_BLINK_COLON] = updated.blinkColon
            prefs[Keys.CLOCK_TZ_MODE] = updated.timeZoneMode.name
        }
    }

    suspend fun setLocationConfig(config: LocationConfig) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = config.cityName
            prefs[Keys.COUNTRY_NAME] = config.country
            prefs[Keys.LATITUDE] = config.latitude
            prefs[Keys.LONGITUDE] = config.longitude
            prefs[Keys.TIMEZONE_ID] = config.timeZoneId
            prefs[Keys.AUTO_PRAYER_ENABLED] = config.autoPrayerEnabled
            prefs[Keys.PRAYER_METHOD] = config.calculationMethod.name
            prefs[Keys.PRAYER_IHTIYAT_MIN] = config.ihtiyatMinutes
        }
    }

    suspend fun setAutoPrayerEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTO_PRAYER_ENABLED] = enabled
        }
    }

    suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_PRESET] = preset.name
        }
    }

    suspend fun setCustomWallpaperUri(uriString: String) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_PRESET] = WallpaperPreset.CUSTOM_PHOTO.name
            prefs[Keys.CUSTOM_WALLPAPER_URI] = uriString
        }
    }

    suspend fun setWallpaperDimAlpha(alpha: Float) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_DIM_ALPHA] = alpha.coerceIn(0.15f, 0.85f)
        }
    }

    suspend fun setScreenSaverTimeout(timeout: ScreenSaverTimeout) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SCREENSAVER_TIMEOUT] = timeout.name
        }
    }
}
