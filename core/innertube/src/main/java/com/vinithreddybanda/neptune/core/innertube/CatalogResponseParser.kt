package com.vinithreddybanda.neptune.core.innertube

import kotlinx.serialization.json.*

/**
 * Converts the supported YouTube Music response renderers into stable catalog
 * models. Search responses can contain several tabs; parsing only the first
 * tab silently drops valid song, album, artist and playlist results.
 */
internal object CatalogResponseParser {
    fun parse(root: JsonObject, pageTitle: String = ""): CatalogPage {
        val contents = root.obj("contents")
        val tabs = contents?.obj("singleColumnBrowseResultsRenderer")?.arr("tabs")
            ?: contents?.obj("twoColumnBrowseResultsRenderer")?.arr("tabs")
            ?: contents?.obj("tabbedSearchResultsRenderer")?.arr("tabs")

        val tabRenderers = tabs.orEmpty()
            .mapNotNull { it.objOrNull()?.obj("tabRenderer") }
            .sortedByDescending { it.bool("selected") == true }

        val tabSectionLists = tabRenderers.mapNotNull {
            it.obj("content")?.obj("sectionListRenderer")
        }
        val directSectionList = contents?.obj("sectionListRenderer")
            ?: contents?.obj("twoColumnBrowseResultsRenderer")
                ?.obj("primaryContents")?.obj("sectionListRenderer")
        val sectionLists = tabSectionLists.ifEmpty {
            listOfNotNull(directSectionList)
        }

        val rawSections = sectionLists.flatMap { it.arr("contents").orEmpty() }
        val chips = rawSections.flatMap(::chips).distinctBy { it.title to it.browseId }
        val sections = rawSections.mapIndexedNotNull(::section)
            .distinctBy { it.id }
        val continuation = sectionLists.firstNotNullOfOrNull { it.continuation() }
            ?: root.obj("continuationContents")?.obj("sectionListContinuation")?.continuation()

        val selectedTabTitle = tabRenderers.firstOrNull { it.bool("selected") == true }
            ?.obj("title")?.displayText()
            ?: tabRenderers.firstOrNull()?.obj("title")?.displayText().orEmpty()

        return CatalogPage(
            title = pageTitle.ifBlank { selectedTabTitle },
            chips = chips,
            sections = sections,
            continuation = continuation
        )
    }

    fun parseContinuation(root: JsonObject): CatalogPage {
        val shelf = root.obj("continuationContents")?.let {
            it.obj("musicShelfContinuation") ?: it.obj("musicPlaylistShelfContinuation")
        }
        val items = shelf?.arr("contents").orEmpty().mapNotNull(::item)
        val token = shelf?.continuation()
        return CatalogPage(
            sections = if (items.isEmpty()) emptyList() else listOf(
                CatalogSection("continuation", "", CatalogLayout.LIST, items, token)
            ),
            continuation = token
        )
    }

    private fun section(index: Int, element: JsonElement): CatalogSection? {
        val outer = element.objOrNull() ?: return null
        val carousel = outer.obj("musicCarouselShelfRenderer")
        val shelf = outer.obj("musicShelfRenderer")
        val grid = outer.obj("gridRenderer")
        val playlist = outer.obj("musicPlaylistShelfRenderer")
        val card = outer.obj("musicCardShelfRenderer")
        val itemSection = outer.obj("itemSectionRenderer")
        val renderer = carousel ?: shelf ?: grid ?: playlist ?: card ?: itemSection ?: return null

        val header = renderer.obj("header")
        val title = header?.obj("musicCarouselShelfBasicHeaderRenderer")
            ?.obj("title")?.displayText()
            ?: header?.obj("musicShelfHeaderRenderer")?.obj("title")?.displayText()
            ?: renderer.obj("title")?.displayText().orEmpty()

        val rawItems = when {
            carousel != null -> carousel.arr("contents")
            shelf != null -> shelf.arr("contents")
            grid != null -> grid.arr("items")
            playlist != null -> playlist.arr("contents")
            card != null -> card.arr("contents")
            else -> itemSection?.arr("contents")
        }.orEmpty()

        val items = rawItems.mapNotNull(::item).distinctBy { it.id }
        if (items.isEmpty() && card == null) return null

        val layout = when {
            carousel != null -> CatalogLayout.CAROUSEL
            grid != null -> CatalogLayout.GRID
            shelf != null || playlist != null || itemSection != null -> CatalogLayout.LIST
            else -> CatalogLayout.CARD
        }
        return CatalogSection(
            id = "section-$index-${title.hashCode()}",
            title = title,
            layout = layout,
            items = items,
            continuation = renderer.continuation()
        )
    }

    private fun item(element: JsonElement): CatalogItem? {
        val outer = element.objOrNull() ?: return null
        val responsive = outer.obj("musicResponsiveListItemRenderer")
        val twoRow = outer.obj("musicTwoRowItemRenderer")
        val card = outer.obj("musicCardShelfRenderer")
        val playlistVideo = outer.obj("playlistVideoRenderer")
        val renderer = responsive ?: twoRow ?: card ?: playlistVideo ?: return null

        // Play buttons can be nested inside thumbnail overlays rather than on
        // the renderer's root navigationEndpoint.
        val watch = renderer.findObject("watchEndpoint")
            ?: renderer.findObject("playlistItemData")
        val browse = renderer.findObject("browseEndpoint")
        val videoId = watch?.string("videoId")
            ?: renderer.string("videoId")
            ?: renderer.findObject("playlistItemData")?.string("videoId")
        val browseId = browse?.string("browseId")
        val playlistId = renderer.findObject("watchPlaylistEndpoint")?.string("playlistId")

        val title = if (responsive != null) {
            responsive.arr("flexColumns").orEmpty().firstOrNull()
                ?.obj("musicResponsiveListItemFlexColumnRenderer")
                ?.obj("text")?.displayText()
        } else {
            renderer.obj("title")?.displayText()
                ?: renderer.obj("headline")?.displayText()
        }
        val safeTitle = title?.takeIf { it.isNotBlank() } ?: return null

        val subtitle = if (responsive != null) {
            responsive.arr("flexColumns").orEmpty().drop(1).mapNotNull {
                it.obj("musicResponsiveListItemFlexColumnRenderer")
                    ?.obj("text")?.displayText()
            }.joinToString(" • ")
        } else {
            renderer.obj("subtitle")?.displayText().orEmpty()
        }

        val thumbnail = renderer.obj("thumbnail")
            ?: renderer.obj("thumbnailRenderer")?.obj("musicThumbnailRenderer")?.obj("thumbnail")
            ?: renderer.obj("thumbnailRenderer")?.obj("thumbnail")
        val artwork = thumbnail?.arr("thumbnails").orEmpty()
            .mapNotNull { image ->
                val imageObject = image.objOrNull() ?: return@mapNotNull null
                val url = imageObject.string("url") ?: return@mapNotNull null
                Triple(
                    url,
                    imageObject.long("width") * imageObject.long("height"),
                    imageObject.long("width")
                )
            }
            .maxWithOrNull(compareBy<Triple<String, Long, Long>> { it.second }.thenBy { it.third })
            ?.first

        val durationText = responsive?.arr("fixedColumns").orEmpty().firstOrNull()
            ?.obj("musicResponsiveListItemFixedColumnRenderer")
            ?.obj("text")?.displayText()
            ?: renderer.obj("lengthText")?.displayText()
        val duration = durationText?.let(::durationMs) ?: 0L
        val pageType = browse?.obj("browseEndpointContextSupportedConfigs")
            ?.obj("browseEndpointContextMusicConfig")?.string("pageType").orEmpty()

        val type = when {
            videoId != null -> if (pageType.contains("MUSIC_VIDEO")) {
                CatalogItemType.VIDEO
            } else {
                CatalogItemType.SONG
            }
            pageType.contains("ARTIST") || browseId?.startsWith("UC") == true ->
                CatalogItemType.ARTIST
            pageType.contains("ALBUM") || browseId?.startsWith("MPRE") == true ->
                CatalogItemType.ALBUM
            pageType.contains("PLAYLIST") || playlistId != null ->
                CatalogItemType.PLAYLIST
            pageType.contains("PODCAST") -> CatalogItemType.PODCAST
            else -> CatalogItemType.UNKNOWN
        }

        val id = videoId ?: browseId ?: playlistId ?: return null
        return CatalogItem(
            id = id,
            type = type,
            title = safeTitle.trim(),
            subtitle = subtitle.trim(),
            videoId = videoId,
            browseId = browseId,
            playlistId = playlistId,
            artworkUrl = artwork,
            durationMs = duration
        )
    }

    private fun chips(element: JsonElement): List<CatalogChip> {
        val renderer = element.objOrNull()?.obj("chipCloudRenderer") ?: return emptyList()
        return renderer.arr("chips").orEmpty().mapNotNull { value ->
            val chip = value.objOrNull()?.obj("chipCloudChipRenderer")
                ?: return@mapNotNull null
            val title = chip.obj("text")?.displayText()?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val endpoint = chip.obj("navigationEndpoint")?.obj("browseEndpoint")
            CatalogChip(
                title = title,
                browseId = endpoint?.string("browseId"),
                params = endpoint?.string("params"),
                selected = chip.bool("isSelected") == true
            )
        }
    }

    private fun JsonObject.continuation(): String? =
        arr("continuations")?.firstOrNull()?.objOrNull()
            ?.obj("nextContinuationData")?.string("continuation")
            ?: arr("continuations")?.firstOrNull()?.objOrNull()
                ?.obj("reloadContinuationData")?.string("continuation")

    private fun JsonElement.findObject(key: String): JsonObject? {
        val objectValue = this as? JsonObject
        if (objectValue != null) {
            (objectValue[key] as? JsonObject)?.let { return it }
            objectValue.values.forEach { child ->
                child.findObject(key)?.let { return it }
            }
        }
        val arrayValue = this as? JsonArray
        arrayValue?.forEach { child ->
            child.findObject(key)?.let { return it }
        }
        return null
    }

    private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject
    private fun JsonObject.arr(key: String): JsonArray? = this[key] as? JsonArray
    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.long(key: String): Long = string(key)?.toLongOrNull() ?: 0L
    private fun JsonObject.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toBooleanStrictOrNull()
    private fun JsonElement.objOrNull(): JsonObject? = this as? JsonObject
    private fun JsonElement.obj(key: String): JsonObject? = (this as? JsonObject)?.get(key) as? JsonObject

    private fun JsonElement.displayText(): String? {
        val objectValue = objOrNull() ?: return (this as? JsonPrimitive)?.contentOrNull
        objectValue.string("simpleText")?.let { return it }
        return objectValue.arr("runs")?.mapNotNull { run ->
            run.objOrNull()?.let { it.string("text") }
        }?.joinToString("")
    }

    private fun durationMs(value: String): Long {
        val parts = value.trim().split(":").mapNotNull(String::toLongOrNull)
        return parts.reversed().mapIndexed { index, number ->
            number * when (index) {
                0 -> 1L
                1 -> 60L
                2 -> 3_600L
                else -> 0L
            }
        }.sum() * 1_000L
    }
}
