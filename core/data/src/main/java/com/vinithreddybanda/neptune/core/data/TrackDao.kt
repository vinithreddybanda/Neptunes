package com.vinithreddybanda.neptune.core.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Upsert suspend fun upsert(track: TrackEntity)
    @Upsert suspend fun upsertAll(tracks: List<TrackEntity>)

    @Query("SELECT * FROM tracks ORDER BY lastPlayedAtEpochMs DESC, addedAtEpochMs DESC")
    fun observeLibrary(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE canonicalId = :id LIMIT 1")
    suspend fun findByCanonicalId(id: String): TrackEntity?

    @Query("SELECT * FROM tracks WHERE videoId = :id LIMIT 1")
    suspend fun findByVideoId(id: String): TrackEntity?

    @Query("UPDATE tracks SET lastPlayedAtEpochMs = :playedAt, playCount = playCount + 1 WHERE canonicalId = :id")
    suspend fun recordPlay(id: String, playedAt: Long)

    @Query("SELECT * FROM tracks ORDER BY lastPlayedAtEpochMs DESC LIMIT :limit")
    suspend fun recentlyPlayed(limit: Int): List<TrackEntity>

    @Query("SELECT * FROM tracks WHERE canonicalId NOT IN (:excludedIds) ORDER BY playCount ASC, addedAtEpochMs DESC LIMIT :limit")
    suspend fun candidates(excludedIds: List<String>, limit: Int): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEvent(event: ListeningEventEntity)

    @Transaction
    suspend fun recordPlayback(id: String, playedAt: Long, event: ListeningEventEntity) {
        recordPlay(id, playedAt)
        insertEvent(event)
    }

    @Query("SELECT * FROM listening_events WHERE trackId = :id ORDER BY playedAtEpochMs DESC LIMIT :limit")
    suspend fun eventsForTrack(id: String, limit: Int): List<ListeningEventEntity>
}
