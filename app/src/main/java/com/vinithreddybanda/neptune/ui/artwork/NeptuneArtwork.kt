package com.vinithreddybanda.neptune.ui.artwork

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.vinithreddybanda.neptune.core.artwork.ArtworkProvider
import com.vinithreddybanda.neptune.core.artwork.ArtworkSource
import com.vinithreddybanda.neptune.core.artwork.ArtworkUrlResolver

/**
 * Shared artwork surface for tracks, albums, playlists, charts and video cards.
 * Provider candidates are tried in descending quality; failed variants fall back
 * without exposing broken-image UI.
 */
@Composable
fun NeptuneArtwork(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    provider: ArtworkProvider = ArtworkProvider.AUTO,
    targetWidth: Int = 1600,
    targetHeight: Int = targetWidth,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable () -> Unit = {
        Box(
            Modifier.fillMaxSize().background(Color(0xFF20242C)),
            contentAlignment = Alignment.Center
        ) {}
    }
) {
    val candidates = remember(url, provider, targetWidth, targetHeight) {
        url?.takeIf(String::isNotBlank)?.let {
            ArtworkUrlResolver.resolve(ArtworkSource(it, provider), targetWidth, targetHeight)
        }.orEmpty()
    }
    var candidateIndex by remember(url, provider, targetWidth, targetHeight) { mutableIntStateOf(0) }
    var exhausted by remember(url, provider, targetWidth, targetHeight) { mutableStateOf(false) }

    Box(modifier, contentAlignment = Alignment.Center) {
        val candidate = candidates.getOrNull(candidateIndex)
        if (candidate == null || exhausted) {
            fallback()
        } else {
            key(candidate) {
                AsyncImage(
                    model = candidate,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale,
                    onError = {
                        if (candidateIndex < candidates.lastIndex) {
                            candidateIndex += 1
                        } else {
                            exhausted = true
                        }
                    }
                )
            }
        }
    }
}
