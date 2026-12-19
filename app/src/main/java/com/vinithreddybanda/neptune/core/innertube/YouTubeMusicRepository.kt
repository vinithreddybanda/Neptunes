package com.vinithreddybanda.neptune.core.innertube

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.util.ArrayDeque

data class YouTubeTrack(
    val videoId: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val artworkUrl: String?
)

/**
 * Repository boundary for YouTube Music data.
 *
 * Parsing is iterative and bounded. Upstream browse responses can contain many
 * nested renderers and continuation objects; never recursively walk the entire
 * response or allow an untrusted response to exhaust the app's stack/CPU.
 */
class YouTubeMusicRepository(private val client: InnertubeClient) {
    suspend fun search(query: String): List<YouTubeTrack> {
        require(query.isNotBlank())
        return parseTracks(client.search(query))
    }

    suspend fun home(): List<YouTubeTrack> {
        val response = try {
            client.browse("FEmusic_home")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        val home = response?.let(::parseTracks).orEmpty()
        return if (home.isNotEmpty()) home else search("Top songs")
    }

    internal fun parseTracks(root: JsonElement): List<YouTubeTrack> {
        val results = LinkedHashMap<String, YouTubeTrack>()
        root.walkBounded(maxNodes = MAX_RESPONSE_NODES, maxDepth = MAX_DEPTH) { node ->
            if (results.size >= MAX_TRACKS) return@walkBounded
            val row = (node as? JsonObject)
                ?.get("musicResponsiveListItemRenderer") as? JsonObject
                ?: return@walkBounded
            val track = parseMusicRow(row) ?: return@walkBounded
            results.putIfAbsent(track.videoId, track)
        }
        return results.values.toList()
    }

    private fun parseMusicRow(row: JsonObject): YouTubeTrack? {
        val videoId = row.findStringBounded("videoId")
            ?.takeIf { it.length in 6..32 && it.all { c -> c.isLetterOrDigit() || c == '_' || c == '-' } }
            ?: return null

        val columns = row["flexColumns"] as? JsonArray
        val columnTexts = columns.orEmpty().mapNotNull { it.displayTextBounded() }
        val title = row["title"]?.displayTextBounded()?.takeIf(String::isNotBlank)
            ?: columnTexts.firstOrNull()?.takeIf(String::isNotBlank)
            ?: return null

        val metadataText = sequenceOf(
            row["subtitle"], row["shortBylineText"], row["longBylineText"],
            row["ownerText"], columns?.getOrNull(1)
        ).filterNotNull().mapNotNull { it.displayTextBounded() }
            .firstOrNull().orEmpty()

        if (metadataText.contains("episode", true) || metadataText.contains("podcast", true)) {
            return null
        }

        val artist = metadataText.split(" • ", " · ", " | ")
            .map(String::trim)
            .firstOrNull { it.isNotBlank() && !it.equals("song", true) && !it.equals("video", true) }
            ?: "YouTube Music"

        val durationText = sequenceOf(
            row["lengthText"], row["fixedColumns"], row["thumbnailOverlay"], row["duration"]
        ).filterNotNull().mapNotNull { it.displayTextBounded() }
            .firstNotNullOfOrNull { DURATION.find(it)?.value }

        val artwork = row["thumbnail"]?.largestThumbnailUrlBounded()
            ?: row["thumbnailRenderer"]?.largestThumbnailUrlBounded()

        return YouTubeTrack(
            videoId = videoId,
            title = title.trim(),
            artist = artist,
            durationMs = durationText?.toDurationMs() ?: 0L,
            artworkUrl = artwork
        )
    }

    private fun JsonObject.findStringBounded(key: String): String? {
        var found: String? = null
        walkBounded(maxNodes = MAX_ROW_NODES, maxDepth = MAX_DEPTH) { node ->
            if (found != null) return@walkBounded
            val obj = node as? JsonObject ?: return@walkBounded
            found = obj[key]?.primitiveText()?.takeIf(String::isNotBlank)
        }
        return found
    }

    /**
     * Resolve renderer text with a bounded iterative walk. Prefer simpleText/runs
     * over accessibility labels and navigation metadata.
     */
    private fun JsonElement.displayTextBounded(): String? {
        var found: String? = null
        walkBounded(maxNodes = MAX_TEXT_NODES, maxDepth = MAX_DEPTH) { node ->
            if (found != null) return@walkBounded
            when (node) {
                is JsonPrimitive -> node.contentOrNull
                    ?.takeIf(String::isNotBlank)
                    ?.let { found = it }
                is JsonObject -> {
                    node["simpleText"]?.primitiveText()?.takeIf(String::isNotBlank)?.let {
                        found = it
                    }
                    if (found == null) {
                        val runs = node["runs"] as? JsonArray
                        val text = runs?.mapNotNull { run ->
                            (run as? JsonObject)?.get("text")?.primitiveText()
                        }?.joinToString("")
                        if (!text.isNullOrBlank()) found = text
                    }
                }
                else -> Unit
            }
        }
        return found
    }

    private fun JsonElement.largestThumbnailUrlBounded(): String? {
        var bestUrl: String? = null
        var bestArea = -1L
        walkBounded(maxNodes = MAX_THUMBNAIL_NODES, maxDepth = MAX_DEPTH) { node ->
            val obj = node as? JsonObject ?: return@walkBounded
            val url = obj["url"]?.primitiveText()?.takeIf(String::isNotBlank) ?: return@walkBounded
            val width = obj["width"]?.primitiveText()?.toIntOrNull() ?: 0
            val height = obj["height"]?.primitiveText()?.toIntOrNull() ?: 0
            val area = width.toLong().coerceAtLeast(0L) * height.toLong().coerceAtLeast(0L)
            if (bestUrl == null || area > bestArea) {
                bestUrl = url
                bestArea = area
            }
        }
        return bestUrl
    }

    private inline fun JsonElement.walkBounded(
        maxNodes: Int,
        maxDepth: Int,
        visit: (JsonElement) -> Unit
    ) {
        val pending = ArrayDeque<Pair<JsonElement, Int>>()
        pending.addLast(this to 0)
        var visited = 0
        while (pending.isNotEmpty() && visited < maxNodes) {
            val (current, depth) = pending.removeLast()
            if (depth > maxDepth) continue
            visited++
            visit(current)
            if (depth == maxDepth) continue
            when (current) {
                is JsonObject -> current.values.forEach { child ->
                    if (pending.size < maxNodes) pending.addLast(child to depth + 1)
                }
                is JsonArray -> current.forEach { child ->
                    if (pending.size < maxNodes) pending.addLast(child to depth + 1)
                }
                else -> Unit
            }
        }
    }

    private fun JsonElement.primitiveText(): String? =
        (this as? JsonPrimitive)?.contentOrNull

    private fun String.toDurationMs(): Long {
        val parts = split(":").mapNotNull(String::toLongOrNull)
        if (parts.size !in 2..3) return 0L
        val seconds = if (parts.size == 3) {
            parts[0] * 3_600L + parts[1] * 60L + parts[2]
        } else {
            parts[0] * 60L + parts[1]
        }
        return seconds * 1_000L
    }

    private companion object {
        const val MAX_RESPONSE_NODES = 20_000
        const val MAX_ROW_NODES = 2_048
        const val MAX_TEXT_NODES = 512
        const val MAX_THUMBNAIL_NODES = 2_048
        const val MAX_DEPTH = 64
        const val MAX_TRACKS = 100
        val DURATION = Regex("(?<!\\d)(?:\\d{1,2}:)?\\d{1,2}:\\d{2}(?!\\d)")
    }
}
