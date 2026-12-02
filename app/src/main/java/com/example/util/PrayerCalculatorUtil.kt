package com.example.util

import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerTimes
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Astronomical solar prayer-time calculator supporting multiple calculation standards
 * (Kemenag RI, Umm Al-Qura, MWL, ISNA) and customizable ihtiyat safety offset in minutes.
 */
object PrayerCalculatorUtil {

    fun calculate(
        latitude: Double,
        longitude: Double,
        calendar: Calendar = Calendar.getInstance(),
        timeZone: TimeZone = calendar.timeZone,
        method: PrayerCalculationMethod = PrayerCalculationMethod.KEMENAG_RI,
        ihtiyatMinutes: Int = 2
    ): PrayerTimes {
        val tzCal = (calendar.clone() as Calendar).apply { this.timeZone = timeZone }
        val year = tzCal.get(Calendar.YEAR)
        val month = tzCal.get(Calendar.MONTH) + 1
        val day = tzCal.get(Calendar.DAY_OF_MONTH)
        val tzHours = timeZone.getOffset(tzCal.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        val dhuhr = computeMidDay(jd, longitude, tzHours)
        val fajr = computeAngleTime(jd, latitude, longitude, tzHours, method.fajrAngle, isMorning = true)
        val asr = computeAsrTime(jd, latitude, longitude, tzHours, shadowFactor = 1.0)
        val maghrib = computeAngleTime(jd, latitude, longitude, tzHours, 0.833, isMorning = false)
        val isya = if (method.ishaFixedMinutes != null) {
            maghrib + method.ishaFixedMinutes / 60.0
        } else {
            computeAngleTime(jd, latitude, longitude, tzHours, method.ishaAngle, isMorning = false)
        }

        val offsetHours = ihtiyatMinutes.coerceIn(-10, 10) / 60.0
        return PrayerTimes(
            id = 1,
            subuh = formatHours(fajr + offsetHours),
            dzuhur = formatHours(dhuhr + offsetHours),
            ashar = formatHours(asr + offsetHours),
            maghrib = formatHours(maghrib + offsetHours),
            isya = formatHours(isya + offsetHours)
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun computeMidDay(jd: Double, longitude: Double, tzHours: Double): Double {
        val (_, eqTime) = sunPosition(jd + 0.5)
        return fixHour(12.0 + tzHours - longitude / 15.0 - eqTime)
    }

    private fun computeAngleTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzHours: Double,
        angle: Double,
        isMorning: Boolean
    ): Double {
        val tOffset = if (isMorning) 0.25 else 0.75
        val (decl, eqTime) = sunPosition(jd + tOffset)
        val midDay = fixHour(12.0 + tzHours - longitude / 15.0 - eqTime)
        val cosVal = (-sinDeg(angle) - sinDeg(decl) * sinDeg(latitude)) /
            (cosDeg(decl) * cosDeg(latitude))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        val hourAngle = acosDeg(clamped) / 15.0
        return if (isMorning) midDay - hourAngle else midDay + hourAngle
    }

    private fun computeAsrTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzHours: Double,
        shadowFactor: Double
    ): Double {
        val (decl, eqTime) = sunPosition(jd + 0.625)
        val midDay = fixHour(12.0 + tzHours - longitude / 15.0 - eqTime)
        val angle = -atanDeg(1.0 / (shadowFactor + tanDeg(kotlin.math.abs(latitude - decl))))
        val cosVal = (-sinDeg(angle) - sinDeg(decl) * sinDeg(latitude)) /
            (cosDeg(decl) * cosDeg(latitude))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        val hourAngle = acosDeg(clamped) / 15.0
        return midDay + hourAngle
    }

    private fun formatHours(rawHours: Double): String {
        val hFixed = fixHour(rawHours + 0.5 / 60.0)
        val hours = floor(hFixed).toInt().coerceIn(0, 23)
        val minutes = floor((hFixed - hours) * 60.0).toInt().coerceIn(0, 59)
        return String.format(Locale.US, "%02d:%02d", hours, minutes)
    }

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atanDeg(x: Double) = Math.toDegrees(atan(x))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
}
