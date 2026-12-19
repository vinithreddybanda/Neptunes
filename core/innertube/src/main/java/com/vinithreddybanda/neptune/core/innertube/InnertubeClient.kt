package com.vinithreddybanda.neptune.core.innertube

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class InnertubeConfiguration(
    val apiKey: String? = null,
    val clientName: String = "WEB_REMIX",
    val clientId: String = "67",
    val clientVersion: String = "1.20260114.03.00",
    val userAgent: String = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0",
    val hl: String = "en",
    val gl: String = "IN"
) {
    init {
        require(clientVersion.isNotBlank())
    }
}

/** HTTP transport for search, next and player endpoints. Parsing is kept separate. */
class InnertubeClient(
    private val configuration: InnertubeConfiguration,
    private val httpClient: HttpClient = HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 8_000
            socketTimeoutMillis = 15_000
        }
    },
    private val json: Json = Json { ignoreUnknownKeys = true }
) : AutoCloseable {

    suspend fun search(query: String): JsonObject {
        require(query.isNotBlank())
        return execute("search", buildJsonObject {
            put("query", query)
            put("context", context())
        })
    }

    suspend fun browse(browseId: String, continuation: String? = null): JsonObject {
        require(browseId.isNotBlank())
        return execute("browse", buildJsonObject {
            put("browseId", browseId)
            if (!continuation.isNullOrBlank()) put("continuation", continuation)
            put("context", context())
        })
    }

    suspend fun next(videoId: String): JsonObject {
        require(videoId.isNotBlank())
        return execute("next", buildJsonObject {
            put("videoId", videoId)
            put("context", context())
        })
    }

    suspend fun player(videoId: String, signatureTimestamp: Int? = null): JsonObject {
        require(videoId.isNotBlank())
        return execute("player", buildJsonObject {
            put("videoId", videoId)
            put("context", context())
            if (signatureTimestamp != null) {
                put("playbackContext", buildJsonObject {
                    put("contentPlaybackContext", buildJsonObject {
                        put("signatureTimestamp", signatureTimestamp)
                    })
                })
            }
        })
    }

    private suspend fun execute(endpoint: String, payload: JsonObject): JsonObject {
        val response = httpClient.post("https://music.youtube.com/youtubei/v1/$endpoint") {
            parameter("prettyPrint", false)
            configuration.apiKey?.takeIf(String::isNotBlank)?.let { parameter("key", it) }
            contentType(ContentType.Application.Json)
            header("X-Goog-Api-Format-Version", "1")
            header("X-Origin", "https://music.youtube.com")
            header("Referer", "https://music.youtube.com/")
            header("Accept", "application/json")
            header("Accept-Language", "${configuration.hl}-${configuration.gl},${configuration.hl};q=0.9")
            header("X-YouTube-Client-Name", configuration.clientId)
            header("X-YouTube-Client-Version", configuration.clientVersion)
            header("User-Agent", configuration.userAgent)
            setBody(payload.toString())
        }
        val body = response.bodyAsText()
        check(response.status.value in 200..299) {
            "InnerTube $endpoint failed with HTTP ${response.status.value}: ${body.take(256)}"
        }
        return json.parseToJsonElement(body) as? JsonObject
            ?: error("InnerTube $endpoint returned a non-object response.")
    }

    private fun context() = buildJsonObject {
        put("client", buildJsonObject {
            put("clientName", configuration.clientName)
            put("clientVersion", configuration.clientVersion)
            put("hl", configuration.hl)
            put("gl", configuration.gl)
        })
    }

    override fun close() = httpClient.close()
}
