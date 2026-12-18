package com.vinithreddybanda.neptune.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lyrics_cache")
data class CachedLyricsEntity(
    @PrimaryKey val trackId: String,
    val provider: String,
    val format: String,
    val rawLyrics: String,
    val cachedAtEpochMs: Long
)
