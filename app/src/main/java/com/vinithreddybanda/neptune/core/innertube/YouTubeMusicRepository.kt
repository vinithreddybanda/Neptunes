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
        val videoId = node["videoId"]?.primitiveText()
            ?: node.findValueForKey("videoId")
            ?: return null
        if (videoId.length !in 6..32) return null

        val columns = node["flexColumns"] as? JsonArray
        val columnTexts = columns?.mapNotNull { it.findNestedText() }.orEmpty()
        val title = (node["title"]?.displayText() ?: columnTexts.firstOrNull())
            ?.trim()
            ?.takeIf(String::isNotBlank)
            ?: return null
        val artist = sequenceOf("shortBylineText", "longBylineText", "subtitle", "ownerText")
            .mapNotNull { node[it]?.displayText() }
            .firstOrNull { it.isNotBlank() }
            ?: columnTexts.getOrNull(1)
            ?: "YouTube Music"
        val durationText = sequenceOf("lengthText", "fixedColumns", "thumbnailOverlay")
            .mapNotNull { node[it]?.displayText() }
            .firstNotNullOfOrNull { Regex("\\d{1,2}:\\d{2}(:\\d{2})?").find(it)?.value }
        val artwork = (node["thumbnail"] ?: node.findValueElementForKey("thumbnail"))
            ?.findThumbnail()
        return YouTubeTrack(videoId, title, artist, durationText?.toDurationMs() ?: 0L, artwork)
    }

    private fun JsonElement.findValueForKey(key: String): String? =
        findValueElementForKey(key)?.primitiveText()

    private fun JsonElement.findValueElementForKey(key: String): JsonElement? {
        when (this) {
            is JsonObject -> {
                this[key]?.let { return it }
                values.forEach { child -> child.findValueElementForKey(key)?.let { return it } }
            }
            is JsonArray -> forEach { child ->
                child.findValueElementForKey(key)?.let { return it }
            }
            else -> Unit
        }
        return null
    }

    private fun JsonElement.findNestedText(): String? {
        when (this) {
            is JsonObject -> {
                this["text"]?.displayText()?.let { return it }
                values.forEach { child -> child.findNestedText()?.let { return it } }
            }
            is JsonArray -> forEach { child -> child.findNestedText()?.let { return it } }
            else -> Unit
        }
        return null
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
        return thumbs.mapNotNull { item ->
            val thumbnail = item as? JsonObject ?: return@mapNotNull null
            val url = thumbnail["url"]?.primitiveText() ?: return@mapNotNull null
            val width = (thumbnail["width"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: 0
            val height = (thumbnail["height"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: 0
            Triple(url, width, height)
        }.maxByOrNull { (_, width, height) -> width.toLong() * height.toLong() }
            ?.first
    }

    private fun String.toDurationMs(): Long {
        val parts = split(":").mapNotNull(String::toLongOrNull)
        if (parts.size !in 2..3) return 0L
        val seconds = if (parts.size == 3) parts[0] * 3_600 + parts[1] * 60 + parts[2]
            else parts[0] * 60 + parts[1]
        return seconds * 1_000L
    }
}
