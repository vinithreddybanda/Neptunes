package com.vinithreddybanda.neptune.core.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tracks",
    indices = [
        Index(value = ["videoId"], unique = true),
        Index(value = ["normalizedTitle", "normalizedArtist"])
    ]
)
data class TrackEntity(
    @PrimaryKey val canonicalId: String,
    val videoId: String,
    val title: String,
    val artist: String,
    val album: String?,
    val durationMs: Long,
    val artworkUrl: String?,
    val normalizedTitle: String,
    val normalizedArtist: String,
    val addedAtEpochMs: Long,
    val lastPlayedAtEpochMs: Long?,
    val playCount: Int
)

@Entity(
    tableName = "listening_events",
    indices = [Index(value = ["trackId", "playedAtEpochMs"])]
)
data class ListeningEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val playedAtEpochMs: Long,
    val listenedDurationMs: Long,
    val completed: Boolean
)
