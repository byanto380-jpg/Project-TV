package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.FootballMatch
import kotlinx.coroutines.flow.Flow

@Dao
interface FootballMatchDao {
    @Query("SELECT * FROM football_matches ORDER BY isLive DESC, id ASC")
    fun observeAll(): Flow<List<FootballMatch>>

    @Query("SELECT COUNT(*) FROM football_matches")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(matches: List<FootballMatch>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(match: FootballMatch): Long

    @Query("DELETE FROM football_matches WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM football_matches")
    suspend fun deleteAll()
}
