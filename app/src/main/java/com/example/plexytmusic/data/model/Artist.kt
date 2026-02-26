package com.example.plexytmusic.data.model

data class Artist(
    val id: String,
    val name: String,
    val artworkUrl: String?,
    val source: MusicSource,
)
