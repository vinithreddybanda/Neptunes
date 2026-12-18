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

/** Resolves player formats, including signature and throttling parameters. */
class YouTubeStreamResolver(
    private val innertube: InnertubeClient,
    private val urlResolver: NewPipeStreamUrlResolver = NewPipeStreamUrlResolver()
) {
    suspend fun resolve(videoId: String): ResolvedAudioStream {
        val signatureTimestamp = urlResolver.signatureTimestamp(videoId)
        val response = innertube.player(videoId, signatureTimestamp)
        val streamingData = response["streamingData"]?.jsonObject
            ?: error("Player response has no streamingData.")
        val formats = streamingData["adaptiveFormats"]?.jsonArray.orEmpty() +
            streamingData["formats"]?.jsonArray.orEmpty()

        val candidates = mutableListOf<ResolvedAudioStream>()
        for (element in formats) {
            val format = element.jsonObject
            val mimeType = format["mimeType"]?.jsonPrimitive?.content ?: continue
            if (!mimeType.startsWith("audio/")) continue

            val directUrl = format["url"]?.jsonPrimitive?.content
            val cipher = format["signatureCipher"]?.jsonPrimitive?.content
                ?: format["cipher"]?.jsonPrimitive?.content
            val resolvedUrl = urlResolver.resolve(videoId, directUrl, cipher) ?: continue

            candidates += ResolvedAudioStream(
                url = resolvedUrl,
                mimeType = mimeType,
                bitrate = format["bitrate"]?.jsonPrimitive?.content?.toIntOrNull() ?: 0,
                contentLength = format["contentLength"]?.jsonPrimitive?.content?.toLongOrNull(),
                expiresAtEpochSeconds = streamingData["expiresInSeconds"]
                    ?.jsonPrimitive?.content?.toLongOrNull()
                    ?.let { System.currentTimeMillis() / 1_000L + it }
            )
        }

        return candidates.maxByOrNull(ResolvedAudioStream::bitrate)
            ?: error("No playable audio formats were returned by the player.")
    }
}
