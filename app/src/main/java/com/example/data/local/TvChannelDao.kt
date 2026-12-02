package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.TvChannel
import kotlinx.coroutines.flow.Flow

@Dao
interface TvChannelDao {
    @Query("SELECT * FROM tv_channels ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<TvChannel>>

    @Query("SELECT COUNT(*) FROM tv_channels")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<TvChannel>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(channel: TvChannel): Long

    @Query("DELETE FROM tv_channels WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM tv_channels")
    suspend fun deleteAll()
}
