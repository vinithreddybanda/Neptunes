package com.vinithreddybanda.neptune.core.sponsorblock

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.security.MessageDigest

enum class SponsorCategory(val apiValue: String) {
    Sponsor("sponsor"),
    SelfPromotion("selfpromo"),
    Interaction("interaction"),
    Intro("intro"),
    Outro("outro"),
    Preview("preview"),
    MusicOffTopic("music_offtopic")
}

data class SkipSegment(
    val startSeconds: Double,
    val endSeconds: Double,
    val category: SponsorCategory
)

/** Uses the API's four-character hash-prefix lookup instead of disclosing raw video IDs. */
class SponsorBlockClient(
    private val httpClient: HttpClient = HttpClient(OkHttp) {
        install(HttpTimeout) {
            requestTimeoutMillis = 8_000
            connectTimeoutMillis = 4_000
            socketTimeoutMillis = 8_000
        }
    },
    private val json: Json = Json { ignoreUnknownKeys = true }
) : AutoCloseable {

    suspend fun segments(
        videoId: String,
        categories: Set<SponsorCategory> = setOf(
            SponsorCategory.Sponsor,
            SponsorCategory.SelfPromotion,
            SponsorCategory.Interaction,
            SponsorCategory.Intro,
            SponsorCategory.Outro
        )
    ): List<SkipSegment> {
        require(videoId.isNotBlank())
        if (categories.isEmpty()) return emptyList()

        val hashPrefix = MessageDigest.getInstance("SHA-256")
            .digest(videoId.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(4)

        val response = httpClient.get("https://sponsor.ajay.app/api/skipSegments/$hashPrefix") {
            parameter(
                "categories",
                categories.joinToString(prefix = "[", postfix = "]") { "\"" + it.apiValue + "\"" }
            )
        }
        if (response.status.value == 404) return emptyList()
        check(response.status.value in 200..299) {
            "SponsorBlock request failed with HTTP ${response.status.value}"
        }

        val matchingVideo = json.parseToJsonElement(response.bodyAsText()).jsonArray
            .firstOrNull { item ->
                item.jsonObject["videoID"]?.jsonPrimitive?.content == videoId
            }?.jsonObject ?: return emptyList()

        return matchingVideo["segments"]?.jsonArray.orEmpty().mapNotNull { value ->
            val item = value.jsonObject
            val categoryName = item["category"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val category = categories.firstOrNull { it.apiValue == categoryName }
                ?: return@mapNotNull null
            val range = item["segment"]?.jsonArray ?: return@mapNotNull null
            if (range.size < 2) return@mapNotNull null
            val start = range[0].jsonPrimitive.content.toDoubleOrNull() ?: return@mapNotNull null
            val end = range[1].jsonPrimitive.content.toDoubleOrNull() ?: return@mapNotNull null
            if (start < 0.0 || end <= start) return@mapNotNull null
            SkipSegment(start, end, category)
        }.sortedBy(SkipSegment::startSeconds)
    }

    override fun close() = httpClient.close()
}
