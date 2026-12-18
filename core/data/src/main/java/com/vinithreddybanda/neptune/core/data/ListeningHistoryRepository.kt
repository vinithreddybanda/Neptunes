package com.vinithreddybanda.neptune.core.data

import kotlinx.coroutines.flow.Flow

class ListeningHistoryRepository(
    private val dao: TrackDao,
    private val clock: () -> Long = System::currentTimeMillis
) {
    fun observeLibrary(): Flow<List<TrackEntity>> = dao.observeLibrary()

    suspend fun recordPlayback(
        canonicalTrackId: String,
        listenedDurationMs: Long,
        completed: Boolean
    ) {
        val now = clock()
        dao.recordPlayback(
            canonicalTrackId,
            now,
            ListeningEventEntity(
                trackId = canonicalTrackId,
                playedAtEpochMs = now,
                listenedDurationMs = listenedDurationMs.coerceAtLeast(0L),
                completed = completed
            )
        )
    }

    suspend fun quickPicks(
        engine: RecommendationEngine,
        limit: Int,
        recentWindow: Int = 20
    ): List<TrackEntity> {
        val recent = dao.recentlyPlayed(recentWindow.coerceAtLeast(1))
        val excluded = recent.mapTo(mutableSetOf()) { it.canonicalId }
        val candidates = dao.candidates(excluded.toList().ifEmpty { listOf("__none__") }, limit * 4)
        return engine.rank(candidates, excluded, clock(), limit)
    }
}
