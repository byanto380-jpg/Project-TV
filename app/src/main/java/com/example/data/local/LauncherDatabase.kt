package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.FootballMatch
import com.example.data.model.PrayerTimes
import com.example.data.model.TvChannel

@Database(
    entities = [TvChannel::class, FootballMatch::class, PrayerTimes::class],
    version = 1,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun tvChannelDao(): TvChannelDao
    abstract fun footballMatchDao(): FootballMatchDao
    abstract fun prayerTimesDao(): PrayerTimesDao

    companion object {
        @Volatile
        private var instance: LauncherDatabase? = null

        fun getInstance(context: Context): LauncherDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "projectivy_tv_launcher.db"
                ).build().also { instance = it }
            }
        }
    }
}
