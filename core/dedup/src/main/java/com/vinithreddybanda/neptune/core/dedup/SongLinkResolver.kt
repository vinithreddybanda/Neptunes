package com.vinithreddybanda.neptune.core.dedup

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class PlatformTrack(val platform: String, val id: String, val url: String)
data class SongLinkResult(
    val canonicalId: String,
    val pageUrl: String,
    val tracks: List<PlatformTrack>
)

class SongLinkResolver(
    private val httpClient: HttpClient = HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 5_000
            socketTimeoutMillis = 10_000
        }
    },
    private val json: Json = Json { ignoreUnknownKeys = true }
) : AutoCloseable {

    suspend fun resolve(url: String): SongLinkResult {
        require(url.startsWith("https://") || url.startsWith("http://"))
        val response = httpClient.get("https://api.song.link/v1-alpha.1/links") {
            parameter("url", url)
        }
        check(response.status.value in 200..299) {
            "Song-link resolution failed with HTTP ${response.status.value}"
        }

        val root = json.parseToJsonElement(response.bodyAsText()).jsonObject
        val links = root["linksByPlatform"]?.jsonObject.orEmpty()
        val tracks = links.mapNotNull { (platform, value) ->
            val item = value.jsonObject
            val id = item["entityUniqueId"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val trackUrl = item["url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            PlatformTrack(platform, id, trackUrl)
        }
        val canonicalId = root["entityUniqueId"]?.jsonPrimitive?.content
            ?: tracks.firstOrNull()?.id
            ?: error("No canonical identity in song-link response.")

        return SongLinkResult(
            canonicalId = canonicalId,
            pageUrl = root["pageUrl"]?.jsonPrimitive?.content ?: url,
            tracks = tracks
        )
    }

    override fun close() = httpClient.close()
}
