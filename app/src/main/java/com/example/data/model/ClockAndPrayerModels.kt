package com.example.data.model

enum class ClockStyle(val label: String, val description: String) {
    MODERN("Modern", "Tegas & presisi dengan aksen biru langit"),
    NEON("Neon Glow", "Efek pendar futuristik untuk layar TV"),
    FLIP("Flip Retro", "Kotak angka klasik bergaya jam meja pintar"),
    MINIMAL("Minimalis", "Tipis, bersih & tenang");

    companion object {
        fun fromName(name: String?): ClockStyle {
            return entries.firstOrNull { it.name == name } ?: MODERN
        }
    }
}

enum class ClockTimeZoneMode(val label: String, val fixedZoneId: String?) {
    FOLLOW_LOCATION("Ikuti Lokasi", null),
    DEVICE_SYSTEM("Sistem Perangkat", null),
    WIB("WIB (UTC+7)", "Asia/Jakarta"),
    WITA("WITA (UTC+8)", "Asia/Makassar"),
    WIT("WIT (UTC+9)", "Asia/Jayapura"),
    MAKKAH("Mekkah (UTC+3)", "Asia/Riyadh");

    companion object {
        fun fromName(name: String?): ClockTimeZoneMode {
            return entries.firstOrNull { it.name == name } ?: FOLLOW_LOCATION
        }
    }
}

data class DigitalClockConfig(
    val style: ClockStyle = ClockStyle.MODERN,
    val use24Hour: Boolean = true,
    val showSeconds: Boolean = true,
    val showTimezoneBadge: Boolean = true,
    val blinkColon: Boolean = true,
    val timeZoneMode: ClockTimeZoneMode = ClockTimeZoneMode.FOLLOW_LOCATION
)

enum class PrayerCalculationMethod(
    val label: String,
    val aladhanId: Int,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutes: Int? = null
) {
    KEMENAG_RI("Kemenag RI", 20, 20.0, 18.0),
    UMM_AL_QURA("Umm Al-Qura (Mekkah)", 4, 18.5, 0.0, ishaFixedMinutes = 90),
    MWL("Muslim World League", 3, 18.0, 17.0),
    ISNA("ISNA", 2, 15.0, 15.0);

    companion object {
        fun fromName(name: String?): PrayerCalculationMethod {
            return entries.firstOrNull { it.name == name } ?: KEMENAG_RI
        }
    }
}
