package com.example.data.model

data class LocationConfig(
    val cityName: String = "Jakarta",
    val country: String = "Indonesia",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val timeZoneId: String = "Asia/Jakarta",
    val autoPrayerEnabled: Boolean = true,
    val calculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.KEMENAG_RI,
    val ihtiyatMinutes: Int = 2
)

data class CitySearchResult(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String = "Asia/Jakarta"
) {
    val displayLabel: String
        get() = listOf(name, region, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
}

enum class WeatherConditionType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    THUNDERSTORM
}

data class DailyWeatherForecast(
    val dayLabel: String,
    val condition: WeatherConditionType,
    val conditionLabel: String,
    val tempMaxC: Int,
    val tempMinC: Int
)

data class WeatherInfo(
    val temperatureC: Int = 29,
    val apparentTempC: Int = 32,
    val humidityPercent: Int = 74,
    val windSpeedKmh: Int = 11,
    val condition: WeatherConditionType = WeatherConditionType.PARTLY_CLOUDY,
    val conditionLabel: String = "Cerah Berawan",
    val isDay: Boolean = true,
    val locationName: String = "Jakarta",
    val dailyForecasts: List<DailyWeatherForecast> = emptyList(),
    val isLoading: Boolean = false,
    val isLiveSynced: Boolean = false,
    val errorMessage: String? = null
)
