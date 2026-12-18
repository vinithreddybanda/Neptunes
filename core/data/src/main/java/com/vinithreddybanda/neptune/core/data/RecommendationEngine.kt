package com.vinithreddybanda.neptune.core.data

import kotlin.math.ln

/** Deterministic local ranking; cloud-radio candidates can be merged upstream. */
class RecommendationEngine {
    fun rank(
        candidates: List<TrackEntity>,
        recentTrackIds: Set<String>,
        nowEpochMs: Long,
        limit: Int
    ): List<TrackEntity> {
        if (limit <= 0) return emptyList()
        return candidates.asSequence()
            .filterNot { it.canonicalId in recentTrackIds }
            .map { it to score(it, nowEpochMs) }
            .sortedWith(
                compareByDescending<Pair<TrackEntity, Double>> { it.second }
                    .thenBy { it.first.title.lowercase() }
            )
            .take(limit)
            .map { it.first }
            .toList()
    }

    private fun score(track: TrackEntity, now: Long): Double {
        val popularity = ln(1.0 + track.playCount.coerceAtLeast(0))
        val lastPlayed = track.lastPlayedAtEpochMs ?: track.addedAtEpochMs
        val ageHours = (now - lastPlayed).coerceAtLeast(0L) / 3_600_000.0
        val freshness = 1.0 / (1.0 + ageHours / 72.0)
        val discoveryBoost = if (track.playCount == 0) 0.35 else 0.0
        return freshness + discoveryBoost + popularity * 0.12
    }
}
