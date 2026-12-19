package com.vinithreddybanda.neptune.core.innertube
data class YouTubeTrack(val videoId:String,val title:String,val artist:String,val durationMs:Long,val artworkUrl:String?)
class YouTubeMusicRepository(private val client:InnertubeClient) {
 suspend fun homePage()=CatalogResponseParser.parse(client.browse("FEmusic_home"),"Home")
 suspend fun home():List<YouTubeTrack> = tracks(homePage())
 suspend fun searchPage(query:String):CatalogPage {require(query.isNotBlank());return CatalogResponseParser.parse(client.search(query),"Search")}
 suspend fun search(query:String):List<YouTubeTrack> = tracks(searchPage(query))
 suspend fun browse(browseId:String,params:String?=null)=CatalogResponseParser.parse(client.browse(browseId,params=params),browseId)
 suspend fun charts()=browse("FEmusic_charts")
 suspend fun moodsAndGenres()=browse("FEmusic_moods_and_genres")
 suspend fun newReleases()=browse("FEmusic_new_releases")
 suspend fun playlist(playlistId:String)=browse(playlistId)
 suspend fun album(browseId:String)=browse(browseId)
 suspend fun artist(browseId:String)=browse(browseId)
 suspend fun continuation(token:String)=CatalogResponseParser.parseContinuation(client.continuation(token))
 private fun tracks(page:CatalogPage)=page.items.filter{it.type==CatalogItemType.SONG||it.type==CatalogItemType.VIDEO}.mapNotNull{item->val id=item.videoId?:return@mapNotNull null;YouTubeTrack(id,item.title,item.subtitle.substringBefore(" • ").ifBlank{"YouTube Music"},item.durationMs,item.artworkUrl)}.distinctBy(YouTubeTrack::videoId)
}
