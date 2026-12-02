package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tv_channels")
data class TvChannel(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val streamUrl: String,
    val subtitle: String = "Live Streaming",
    val sortOrder: Int = 0
) {
    val categoryEnum: ChannelCategory
        get() = ChannelCategory.fromStorage(category)

    val isHaramain: Boolean
        get() = categoryEnum == ChannelCategory.HARAMAIN
}
