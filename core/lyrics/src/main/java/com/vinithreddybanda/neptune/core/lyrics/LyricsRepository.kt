package com.vinithreddybanda.neptune.core.lyrics

import kotlinx.coroutines.CancellationException

data class LyricsLookup(
    val wordTimedTtml: String?,
    val lineSynced: LyricsDocument?,
    val source: LyricsSource
)

enum class LyricsSource { BetterLyrics, LrcLib, None }

/** Prefer word timing, then line-synced lyrics. Cancellation is never swallowed. */
class LyricsRepository(
    private val betterLyrics: BetterLyricsClient,
    private val lrcLib: LrcLibClient
) {
    suspend fun find(
        title: String,
        artist: String,
        durationSeconds: Int,
        album: String? = null
    ): LyricsLookup {
        val ttml = try {
            betterLyrics.find(title, artist, durationSeconds, album)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        if (!ttml.isNullOrBlank()) return LyricsLookup(ttml, null, LyricsSource.BetterLyrics)

        val lrc = try {
            lrcLib.findExact(title, artist, durationSeconds)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        return if (lrc != null) {
            LyricsLookup(null, lrc, LyricsSource.LrcLib)
        } else {
            LyricsLookup(null, null, LyricsSource.None)
        }
    }

    fun close() {
        betterLyrics.close()
        lrcLib.close()
    }
}
