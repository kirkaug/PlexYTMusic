package com.example.plexytmusic.data.remote.plex

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PlexApiService {

    /** Returns all music library sections. */
    @GET("/library/sections")
    suspend fun getSections(): PlexSectionsResponse

    /** Returns all artists in a library section. */
    @GET("/library/sections/{sectionId}/all")
    suspend fun getArtists(
        @Path("sectionId") sectionId: String,
        @Query("type") type: Int = 8, // 8 = artist
    ): PlexMetadataResponse

    /** Returns albums for an artist. */
    @GET("/library/metadata/{artistId}/children")
    suspend fun getAlbumsForArtist(
        @Path("artistId") artistId: String,
    ): PlexMetadataResponse

    /** Returns all albums in a section. */
    @GET("/library/sections/{sectionId}/all")
    suspend fun getAllAlbums(
        @Path("sectionId") sectionId: String,
        @Query("type") type: Int = 9, // 9 = album
    ): PlexMetadataResponse

    /** Returns tracks for an album. */
    @GET("/library/metadata/{albumId}/children")
    suspend fun getTracksForAlbum(
        @Path("albumId") albumId: String,
    ): PlexMetadataResponse

    /** Returns playlists of type audio. */
    @GET("/playlists")
    suspend fun getPlaylists(
        @Query("playlistType") playlistType: String = "audio",
    ): PlexPlaylistsResponse

    /** Returns tracks inside a playlist. */
    @GET("/playlists/{playlistId}/items")
    suspend fun getPlaylistItems(
        @Path("playlistId") playlistId: String,
    ): PlexMetadataResponse

    /** Full-text search. */
    @GET("/hubs/search")
    suspend fun search(
        @Query("query") query: String,
        @Query("limit") limit: Int = 30,
        @Query("sectionId") sectionId: String? = null,
    ): PlexSearchResponse
}
