package com.vinithreddybanda.neptune.core.innertube
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.json.*
import java.io.IOException

data class InnertubeClientProfile(val clientName:String,val clientId:String,val clientVersion:String,val userAgent:String)
data class InnertubeConfiguration(
 val apiKey:String?=null,val clientName:String="WEB_REMIX",val clientId:String="67",
 val clientVersion:String="1.20261115.14.00",
 val userAgent:String="Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0",
 val hl:String="en",val gl:String="IN",
 val profiles:List<InnertubeClientProfile> = listOf(
  InnertubeClientProfile("WEB_REMIX","67","1.20261115.14.00","Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0"),
  InnertubeClientProfile("ANDROID_MUSIC","21","7.02.51","com.google.android.apps.youtube.music/7.02.51 (Linux; U; Android 14; en_US) gzip")
 )
){init{require(clientVersion.isNotBlank());require(profiles.isNotEmpty())}}

/** InnerTube transport with bounded retry and client-identity fallback. */
class InnertubeClient(
 private val configuration:InnertubeConfiguration,
 private val httpClient:HttpClient=HttpClient(OkHttp){install(HttpTimeout){requestTimeoutMillis=60_000;connectTimeoutMillis=15_000;socketTimeoutMillis=60_000}},
 private val json:Json=Json{ignoreUnknownKeys=true}
):AutoCloseable {
 @Volatile private var visitorData:String?=null
 suspend fun search(query:String,params:String?=null):JsonObject {
  require(query.isNotBlank())
  return execute("search",buildJsonObject{put("query",query);params?.takeIf(String::isNotBlank)?.let{put("params",it)};put("context",context())})
 }
 suspend fun browse(browseId:String,continuation:String?=null,params:String?=null):JsonObject {
  require(browseId.isNotBlank())
  return execute("browse",buildJsonObject{put("browseId",browseId);continuation?.takeIf(String::isNotBlank)?.let{put("continuation",it)};params?.takeIf(String::isNotBlank)?.let{put("params",it)};put("context",context())})
 }
 suspend fun continuation(token:String):JsonObject {require(token.isNotBlank());return execute("browse",buildJsonObject{put("continuation",token);put("context",context())})}
 suspend fun next(videoId:String):JsonObject {require(videoId.isNotBlank());return execute("next",buildJsonObject{put("videoId",videoId);put("context",context())})}
 suspend fun player(videoId:String,signatureTimestamp:Int?=null):JsonObject {
  require(videoId.isNotBlank())
  return execute("player",buildJsonObject{put("videoId",videoId);put("context",context());signatureTimestamp?.let{put("playbackContext",buildJsonObject{put("contentPlaybackContext",buildJsonObject{put("signatureTimestamp",it)})})}})
 }
 private suspend fun execute(endpoint:String,payload:JsonObject):JsonObject {
  var last:Throwable?=null
  for(profile in configuration.profiles){
   for(attempt in 0 until MAX_ATTEMPTS){
    try {
     val response=httpClient.post(API_BASE+"/"+endpoint){
      parameter("prettyPrint",false);configuration.apiKey?.takeIf(String::isNotBlank)?.let{parameter("key",it)}
      contentType(ContentType.Application.Json);header("X-Goog-Api-Format-Version","1")
      header("X-Origin",MUSIC_ORIGIN);header("Referer",MUSIC_ORIGIN+"/")
      header("Accept","application/json");header("Accept-Language",configuration.hl+"-"+configuration.gl+","+configuration.hl+";q=0.9")
      header("X-YouTube-Client-Name",profile.clientId);header("X-YouTube-Client-Version",profile.clientVersion)
      header("User-Agent",profile.userAgent);visitorData?.let{header("X-Goog-Visitor-Id",it)}
      setBody(payload.withClient(profile).toString())
     }
     val body=response.bodyAsText();val status=response.status.value
     if(status in 200..299){
      val parsed=json.parseToJsonElement(body).jsonObject
      visitorData=parsed["responseContext"]?.jsonObject?.get("visitorData")?.let{it.toString().trim('"')}?.takeIf(String::isNotBlank)
      return parsed
     }
     last=IllegalStateException("InnerTube "+endpoint+" HTTP "+status+": "+body.take(240))
     if(status==429||status in 500..599){
      if(attempt<MAX_ATTEMPTS-1)delay(RETRY_BASE_MS*(1L shl attempt))
      else if(status==429)delay(RATE_LIMIT_COOLDOWN_MS)
     } else break
    }catch(cancelled:CancellationException){throw cancelled}
    catch(io:IOException){last=io;if(attempt<MAX_ATTEMPTS-1)delay(RETRY_BASE_MS*(1L shl attempt))}
    catch(failure:Throwable){last=failure;break}
   }
  }
  throw IllegalStateException("InnerTube "+endpoint+" failed across "+configuration.profiles.size+" client profiles",last)
 }
 private fun JsonObject.withClient(profile:InnertubeClientProfile):JsonObject=buildJsonObject{
  for((key,value) in this@withClient){
   if(key=="context") put("context",buildJsonObject{
    put("client",buildJsonObject{put("clientName",profile.clientName);put("clientVersion",profile.clientVersion);put("hl",configuration.hl);put("gl",configuration.gl);visitorData?.let{put("visitorData",it)}})
   }) else put(key,value)
  }
 }
 private fun context()=buildJsonObject{put("client",buildJsonObject{put("clientName",configuration.clientName);put("clientVersion",configuration.clientVersion);put("hl",configuration.hl);put("gl",configuration.gl);visitorData?.let{put("visitorData",it)}})}
 override fun close()=httpClient.close()
 private companion object {const val API_BASE="https://music.youtube.com/youtubei/v1";const val MUSIC_ORIGIN="https://music.youtube.com";const val MAX_ATTEMPTS=3;const val RETRY_BASE_MS=400L;const val RATE_LIMIT_COOLDOWN_MS=1_500L}
}
