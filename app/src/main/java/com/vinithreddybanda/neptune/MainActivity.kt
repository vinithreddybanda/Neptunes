package com.vinithreddybanda.neptune

import android.net.Uri
import android.os.Bundle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.vinithreddybanda.neptune.ui.artwork.NeptuneArtwork
import com.vinithreddybanda.neptune.core.data.TrackEntity
import com.vinithreddybanda.neptune.core.innertube.YouTubeTrack
import com.vinithreddybanda.neptune.core.innertube.CatalogPage
import com.vinithreddybanda.neptune.core.innertube.CatalogSection
import com.vinithreddybanda.neptune.core.innertube.CatalogChip
import com.vinithreddybanda.neptune.core.innertube.CatalogItem
import com.vinithreddybanda.neptune.core.innertube.CatalogItemType
import com.vinithreddybanda.neptune.core.player.PlaybackControllerConnection
import com.vinithreddybanda.neptune.core.player.PlaybackQueueController
import com.vinithreddybanda.neptune.core.ui.NeptunePageTransition
import com.vinithreddybanda.neptune.ui.components.icons.NeptuneIcon
import com.vinithreddybanda.neptune.ui.components.icons.NeptuneSymbol
import com.vinithreddybanda.neptune.ui.components.navigation.NeptuneCapsuleNavigation
import com.vinithreddybanda.neptune.ui.components.navigation.NeptuneNavigationItem
import com.vinithreddybanda.neptune.ui.theme.NeptuneTypography
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executor

private val Ink = Color(0xFF090909)
private val Panel = Color(0xFF151515)
private val Elevated = Color(0xFF202020)
private val Hairline = Color(0xFF292929)
private val Paper = Color(0xFFF5F5F5)
private val Muted = Color(0xFF929292)
private val Accent = Color(0xFFD7E2FF)

private enum class Destination(val label: String, val symbol: NeptuneSymbol) {
    Home("Home", NeptuneSymbol.Home),
    Search("Search", NeptuneSymbol.Search),
    Library("Library", NeptuneSymbol.Library)
}

private data class PlaybackUiState(
    val title: String = "",
    val artist: String = "",
    val artwork: String? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val hasItem: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveMode()
        setContent {
            MaterialTheme(
                typography = NeptuneTypography,
                colorScheme = darkColorScheme(
                    background = Ink,
                    surface = Panel,
                    onBackground = Paper,
                    onSurface = Paper,
                    primary = Paper,
                    onPrimary = Ink,
                    secondary = Muted
                )
            ) {
                NeptuneMusicApp()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveMode()
    }

    private fun enableImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }
    }
}

@Composable
private fun NeptuneMusicApp() {
    val context = LocalContext.current
    val application = context.applicationContext as NeptuneApplication
    val graph = remember { application.services }
    val connection = remember { graph.connectPlayback() }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var destination by remember { mutableStateOf(Destination.Home) }
    var fullPlayerVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var homeTracks by remember { mutableStateOf<List<YouTubeTrack>>(emptyList()) }
    var homeCatalog by remember { mutableStateOf<CatalogPage?>(null) }
    var searchTracks by remember { mutableStateOf<List<YouTubeTrack>>(emptyList()) }
    var searchCatalog by remember { mutableStateOf<CatalogPage?>(null) }
    var searchLoading by remember { mutableStateOf(false) }
    var homeLoading by remember { mutableStateOf(true) }
    var homeError by remember { mutableStateOf<String?>(null) }
    var homeRetryToken by remember { mutableStateOf(0) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var searchRetryToken by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var playback by remember { mutableStateOf(PlaybackUiState()) }
    val scope = rememberCoroutineScope()

    DisposableEffect(connection) {
        val future = connection.controllerFuture
        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess { connected ->
                        controller = connected
                        playback = connected.toPlaybackUiState()
                    }
                    .onFailure { errorMessage = "Playback service could not connect: ${it.message}" }
            },
            Executor { command -> command.run() }
        )
        onDispose {
            controller = null
            connection.release()
        }
    }

    LaunchedEffect(controller) {
        val active = controller ?: return@LaunchedEffect
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playback = active.toPlaybackUiState().copy(isPlaying = isPlaying)
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                playback = active.toPlaybackUiState()
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                playback = active.toPlaybackUiState()
            }
        }
        active.addListener(listener)
        try {
            while (true) {
                playback = active.toPlaybackUiState()
                delay(500)
            }
        } finally {
            active.removeListener(listener)
        }
    }

    LaunchedEffect(homeRetryToken) {
        homeLoading = true
        homeError = null
        try {
            val page = withContext(Dispatchers.IO) { loadHomeCatalog(graph) }
            homeCatalog = page
            homeTracks = page.toPlayableTracks()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            homeError = failure.message?.takeIf(String::isNotBlank)
                ?: "The music service could not return Home data."
        } finally {
            homeLoading = false
        }
    }

    LaunchedEffect(searchQuery, searchRetryToken) {
        if (searchQuery.isBlank()) {
            searchTracks = emptyList()
            searchCatalog = null
            searchError = null
            searchLoading = false
            return@LaunchedEffect
        }

        searchLoading = true
        searchError = null
        searchTracks = emptyList()
        searchCatalog = null
        try {
            delay(380)
            val page = withContext(Dispatchers.IO) {
                graph.musicRepository.searchPage(searchQuery.trim())
            }
            searchCatalog = page
            searchTracks = page.toPlayableTracks()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            searchError = failure.message?.takeIf(String::isNotBlank)
                ?: "The music service could not complete this search."
        } finally {
            searchLoading = false
        }
    }

    BackHandler(enabled = fullPlayerVisible) { fullPlayerVisible = false }

    Box(Modifier.fillMaxSize().background(Ink)) {
        Column(Modifier.fillMaxSize()) {
            AppHeader(
                destination = destination,
                onAccountClick = { errorMessage = "YouTube Music account linking needs a configured Google OAuth client. Anonymous browsing and playback remain available." }
            )
            NeptunePageTransition(
                targetState = destination,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    Destination.Home -> HomeScreen(
                        tracks = homeTracks,
                        page = homeCatalog,
                        loading = homeLoading,
                        error = homeError,
                        onRetry = { homeRetryToken += 1 },
                        onTrackClick = { track -> playTrack(track, homeTracks, controller, graph, scope) { errorMessage = it } },
                        onCatalogItemClick = { item ->
                            item.videoId?.let { id ->
                                val track = YouTubeTrack(id, item.title, item.subtitle.substringBefore(" • ").ifBlank { "YouTube Music" }, item.durationMs, item.artworkUrl)
                                playTrack(track, homeTracks.ifEmpty { listOf(track) }, controller, graph, scope) { errorMessage = it }
                            } ?: item.browseId?.let { browseId ->
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { graph.musicRepository.browse(browseId) } }
                                        .onSuccess { homeCatalog = it.copy(title = item.title) }
                                        .onFailure { errorMessage = "Could not open ${item.title}: ${it.message}" }
                                }
                            } ?: item.playlistId?.let { playlistId ->
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { graph.musicRepository.playlist(playlistId) } }
                                        .onSuccess { homeCatalog = it.copy(title = item.title) }
                                        .onFailure { errorMessage = "Could not open playlist: ${it.message}" }
                                }
                            }
                        },
                        onChipClick = { chip ->
                            chip.browseId?.let { browseId ->
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { graph.musicRepository.browse(browseId, chip.params) } }
                                        .onSuccess { homeCatalog = it.copy(title = chip.title) }
                                        .onFailure { errorMessage = "Could not load ${chip.title}: ${it.message}" }
                                }
                            }
                        },
                        onOpenSearch = { destination = Destination.Search }
                    )
                    Destination.Search -> SearchScreen(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        tracks = searchTracks,
                        page = searchCatalog,
                        loading = searchLoading,
                        error = searchError,
                        onRetry = { searchRetryToken += 1 },
                        onSearch = { searchQuery = it },
                        onTrackClick = { track -> playTrack(track, searchTracks, controller, graph, scope) { errorMessage = it } },
                        onCatalogItemClick = { item ->
                            item.videoId?.let { id ->
                                val track = YouTubeTrack(id, item.title, item.subtitle.substringBefore(" • ").ifBlank { "YouTube Music" }, item.durationMs, item.artworkUrl)
                                playTrack(track, searchTracks.ifEmpty { listOf(track) }, controller, graph, scope) { errorMessage = it }
                            } ?: item.browseId?.let { browseId ->
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { graph.musicRepository.browse(browseId) } }
                                        .onSuccess { searchCatalog = it.copy(title = item.title) }
                                        .onFailure { errorMessage = "Could not open ${item.title}: ${it.message}" }
                                }
                            }
                        }
                    )
                    Destination.Library -> LibraryScreen(
                        tracks = graph.listeningHistoryRepository.observeLibrary(),
                        onTrackClick = { track ->
                            val candidate = YouTubeTrack(
                                videoId = track.videoId,
                                title = track.title,
                                artist = track.artist,
                                durationMs = track.durationMs,
                                artworkUrl = track.artworkUrl
                            )
                            playTrack(candidate, listOf(candidate), controller, graph, scope) { errorMessage = it }
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = playback.hasItem && !fullPlayerVisible,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 86.dp),
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut() + slideOutVertically { it / 3 }
        ) {
            MiniPlayer(
                state = playback,
                onOpen = { fullPlayerVisible = true },
                onPlayPause = { controller?.let { if (it.isPlaying) it.pause() else it.play() } },
                onNext = { controller?.seekToNext() }
            )
        }

        AnimatedVisibility(
            visible = !fullPlayerVisible,
            modifier = Modifier.align(Alignment.BottomCenter).padding(
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 8.dp
            ),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NeptuneCapsuleNavigation(
                items = Destination.entries.map {
                    NeptuneNavigationItem(it.name, it.symbol, it.label)
                },
                selectedId = destination.name,
                onItemSelected = { destination = Destination.valueOf(it) },
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        AnimatedVisibility(
            visible = fullPlayerVisible,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 12 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 12 })
        ) {
            FullPlayer(
                state = playback,
                onClose = { fullPlayerVisible = false },
                onPlayPause = { controller?.let { if (it.isPlaying) it.pause() else it.play() } },
                onPrevious = { controller?.seekToPrevious() },
                onNext = { controller?.seekToNext() },
                onSeek = { controller?.seekTo(it) }
            )
        }

        errorMessage?.let { message ->
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    .clickable { errorMessage = null },
                color = Elevated,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)
            ) {
                Text(message, color = Paper, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
            }
        }
    }
}

private suspend fun loadHomeCatalog(graph: NeptuneServiceGraph): CatalogPage {
    val page = graph.musicRepository.homePage()
    if (page.items.isNotEmpty()) return page

    // Only fall back when the Home response contains no parseable catalog items.
    val fallback = graph.musicRepository.searchPage("Top songs")
    if (fallback.items.isNotEmpty()) return fallback.copy(title = "Popular music")

    throw IllegalStateException(
        "The service responded, but no catalog items could be parsed from Home or the fallback search."
    )
}

private fun CatalogPage.toPlayableTracks(): List<YouTubeTrack> = items
    .filter { it.type == CatalogItemType.SONG || it.type == CatalogItemType.VIDEO }
    .mapNotNull { item ->
        val id = item.videoId ?: return@mapNotNull null
        YouTubeTrack(id, item.title, item.subtitle.substringBefore(" • ").ifBlank { "YouTube Music" }, item.durationMs, item.artworkUrl)
    }.distinctBy(YouTubeTrack::videoId)

private fun MediaController.toPlaybackUiState(): PlaybackUiState {
    val item = currentMediaItem ?: return PlaybackUiState()
    val metadata = item.mediaMetadata
    val duration = duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
    return PlaybackUiState(
        title = metadata.title?.toString().orEmpty(),
        artist = metadata.artist?.toString().orEmpty(),
        artwork = metadata.artworkUri?.toString(),
        isPlaying = isPlaying,
        durationMs = duration,
        positionMs = currentPosition.coerceAtLeast(0L),
        hasItem = true
    )
}

private fun playTrack(
    track: YouTubeTrack,
    source: List<YouTubeTrack>,
    controller: MediaController?,
    graph: NeptuneServiceGraph,
    scope: kotlinx.coroutines.CoroutineScope,
    onError: (String) -> Unit
) {
    val active = controller ?: run {
        onError("Playback is still connecting. Try again in a moment.")
        return
    }
    scope.launch {
        runCatching {
            val queue = source.distinctBy { it.videoId }
            val selectedIndex = queue.indexOfFirst { it.videoId == track.videoId }
            val ordered = (if (selectedIndex >= 0) queue.drop(selectedIndex) else listOf(track))
                .take(6)
                .ifEmpty { listOf(track) }

            // Start the selected song immediately; resolve following queue items off the UI thread.
            val firstStream = withContext(Dispatchers.IO) {
                graph.streamResolver.resolve(track.videoId)
            }
            val firstItem = MediaItem.Builder()
                .setMediaId(track.videoId)
                .setUri(Uri.parse(firstStream.url))
                .setMediaMetadata(track.toMediaMetadata())
                .build()
            withContext(Dispatchers.Main) {
                PlaybackQueueController(active).replace(listOf(firstItem), autoplay = true)
            }
            withContext(Dispatchers.IO) {
                val dao = graph.database.trackDao()
                val existing = dao.findByVideoId(track.videoId)
                val now = System.currentTimeMillis()
                dao.upsert(
                    track.toEntity(now).copy(
                        addedAtEpochMs = existing?.addedAtEpochMs ?: now,
                        playCount = (existing?.playCount ?: 0) + 1
                    )
                )
            }

            scope.launch {
                ordered.drop(1).forEach { candidate ->
                    val nextItem = runCatching {
                        val stream = withContext(Dispatchers.IO) {
                            graph.streamResolver.resolve(candidate.videoId)
                        }
                        MediaItem.Builder()
                            .setMediaId(candidate.videoId)
                            .setUri(Uri.parse(stream.url))
                            .setMediaMetadata(candidate.toMediaMetadata())
                            .build()
                    }.getOrNull() ?: return@forEach
                    PlaybackQueueController(active).append(listOf(nextItem))
                }
            }
        }.onFailure {
            onError("Could not start this track: ${it.message ?: "stream unavailable"}")
        }
    }
}
private fun YouTubeTrack.toMediaMetadata(): MediaMetadata =
    MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setArtworkUri(artworkUrl?.let(Uri::parse))
        .build()

private fun YouTubeTrack.toEntity(now: Long = System.currentTimeMillis()): TrackEntity {
    val normalizedTitle = title.trim().lowercase()
    val normalizedArtist = artist.trim().lowercase()
    return TrackEntity(
        canonicalId = videoId,
        videoId = videoId,
        title = title,
        artist = artist,
        album = null,
        durationMs = durationMs,
        artworkUrl = artworkUrl,
        normalizedTitle = normalizedTitle,
        normalizedArtist = normalizedArtist,
        addedAtEpochMs = now,
        lastPlayedAtEpochMs = now,
        playCount = 1
    )
}

@Composable
private fun AppHeader(destination: Destination, onAccountClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 22.dp, end = 18.dp, top = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("NEPTUNES", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.2.sp)
            Text(destination.label, color = Paper, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp)
        }
        Surface(
            modifier = Modifier.size(40.dp).clickable(onClick = onAccountClick),
            shape = CircleShape,
            color = Panel,
            border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)
        ) {
            Box(contentAlignment = Alignment.Center) {
                NeptuneIcon(NeptuneSymbol.Person, "Account", size = 19.dp, tint = Paper)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    tracks: List<YouTubeTrack>,
    page: CatalogPage?,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onTrackClick: (YouTubeTrack) -> Unit,
    onCatalogItemClick: (CatalogItem) -> Unit,
    onChipClick: (CatalogChip) -> Unit,
    onOpenSearch: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Made for your\nmoments.", color = Paper, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.5).sp)
                Text("A quieter place for everything you play.", color = Muted, fontSize = 13.sp)
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSearch),
                    shape = RoundedCornerShape(16.dp), color = Panel,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)
                ) {
                    Row(Modifier.padding(horizontal = 15.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                        NeptuneIcon(NeptuneSymbol.Search, null, tint = Muted, size = 19.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Find songs, artists, albums", color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }
        if (!page?.chips.isNullOrEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(page!!.chips, key = { it.title + (it.browseId ?: "") }) { chip ->
                        Surface(
                            modifier = Modifier.clickable { onChipClick(chip) },
                            shape = CircleShape,
                            color = if (chip.selected) Paper else Panel,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)
                        ) {
                            Text(chip.title, color = if (chip.selected) Ink else Paper, fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp))
                        }
                    }
                }
            }
        }
        if (loading) {
            item { LoadingState("Finding something worth playing…") }
        } else if (!error.isNullOrBlank()) {
            item { EmptyState("Couldn't load music", error, onRetry) }
        } else if (page?.sections.isNullOrEmpty() && tracks.isEmpty()) {
            item { EmptyState("Nothing here yet", "The catalog returned no music for this page. Try again.", onRetry) }
        } else {
            items(page?.sections.orEmpty(), key = CatalogSection::id) { section ->
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    if (section.title.isNotBlank()) SectionTitle(section.title.uppercase())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(section.items, key = CatalogItem::id) { item ->
                            Surface(
                                modifier = Modifier.width(124.dp).clickable { onCatalogItemClick(item) },
                                color = Color.Transparent
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Artwork(item.artworkUrl, Modifier.size(124.dp), item.title)
                                    Text(item.title, color = Paper, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                    Text(item.subtitle.ifBlank { item.type.name.lowercase().replaceFirstChar(Char::uppercase) },
                                        color = Muted, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
            if (page?.sections.isNullOrEmpty() && tracks.isNotEmpty()) {
                item { SectionTitle("QUICK PICKS") }
                items(tracks.take(30), key = YouTubeTrack::videoId) { track ->
                    TrackRow(track = track, onClick = { onTrackClick(track) })
                }
            }
        }
        item {
            Text("Discover music from the connected catalog. Shelves and categories are supplied by the service; Neptunes controls how they are presented.",
                color = Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 8.dp, bottom = 20.dp))
        }
    }
}

@Composable
private fun SearchScreen(
    query: String, onQueryChange: (String) -> Unit, tracks: List<YouTubeTrack>,
    page: CatalogPage?, loading: Boolean, error: String?, onRetry: () -> Unit,
    onSearch: (String) -> Unit, onTrackClick: (YouTubeTrack) -> Unit,
    onCatalogItemClick: (CatalogItem) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Surface(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), color = Panel,
            shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)) {
            Row(Modifier.padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                NeptuneIcon(NeptuneSymbol.Search, null, tint = Muted, size = 19.dp)
                Spacer(Modifier.width(10.dp))
                BasicTextField(value = query, onValueChange = onQueryChange, modifier = Modifier.weight(1f),
                    singleLine = true, textStyle = MaterialTheme.typography.bodyLarge.copy(color = Paper, fontSize = 14.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    decorationBox = { inner -> Box { if (query.isEmpty()) Text("Songs, artists, albums…", color = Muted, fontSize = 14.sp); inner() } })
                if (query.isNotEmpty()) Text("×", color = Muted, fontSize = 22.sp,
                    modifier = Modifier.clickable { onQueryChange("") }.padding(start = 8.dp))
            }
        }
        when {
            loading -> LoadingState("Searching the music catalog…")
            !error.isNullOrBlank() -> EmptyState("Search couldn't load", error, onRetry)
            query.isBlank() -> Column(Modifier.padding(horizontal = 22.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("START WITH A SEARCH")
                Text("Search songs, artists, albums, playlists and videos.", color = Muted, fontSize = 13.sp)
            }
            page?.sections.isNullOrEmpty() && tracks.isEmpty() -> EmptyState("No results", "Try a different title or artist.", onRetry)
            else -> LazyColumn(Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 170.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                if (!page?.chips.isNullOrEmpty()) item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(page!!.chips, key = { it.title + (it.browseId ?: "") }) { chip ->
                            Surface(Modifier.clickable {
                                chip.browseId?.let { onCatalogItemClick(CatalogItem(it, CatalogItemType.UNKNOWN, chip.title, browseId = it)) }
                            }, shape = CircleShape, color = if (chip.selected) Paper else Panel,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)) {
                                Text(chip.title, color = if (chip.selected) Ink else Paper, fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                            }
                        }
                    }
                }
                items(page?.sections.orEmpty(), key = CatalogSection::id) { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (section.title.isNotBlank()) SectionTitle(section.title.uppercase())
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(section.items, key = CatalogItem::id) { item ->
                                Surface(Modifier.width(124.dp).clickable { onCatalogItemClick(item) }, color = Color.Transparent) {
                                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Artwork(item.artworkUrl, Modifier.size(124.dp), item.title)
                                        Text(item.title, color = Paper, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                        Text(item.subtitle.ifBlank { item.type.name.lowercase().replaceFirstChar(Char::uppercase) },
                                            color = Muted, fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
                if (page?.sections.isNullOrEmpty()) {
                    item { SectionTitle("TOP RESULTS") }
                    items(tracks, key = YouTubeTrack::videoId) { track -> TrackRow(track = track, onClick = { onTrackClick(track) }) }
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    tracks: kotlinx.coroutines.flow.Flow<List<TrackEntity>>,
    onTrackClick: (TrackEntity) -> Unit
) {
    val library by produceState(initialValue = emptyList<TrackEntity>(), tracks) {
        tracks.collect { value = it }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Your music,\nkept close.", color = Paper, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
            Text("${library.size} saved tracks", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        item {
            Surface(color = Panel, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Color(0xFF303A4A), Color(0xFF171B22)))), contentAlignment = Alignment.Center) {
                        NeptuneIcon(NeptuneSymbol.Heart, null, tint = Paper, size = 21.dp)
                    }
                    Column(Modifier.weight(1f).padding(start = 13.dp)) {
                        Text("Liked & saved", color = Paper, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Tracks played on this device", color = Muted, fontSize = 11.sp)
                    }
                    Text(library.size.toString(), color = Muted, fontSize = 12.sp)
                }
            }
        }
        if (library.isEmpty()) {
            item { EmptyState("Your library is empty", "Play a track and it will be saved here on this device.") }
        } else {
            item { SectionTitle("RECENTLY PLAYED") }
            items(library, key = { it.canonicalId }) { track ->
                LibraryTrackRow(track, onClick = { onTrackClick(track) })
            }
        }
        item {
            Text("Library data stays on this device. Account sync is not enabled until you connect an authenticated YouTube Music session.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun MiniPlayer(
    state: PlaybackUiState,
    onOpen: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).clickable(onClick = onOpen),
        color = Color(0xFF202020),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF363636)),
        shadowElevation = 14.dp
    ) {
        Column {
            Row(Modifier.padding(horizontal = 11.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Artwork(state.artwork, Modifier.size(42.dp), state.title)
                Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                    Text(state.title, color = Paper, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(state.artist, color = Muted, fontSize = 10.sp, maxLines = 1)
                }
                PlayerIconButton(if (state.isPlaying) NeptuneSymbol.Pause else NeptuneSymbol.Play, if (state.isPlaying) "Pause" else "Play", onPlayPause)
                PlayerIconButton(NeptuneSymbol.Next, "Next", onNext)
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(Hairline)) {
                Box(Modifier.fillMaxWidth((state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)).height(2.dp).background(Accent))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullPlayer(
    state: PlaybackUiState,
    onClose: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit
) {
    var dragPosition by remember(state.title) { mutableFloatStateOf(state.positionMs.toFloat()) }
    var isDragging by remember(state.title) { mutableStateOf(false) }
    LaunchedEffect(state.positionMs) {
        if (!isDragging) dragPosition = state.positionMs.toFloat()
    }
    val duration = state.durationMs.coerceAtLeast(1L)
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF252A33), Ink, Ink))).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 22.dp), verticalAlignment = Alignment.CenterVertically) {
            PlayerIconButton(NeptuneSymbol.ChevronDown, "Close player", onClose)
            Spacer(Modifier.weight(1f))
            Text("NOW PLAYING", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.weight(0.4f))
        Artwork(state.artwork, Modifier.fillMaxWidth().weight(4f), state.title, large = true)
        Spacer(Modifier.height(30.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(state.title.ifBlank { "Nothing playing" }, color = Paper, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(state.artist, color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 5.dp), maxLines = 1)
            }
        }
        Spacer(Modifier.height(24.dp))
        Slider(
            value = dragPosition.coerceIn(0f, duration.toFloat()),
            onValueChange = { isDragging = true; dragPosition = it },
            onValueChangeFinished = { isDragging = false; onSeek(dragPosition.toLong()) },
            valueRange = 0f..duration.toFloat(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(state.positionMs), color = Muted, fontSize = 10.sp)
            Text(formatTime(state.durationMs), color = Muted, fontSize = 10.sp)
        }
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            PlayerIconButton(NeptuneSymbol.Previous, "Previous", onPrevious, 28.dp)
            Surface(
                modifier = Modifier.size(66.dp).clickable(onClick = onPlayPause),
                shape = CircleShape,
                color = Paper
            ) {
                Box(contentAlignment = Alignment.Center) {
                    NeptuneIcon(if (state.isPlaying) NeptuneSymbol.Pause else NeptuneSymbol.Play, if (state.isPlaying) "Pause" else "Play", tint = Ink, size = 27.dp)
                }
            }
            PlayerIconButton(NeptuneSymbol.Next, "Next", onNext, 28.dp)
        }
        Spacer(Modifier.weight(0.8f))
        Text("NEPTUNES", color = Color(0xFF555555), fontSize = 9.sp, letterSpacing = 2.sp, modifier = Modifier.padding(bottom = 22.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
    }
}

@Composable
private fun TrackRow(track: YouTubeTrack, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).clickable(onClick = onClick).padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(track.artworkUrl, Modifier.size(52.dp), track.title)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(track.title, color = Paper, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(track.artist, color = Muted, fontSize = 11.sp, maxLines = 1)
        }
        Text(formatTime(track.durationMs), color = Muted, fontSize = 10.sp)
        NeptuneIcon(NeptuneSymbol.Play, "Play ${track.title}", tint = Muted, size = 17.dp, modifier = Modifier.padding(start = 12.dp, end = 4.dp))
    }
}

@Composable
private fun LibraryTrackRow(track: TrackEntity, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).clickable(onClick = onClick).padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(track.artworkUrl, Modifier.size(50.dp), track.title)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(track.title, color = Paper, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(track.artist, color = Muted, fontSize = 11.sp, maxLines = 1)
        }
        Text(formatTime(track.durationMs), color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun Artwork(url: String?, modifier: Modifier, title: String, large: Boolean = false) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (large) 26.dp else 11.dp),
        color = Elevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF343434))
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (!url.isNullOrBlank()) {
                NeptuneArtwork(
                    url = url,
                    contentDescription = "Artwork for $title",
                    modifier = Modifier.fillMaxSize(),
                    targetWidth = if (large) 1600 else 800,
                    targetHeight = if (large) 1600 else 800
                )
            } else {
                Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF384253), Color(0xFF17191E)))))
                NeptuneIcon(NeptuneSymbol.MusicNote, null, tint = Color(0xFFB7C2D5), size = if (large) 56.dp else 20.dp)
            }
        }
    }
}

@Composable
private fun PlayerIconButton(icon: NeptuneSymbol, description: String, onClick: () -> Unit, size: androidx.compose.ui.unit.Dp = 22.dp) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        NeptuneIcon(icon, description, tint = Paper, size = size)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
}

@Composable
private fun LoadingState(message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 44.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CircularProgressIndicator(color = Accent, strokeWidth = 2.dp, modifier = Modifier.size(25.dp))
        Text(message, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun EmptyState(title: String, detail: String, onRetry: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = Paper, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(detail, color = Muted, fontSize = 11.sp)
        if (onRetry != null) {
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Elevated, contentColor = Paper)) {
                Text("Retry", fontSize = 12.sp)
            }
        }
    }
}

private fun formatTime(milliseconds: Long): String {
    val seconds = (milliseconds.coerceAtLeast(0L) / 1_000L).toInt()
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
