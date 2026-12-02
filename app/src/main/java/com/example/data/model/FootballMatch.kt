package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "football_matches")
data class FootballMatch(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val teams: String,
    val scheduleTime: String,
    val channelName: String,
    val isLive: Boolean = false,
    val streamUrl: String = ""
)
