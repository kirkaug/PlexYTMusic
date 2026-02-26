package com.example.plexytmusic.data.remote.ytmusic

import okhttp3.OkHttpClient
import okhttp3.Request
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as NPRequest
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import java.util.concurrent.TimeUnit

/**
 * Bridges NewPipeExtractor's [Downloader] interface to OkHttp.
 * NewPipe requires a Downloader implementation to perform HTTP requests on its behalf.
 */
class NewPipeDownloader private constructor(private val client: OkHttpClient) : Downloader() {

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Android 14; Mobile) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36"

        fun create(): NewPipeDownloader {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
            return NewPipeDownloader(client)
        }
    }

    override fun execute(request: NPRequest): Response {
        val okRequest = Request.Builder()
            .url(request.url())
            .apply {
                request.headers().forEach { (key, values) ->
                    values.forEach { addHeader(key, it) }
                }
                if (!request.headers().containsKey("User-Agent")) {
                    addHeader("User-Agent", USER_AGENT)
                }
                when (val body = request.dataToSend()) {
                    null -> {}
                    else -> post(
                        okhttp3.RequestBody.create(
                            okhttp3.MediaType.parse("application/json"),
                            body,
                        )
                    )
                }
            }
            .build()

        val response = client.newCall(okRequest).execute()

        if (response.code() == 429) {
            throw ReCaptchaException("Rate-limited by YouTube (429)", request.url())
        }

        return Response(
            response.code(),
            response.message(),
            response.headers().toMultimap(),
            response.body()?.string(),
            response.request().url().toString(),
        )
    }
}
