package com.vinithreddybanda.neptune.core.innertube

import kotlinx.coroutines.CancellationException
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

/**
 * Parses the documented renderer paths used by YouTube Music's InnerTube
 * search and browse responses. Deliberately does not recursively scan arbitrary
 * JSON: unrelated nested IDs/text are not music results.
 */
class YouTubeMusicRepository(private val client: InnertubeClient) {
    suspend fun search(query: String): List<YouTubeTrack> {
        require(query.isNotBlank())
        return parseSearch(client.search(query))
    }

    suspend fun home(): List<YouTubeTrack> {
        val response = try {
            client.browse("FEmusic_home")
        } catch (cancelled: CancellationException) {
            throw cancelled
        }
        val homeTracks = parseHome(response)
        return if (homeTracks.isNotEmpty()) homeTracks else search("Top songs")
    }

    internal fun parseSearch(root: JsonObject): List<YouTubeTrack> {
        val sectionList = root.searchSectionList() ?: return emptyList()
        val tracks = LinkedHashMap<String, YouTubeTrack>()
        val sections = sectionList.array("contents").orEmpty()

        sections.forEach { section ->
            val obj = section.objectOrNull() ?: return@forEach
            obj.objectOrNull("musicShelfRenderer")
                ?.array("contents")
                .orEmpty()
                .forEach { content ->
                    content.objectOrNull()?.objectOrNull("musicResponsiveListItemRenderer")
                        ?.let(::parseResponsiveRow)
                        ?.let { tracks.putIfAbsent(it.videoId, it) }
                }

            obj.objectOrNull("itemSectionRenderer")
                ?.array("contents")
                .orEmpty()
                .forEach { content ->
                    val item = content.objectOrNull() ?: return@forEach
                    val row = item.objectOrNull("musicResponsiveListItemRenderer")
                    val parsed = row?.let(::parseResponsiveRow)
                        ?: item.objectOrNull("musicCardShelfRenderer")?.let(::parseCardShelf)
                    parsed?.let { tracks.putIfAbsent(it.videoId, it) }
                }

            // Some search clients return music rows directly in a card shelf.
            obj.objectOrNull("musicCardShelfRenderer")
                ?.let(::parseCardShelf)
                ?.let { tracks.putIfAbsent(it.videoId, it) }

            if (tracks.size >= MAX_RESULTS) return tracks.values.take(MAX_RESULTS)
        }
        return tracks.values.take(MAX_RESULTS)
    }

    internal fun parseHome(root: JsonObject): List<YouTubeTrack> {
        val sectionList = root.objectOrNull("contents")
            ?.objectOrNull("singleColumnBrowseResultsRenderer")
            ?.array("tabs")
            ?.firstOrNull()
            ?.objectOrNull()
            ?.objectOrNull("tabRenderer")
            ?.objectOrNull("content")
            ?.objectOrNull("sectionListRenderer")
            ?: root.objectOrNull("contents")?.objectOrNull("sectionListRenderer")
            ?: return emptyList()

        val tracks = LinkedHashMap<String, YouTubeTrack>()
        sectionList.array("contents").orEmpty().forEach { section ->
            val obj = section.objectOrNull() ?: return@forEach

            // Home's horizontal shelves are MusicCarouselShelfRenderer ->
            // MusicTwoRowItemRenderer, not a flat list of responsive rows.
            obj.objectOrNull("musicCarouselShelfRenderer")
                ?.array("contents")
                .orEmpty()
                .forEach { content ->
                    val item = content.objectOrNull()?.objectOrNull("musicTwoRowItemRenderer")
                        ?: return@forEach
                    parseTwoRowSong(item)?.let { tracks.putIfAbsent(it.videoId, it) }
                }

            obj.objectOrNull("musicShelfRenderer")
                ?.array("contents")
                .orEmpty()
                .forEach { content ->
                    content.objectOrNull()?.objectOrNull("musicResponsiveListItemRenderer")
                        ?.let(::parseResponsiveRow)
                        ?.let { tracks.putIfAbsent(it.videoId, it) }
                }

            if (tracks.size >= MAX_RESULTS) return tracks.values.take(MAX_RESULTS)
        }
        return tracks.values.take(MAX_RESULTS)
    }

    private fun parseResponsiveRow(row: JsonObject): YouTubeTrack? {
        val navigation = row.objectOrNull("navigationEndpoint")
        val videoId = row.objectOrNull("playlistItemData")?.string("videoId")
            ?: navigation?.objectOrNull("watchEndpoint")?.string("videoId")
            ?: row.objectOrNull("overlay")
                ?.objectOrNull("musicItemThumbnailOverlayRenderer")
                ?.objectOrNull("content")
                ?.objectOrNull("musicPlayButtonRenderer")
                ?.objectOrNull("playNavigationEndpoint")
                ?.objectOrNull("watchEndpoint")
                ?.string("videoId")
            ?: return null

        val columns = row.array("flexColumns").orEmpty()
        val title = columns.getOrNull(0)
            ?.objectOrNull()
            ?.objectOrNull("musicResponsiveListItemFlexColumnRenderer")
            ?.objectOrNull("text")
            ?.displayText()
            ?.takeIf(String::isNotBlank)
            ?: return null

        val artist = columns.getOrNull(1)
            ?.objectOrNull()
            ?.objectOrNull("musicResponsiveListItemFlexColumnRenderer")
            ?.objectOrNull("text")
            ?.displayText()
            ?.split(" • ", " · ", " | ")
            ?.firstOrNull { it.isNotBlank() && !it.equals("Song", true) && !it.equals("Video", true) }
            ?: "YouTube Music"

        val duration = row.array("fixedColumns").orEmpty()
            .firstOrNull()
            ?.objectOrNull()
            ?.objectOrNull("musicResponsiveListItemFixedColumnRenderer")
            ?.objectOrNull("text")
            ?.displayText()
            ?.let(DURATION::find)
            ?.value
            ?.toDurationMs()
            ?: 0L

        val artwork = row.objectOrNull("thumbnail")
            ?.musicThumbnailUrl()
            ?: row.objectOrNull("thumbnailRenderer")?.musicThumbnailUrl()

        return YouTubeTrack(videoId, title.trim(), artist.trim(), duration, artwork)
    }

    private fun parseCardShelf(card: JsonObject): YouTubeTrack? {
        val videoId = card.objectOrNull("onTap")
            ?.objectOrNull("watchEndpoint")
            ?.string("videoId")
            ?: return null
        val title = card.objectOrNull("title")?.displayText()?.takeIf(String::isNotBlank)
            ?: return null
        val artist = card.objectOrNull("subtitle")?.displayText()
            ?.split(" • ", " · ", " | ")
            ?.firstOrNull { it.isNotBlank() }
            ?: "YouTube Music"
        val artwork = card.objectOrNull("thumbnail")?.musicThumbnailUrl()
        return YouTubeTrack(videoId, title.trim(), artist.trim(), 0L, artwork)
    }

    private fun parseTwoRowSong(item: JsonObject): YouTubeTrack? {
        val videoId = item.objectOrNull("navigationEndpoint")
            ?.objectOrNull("watchEndpoint")
            ?.string("videoId")
            ?: return null
        val title = item.objectOrNull("title")?.displayText()?.takeIf(String::isNotBlank)
            ?: return null
        val artist = item.objectOrNull("subtitle")?.displayText()
            ?.split(" • ", " · ", " | ")
            ?.firstOrNull { it.isNotBlank() }
            ?: "YouTube Music"
        val artwork = item.objectOrNull("thumbnailRenderer")?.musicThumbnailUrl()
        return YouTubeTrack(videoId, title.trim(), artist.trim(), 0L, artwork)
    }

    private fun JsonObject.searchSectionList(): JsonObject? {
        val contents = objectOrNull("contents") ?: return null
        return contents.objectOrNull("tabbedSearchResultsRenderer")
            ?.array("tabs")?.firstOrNull()
            ?.objectOrNull()?.objectOrNull("tabRenderer")
            ?.objectOrNull("content")?.objectOrNull("sectionListRenderer")
            ?: contents.objectOrNull("twoColumnSearchResultsRenderer")
                ?.objectOrNull("primaryContents")
                ?.objectOrNull("sectionListRenderer")
            ?: contents.objectOrNull("sectionListRenderer")
    }

    private fun JsonObject.musicThumbnailUrl(): String? {
        val thumbnail = objectOrNull("musicThumbnailRenderer")
            ?.objectOrNull("thumbnail")
            ?: objectOrNull("croppedSquareThumbnailRenderer")
                ?.objectOrNull("thumbnail")
            ?: objectOrNull("thumbnail")
        val candidates = thumbnail?.array("thumbnails").orEmpty()
        return candidates.mapNotNull { candidate ->
            val obj = candidate.objectOrNull() ?: return@mapNotNull null
            val url = obj.string("url") ?: return@mapNotNull null
            val width = obj.string("width")?.toLongOrNull() ?: 0L
            val height = obj.string("height")?.toLongOrNull() ?: 0L
            Triple(url, width * height, width)
        }.maxWithOrNull(compareBy<Triple<String, Long, Long>> { it.second }.thenBy { it.third })?.first
    }

    private fun JsonElement.displayText(): String? {
        val obj = objectOrNull()
        obj?.string("simpleText")?.takeIf(String::isNotBlank)?.let { return it }
        obj?.array("runs")?.let { runs ->
            val text = runs.mapNotNull { it.objectOrNull()?.string("text") }.joinToString("")
            if (text.isNotBlank()) return text
        }
        return primitiveText()
    }

    private fun JsonElement.objectOrNull(): JsonObject? = this as? JsonObject
    private fun JsonElement.objectOrNull(key: String): JsonObject? =
        (this as? JsonObject)?.get(key) as? JsonObject
    private fun JsonElement.array(key: String): JsonArray? =
        (this as? JsonObject)?.get(key) as? JsonArray
    private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray
    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonElement.string(key: String): String? =
        (this as? JsonObject)?.string(key)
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
        const val MAX_RESULTS = 100
        val DURATION = Regex("(?<!\\d)(?:\\d{1,2}:)?\\d{1,2}:\\d{2}(?!\\d)")
    }
}
