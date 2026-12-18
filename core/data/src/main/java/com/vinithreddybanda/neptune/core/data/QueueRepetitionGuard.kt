package com.vinithreddybanda.neptune.core.data

/** Removes recent history and duplicates before generated items enter the queue. */
class QueueRepetitionGuard(private val historyWindow: Int = 20) {
    fun filter(
        candidates: List<TrackEntity>,
        recentlyPlayedIds: List<String>,
        alreadyQueuedIds: Set<String>,
        limit: Int
    ): List<TrackEntity> {
        if (limit <= 0) return emptyList()
        val blocked = recentlyPlayedIds.take(historyWindow.coerceAtLeast(0)).toHashSet() +
            alreadyQueuedIds
        val accepted = HashSet<String>(limit)
        return candidates.asSequence()
            .filter { it.canonicalId !in blocked }
            .filter { accepted.add(it.canonicalId) }
            .take(limit)
            .toList()
    }
}
