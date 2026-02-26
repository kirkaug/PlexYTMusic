package com.example.plexytmusic.ui.browse

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.plexytmusic.data.model.Album
import com.example.plexytmusic.data.model.Artist
import com.example.plexytmusic.data.model.MusicSource
import com.example.plexytmusic.data.model.Track
import com.example.plexytmusic.playback.PlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    browseViewModel: BrowseViewModel,
    playerViewModel: PlayerViewModel,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
) {
    val uiState by browseViewModel.uiState.collectAsStateWithLifecycle()
    val selectedSource by browseViewModel.selectedSource.collectAsStateWithLifecycle()
    val searchQuery by browseViewModel.searchQuery.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Browse") },
                    actions = {
                        IconButton(onClick = { /* settings nav */ }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    },
                )
                // Source selector tabs
                TabRow(selectedTabIndex = if (selectedSource == MusicSource.PLEX) 0 else 1) {
                    Tab(
                        selected = selectedSource == MusicSource.PLEX,
                        onClick = { browseViewModel.selectSource(MusicSource.PLEX) },
                        text = { Text("Plex") },
                        icon = { Icon(Icons.Default.Storage, null, Modifier.size(16.dp)) },
                    )
                    Tab(
                        selected = selectedSource == MusicSource.YOUTUBE_MUSIC,
                        onClick = { browseViewModel.selectSource(MusicSource.YOUTUBE_MUSIC) },
                        text = { Text("YT Music") },
                        icon = { Icon(Icons.Default.MusicNote, null, Modifier.size(16.dp)) },
                    )
                }
                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = browseViewModel::onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = {
                        Text(
                            if (selectedSource == MusicSource.PLEX)
                                "Search Plex library..."
                            else
                                "Search YouTube Music..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { browseViewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                )
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val state = uiState) {
                is BrowseUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                is BrowseUiState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Default.ErrorOutline, null, Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(state.message, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }

                is BrowseUiState.Success -> {
                    if (state.searchResults != null) {
                        SearchResultsContent(
                            results = state.searchResults,
                            playerViewModel = playerViewModel,
                            onAlbumClick = onAlbumClick,
                        )
                    } else {
                        LibraryContent(
                            artists = state.plexArtists,
                            albums = state.plexAlbums,
                            playerViewModel = playerViewModel,
                            onAlbumClick = onAlbumClick,
                            onArtistClick = onArtistClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryContent(
    artists: List<Artist>,
    albums: List<Album>,
    playerViewModel: PlayerViewModel,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
        if (artists.isNotEmpty()) {
            item {
                SectionHeader("Artists")
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp)) {
                    items(artists) { artist ->
                        ArtistCard(artist = artist, onClick = { onArtistClick(artist) })
                    }
                }
            }
        }
        if (albums.isNotEmpty()) {
            item { SectionHeader("Albums") }
            items(albums) { album ->
                AlbumRow(
                    album = album,
                    onClick = { onAlbumClick(album) },
                )
            }
        }
    }
}

@Composable
private fun SearchResultsContent(
    results: com.example.plexytmusic.data.repository.SearchResult,
    playerViewModel: PlayerViewModel,
    onAlbumClick: (Album) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
        if (results.tracks.isNotEmpty()) {
            item { SectionHeader("Tracks") }
            items(results.tracks) { track ->
                TrackRow(
                    track = track,
                    onPlayClick = { playerViewModel.playNow(listOf(track)) },
                    onAddToQueueClick = { playerViewModel.addToQueue(listOf(track)) },
                    onPlayNextClick = { playerViewModel.playNext(listOf(track)) },
                )
            }
        }
        if (results.albums.isNotEmpty()) {
            item { SectionHeader("Albums") }
            items(results.albums) { album ->
                AlbumRow(album = album, onClick = { onAlbumClick(album) })
            }
        }
    }
}

// ── Reusable item composables ─────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun ArtistCard(artist: Artist, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .padding(end = 8.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = artist.artworkUrl,
            contentDescription = artist.name,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(50)),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AlbumRow(album: Album, onClick: () -> Unit) {
    ListItem(
        leadingContent = {
            AsyncImage(
                model = album.artworkUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop,
            )
        },
        headlineContent = { Text(album.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            Text(
                buildString {
                    append(album.artist)
                    if (album.year != null) append(" · ${album.year}")
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
    HorizontalDivider(modifier = Modifier.padding(start = 72.dp))
}

@Composable
fun TrackRow(
    track: Track,
    onPlayClick: () -> Unit,
    onAddToQueueClick: () -> Unit,
    onPlayNextClick: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    ListItem(
        leadingContent = {
            AsyncImage(
                model = track.artworkUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop,
            )
        },
        headlineContent = { Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SourceIndicator(track.source)
                Spacer(Modifier.width(4.dp))
                Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        trailingContent = {
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Track options")
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Play now") },
                        leadingIcon = { Icon(Icons.Default.PlayArrow, null) },
                        onClick = { onPlayClick(); showMenu = false },
                    )
                    DropdownMenuItem(
                        text = { Text("Play next") },
                        leadingIcon = { Icon(Icons.Default.Queue, null) },
                        onClick = { onPlayNextClick(); showMenu = false },
                    )
                    DropdownMenuItem(
                        text = { Text("Add to queue") },
                        leadingIcon = { Icon(Icons.Default.AddToQueue, null) },
                        onClick = { onAddToQueueClick(); showMenu = false },
                    )
                }
            }
        },
        modifier = Modifier.clickable(onClick = onPlayClick),
    )
    HorizontalDivider(modifier = Modifier.padding(start = 64.dp))
}

@Composable
private fun SourceIndicator(source: MusicSource) {
    val (label, color) = when (source) {
        MusicSource.PLEX -> "P" to MaterialTheme.colorScheme.primary
        MusicSource.YOUTUBE_MUSIC -> "YT" to MaterialTheme.colorScheme.secondary
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = MaterialTheme.shapes.extraSmall,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}
