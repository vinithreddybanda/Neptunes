package com.vinithreddybanda.neptune.core.innertube
enum class CatalogItemType { SONG, VIDEO, ALBUM, ARTIST, PLAYLIST, PODCAST, UNKNOWN }
enum class CatalogLayout { CAROUSEL, GRID, LIST, CARD, UNKNOWN }
data class CatalogItem(val id:String,val type:CatalogItemType,val title:String,val subtitle:String="",val videoId:String?=null,val browseId:String?=null,val playlistId:String?=null,val artworkUrl:String?=null,val durationMs:Long=0L)
data class CatalogChip(val title:String,val browseId:String?,val params:String?=null,val selected:Boolean=false)
data class CatalogSection(val id:String,val title:String,val layout:CatalogLayout,val items:List<CatalogItem>,val continuation:String?=null)
data class CatalogPage(val title:String="",val chips:List<CatalogChip> = emptyList(),val sections:List<CatalogSection> = emptyList(),val continuation:String?=null){val items:List<CatalogItem> get()=sections.flatMap(CatalogSection::items)}
