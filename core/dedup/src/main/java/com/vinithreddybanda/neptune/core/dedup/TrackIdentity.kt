package com.vinithreddybanda.neptune.core.dedup

import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs

data class TrackMetadata(val title: String, val artist: String, val durationMs: Long)

object TrackIdentity {
    fun canonicalKey(track: TrackMetadata): String =
        "${normalize(track.title)}|${normalize(track.artist)}|${track.durationMs.coerceAtLeast(0L) / 2_000L}"

    fun isDuplicate(first: TrackMetadata, second: TrackMetadata): Boolean {
        if (normalize(first.title) != normalize(second.title)) return false
        if (normalize(first.artist) != normalize(second.artist)) return false
        if (first.durationMs <= 0L || second.durationMs <= 0L) return true
        return abs(first.durationMs - second.durationMs) <= 2_000L
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
}
