package com.vinithreddybanda.neptune.core.innertube

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class ResolvedAudioStream(
    val url: String,
    val mimeType: String,
    val bitrate: Int,
    val contentLength: Long?,
    val expiresAtEpochSeconds: Long?
)

/**
 * Extracts direct audio URLs from a player response. Cipher-only formats are
 * deliberately rejected until a maintained signature decipherer is integrated.
 */
class YouTubeStreamResolver(private val innertube: InnertubeClient) {
    suspend fun resolve(videoId: String): ResolvedAudioStream {
        val response = innertube.player(videoId)
        val streamingData = response["streamingData"]?.jsonObject
            ?: error("Player response has no streamingData.")
        val formats = streamingData["adaptiveFormats"]?.jsonArray.orEmpty() +
            streamingData["formats"]?.jsonArray.orEmpty()

        val selected = formats.mapNotNull { element ->
            val format = element.jsonObject
            val mimeType = format["mimeType"]?.jsonPrimitive?.content ?: return@mapNotNull null
            if (!mimeType.startsWith("audio/")) return@mapNotNull null
            val url = format["url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val bitrate = format["bitrate"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0
            val length = format["contentLength"]?.jsonPrimitive?.content?.toLongOrNull()
            Triple(format, mimeType, url).let { tuple ->
                tuple to (bitrate to length)
            }
        }.maxByOrNull { it.second.first }
            ?: error("No directly playable audio format. Signature-cipher formats require decipher support.")

        val (format, mimeType, url) = selected.first
        val length = selected.second.second
        val expiresIn = streamingData["expiresInSeconds"]?.jsonPrimitive?.content?.toLongOrNull()
        return ResolvedAudioStream(
            url = url,
            mimeType = mimeType,
            bitrate = selected.second.first,
            contentLength = length,
            expiresAtEpochSeconds = expiresIn?.let { System.currentTimeMillis() / 1_000L + it }
        )
    }
}
