package com.example.plexytmusic.playback

import android.content.ComponentName
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.plexytmusic.data.model.Track
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerState(
    val isPlaying: Boolean = false,
    val currentTrack: Track? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPercent: Int = 0,
    val error: String? = null,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    val queueManager: QueueManager,
) : ViewModel() {

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var controller: MediaController? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playerState.value = _playerState.value.copy(isPlaying = isPlaying)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val index = controller?.currentMediaItemIndex ?: return
            val track = queueManager.queue.value.getOrNull(index)
            _playerState.value = _playerState.value.copy(
                currentTrack = track,
                positionMs = 0L,
                durationMs = track?.durationMs ?: 0L,
            )
        }

        override fun onPlayerError(error: PlaybackException) {
            _playerState.value = _playerState.value.copy(
                error = error.message ?: "Playback error",
            )
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _playerState.value = _playerState.value.copy(shuffleEnabled = shuffleModeEnabled)
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _playerState.value = _playerState.value.copy(repeatMode = repeatMode)
        }
    }

    init {
        connectToService()
    }

    private fun connectToService() {
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        future.addListener({
            val ctrl = future.get()
            controller = ctrl
            queueManager.attachController(ctrl)
            ctrl.addListener(playerListener)
        }, MoreExecutors.directExecutor())
    }

    // ── Playback controls ──────────────────────────────────────────────────────

    fun play() { controller?.play() }
    fun pause() { controller?.pause() }
    fun togglePlayPause() {
        controller?.let { if (it.isPlaying) it.pause() else it.play() }
    }
    fun seekTo(positionMs: Long) { controller?.seekTo(positionMs) }
    fun skipToNext() { controller?.seekToNextMediaItem() }
    fun skipToPrevious() { controller?.seekToPreviousMediaItem() }
    fun toggleShuffle() { controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }
    fun cycleRepeatMode() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    // ── Queue shortcuts ────────────────────────────────────────────────────────

    fun playNow(tracks: List<Track>, startIndex: Int = 0) =
        viewModelScope.launch { queueManager.playNow(tracks, startIndex) }

    fun addToQueue(tracks: List<Track>) =
        viewModelScope.launch { queueManager.addToQueue(tracks) }

    fun playNext(tracks: List<Track>) =
        viewModelScope.launch { queueManager.playNext(tracks) }

    fun removeFromQueue(index: Int) = queueManager.removeAt(index)

    fun moveInQueue(from: Int, to: Int) = queueManager.moveTrack(from, to)

    // ── Position polling ───────────────────────────────────────────────────────

    fun updatePosition() {
        controller?.let { ctrl ->
            _playerState.value = _playerState.value.copy(
                positionMs = ctrl.currentPosition,
                durationMs = ctrl.duration.coerceAtLeast(0L),
                bufferedPercent = ctrl.bufferedPercentage,
            )
        }
    }

    override fun onCleared() {
        controller?.removeListener(playerListener)
        controller?.release()
        super.onCleared()
    }
}
