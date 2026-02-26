package com.example.plexytmusic.data.remote.plex

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds required Plex HTTP headers to every request:
 *   - X-Plex-Token: the user's authentication token
 *   - Accept: application/json so the server responds with JSON instead of XML
 */
class PlexAuthInterceptor(private val tokenProvider: () -> String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val request = original.newBuilder()
            .header("X-Plex-Token", tokenProvider())
            .header("Accept", "application/json")
            .header("X-Plex-Client-Identifier", "PlexYTMusic-Android")
            .header("X-Plex-Product", "PlexYTMusic")
            .header("X-Plex-Version", "1.0.0")
            .header("X-Plex-Platform", "Android")
            .build()
        return chain.proceed(request)
    }
}
