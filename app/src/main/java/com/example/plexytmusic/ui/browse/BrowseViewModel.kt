package com.example.plexytmusic.ui.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plexytmusic.data.model.Album
import com.example.plexytmusic.data.model.Artist
import com.example.plexytmusic.data.model.MusicSource
import com.example.plexytmusic.data.model.Track
import com.example.plexytmusic.data.repository.PlexRepository
import com.example.plexytmusic.data.repository.SearchResult
import com.example.plexytmusic.data.repository.YTMusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface BrowseUiState {
    object Loading : BrowseUiState
    data class Success(
        val plexArtists: List<Artist> = emptyList(),
        val plexAlbums: List<Album> = emptyList(),
        val searchResults: SearchResult? = null,
    ) : BrowseUiState
    data class Error(val message: String) : BrowseUiState
}

@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val plexRepository: PlexRepository,
    private val ytMusicRepository: YTMusicRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<BrowseUiState>(BrowseUiState.Loading)
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private val _selectedSource = MutableStateFlow(MusicSource.PLEX)
    val selectedSource: StateFlow<MusicSource> = _selectedSource.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _albumTracks = MutableStateFlow<List<Track>>(emptyList())
    val albumTracks: StateFlow<List<Track>> = _albumTracks.asStateFlow()

    init {
        loadPlexLibrary()

        // Debounce search input
        viewModelScope.launch {
            _searchQuery
                .debounce(400L)
                .filter { it.length >= 2 }
                .collect { query -> search(query) }
        }
    }

    fun selectSource(source: MusicSource) {
        _selectedSource.value = source
        when (source) {
            MusicSource.PLEX -> loadPlexLibrary()
            MusicSource.YOUTUBE_MUSIC -> _uiState.value = BrowseUiState.Success()
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            // Clear search results, return to library view
            loadPlexLibrary()
        }
    }

    private fun loadPlexLibrary() {
        viewModelScope.launch {
            _uiState.value = BrowseUiState.Loading
            try {
                combine(
                    plexRepository.getArtists(),
                    plexRepository.getAllAlbums(),
                ) { artists, albums ->
                    BrowseUiState.Success(
                        plexArtists = artists,
                        plexAlbums = albums,
                    )
                }.collect { _uiState.value = it }
            } catch (e: Exception) {
                _uiState.value = BrowseUiState.Error(e.message ?: "Failed to load Plex library")
            }
        }
    }

    private fun search(query: String) {
        viewModelScope.launch {
            _uiState.value = BrowseUiState.Loading
            try {
                val results = when (_selectedSource.value) {
                    MusicSource.PLEX -> plexRepository.search(query)
                    MusicSource.YOUTUBE_MUSIC -> ytMusicRepository.search(query)
                }
                _uiState.value = BrowseUiState.Success(searchResults = results)
            } catch (e: Exception) {
                _uiState.value = BrowseUiState.Error(e.message ?: "Search failed")
            }
        }
    }

    suspend fun getTracksForAlbum(albumId: String, source: MusicSource): List<Track> {
        return when (source) {
            MusicSource.PLEX -> plexRepository.getTracksForAlbum(albumId)
            MusicSource.YOUTUBE_MUSIC -> ytMusicRepository.getTracksForAlbum(albumId)
        }
    }
}
