package com.vinithreddybanda.neptune.core.innertube

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class YouTubeTrack(
    val videoId: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val artworkUrl: String?
)

/**
 * Small, defensive adapter over the InnerTube JSON surface.
 * It intentionally ignores renderers that do not represent playable videos.
 */
class YouTubeMusicRepository(private val client: InnertubeClient) {
    suspend fun search(query: String): List<YouTubeTrack> =
        parseTracks(client.search(query))

    suspend fun home(): List<YouTubeTrack> {
        val response = runCatching { client.browse("FEmusic_home") }.getOrNull()
        val browseTracks = response?.let(::parseTracks).orEmpty()
        if (browseTracks.isNotEmpty()) return browseTracks
        return search("Top songs")
    }

    private fun parseTracks(root: JsonElement): List<YouTubeTrack> {
        val found = LinkedHashMap<String, YouTubeTrack>()
        fun visit(element: JsonElement) {
            when (element) {
                is JsonObject -> {
                    parseCandidate(element)?.let { found.putIfAbsent(it.videoId, it) }
                    element.values.forEach(::visit)
                }
                is JsonArray -> element.forEach(::visit)
                else -> Unit
            }
        }
        visit(root)
        return found.values.toList()
    }

    private fun parseCandidate(node: JsonObject): YouTubeTrack? {
        val videoId = node["videoId"]?.primitiveText()?.takeIf { it.length in 6..32 } ?: return null
        val title = node["title"]?.displayText()?.trim()?.takeIf(String::isNotBlank) ?: return null
        val artist = sequenceOf("shortBylineText", "longBylineText", "subtitle", "ownerText")
            .mapNotNull { node[it]?.displayText() }
            .firstOrNull { it.isNotBlank() }
            ?.replace(" • ", " · ")
            ?: "YouTube Music"
        val durationText = sequenceOf("lengthText", "fixedColumns", "thumbnailOverlay")
            .mapNotNull { node[it]?.displayText() }
            .firstOrNull { it.matches(Regex("\\d{1,2}:\\d{2}(:\\d{2})?")) }
        val durationMs = durationText?.toDurationMs() ?: 0L
        val artwork = node["thumbnail"]?.findThumbnail()
        return YouTubeTrack(videoId, title, artist, durationMs, artwork)
    }

    private fun JsonElement.displayText(): String? {
        val obj = this as? JsonObject
        if (obj != null) {
            obj["simpleText"]?.primitiveText()?.let { return it }
            val runs = obj["runs"] as? JsonArray
            if (runs != null) return runs.mapNotNull { (it as? JsonObject)?.get("text")?.primitiveText() }.joinToString("")
            return null
        }
        return primitiveText()
    }

    private fun JsonElement.primitiveText(): String? =
        (this as? JsonPrimitive)?.contentOrNull

    private fun JsonElement.findThumbnail(): String? {
        val obj = this as? JsonObject ?: return null
        val thumbs = obj["thumbnails"] as? JsonArray ?: return null
        return thumbs.lastOrNull()?.let { (it as? JsonObject)?.get("url")?.primitiveText() }
    }

    private fun String.toDurationMs(): Long {
        val parts = split(":").mapNotNull(String::toLongOrNull)
        if (parts.size !in 2..3) return 0L
        val seconds = if (parts.size == 3) parts[0] * 3_600 + parts[1] * 60 + parts[2]
            else parts[0] * 60 + parts[1]
        return seconds * 1_000L
    }
}
