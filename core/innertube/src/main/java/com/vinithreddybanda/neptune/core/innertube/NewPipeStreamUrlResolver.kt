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

private object NewPipeRuntime {
    init { NewPipe.init(NeptuneNewPipeDownloader()) }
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
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0")
        request.headers().forEach { (name, values) ->
            builder.removeHeader(name)
            values.forEach { value -> builder.addHeader(name, value) }
        }
        val response = client.newCall(builder.build()).execute()
        response.use {
            if (it.code == 429) throw ReCaptchaException("Rate limited by upstream extractor", request.url())
            return Response(it.code, it.message, it.headers.toMultimap(), it.body.string(), it.request.url.toString())
        }
    }
}

/** Applies YouTube signature and n-parameter transforms without hiding failures. */
class NewPipeStreamUrlResolver {
    suspend fun signatureTimestamp(videoId: String): Int? = withContext(Dispatchers.IO) {
        NewPipeRuntime.ensureInitialized()
        runCatching { YoutubeJavaScriptPlayerManager.getSignatureTimestamp(videoId) }.getOrNull()
    }

    suspend fun resolve(videoId: String, directUrl: String?, signatureCipher: String?): String =
        withContext(Dispatchers.IO) {
            NewPipeRuntime.ensureInitialized()
            try {
                val unsignedUrl = when {
                    !directUrl.isNullOrBlank() -> directUrl
                    !signatureCipher.isNullOrBlank() -> decipherCipher(videoId, signatureCipher)
                    else -> throw ParsingException("Player format has no direct URL or signature cipher.")
                }
                val parsed = URLBuilder(unsignedUrl)
                val resolved = if (parsed.parameters.contains("n")) {
                    YoutubeJavaScriptPlayerManager
                        .getUrlWithThrottlingParameterDeobfuscated(videoId, unsignedUrl)
                } else {
                    unsignedUrl
                }
                if (!resolved.startsWith("https://")) {
                    throw IllegalStateException("Resolved audio URL is not HTTPS.")
                }
                resolved
            } catch (error: Exception) {
                throw IllegalStateException(
                    "YouTube signature/throttling decipher failed: " +
                        (error.message ?: error.javaClass.simpleName),
                    error
                )
            }
        }

    private fun decipherCipher(videoId: String, cipher: String): String {
        val parameters = parseQueryString(cipher)
        val rawUrl = parameters["url"] ?: throw ParsingException("Signature cipher has no URL.")
        val url = URLBuilder(rawUrl)
        val signature = parameters["sig"] ?: parameters["signature"]
        val encryptedSignature = parameters["s"]
        when {
            !signature.isNullOrBlank() ->
                url.parameters[parameters["sp"] ?: "signature"] = signature
            !encryptedSignature.isNullOrBlank() -> {
                val deciphered = YoutubeJavaScriptPlayerManager.deobfuscateSignature(videoId, encryptedSignature)
                url.parameters[parameters["sp"] ?: "signature"] = deciphered
            }
            else -> throw ParsingException("Signature cipher contains neither sig nor s.")
        }
        return url.buildString()
    }
}
