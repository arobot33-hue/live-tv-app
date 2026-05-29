package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playlistId: Int,
    val name: String,
    val logoUrl: String,
    val streamUrl: String,
    val category: String, // Normalized category, e.g., "News", "Movies", "Sports", "General"
    val originalGroup: String, // Group title read directly from the M3U (if any)
    val isFavorite: Boolean = false
)
