package com.vinithreddybanda.neptune.core.innertube

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

data class YouTubeTrack(
    val videoId: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val artworkUrl: String?
)

/** Parses recognized YouTube Music rows; arbitrary nested video IDs are not songs. */
class YouTubeMusicRepository(private val client: InnertubeClient) {
    suspend fun search(query: String): List<YouTubeTrack> {
        require(query.isNotBlank())
        return parseTracks(client.search(query))
    }

    suspend fun home(): List<YouTubeTrack> {
        val response = runCatching { client.browse("FEmusic_home") }.getOrNull()
        return response?.let(::parseTracks).orEmpty().ifEmpty { search("Top songs") }
    }

    private fun parseTracks(root: JsonElement): List<YouTubeTrack> {
        val results = LinkedHashMap<String, YouTubeTrack>()
        fun visit(element: JsonElement) {
            when (element) {
                is JsonObject -> {
                    element["musicResponsiveListItemRenderer"]?.let { it as? JsonObject }
                        ?.let(::parseMusicRow)?.let { results.putIfAbsent(it.videoId, it) }
                    element.values.forEach { child ->
                        when (child) {
                            is JsonObject -> visit(child)
                            is JsonArray -> child.forEach(::visit)
                            else -> Unit
                        }
                    }
                }
                is JsonArray -> element.forEach(::visit)
                else -> Unit
            }
        }
        visit(root)
        return results.values.toList()
    }

    private fun parseMusicRow(row: JsonObject): YouTubeTrack? {
        val videoId = row.findString("videoId")
            ?.takeIf { it.length in 6..32 && it.all { c -> c.isLetterOrDigit() || c == '_' || c == '-' } }
            ?: return null
        val columns = row["flexColumns"] as? JsonArray
        val columnTexts = columns.orEmpty().mapNotNull { it.displayTextDeep() }
        val title = row["title"]?.displayTextDeep()?.takeIf(String::isNotBlank)
            ?: columnTexts.firstOrNull()?.takeIf(String::isNotBlank) ?: return null
        val metadataText = sequenceOf(
            row["subtitle"], row["shortBylineText"], row["longBylineText"],
            row["ownerText"], columns?.getOrNull(1)
        ).filterNotNull().mapNotNull { it.displayTextDeep() }.firstOrNull().orEmpty()
        if (metadataText.contains("episode", true) || metadataText.contains("podcast", true)) return null

        val artist = metadataText.split(" • ", " · ", " | ")
            .map(String::trim)
            .firstOrNull { it.isNotBlank() && !it.equals("song", true) && !it.equals("video", true) }
            ?: "YouTube Music"
        val durationText = sequenceOf(row["lengthText"], row["fixedColumns"], row["thumbnailOverlay"], row["duration"])
            .filterNotNull().mapNotNull { it.displayTextDeep() }
            .firstNotNullOfOrNull { DURATION.find(it)?.value }
        val artwork = row["thumbnail"]?.largestThumbnailUrl()
            ?: row["thumbnailRenderer"]?.largestThumbnailUrl()
        return YouTubeTrack(videoId, title.trim(), artist, durationText?.toDurationMs() ?: 0L, artwork)
    }

    private fun JsonObject.findString(key: String): String? {
        this[key]?.primitiveText()?.takeIf(String::isNotBlank)?.let { return it }
        values.forEach { value ->
            when (value) {
                is JsonObject -> value.findString(key)?.let { return it }
                is JsonArray -> value.forEach { child ->
                    if (child is JsonObject) child.findString(key)?.let { return it }
                }
                else -> Unit
            }
        }
        return null
    }

    /**
     * YouTube Music nests text below renderer-specific wrappers such as
     * musicResponsiveListItemFlexColumnRenderer. Walk the tree rather than
     * assuming the text object is directly attached to the row.
     */
    private fun JsonElement.displayTextDeep(): String? = when (this) {
        is JsonPrimitive -> contentOrNull
        is JsonObject -> {
            this["simpleText"]?.primitiveText()?.takeIf(String::isNotBlank)
                ?: (this["runs"] as? JsonArray)?.mapNotNull { run ->
                    (run as? JsonObject)?.get("text")?.primitiveText()
                }?.joinToString("")?.takeIf(String::isNotBlank)
                ?: sequenceOf("text", "title", "label", "accessibility")
                    .mapNotNull { key -> this[key]?.displayTextDeep() }
                    .firstOrNull { it.isNotBlank() }
                ?: values.asSequence()
                    .mapNotNull { child -> child.displayTextDeep() }
                    .firstOrNull { it.isNotBlank() }
        }
        is JsonArray -> mapNotNull { it.displayTextDeep() }
            .filter(String::isNotBlank)
            .joinToString(" ")
            .takeIf(String::isNotBlank)
        else -> null
    }

    private fun JsonElement.largestThumbnailUrl(): String? {
        val candidates = mutableListOf<Triple<String, Int, Int>>()
        fun visit(node: JsonElement) {
            when (node) {
                is JsonObject -> {
                    val url = node["url"]?.primitiveText()
                    if (!url.isNullOrBlank()) {
                        val width = node["width"]?.primitiveText()?.toIntOrNull() ?: 0
                        val height = node["height"]?.primitiveText()?.toIntOrNull() ?: 0
                        candidates += Triple(url, width, height)
                    }
                    node.values.forEach(::visit)
                }
                is JsonArray -> node.forEach(::visit)
                else -> Unit
            }
        }
        visit(this)
        return candidates.maxByOrNull { (_, w, h) -> w.toLong() * h.toLong() }?.first
    }

    private fun JsonElement.primitiveText(): String? = (this as? JsonPrimitive)?.contentOrNull

    private fun String.toDurationMs(): Long {
        val parts = split(":").mapNotNull(String::toLongOrNull)
        if (parts.size !in 2..3) return 0L
        val seconds = if (parts.size == 3) parts[0] * 3600L + parts[1] * 60L + parts[2]
            else parts[0] * 60L + parts[1]
        return seconds * 1000L
    }

    private companion object {
        val DURATION = Regex("(?<!\\d)(?:\\d{1,2}:)?\\d{1,2}:\\d{2}(?!\\d)")
    }
}
