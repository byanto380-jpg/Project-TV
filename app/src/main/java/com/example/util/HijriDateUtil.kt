package com.example.util

import android.icu.util.IslamicCalendar
import com.example.data.model.ClockTimeZoneMode
import com.example.data.model.DigitalClockConfig
import com.example.data.model.LocationConfig
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class ClockParts(
    val hours: String,
    val minutes: String,
    val seconds: String,
    val amPm: String?,
    val formattedFull: String,
    val timeZoneBadge: String
)

object HijriDateUtil {

    private val indonesianDays = listOf(
        "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    )

    private val indonesianMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    private val hijriMonths = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Syaban",
        "Ramadhan",
        "Syawal",
        "Dzulqaidah",
        "Dzulhijjah"
    )

    fun resolveTimeZone(
        clockConfig: DigitalClockConfig,
        locationConfig: LocationConfig
    ): TimeZone {
        return when (clockConfig.timeZoneMode) {
            ClockTimeZoneMode.FOLLOW_LOCATION -> TimeZone.getTimeZone(locationConfig.timeZoneId)
            ClockTimeZoneMode.DEVICE_SYSTEM -> TimeZone.getDefault()
            else -> TimeZone.getTimeZone(clockConfig.timeZoneMode.fixedZoneId ?: locationConfig.timeZoneId)
        }
    }

    fun shortTimeZoneLabel(timeZone: TimeZone): String {
        return when (timeZone.id) {
            "Asia/Jakarta", "Asia/Pontianak" -> "WIB"
            "Asia/Makassar", "Asia/Ujung_Pandang" -> "WITA"
            "Asia/Jayapura" -> "WIT"
            "Asia/Riyadh" -> "AST"
            else -> {
                val offsetHours = timeZone.rawOffset / 3_600_000
                if (offsetHours >= 0) "UTC+$offsetHours" else "UTC$offsetHours"
            }
        }
    }

    fun formatGregorianDate(calendar: Calendar): String {
        val dayOfWeekIndex = (calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthIndex = calendar.get(Calendar.MONTH).coerceIn(0, 11)
        val year = calendar.get(Calendar.YEAR)
        return "${indonesianDays[dayOfWeekIndex]}, $day ${indonesianMonths[monthIndex]} $year"
    }

    fun formatHijriDate(timeMillis: Long): String {
        val islamic = IslamicCalendar()
        islamic.timeInMillis = timeMillis
        val day = islamic.get(IslamicCalendar.DAY_OF_MONTH)
        val monthIndex = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
        val year = islamic.get(IslamicCalendar.YEAR)
        return "$day ${hijriMonths[monthIndex]} $year H"
    }

    fun formatClockParts(
        calendar: Calendar,
        config: DigitalClockConfig,
        timeZone: TimeZone
    ): ClockParts {
        val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)

        val hourDisplay = if (config.use24Hour) {
            hour24
        } else {
            val h12 = hour24 % 12
            if (h12 == 0) 12 else h12
        }
        val amPm = if (config.use24Hour) null else if (hour24 < 12) "AM" else "PM"

        val hStr = String.format(Locale.US, "%02d", hourDisplay)
        val mStr = String.format(Locale.US, "%02d", minute)
        val sStr = String.format(Locale.US, "%02d", second)

        val base = if (config.showSeconds) "$hStr:$mStr:$sStr" else "$hStr:$mStr"
        val full = if (amPm != null) "$base $amPm" else base

        return ClockParts(
            hours = hStr,
            minutes = mStr,
            seconds = sStr,
            amPm = amPm,
            formattedFull = full,
            timeZoneBadge = shortTimeZoneLabel(timeZone)
        )
    }

    fun formatClockHHMM(calendar: Calendar, includeSeconds: Boolean = false): String {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        return if (includeSeconds) {
            val second = calendar.get(Calendar.SECOND)
            String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second)
        } else {
            String.format(Locale.US, "%02d:%02d", hour, minute)
        }
    }
}
