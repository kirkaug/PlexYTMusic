package com.example.plexytmusic.data.model

/**
 * Unified track model representing a playable item from either Plex or YouTube Music.
 *
 * [streamUrlProvider] is a suspend lambda resolved lazily at playback time, because
 * YouTube Music stream URLs expire quickly and must not be fetched in advance.
 */
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val durationMs: Long,
    val artworkUrl: String?,
    val source: MusicSource,
    /** Resolved fresh each time playback begins. Returns a direct audio stream URL. */
    val streamUrlProvider: suspend () -> String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Track) return false
        return id == other.id && source == other.source
    }

    override fun hashCode(): Int = 31 * id.hashCode() + source.hashCode()
}

enum class MusicSource {
    PLEX,
    YOUTUBE_MUSIC,
}
