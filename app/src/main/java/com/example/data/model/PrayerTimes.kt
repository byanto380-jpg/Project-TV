package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_times")
data class PrayerTimes(
    @PrimaryKey val id: Int = 1,
    val subuh: String = "04:12",
    val dzuhur: String = "11:48",
    val ashar: String = "15:12",
    val maghrib: String = "17:58",
    val isya: String = "19:12"
) {
    fun asOrderedList(): List<Pair<String, String>> = listOf(
        "Subuh" to subuh,
        "Dzuhur" to dzuhur,
        "Ashar" to ashar,
        "Maghrib" to maghrib,
        "Isya" to isya
    )
}
