package com.vinithreddybanda.neptune.core.player

import androidx.media3.common.MediaItem
import androidx.media3.common.Player

/**
 * Thin queue policy adapter. Media3 owns timeline transitions and gapless handoff;
 * this class only validates and submits ordered media items.
 */
class PlaybackQueueController(private val player: Player) {
    fun replace(
        items: List<MediaItem>,
        startIndex: Int = 0,
        startPositionMs: Long = 0L,
        autoplay: Boolean = true
    ) {
        require(items.isNotEmpty()) { "Playback queue cannot be empty." }
        require(startIndex in items.indices) { "Start index is outside the queue." }
        require(startPositionMs >= 0L)
        player.setMediaItems(items, startIndex, startPositionMs)
        player.prepare()
        player.playWhenReady = autoplay
    }

    fun append(items: List<MediaItem>) {
        if (items.isEmpty()) return
        player.addMediaItems(items)
    }

    fun playNext(item: MediaItem) {
        val insertAt = (player.currentMediaItemIndex + 1).coerceAtLeast(0)
        player.addMediaItem(insertAt, item)
    }

    fun move(fromIndex: Int, toIndex: Int) {
        require(fromIndex in 0 until player.mediaItemCount)
        require(toIndex in 0 until player.mediaItemCount)
        player.moveMediaItem(fromIndex, toIndex)
    }

    fun remove(index: Int) {
        require(index in 0 until player.mediaItemCount)
        player.removeMediaItem(index)
    }

    fun clear() = player.clearMediaItems()
}
