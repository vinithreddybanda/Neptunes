package com.vinithreddybanda.neptune.core.innertube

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

/** Resolves a playable audio format and preserves actionable player diagnostics. */
class YouTubeStreamResolver(
    private val innertube: InnertubeClient,
    private val urlResolver: NewPipeStreamUrlResolver = NewPipeStreamUrlResolver()
) {
    suspend fun resolve(videoId: String): ResolvedAudioStream {
        val response = innertube.player(videoId, urlResolver.signatureTimestamp(videoId))
        val status = response["playabilityStatus"]?.jsonObject
        val statusCode = status?.get("status")?.jsonPrimitive?.content
        val reason = status?.get("reason")?.jsonPrimitive?.content
        if (statusCode != null && statusCode != "OK") {
            error("YouTube refused playback (" + statusCode + "): " + (reason ?: "no reason supplied"))
        }

        val streamingData = response["streamingData"]?.jsonObject
            ?: error("YouTube returned no streamingData (status=" + (statusCode ?: "unknown") + ").")
        val formats = streamingData["adaptiveFormats"]?.jsonArray.orEmpty() +
            streamingData["formats"]?.jsonArray.orEmpty()
        if (formats.isEmpty()) {
            error("YouTube returned no media formats. The player client may be restricted or the response changed.")
        }

        val failures = mutableListOf<String>()
        val candidates = mutableListOf<ResolvedAudioStream>()
        for (element in formats) {
            val format = runCatching { element.jsonObject }.getOrNull() ?: continue
            val mimeType = format["mimeType"]?.jsonPrimitive?.content ?: continue
            if (!mimeType.startsWith("audio/")) continue
            val directUrl = format["url"]?.jsonPrimitive?.content
            val cipher = format["signatureCipher"]?.jsonPrimitive?.content
                ?: format["cipher"]?.jsonPrimitive?.content
            if (directUrl.isNullOrBlank() && cipher.isNullOrBlank()) {
                failures += mimeType + " has no direct URL or cipher"
                continue
            }
            val resolvedUrl = runCatching { urlResolver.resolve(videoId, directUrl, cipher) }
                .onFailure { failures += mimeType + ": " + (it.message ?: it.javaClass.simpleName) }
                .getOrNull()
            if (resolvedUrl.isNullOrBlank()) continue
            candidates += ResolvedAudioStream(
                url = resolvedUrl,
                mimeType = mimeType,
                bitrate = format["bitrate"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                contentLength = format["contentLength"]?.jsonPrimitive?.content?.toLongOrNull(),
                expiresAtEpochSeconds = streamingData["expiresInSeconds"]?.jsonPrimitive?.content?.toLongOrNull()
                    ?.let { System.currentTimeMillis() / 1000L + it }
            )
        }
        return candidates.maxByOrNull(ResolvedAudioStream::bitrate) ?: run {
            val audioCount = formats.count { item ->
                runCatching { item.jsonObject["mimeType"]?.jsonPrimitive?.content?.startsWith("audio/") == true }
                    .getOrDefault(false)
            }
            val detail = failures.take(3).joinToString("; ")
            error(
                "No playable audio format could be resolved. Player status=" + (statusCode ?: "unknown") +
                    ", audio formats=" + audioCount + ". " +
                    (detail.ifBlank { "No supported audio URLs were present." })
            )
        }
    }
}
