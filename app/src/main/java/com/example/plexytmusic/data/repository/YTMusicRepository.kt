package com.example.plexytmusic.data.repository

import com.example.plexytmusic.data.model.Album
import com.example.plexytmusic.data.model.Artist
import com.example.plexytmusic.data.model.MusicSource
import com.example.plexytmusic.data.model.Playlist
import com.example.plexytmusic.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.search.SearchExtractor
import org.schabi.newpipe.extractor.services.youtube.extractors.YoutubeStreamExtractor
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YTMusicRepository @Inject constructor() : MusicRepository {

    private val ytService get() = NewPipe.getService(ServiceList.YouTube.serviceId)

    // ── Search ─────────────────────────────────────────────────────────────────

    override suspend fun search(query: String): SearchResult = withContext(Dispatchers.IO) {
        val extractor: SearchExtractor = ytService
            .searchExtractor
            .apply {
                // YouTube Music content filter: EgWKAQIIAWoKEAkQBRAKEAMQBA%3D%3D
                // searches songs specifically
            }

        // Use the standard YouTube search and filter to audio/music results
        val searchExtractor = ytService.getSearchExtractor(
            query,
            listOf("EgWKAQIIAWoKEAkQBRAKEAMQBA=="), // YTMusic song filter
            null,
        )
        searchExtractor.fetchPage()
        val items = searchExtractor.initialPage.items

        val tracks = items
            .filterIsInstance<org.schabi.newpipe.extractor.stream.StreamInfoItem>()
            .filter { it.streamType == StreamType.AUDIO_STREAM || it.streamType == StreamType.VIDEO_STREAM }
            .map { item ->
                Track(
                    id = item.url,
                    title = item.name,
                    artist = item.uploaderName ?: "",
                    album = null,
                    durationMs = item.duration * 1000L,
                    artworkUrl = item.thumbnails.firstOrNull()?.url,
                    source = MusicSource.YOUTUBE_MUSIC,
                    streamUrlProvider = { resolveStreamUrl(item.url) },
                )
            }

        SearchResult(tracks = tracks)
    }

    // ── Stream URL resolution ──────────────────────────────────────────────────

    /**
     * Resolves a fresh audio stream URL for a YouTube video URL.
     * Must be called on IO dispatcher. URLs expire in ~6 hours so this is
     * always called fresh at playback time, never cached.
     */
    suspend fun resolveStreamUrl(videoUrl: String): String = withContext(Dispatchers.IO) {
        val info = StreamInfo.getInfo(ytService, videoUrl)
        val audioStreams: List<AudioStream> = info.audioStreams
        // Prefer opus > aac > mp4a, highest bitrate
        val stream = audioStreams
            .sortedWith(compareByDescending<AudioStream> { it.averageBitrate })
            .firstOrNull()
            ?: error("No audio stream available for $videoUrl")
        stream.content // the direct CDN URL
    }

    // ── Playlists (YTMusic playlists not supported without login) ─────────────

    override fun getPlaylists(): Flow<List<Playlist>> = flow { emit(emptyList()) }

    override suspend fun getTracksForPlaylist(playlistId: String): List<Track> = emptyList()

    // ── Artists / Albums (limited without YTMusic login) ─────────────────────

    override fun getArtists(): Flow<List<Artist>> = flow { emit(emptyList()) }
        .flowOn(Dispatchers.IO)

    override suspend fun getAlbums(artistId: String): List<Album> = emptyList()

    override fun getAllAlbums(): Flow<List<Album>> = flow { emit(emptyList()) }

    override suspend fun getTracksForAlbum(albumId: String): List<Track> = emptyList()
}
