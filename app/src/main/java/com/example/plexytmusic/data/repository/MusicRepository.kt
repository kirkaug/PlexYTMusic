package com.example.plexytmusic.data.repository

import com.example.plexytmusic.data.model.Album
import com.example.plexytmusic.data.model.Artist
import com.example.plexytmusic.data.model.Playlist
import com.example.plexytmusic.data.model.Track
import kotlinx.coroutines.flow.Flow

/**
 * Common interface implemented by both PlexRepository and YTMusicRepository.
 * The UI / ViewModel layer only depends on this interface.
 */
interface MusicRepository {

    /** Search across tracks, albums, and artists. */
    suspend fun search(query: String): SearchResult

    /** Browse artists in the library. */
    fun getArtists(): Flow<List<Artist>>

    /** Get albums for a specific artist. */
    suspend fun getAlbums(artistId: String): List<Album>

    /** Get all albums in the library. */
    fun getAllAlbums(): Flow<List<Album>>

    /** Get tracks for a specific album. */
    suspend fun getTracksForAlbum(albumId: String): List<Track>

    /** Get user-created playlists. */
    fun getPlaylists(): Flow<List<Playlist>>

    /** Get tracks for a specific playlist. */
    suspend fun getTracksForPlaylist(playlistId: String): List<Track>
}

data class SearchResult(
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
)
