package com.vinithreddybanda.neptune.core.innertube

import io.ktor.http.URLBuilder
import io.ktor.http.parseQueryString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ParsingException
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import org.schabi.newpipe.extractor.services.youtube.YoutubeJavaScriptPlayerManager
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Adapted from the GPL-3.0 InnerTube/NewPipe bridge in AsterTune.
 * Upstream: https://github.com/yuuichi-s/AsterTune/tree/dev/innertube
 *
 * NewPipe's JavaScript player manager handles signature and n-parameter
 * deobfuscation. Blocking extractor work is isolated on Dispatchers.IO.
 */
private object NewPipeRuntime {
    init {
        NewPipe.init(NeptuneNewPipeDownloader())
    }

    fun ensureInitialized() = Unit
}

private class NeptuneNewPipeDownloader : Downloader() {
    private val client = OkHttpClient.Builder()
        .callTimeout(15, TimeUnit.SECONDS)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    @Throws(IOException::class, ReCaptchaException::class)
    override fun execute(request: Request): Response {
        val builder = okhttp3.Request.Builder()
            .method(request.httpMethod(), request.dataToSend()?.toRequestBody())
            .url(request.url())
            .addHeader(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0"
            )

        request.headers().forEach { (name, values) ->
            builder.removeHeader(name)
            values.forEach { value -> builder.addHeader(name, value) }
        }

        val response = client.newCall(builder.build()).execute()
        response.use {
            if (it.code == 429) {
                throw ReCaptchaException("Rate limited by upstream extractor", request.url())
            }
            return Response(
                it.code,
                it.message,
                it.headers.toMultimap(),
                it.body.string(),
                it.request.url.toString()
            )
        }
    }
}

class NewPipeStreamUrlResolver {
    suspend fun signatureTimestamp(videoId: String): Int? = withContext(Dispatchers.IO) {
        NewPipeRuntime.ensureInitialized()
        runCatching {
            YoutubeJavaScriptPlayerManager.getSignatureTimestamp(videoId)
        }.getOrNull()
    }

    suspend fun resolve(
        videoId: String,
        directUrl: String?,
        signatureCipher: String?
    ): String? = withContext(Dispatchers.IO) {
        NewPipeRuntime.ensureInitialized()
        runCatching {
            val unsignedUrl = directUrl ?: signatureCipher?.let { cipher ->
                val parameters = parseQueryString(cipher)
                val signature = parameters["s"]
                    ?: throw ParsingException("Cipher response has no signature.")
                val signatureParameter = parameters["sp"] ?: "signature"
                val url = parameters["url"]?.let { URLBuilder(it) }
                    ?: throw ParsingException("Cipher response has no URL.")
                url.parameters[signatureParameter] =
                    YoutubeJavaScriptPlayerManager.deobfuscateSignature(videoId, signature)
                url.toString()
            } ?: throw ParsingException("No direct URL or signature cipher was returned.")

            YoutubeJavaScriptPlayerManager
                .getUrlWithThrottlingParameterDeobfuscated(videoId, unsignedUrl)
        }.getOrNull()
    }
}
