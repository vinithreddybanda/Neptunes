package com.vinithreddybanda.neptune.core.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface LyricsDao {
    @Upsert
    suspend fun upsert(lyrics: CachedLyricsEntity)

    @Query("SELECT * FROM lyrics_cache WHERE trackId = :trackId LIMIT 1")
    suspend fun find(trackId: String): CachedLyricsEntity?

    @Query("DELETE FROM lyrics_cache WHERE cachedAtEpochMs < :cutoffEpochMs")
    suspend fun deleteOlderThan(cutoffEpochMs: Long)
}
