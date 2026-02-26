package com.example.plexytmusic.data.repository

import com.example.plexytmusic.data.model.Album
import com.example.plexytmusic.data.model.Artist
import com.example.plexytmusic.data.model.MusicSource
import com.example.plexytmusic.data.model.Playlist
import com.example.plexytmusic.data.model.Track
import com.example.plexytmusic.data.remote.plex.PlexApiService
import com.example.plexytmusic.data.remote.plex.PlexMetadata
import com.example.plexytmusic.util.PlexConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlexRepository @Inject constructor(
    private val api: PlexApiService,
    private val config: PlexConfig,
) : MusicRepository {

    /** The music section key — cached after first load. */
    private var musicSectionKey: String? = null

    private suspend fun getMusicSectionKey(): String {
        musicSectionKey?.let { return it }
        val key = api.getSections()
            .mediaContainer
            .directories
            ?.firstOrNull { it.type == "artist" }
            ?.key
            ?: error("No music library found on Plex server")
        musicSectionKey = key
        return key
    }

    // ── Artists ──────────────────────────────────────────────────────────────

    override fun getArtists(): Flow<List<Artist>> = flow {
        val sectionKey = getMusicSectionKey()
        val metadata = api.getArtists(sectionKey).mediaContainer.metadata ?: emptyList()
        emit(metadata.map { it.toArtist() })
    }

    // ── Albums ────────────────────────────────────────────────────────────────

    override suspend fun getAlbums(artistId: String): List<Album> =
        api.getAlbumsForArtist(artistId)
            .mediaContainer
            .metadata
            ?.map { it.toAlbum() }
            ?: emptyList()

    override fun getAllAlbums(): Flow<List<Album>> = flow {
        val sectionKey = getMusicSectionKey()
        val metadata = api.getAllAlbums(sectionKey).mediaContainer.metadata ?: emptyList()
        emit(metadata.map { it.toAlbum() })
    }

    // ── Tracks ────────────────────────────────────────────────────────────────

    override suspend fun getTracksForAlbum(albumId: String): List<Track> =
        api.getTracksForAlbum(albumId)
            .mediaContainer
            .metadata
            ?.map { it.toTrack() }
            ?: emptyList()

    // ── Playlists ─────────────────────────────────────────────────────────────

    override fun getPlaylists(): Flow<List<Playlist>> = flow {
        val metadata = api.getPlaylists().mediaContainer.metadata ?: emptyList()
        emit(metadata.map { it.toPlaylist() })
    }

    override suspend fun getTracksForPlaylist(playlistId: String): List<Track> =
        api.getPlaylistItems(playlistId)
            .mediaContainer
            .metadata
            ?.map { it.toTrack() }
            ?: emptyList()

    // ── Search ────────────────────────────────────────────────────────────────

    override suspend fun search(query: String): SearchResult {
        val hubs = api.search(query).mediaContainer.hubs ?: return SearchResult()
        return SearchResult(
            tracks = hubs.firstOrNull { it.type == "track" }?.metadata?.map { it.toTrack() } ?: emptyList(),
            albums = hubs.firstOrNull { it.type == "album" }?.metadata?.map { it.toAlbum() } ?: emptyList(),
            artists = hubs.firstOrNull { it.type == "artist" }?.metadata?.map { it.toArtist() } ?: emptyList(),
        )
    }

    // ── Mappers ───────────────────────────────────────────────────────────────

    private fun PlexMetadata.toArtist() = Artist(
        id = ratingKey,
        name = title,
        artworkUrl = thumb?.let { config.baseUrl.trimEnd('/') + it + "?X-Plex-Token=${config.token}" },
        source = MusicSource.PLEX,
    )

    private fun PlexMetadata.toAlbum() = Album(
        id = ratingKey,
        title = title,
        artist = parentTitle ?: "",
        year = year,
        artworkUrl = thumb?.let { config.baseUrl.trimEnd('/') + it + "?X-Plex-Token=${config.token}" },
        trackCount = 0,
        source = MusicSource.PLEX,
    )

    private fun PlexMetadata.toPlaylist() = Playlist(
        id = ratingKey,
        title = title,
        artworkUrl = thumb?.let { config.baseUrl.trimEnd('/') + it + "?X-Plex-Token=${config.token}" },
        trackCount = 0,
        source = MusicSource.PLEX,
    )

    private fun PlexMetadata.toTrack(): Track {
        val partKey = media?.firstOrNull()?.parts?.firstOrNull()?.key
        return Track(
            id = ratingKey,
            title = title,
            artist = grandparentTitle ?: parentTitle ?: "",
            album = parentTitle,
            durationMs = duration ?: 0L,
            artworkUrl = thumb?.let { config.baseUrl.trimEnd('/') + it + "?X-Plex-Token=${config.token}" },
            source = MusicSource.PLEX,
            streamUrlProvider = {
                requireNotNull(partKey) { "No media part found for track $ratingKey" }
                "${config.baseUrl.trimEnd('/')}$partKey?X-Plex-Token=${config.token}"
            },
        )
    }
}
