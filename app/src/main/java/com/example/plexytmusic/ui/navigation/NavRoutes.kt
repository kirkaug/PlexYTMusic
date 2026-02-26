package com.example.plexytmusic.ui.navigation

sealed class Screen(val route: String) {
    object Browse : Screen("browse")
    object Search : Screen("search")
    object Queue : Screen("queue")
    object NowPlaying : Screen("now_playing")
    object Settings : Screen("settings")

    object AlbumDetail : Screen("album/{albumId}/{source}") {
        fun route(albumId: String, source: String) = "album/$albumId/$source"
    }
    object ArtistDetail : Screen("artist/{artistId}/{source}") {
        fun route(artistId: String, source: String) = "artist/$artistId/$source"
    }
    object PlaylistDetail : Screen("playlist/{playlistId}/{source}") {
        fun route(playlistId: String, source: String) = "playlist/$playlistId/$source"
    }
}
