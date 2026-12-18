package com.vinithreddybanda.neptune

import android.content.Context
import com.vinithreddybanda.neptune.core.data.ListeningHistoryRepository
import com.vinithreddybanda.neptune.core.data.NeptuneDatabase
import com.vinithreddybanda.neptune.core.data.QuickPickCoordinator
import com.vinithreddybanda.neptune.core.data.QueueRepetitionGuard
import com.vinithreddybanda.neptune.core.data.RecommendationEngine
import com.vinithreddybanda.neptune.core.dedup.SongLinkResolver
import com.vinithreddybanda.neptune.core.innertube.InnertubeClient
import com.vinithreddybanda.neptune.core.innertube.InnertubeConfiguration
import com.vinithreddybanda.neptune.core.innertube.YouTubeStreamResolver
import com.vinithreddybanda.neptune.core.innertube.YouTubeMusicRepository
import com.vinithreddybanda.neptune.core.lyrics.BetterLyricsClient
import com.vinithreddybanda.neptune.core.lyrics.LrcLibClient
import com.vinithreddybanda.neptune.core.lyrics.LyricsRepository
import com.vinithreddybanda.neptune.core.player.PlaybackControllerConnection
import com.vinithreddybanda.neptune.core.sponsorblock.SponsorBlockClient

/**
 * Explicit app-level dependency graph. Network clients are lazy so cold start
 * does not perform remote work or allocate sockets before a feature needs them.
 */
class NeptuneServiceGraph(context: Context) {
    private val appContext = context.applicationContext

    val database: NeptuneDatabase by lazy {
        NeptuneDatabase.getInstance(appContext)
    }

    val innertubeClient: InnertubeClient by lazy {
        InnertubeClient(InnertubeConfiguration())
    }

    val musicRepository: YouTubeMusicRepository by lazy {
        YouTubeMusicRepository(innertubeClient)
    }

    val streamResolver: YouTubeStreamResolver by lazy {
        YouTubeStreamResolver(innertubeClient)
    }

    val lyricsRepository: LyricsRepository by lazy {
        LyricsRepository(BetterLyricsClient(), LrcLibClient())
    }

    val songLinkResolver: SongLinkResolver by lazy {
        SongLinkResolver()
    }

    val sponsorBlockClient: SponsorBlockClient by lazy {
        SponsorBlockClient()
    }

    val recommendationEngine = RecommendationEngine()
    val queueRepetitionGuard = QueueRepetitionGuard()
    val quickPickCoordinator = QuickPickCoordinator(queueRepetitionGuard)

    val listeningHistoryRepository: ListeningHistoryRepository by lazy {
        ListeningHistoryRepository(database.trackDao())
    }

    fun connectPlayback(): PlaybackControllerConnection =
        PlaybackControllerConnection(appContext)
}
