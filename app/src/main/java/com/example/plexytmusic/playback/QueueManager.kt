package com.example.plexytmusic.playback

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import com.example.plexytmusic.data.model.MusicSource
import com.example.plexytmusic.data.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the unified playback queue that can contain a mix of Plex and
 * YouTube Music tracks. Communicates with [PlaybackService] via [MediaController].
 *
 * Track-to-MediaItem conversion stores the stream URL provider coroutine as a
 * tag so [ResolvingDataSource] can call it right before buffering starts.
 */
@Singleton
class QueueManager @Inject constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _queue = MutableStateFlow<List<Track>>(emptyList())
    val queue: StateFlow<List<Track>> = _queue.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    // StreamURL cache keyed by track id+source to avoid redundant calls
    // Values expire after playback of each track
    private val streamUrlCache = mutableMapOf<String, String>()

    private var controller: MediaController? = null

    fun attachController(mediaController: MediaController) {
        controller = mediaController
    }

    // ── Queue operations ───────────────────────────────────────────────────────

    /** Replace the entire queue and start playing from [startIndex]. */
    fun playNow(tracks: List<Track>, startIndex: Int = 0) {
        _queue.value = tracks
        _currentIndex.value = startIndex
        controller?.let { ctrl ->
            ctrl.setMediaItems(tracks.map { it.toMediaItem() }, startIndex, 0L)
            ctrl.prepare()
            ctrl.play()
        }
    }

    /** Add [tracks] to the end of the queue. */
    fun addToQueue(tracks: List<Track>) {
        val updated = _queue.value + tracks
        _queue.value = updated
        controller?.addMediaItems(tracks.map { it.toMediaItem() })
    }

    /** Insert [tracks] immediately after the currently playing item. */
    fun playNext(tracks: List<Track>) {
        val insertAt = (_currentIndex.value + 1).coerceAtMost(_queue.value.size)
        val updated = _queue.value.toMutableList().also { it.addAll(insertAt, tracks) }
        _queue.value = updated
        controller?.addMediaItems(insertAt, tracks.map { it.toMediaItem() })
    }

    /** Remove the track at [index] from the queue. */
    fun removeAt(index: Int) {
        val updated = _queue.value.toMutableList().also { it.removeAt(index) }
        _queue.value = updated
        controller?.removeMediaItem(index)
    }

    /** Move a track within the queue (for drag-to-reorder). */
    fun moveTrack(from: Int, to: Int) {
        val updated = _queue.value.toMutableList().also { list ->
            val item = list.removeAt(from)
            list.add(to, item)
        }
        _queue.value = updated
        controller?.moveMediaItem(from, to)
    }

    /** Resolve and return the stream URL for a track. Caches per playback. */
    suspend fun resolveStreamUrl(track: Track): String {
        val key = "${track.source}:${track.id}"
        streamUrlCache[key]?.let { return it }
        val url = track.streamUrlProvider()
        if (track.source == MusicSource.PLEX) {
            // Plex URLs don't expire, safe to cache
            streamUrlCache[key] = url
        }
        return url
    }

    // ── Conversion ─────────────────────────────────────────────────────────────

    private fun Track.toMediaItem(): MediaItem {
        val sourceTag = if (source == MusicSource.PLEX) "plex" else "ytmusic"
        return MediaItem.Builder()
            .setMediaId("$sourceTag:$id")
            .setRequestMetadata(
                MediaItem.RequestMetadata.Builder()
                    .setMediaUri(Uri.parse("stream://$sourceTag/$id"))
                    .build()
            )
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(artworkUrl?.let { Uri.parse(it) })
                    .setDurationMs(durationMs)
                    .setExtras(android.os.Bundle().apply {
                        putString("source", sourceTag)
                        putString("trackId", id)
                    })
                    .build()
            )
            .build()
    }
}
