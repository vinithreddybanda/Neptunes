package com.vinithreddybanda.neptune.core.artwork

import java.net.URI
import java.util.Locale

/**
 * Provider-aware artwork URL negotiation.
 *
 * Only transforms URL formats whose sizing contract is known. Unknown hosts are
 * left untouched. Every generated URL is a candidate, not a claim that the
 * provider actually has that resolution; the UI must fall back on load failure.
 */
enum class ArtworkProvider {
    AUTO,
    YOUTUBE,
    GOOGLE_IMAGE,
    APPLE_MUSIC,
    SPOTIFY,
    DEEZER,
    SOUNDCLOUD,
    UNKNOWN
}

data class ArtworkSource(
    val url: String,
    val provider: ArtworkProvider = ArtworkProvider.AUTO
)

object ArtworkUrlResolver {
    private val googleSizeSuffix = Regex("=(?:w\\d+-h\\d+|s\\d+)[^?]*$")
    private val youtubeVideoPath = Regex("/(?:vi|vi_webp)/([A-Za-z0-9_-]{11})/[^/?]+")
    private val appleArtworkTemplate = Regex("\\{w}x\\{h}")

    fun resolve(
        source: ArtworkSource,
        targetWidth: Int = 1600,
        targetHeight: Int = targetWidth
    ): List<String> {
        val original = source.url.trim()
        if (original.isEmpty()) return emptyList()
        val provider = source.provider.takeUnless { it == ArtworkProvider.AUTO }
            ?: detectProvider(original)
        val candidates = when (provider) {
            ArtworkProvider.YOUTUBE -> youtubeCandidates(original)
            ArtworkProvider.GOOGLE_IMAGE -> googleImageCandidates(original, targetWidth, targetHeight)
            ArtworkProvider.APPLE_MUSIC -> appleMusicCandidates(original, targetWidth, targetHeight)
            ArtworkProvider.DEEZER -> deezerCandidates(original)
            ArtworkProvider.SOUNDCLOUD -> soundCloudCandidates(original)
            // Spotify returns a set of explicit image objects. The caller should
            // select the largest width/height from that set; do not rewrite CDN URLs.
            ArtworkProvider.SPOTIFY, ArtworkProvider.UNKNOWN, ArtworkProvider.AUTO -> listOf(original)
        }
        return candidates.asSequence()
            .filter(String::isNotBlank)
            .distinct()
            .toList()
    }

    fun detectProvider(url: String): ArtworkProvider {
        val host = runCatching { URI(url).host?.lowercase(Locale.ROOT).orEmpty() }.getOrDefault("")
        return when {
            host == "i.ytimg.com" || host == "img.youtube.com" || host.endsWith(".ytimg.com") ->
                ArtworkProvider.YOUTUBE
            host.endsWith("googleusercontent.com") || host.endsWith("ggpht.com") ->
                ArtworkProvider.GOOGLE_IMAGE
            host == "is1-ssl.mzstatic.com" || host.endsWith(".mzstatic.com") ->
                ArtworkProvider.APPLE_MUSIC
            host == "i.scdn.co" || host.endsWith(".scdn.co") ->
                ArtworkProvider.SPOTIFY
            host.endsWith("dzcdn.net") || host.endsWith("deezer.com") ->
                ArtworkProvider.DEEZER
            host.endsWith("sndcdn.com") || host.endsWith("soundcloud.com") ->
                ArtworkProvider.SOUNDCLOUD
            else -> ArtworkProvider.UNKNOWN
        }
    }

    private fun youtubeCandidates(url: String): List<String> {
        val uri = runCatching { URI(url) }.getOrNull() ?: return listOf(url)
        val match = youtubeVideoPath.find(uri.path.orEmpty()) ?: return listOf(url)
        val videoId = match.groupValues[1]
        val host = uri.host ?: "i.ytimg.com"
        val scheme = uri.scheme ?: "https"
        return listOf(
            "$scheme://$host/vi/$videoId/maxresdefault.jpg",
            "$scheme://$host/vi/$videoId/sddefault.jpg",
            "$scheme://$host/vi/$videoId/hq720.jpg",
            "$scheme://$host/vi/$videoId/hqdefault.jpg",
            url
        )
    }

    private fun googleImageCandidates(url: String, width: Int, height: Int): List<String> {
        val (base, query) = url.split('?', limit = 2).let { it[0] to it.getOrNull(1) }
        if (!base.contains("googleusercontent.com", ignoreCase = true) &&
            !base.contains("ggpht.com", ignoreCase = true)
        ) return listOf(url)

        val cleanBase = base.replace(googleSizeSuffix, "")
        val sizes = listOf(1600, 1200, 960, 720, 512)
        val maxDimension = maxOf(width, height).coerceAtLeast(1)
        return sizes.map { size ->
            val scale = minOf(1f, size.toFloat() / maxDimension)
            val w = (width.coerceAtLeast(1) * scale).toInt().coerceAtLeast(1)
            val h = (height.coerceAtLeast(1) * scale).toInt().coerceAtLeast(1)
            "$cleanBase=w${w}-h${h}-l90-rj" + query?.let { "?$it" }.orEmpty()
        } + url
    }

    private fun appleMusicCandidates(url: String, width: Int, height: Int): List<String> {
        if (!appleArtworkTemplate.containsMatchIn(url)) return listOf(url)
        val maxDimension = maxOf(width, height).coerceAtLeast(1)
        return listOf(1600, 1200, 1000, 800, 500).map { size ->
            val scale = minOf(1f, size.toFloat() / maxDimension)
            val w = (width.coerceAtLeast(1) * scale).toInt().coerceAtLeast(1)
            val h = (height.coerceAtLeast(1) * scale).toInt().coerceAtLeast(1)
            url.replace("{w}x{h}", "${w}x${h}")
        } + url.replace("{w}", width.toString()).replace("{h}", height.toString())
    }

    private fun deezerCandidates(url: String): List<String> {
        val dimension = Regex("/\\d+x\\d+-")
        if (!dimension.containsMatchIn(url)) return listOf(url)
        return listOf(1200, 1000, 800, 500, 250).map { size ->
            dimension.replace(url, "/${size}x${size}-")
        } + url
    }

    private fun soundCloudCandidates(url: String): List<String> {
        if (!url.contains("sndcdn.com", ignoreCase = true)) return listOf(url)
        val high = url.replace("-large.", "-t3000x3000.")
        val medium = url.replace("-large.", "-t500x500.")
        return listOf(high, medium, url)
    }
}
