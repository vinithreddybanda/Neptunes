package com.vinithreddybanda.neptune.core.data

data class CloudQuickPickCandidate(
    val canonicalId: String,
    val videoId: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val artworkUrl: String?,
    val provider: String
)

sealed interface QuickPickItem {
    val canonicalId: String

    data class Local(val track: TrackEntity) : QuickPickItem {
        override val canonicalId: String get() = track.canonicalId
    }

    data class Cloud(val track: CloudQuickPickCandidate) : QuickPickItem {
        override val canonicalId: String get() = track.canonicalId
    }
}

/**
 * Hybrid picker: local behavior-ranked items take precedence; remote candidates
 * fill the remaining slots. One canonical identity can enter the result once.
 */
class QuickPickCoordinator(
    private val repetitionGuard: QueueRepetitionGuard = QueueRepetitionGuard()
) {
    fun combine(
        local: List<TrackEntity>,
        cloud: List<CloudQuickPickCandidate>,
        recentIds: List<String>,
        queuedIds: Set<String>,
        limit: Int
    ): List<QuickPickItem> {
        if (limit <= 0) return emptyList()

        val localItems = repetitionGuard.filter(
            candidates = local,
            recentlyPlayedIds = recentIds,
            alreadyQueuedIds = queuedIds,
            limit = limit
        ).map(QuickPickItem::Local)

        val accepted = (queuedIds + recentIds + localItems.map { it.canonicalId }).toMutableSet()
        val cloudItems = cloud.asSequence()
            .filter { it.canonicalId !in accepted }
            .filter { accepted.add(it.canonicalId) }
            .take((limit - localItems.size).coerceAtLeast(0))
            .map(QuickPickItem::Cloud)
            .toList()

        return (localItems + cloudItems).take(limit)
    }
}
