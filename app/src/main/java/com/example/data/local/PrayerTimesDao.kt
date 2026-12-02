package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.PrayerTimes
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerTimesDao {
    @Query("SELECT * FROM prayer_times WHERE id = 1")
    fun observe(): Flow<PrayerTimes?>

    @Query("SELECT * FROM prayer_times WHERE id = 1")
    suspend fun getOnce(): PrayerTimes?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(prayerTimes: PrayerTimes)
}
