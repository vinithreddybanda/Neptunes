package com.vinithreddybanda.neptune.core.lyrics

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Retrieves word-timed TTML without flattening its syllable timing metadata. */
class BetterLyricsClient(
    private val httpClient: HttpClient = HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 5_000
            socketTimeoutMillis = 10_000
        }
    },
    private val json: Json = Json { ignoreUnknownKeys = true }
) : AutoCloseable {

    suspend fun find(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String? = null
    ): String? {
        require(title.isNotBlank() && artist.isNotBlank())
        val response = httpClient.get("https://lyrics-api.boidu.dev/getLyrics") {
            parameter("s", title)
            parameter("a", artist)
            if (durationSeconds > 0) parameter("d", durationSeconds)
            if (!album.isNullOrBlank()) parameter("al", album)
        }
        if (response.status.value == 404) return null
        check(response.status.value in 200..299) {
            "Word-synced lyrics request failed with HTTP ${response.status.value}"
        }
        return json.parseToJsonElement(response.bodyAsText())
            .jsonObject["ttml"]?.jsonPrimitive?.content
            ?.trim()?.takeIf(String::isNotEmpty)
    }

    override fun close() = httpClient.close()
}
