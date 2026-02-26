package com.example.plexytmusic.data.remote.plex

import com.google.gson.annotations.SerializedName

// ── Sections ─────────────────────────────────────────────────────────────────

data class PlexSectionsResponse(
    @SerializedName("MediaContainer") val mediaContainer: PlexSectionsContainer,
)

data class PlexSectionsContainer(
    @SerializedName("Directory") val directories: List<PlexSection>? = null,
)

data class PlexSection(
    val key: String,
    val title: String,
    val type: String, // "artist" for music libraries
)

// ── Generic metadata container ────────────────────────────────────────────────

data class PlexMetadataResponse(
    @SerializedName("MediaContainer") val mediaContainer: PlexMetadataContainer,
)

data class PlexMetadataContainer(
    @SerializedName("Metadata") val metadata: List<PlexMetadata>? = null,
    val size: Int = 0,
)

data class PlexMetadata(
    val ratingKey: String,
    val title: String,
    val parentTitle: String? = null,   // artist name for albums / albums for tracks
    val grandparentTitle: String? = null, // artist name for tracks
    val year: Int? = null,
    val duration: Long? = null,         // ms
    val thumb: String? = null,
    val art: String? = null,
    val type: String? = null,           // "artist", "album", "track"
    @SerializedName("Media") val media: List<PlexMedia>? = null,
)

data class PlexMedia(
    val id: String,
    val duration: Long? = null,
    val bitrate: Int? = null,
    val audioCodec: String? = null,
    @SerializedName("Part") val parts: List<PlexPart>? = null,
)

data class PlexPart(
    val id: String,
    val key: String,   // relative path — append to server base URL to stream
    val duration: Long? = null,
    val file: String? = null,
)

// ── Playlists ─────────────────────────────────────────────────────────────────

data class PlexPlaylistsResponse(
    @SerializedName("MediaContainer") val mediaContainer: PlexPlaylistsContainer,
)

data class PlexPlaylistsContainer(
    @SerializedName("Metadata") val metadata: List<PlexMetadata>? = null,
)

// ── Search ────────────────────────────────────────────────────────────────────

data class PlexSearchResponse(
    @SerializedName("MediaContainer") val mediaContainer: PlexSearchContainer,
)

data class PlexSearchContainer(
    @SerializedName("Hub") val hubs: List<PlexHub>? = null,
)

data class PlexHub(
    val type: String,   // "artist", "album", "track"
    val title: String,
    @SerializedName("Metadata") val metadata: List<PlexMetadata>? = null,
)
