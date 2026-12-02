package com.example.util

import com.example.data.model.PrayerTimes
import java.util.Calendar
import java.util.Locale

data class NextPrayerInfo(
    val name: String,
    val time: String,
    val remainingLabel: String,
    val remainingHhMmSs: String = ""
)

object PrayerScheduleUtil {

    private val timeRegex = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

    fun isValidTimeHHMM(value: String): Boolean {
        return timeRegex.matches(value.trim())
    }

    fun toMinutesOfDay(hhmm: String): Int? {
        val trimmed = hhmm.trim()
        if (!isValidTimeHHMM(trimmed)) return null
        val parts = trimmed.split(':')
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        return hour * 60 + minute
    }

    fun findNextPrayer(prayerTimes: PrayerTimes, nowCalendar: Calendar): NextPrayerInfo {
        val nowHour = nowCalendar.get(Calendar.HOUR_OF_DAY)
        val nowMinute = nowCalendar.get(Calendar.MINUTE)
        val nowSecond = nowCalendar.get(Calendar.SECOND)
        val nowMinutes = nowHour * 60 + nowMinute
        val nowTotalSeconds = nowMinutes * 60 + nowSecond
        val ordered = prayerTimes.asOrderedList()

        for ((name, time) in ordered) {
            val targetMinutes = toMinutesOfDay(time) ?: continue
            if (targetMinutes >= nowMinutes) {
                val diffSec = (targetMinutes * 60 - nowTotalSeconds).coerceAtLeast(0)
                return NextPrayerInfo(
                    name = name,
                    time = time,
                    remainingLabel = formatRemaining(targetMinutes - nowMinutes),
                    remainingHhMmSs = formatCountdown(diffSec)
                )
            }
        }

        val first = ordered.first()
        val subuhMinutes = toMinutesOfDay(first.second) ?: (4 * 60 + 12)
        val wrapMinutes = (24 * 60 - nowMinutes) + subuhMinutes
        val wrapSeconds = (24 * 3600 - nowTotalSeconds) + (subuhMinutes * 60)
        return NextPrayerInfo(
            name = first.first,
            time = first.second,
            remainingLabel = formatRemaining(wrapMinutes),
            remainingHhMmSs = formatCountdown(wrapSeconds)
        )
    }

    fun shiftTimeMinutes(hhmm: String, deltaMinutes: Int): String {
        val mins = toMinutesOfDay(hhmm) ?: return hhmm
        val shifted = ((mins + deltaMinutes) % 1440 + 1440) % 1440
        return String.format(Locale.US, "%02d:%02d", shifted / 60, shifted % 60)
    }

    private fun formatRemaining(diffMinutes: Int): String {
        if (diffMinutes <= 0) return "Sekarang"
        val hours = diffMinutes / 60
        val mins = diffMinutes % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}j ${mins}m lagi"
            hours > 0 -> "${hours}j lagi"
            else -> "${mins}m lagi"
        }
    }

    private fun formatCountdown(totalSeconds: Int): String {
        if (totalSeconds <= 0) return "00:00:00"
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }
}
