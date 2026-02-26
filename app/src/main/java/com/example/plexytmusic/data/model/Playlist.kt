package com.example.plexytmusic.data.model

data class Playlist(
    val id: String,
    val title: String,
    val artworkUrl: String?,
    val trackCount: Int,
    val source: MusicSource,
)
