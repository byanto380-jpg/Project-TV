package com.example.data.remote

import com.example.data.model.CitySearchResult
import com.example.data.model.DailyWeatherForecast
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerTimes
import com.example.data.model.WeatherConditionType
import com.example.data.model.WeatherInfo
import com.example.util.PrayerCalculatorUtil
import com.example.util.PrayerScheduleUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class WeatherSyncResult(
    val weatherInfo: WeatherInfo,
    val resolvedTimeZoneId: String?
)

class WeatherAndPrayerService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetchWeather(
        latitude: Double,
        longitude: Double,
        locationName: String
    ): WeatherSyncResult = withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&forecast_days=4&timezone=auto"

        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Weather HTTP ${response.code}")
            }
            val body = response.body?.string().orEmpty()
            val json = JSONObject(body)
            val resolvedTz = json.optString("timezone").takeIf { it.isNotBlank() }
            val current = json.getJSONObject("current")
            val tempC = kotlin.math.round(current.optDouble("temperature_2m", 28.0)).toInt()
            val apparentC = kotlin.math.round(current.optDouble("apparent_temperature", tempC.toDouble())).toInt()
            val humidity = current.optInt("relative_humidity_2m", 70)
            val wind = kotlin.math.round(current.optDouble("wind_speed_10m", 10.0)).toInt()
            val isDay = current.optInt("is_day", 1) == 1
            val wmoCode = current.optInt("weather_code", 1)
            val (condition, label) = mapWmoCode(wmoCode, isDay)

            val dailyList = mutableListOf<DailyWeatherForecast>()
            val dailyObj = json.optJSONObject("daily")
            if (dailyObj != null) {
                val dates = dailyObj.optJSONArray("time")
                val codes = dailyObj.optJSONArray("weather_code")
                val maxArr = dailyObj.optJSONArray("temperature_2m_max")
                val minArr = dailyObj.optJSONArray("temperature_2m_min")
                val count = dates?.length() ?: 0
                val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val outFmt = SimpleDateFormat("EEE, d MMM", Locale.forLanguageTag("id-ID"))

                for (i in 0 until count.coerceAtMost(4)) {
                    val dateStr = dates?.optString(i).orEmpty()
                    val dayLabel = when (i) {
                        0 -> "Hari Ini"
                        1 -> "Besok"
                        else -> runCatching {
                            inFmt.parse(dateStr)?.let { outFmt.format(it) }
                        }.getOrNull() ?: dateStr
                    }
                    val dCode = codes?.optInt(i, 1) ?: 1
                    val (dCond, dLabel) = mapWmoCode(dCode, isDay = true)
                    val maxT = kotlin.math.round(maxArr?.optDouble(i, 30.0) ?: 30.0).toInt()
                    val minT = kotlin.math.round(minArr?.optDouble(i, 24.0) ?: 24.0).toInt()
                    dailyList.add(
                        DailyWeatherForecast(
                            dayLabel = dayLabel,
                            condition = dCond,
                            conditionLabel = dLabel,
                            tempMaxC = maxT,
                            tempMinC = minT
                        )
                    )
                }
            }

            WeatherSyncResult(
                weatherInfo = WeatherInfo(
                    temperatureC = tempC,
                    apparentTempC = apparentC,
                    humidityPercent = humidity,
                    windSpeedKmh = wind,
                    condition = condition,
                    conditionLabel = label,
                    isDay = isDay,
                    locationName = locationName,
                    dailyForecasts = dailyList,
                    isLoading = false,
                    isLiveSynced = true,
                    errorMessage = null
                ),
                resolvedTimeZoneId = resolvedTz
            )
        }
    }

    suspend fun searchCities(query: String): List<CitySearchResult> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=8&language=id&format=json"
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext emptyList()
            val json = JSONObject(response.body?.string().orEmpty())
            val results = json.optJSONArray("results") ?: return@withContext emptyList()
            val list = mutableListOf<CitySearchResult>()
            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val tz = item.optString("timezone").ifBlank { "Asia/Jakarta" }
                list.add(
                    CitySearchResult(
                        name = item.optString("name"),
                        region = item.optString("admin1"),
                        country = item.optString("country"),
                        latitude = item.optDouble("latitude"),
                        longitude = item.optDouble("longitude"),
                        timeZoneId = tz
                    )
                )
            }
            list
        }
    }

    suspend fun fetchAutoPrayerTimes(
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: PrayerCalculationMethod,
        ihtiyatMinutes: Int
    ): PrayerTimes = withContext(Dispatchers.IO) {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val fallback = PrayerCalculatorUtil.calculate(
            latitude = latitude,
            longitude = longitude,
            calendar = Calendar.getInstance(tz),
            timeZone = tz,
            method = method,
            ihtiyatMinutes = ihtiyatMinutes
        )

        runCatching {
            val timestampSec = System.currentTimeMillis() / 1000L
            val encodedTz = URLEncoder.encode(timeZoneId, "UTF-8")
            val url = "https://api.aladhan.com/v1/timings/$timestampSec" +
                "?latitude=$latitude&longitude=$longitude&method=${method.aladhanId}&timezonestring=$encodedTz"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("AlAdhan HTTP ${response.code}")
                }
                val json = JSONObject(response.body?.string().orEmpty())
                val timings = json.getJSONObject("data").getJSONObject("timings")
                fun parseAndShift(key: String, fallbackVal: String): String {
                    val raw = timings.optString(key, "").substringBefore(" ").trim()
                    return if (PrayerScheduleUtil.isValidTimeHHMM(raw)) {
                        PrayerScheduleUtil.shiftTimeMinutes(raw, ihtiyatMinutes)
                    } else {
                        fallbackVal
                    }
                }

                PrayerTimes(
                    id = 1,
                    subuh = parseAndShift("Fajr", fallback.subuh),
                    dzuhur = parseAndShift("Dhuhr", fallback.dzuhur),
                    ashar = parseAndShift("Asr", fallback.ashar),
                    maghrib = parseAndShift("Maghrib", fallback.maghrib),
                    isya = parseAndShift("Isha", fallback.isya)
                )
            }
        }.getOrElse { fallback }
    }

    private fun mapWmoCode(code: Int, isDay: Boolean): Pair<WeatherConditionType, String> {
        return when (code) {
            0 -> (if (isDay) WeatherConditionType.CLEAR_DAY else WeatherConditionType.CLEAR_NIGHT) to
                if (isDay) "Cerah" else "Cerah Malam"
            1, 2 -> WeatherConditionType.PARTLY_CLOUDY to "Cerah Berawan"
            3 -> WeatherConditionType.CLOUDY to "Mendung"
            45, 48 -> WeatherConditionType.FOG to "Berkabut"
            51, 53, 55, 56, 57 -> WeatherConditionType.RAIN to "Gerimis"
            61, 63, 65, 66, 67, 80, 81, 82 -> WeatherConditionType.RAIN to "Hujan"
            95, 96, 99 -> WeatherConditionType.THUNDERSTORM to "Badai Petir"
            else -> WeatherConditionType.PARTLY_CLOUDY to "Berawan"
        }
    }
}
