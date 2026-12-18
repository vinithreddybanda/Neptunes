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

data class LyricLine(val startTimeMs: Long, val text: String)

data class LyricsDocument(
    val plainText: String?,
    val syncedText: String?,
    val lines: List<LyricLine>,
    val instrumental: Boolean
)

class LrcLibClient(
    private val httpClient: HttpClient = HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 12_000
            connectTimeoutMillis = 6_000
            socketTimeoutMillis = 12_000
        }
    },
    private val json: Json = Json { ignoreUnknownKeys = true }
) : AutoCloseable {

    suspend fun findExact(
        title: String,
        artist: String,
        durationSeconds: Int
    ): LyricsDocument? {
        require(title.isNotBlank() && artist.isNotBlank() && durationSeconds > 0)
        val response = httpClient.get("https://lrclib.net/api/get") {
            parameter("track_name", title)
            parameter("artist_name", artist)
            parameter("duration", durationSeconds)
        }
        if (response.status.value == 404) return null
        check(response.status.value in 200..299) {
            "LRCLIB lookup failed with HTTP ${response.status.value}"
        }

        val root = json.parseToJsonElement(response.bodyAsText()).jsonObject
        val plain = root["plainLyrics"]?.jsonPrimitive?.content
        val synced = root["syncedLyrics"]?.jsonPrimitive?.content
        val instrumental = root["instrumental"]?.jsonPrimitive?.content
            ?.toBooleanStrictOrNull() ?: false

        return LyricsDocument(
            plainText = plain,
            syncedText = synced,
            lines = synced?.let(::parseLrc).orEmpty(),
            instrumental = instrumental
        )
    }

    private fun parseLrc(raw: String): List<LyricLine> {
        val timestamp = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?]""")
        return raw.lineSequence().flatMap { line ->
            val matches = timestamp.findAll(line).toList()
            if (matches.isEmpty()) emptySequence()
            else {
                val text = line.substringAfterLast("]").trim()
                matches.asSequence().map { match ->
                    val minutes = match.groupValues[1].toLong()
                    val seconds = match.groupValues[2].toLong()
                    val fraction = match.groupValues[3].padEnd(3, '0')
                        .take(3).toLongOrNull() ?: 0L
                    LyricLine(minutes * 60_000L + seconds * 1_000L + fraction, text)
                }
            }
        }.sortedBy(LyricLine::startTimeMs).toList()
    }

    override fun close() = httpClient.close()
}
