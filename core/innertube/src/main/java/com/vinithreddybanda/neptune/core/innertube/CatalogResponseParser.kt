package com.vinithreddybanda.neptune.core.innertube
import kotlinx.serialization.json.*
/** Maps known InnerTube music renderers into stable catalog primitives. */
internal object CatalogResponseParser {
 fun parse(root:JsonObject,pageTitle:String=""):CatalogPage {
  val c=root.obj("contents")
  val tabs=c?.obj("singleColumnBrowseResultsRenderer")?.arr("tabs") ?: c?.obj("twoColumnBrowseResultsRenderer")?.arr("tabs") ?: c?.obj("tabbedSearchResultsRenderer")?.arr("tabs")
  val tab=tabs?.firstOrNull()?.objOrNull()?.obj("tabRenderer")
  val sl=tab?.obj("content")?.obj("sectionListRenderer") ?: c?.obj("sectionListRenderer") ?: c?.obj("twoColumnBrowseResultsRenderer")?.obj("primaryContents")?.obj("sectionListRenderer")
  val raw=sl?.arr("contents").orEmpty()
  return CatalogPage(pageTitle.ifBlank{tab?.obj("title")?.displayText().orEmpty()},raw.flatMap(::chips).distinctBy{it.title to it.browseId},raw.mapIndexedNotNull(::section),sl?.continuation() ?: root.obj("continuationContents")?.obj("sectionListContinuation")?.continuation())
 }
 fun parseContinuation(root:JsonObject):CatalogPage {
  val shelf=root.obj("continuationContents")?.let{it.obj("musicShelfContinuation")?:it.obj("musicPlaylistShelfContinuation")}
  val items=shelf?.arr("contents").orEmpty().mapNotNull(::item); val token=shelf?.continuation()
  return CatalogPage(sections=if(items.isEmpty()) emptyList() else listOf(CatalogSection("continuation","",CatalogLayout.LIST,items,token)),continuation=token)
 }
 private fun section(indexed:IndexedValue<JsonElement>):CatalogSection? {
  val (index,e)=indexed; val o=e.objOrNull()?:return null
  val carousel=o.obj("musicCarouselShelfRenderer"); val shelf=o.obj("musicShelfRenderer"); val grid=o.obj("gridRenderer"); val playlist=o.obj("musicPlaylistShelfRenderer"); val card=o.obj("musicCardShelfRenderer"); val itemSection=o.obj("itemSectionRenderer")
  val r=carousel?:shelf?:grid?:playlist?:card?:itemSection?:return null
  val h=r.obj("header"); val title=h?.obj("musicCarouselShelfBasicHeaderRenderer")?.obj("title")?.displayText()?:h?.obj("musicShelfHeaderRenderer")?.obj("title")?.displayText()?:r.obj("title")?.displayText().orEmpty()
  val raw=(when {carousel!=null->carousel.arr("contents");shelf!=null->shelf.arr("contents");grid!=null->grid.arr("items");playlist!=null->playlist.arr("contents");card!=null->card.arr("contents");else->itemSection.arr("contents")}).orEmpty()
  val items=raw.mapNotNull(::item).distinctBy{it.id}; if(items.isEmpty()&&card==null)return null
  val layout=when{carousel!=null->CatalogLayout.CAROUSEL;grid!=null->CatalogLayout.GRID;shelf!=null||playlist!=null||itemSection!=null->CatalogLayout.LIST;else->CatalogLayout.CARD}
  return CatalogSection("section-"+index+"-"+title.hashCode(),title,layout,items,r.continuation())
 }
 private fun item(e:JsonElement):CatalogItem? {
  val o=e.objOrNull()?:return null; val responsive=o.obj("musicResponsiveListItemRenderer"); val two=o.obj("musicTwoRowItemRenderer"); val card=o.obj("musicCardShelfRenderer"); val video=o.obj("playlistVideoRenderer"); val r=responsive?:two?:card?:video?:return null
  val ep=r.obj("navigationEndpoint")?:r.obj("onTap"); val watch=ep?.obj("watchEndpoint")?:r.obj("playlistItemData"); val browse=ep?.obj("browseEndpoint")
  val videoId=watch?.string("videoId"); val browseId=browse?.string("browseId"); val playlistId=ep?.obj("watchPlaylistEndpoint")?.string("playlistId")
  val title=if(responsive!=null)responsive.arr("flexColumns").orEmpty().firstOrNull()?.obj("musicResponsiveListItemFlexColumnRenderer")?.obj("text")?.displayText() else r.obj("title")?.displayText()
  val safeTitle=title?.takeIf{it.isNotBlank()}?:return null
  val subtitle=if(responsive!=null)responsive.arr("flexColumns").orEmpty().drop(1).mapNotNull{it.obj("musicResponsiveListItemFlexColumnRenderer")?.obj("text")?.displayText()}.joinToString(" • ") else r.obj("subtitle")?.displayText().orEmpty()
  val thumb=r.obj("thumbnail")?:r.obj("thumbnailRenderer")?.obj("musicThumbnailRenderer")?.obj("thumbnail")?:r.obj("thumbnailRenderer")?.obj("thumbnail")
  val artwork=thumb?.arr("thumbnails").orEmpty().mapNotNull{im->val x=im.objOrNull()?:return@mapNotNull null;val u=x.string("url")?:return@mapNotNull null;Triple(u,x.long("width")*x.long("height"),x.long("width"))}.maxWithOrNull(compareBy<Triple<String,Long,Long>>{it.second}.thenBy{it.third})?.first
  val durationText=responsive?.arr("fixedColumns").orEmpty().firstOrNull()?.obj("musicResponsiveListItemFixedColumnRenderer")?.obj("text")?.displayText()?:r.obj("lengthText")?.displayText()
  val duration=durationText?.let(::durationMs)?:0L
  val pageType=browse?.obj("browseEndpointContextSupportedConfigs")?.obj("browseEndpointContextMusicConfig")?.string("pageType").orEmpty()
  val type=when{videoId!=null->if(pageType.contains("MUSIC_VIDEO"))CatalogItemType.VIDEO else CatalogItemType.SONG;pageType.contains("ARTIST")||browseId?.startsWith("UC")==true->CatalogItemType.ARTIST;pageType.contains("ALBUM")||browseId?.startsWith("MPRE")==true->CatalogItemType.ALBUM;pageType.contains("PLAYLIST")||playlistId!=null->CatalogItemType.PLAYLIST;pageType.contains("PODCAST")->CatalogItemType.PODCAST;else->CatalogItemType.UNKNOWN}
  val id=videoId?:browseId?:playlistId?:return null
  return CatalogItem(id,type,safeTitle.trim(),subtitle.trim(),videoId,browseId,playlistId,artwork,duration)
 }
 private fun chips(e:JsonElement):List<CatalogChip>{
  val r=e.objOrNull()?.obj("chipCloudRenderer")?:return emptyList()
  return r.arr("chips").orEmpty().mapNotNull{v->val x=v.objOrNull()?.obj("chipCloudChipRenderer")?:return@mapNotNull null;val t=x.obj("text")?.displayText()?.takeIf{it.isNotBlank()}?:return@mapNotNull null;val ep=x.obj("navigationEndpoint")?.obj("browseEndpoint");CatalogChip(t,ep?.string("browseId"),ep?.string("params"),x.string("isSelected")?.toBooleanStrictOrNull()?:false)}
 }
 private fun JsonObject.continuation():String?=arr("continuations")?.firstOrNull()?.objOrNull()?.obj("nextContinuationData")?.string("continuation")?:arr("continuations")?.firstOrNull()?.objOrNull()?.obj("reloadContinuationData")?.string("continuation")
 private fun JsonObject.obj(k:String)=this[k] as? JsonObject
 private fun JsonObject.arr(k:String)=this[k] as? JsonArray
 private fun JsonObject.string(k:String)=(this[k] as? JsonPrimitive)?.contentOrNull
 private fun JsonObject.long(k:String)=string(k)?.toLongOrNull()?:0L
 private fun JsonElement.objOrNull()=this as? JsonObject
 private fun JsonElement.obj(k:String)=(this as? JsonObject)?.get(k) as? JsonObject
 private fun JsonElement.displayText():String? {val o=objOrNull()?:return (this as? JsonPrimitive)?.contentOrNull;o.string("simpleText")?.let{return it};return o.arr("runs")?.mapNotNull{it.objOrNull()?.let{x->(x["text"] as? JsonPrimitive)?.contentOrNull}}?.joinToString("")}
 private fun durationMs(s:String):Long {val p=s.trim().split(":").mapNotNull(String::toLongOrNull);return p.reversed().mapIndexed{i,n->n*when(i){0->1L;1->60L;2->3600L;else->0L}}.sum()*1000L}
}
