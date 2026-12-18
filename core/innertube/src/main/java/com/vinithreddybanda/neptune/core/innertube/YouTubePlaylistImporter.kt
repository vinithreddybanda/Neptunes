package com.vinithreddybanda.neptune.core.innertube

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import kotlinx.serialization.json.JsonObject

data class YouTubePlaylistReference(val playlistId: String, val browseId: String)

object YouTubePlaylistImporter {
    fun parse(url: String): YouTubePlaylistReference? = runCatching {
        val uri = URI(url)
        val host = uri.host?.lowercase().orEmpty()
        if (host !in setOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com", "youtu.be")) {
            return null
        }
        val query = uri.rawQuery.orEmpty().split('&').mapNotNull { part ->
            val pair = part.split('=', limit = 2)
            if (pair.size != 2) null else {
                URLDecoder.decode(pair[0], StandardCharsets.UTF_8) to
                    URLDecoder.decode(pair[1], StandardCharsets.UTF_8)
            }
        }.toMap()
        val id = query["list"]?.takeIf(String::isNotBlank) ?: return null
        YouTubePlaylistReference(id, "VL$id")
    }.getOrNull()

    suspend fun fetch(url: String, client: InnertubeClient): JsonObject {
        val reference = parse(url) ?: throw IllegalArgumentException("Unsupported or invalid playlist URL.")
        return client.browse(reference.browseId)
    }
}
