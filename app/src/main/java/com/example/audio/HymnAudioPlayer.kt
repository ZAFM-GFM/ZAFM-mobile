package com.example.audio

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.model.Hymn
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class HymnAudioState(
    val activeHymnId: Int? = null,
    val activeHymnTitle: String = "",
    val activeHymnPage: Int = 0,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val isOffline: Boolean = true,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

/**
 * Media3 [MediaController] client connected to [HymnPlaybackService].
 * All playback executes inside the foreground service so audio continues playing
 * with lock screen and notification controls when leaving the reader or app.
 */
class HymnAudioPlayer(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val mainExecutor = ContextCompat.getMainExecutor(context)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var tickerJob: Job? = null
    private var audioLibrary: List<Hymn> = emptyList()
    private var pendingAction: ((MediaController) -> Unit)? = null

    private val _state = MutableStateFlow(HymnAudioState())
    val state: StateFlow<HymnAudioState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncStateFromController()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncStateFromController()
            if (isPlaying) startTicker() else stopTicker()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                controller?.let { ctrl ->
                    ctrl.pause()
                    ctrl.seekTo(0L)
                }
            }
            syncStateFromController()
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            syncStateFromController()
        }

        override fun onPlayerError(error: PlaybackException) {
            stopTicker()
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "Unable to play audio"
                )
            }
        }
    }

    init {
        ensureControllerConnected()
    }

    fun setAudioLibrary(hymns: List<Hymn>) {
        audioLibrary = hymns.filter { it.hasAudio }
    }

    fun togglePlayPause(hymn: Hymn) {
        if (!hymn.hasAudio) return

        val action: (MediaController) -> Unit = { ctrl ->
            val targetId = hymn.id.toString()
            val currentId = ctrl.currentMediaItem?.mediaId
            if (currentId == targetId && ctrl.playbackState != Player.STATE_IDLE) {
                if (ctrl.isPlaying) {
                    ctrl.pause()
                } else {
                    if (ctrl.playbackState == Player.STATE_ENDED) {
                        ctrl.seekTo(0L)
                    }
                    ctrl.play()
                }
                syncStateFromController()
            } else {
                playHymnWithQueue(ctrl, hymn)
            }
        }

        val ready = controller
        if (ready != null) {
            action(ready)
        } else {
            pendingAction = action
            ensureControllerConnected()
            _state.update {
                it.copy(
                    activeHymnId = hymn.id,
                    activeHymnTitle = hymn.title,
                    activeHymnPage = hymn.pageNumber,
                    isPreparing = true,
                    isOffline = hymn.isOfflineAudio,
                    errorMessage = null
                )
            }
        }
    }

    private fun playHymnWithQueue(ctrl: MediaController, hymn: Hymn) {
        val queueHymns = if (audioLibrary.any { it.id == hymn.id }) {
            audioLibrary
        } else {
            listOf(hymn) + audioLibrary
        }
        val mediaItems = queueHymns.mapNotNull { item ->
            HymnPlaybackService.buildMediaItem(context, item)
        }
        if (mediaItems.isEmpty()) {
            _state.update {
                it.copy(isPreparing = false, isPlaying = false, errorMessage = "Unable to play audio")
            }
            return
        }

        val startIndex = mediaItems.indexOfFirst { it.mediaId == hymn.id.toString() }.coerceAtLeast(0)
        _state.update {
            it.copy(
                activeHymnId = hymn.id,
                activeHymnTitle = hymn.title,
                activeHymnPage = hymn.pageNumber,
                isPreparing = true,
                isPlaying = false,
                isOffline = hymn.isOfflineAudio,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        ctrl.setMediaItems(mediaItems, startIndex, 0L)
        ctrl.prepare()
        ctrl.play()
        syncStateFromController()
    }

    fun pause() {
        controller?.pause()
        syncStateFromController()
    }

    fun seekTo(positionMs: Int) {
        val ctrl = controller ?: return
        val maxDuration = ctrl.duration.takeIf { it > 0L } ?: _state.value.durationMs.toLong()
        val targetMs = positionMs.toLong().coerceIn(0L, maxDuration.coerceAtLeast(0L))
        ctrl.seekTo(targetMs)
        _state.update { it.copy(positionMs = targetMs.toInt()) }
    }

    fun skipBy(deltaMs: Int) {
        val ctrl = controller ?: return
        val duration = ctrl.duration.takeIf { it > 0L } ?: return
        val target = (ctrl.currentPosition + deltaMs).coerceIn(0L, duration)
        ctrl.seekTo(target)
        _state.update { it.copy(positionMs = target.toInt()) }
    }

    fun skipToNext() {
        val ctrl = controller ?: return
        if (ctrl.hasNextMediaItem()) {
            ctrl.seekToNextMediaItem()
            ctrl.play()
        }
    }

    fun skipToPrevious() {
        val ctrl = controller ?: return
        if (ctrl.hasPreviousMediaItem()) {
            ctrl.seekToPreviousMediaItem()
            ctrl.play()
        }
    }

    fun stop() {
        stopTicker()
        controller?.let { ctrl ->
            ctrl.stop()
            ctrl.clearMediaItems()
        }
        _state.value = HymnAudioState()
    }

    /**
     * Releases only this UI client's [MediaController] binding.
     * The background [HymnPlaybackService] keeps running uninterrupted if a hymn is playing.
     */
    fun release() {
        stopTicker()
        pendingAction = null
        controller?.removeListener(playerListener)
        controller = null
        controllerFuture?.let { future ->
            MediaController.releaseFuture(future)
        }
        controllerFuture = null
    }

    private fun ensureControllerConnected() {
        if (controller != null || controllerFuture != null) return
        val sessionToken = SessionToken(
            context,
            ComponentName(context, HymnPlaybackService::class.java)
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener({
            val bound = runCatching { future.get() }.getOrNull()
            if (bound == null) {
                controllerFuture = null
                _state.update { it.copy(isPreparing = false, isPlaying = false) }
                return@addListener
            }
            controller = bound
            bound.addListener(playerListener)
            val action = pendingAction
            pendingAction = null
            if (action != null) {
                action(bound)
            } else {
                syncStateFromController()
                if (bound.isPlaying) startTicker()
            }
        }, mainExecutor)
    }

    private fun syncStateFromController() {
        val ctrl = controller ?: return
        val item = ctrl.currentMediaItem
        if (item == null || ctrl.mediaItemCount == 0) {
            stopTicker()
            _state.value = HymnAudioState()
            return
        }

        val hymnId = item.mediaId.toIntOrNull()
        val meta = item.mediaMetadata
        val extras = meta.extras
        val fallbackHymn = hymnId?.let { id -> audioLibrary.firstOrNull { it.id == id } }
        val duration = ctrl.duration.takeIf { it > 0L }?.toInt() ?: 0
        val position = ctrl.currentPosition.coerceAtLeast(0L).toInt()
        val isPreparing = ctrl.playbackState == Player.STATE_BUFFERING

        _state.update { prev ->
            HymnAudioState(
                activeHymnId = hymnId,
                activeHymnTitle = meta.title?.toString()?.takeIf { it.isNotBlank() }
                    ?: fallbackHymn?.title.orEmpty(),
                activeHymnPage = extras?.getInt(HymnPlaybackService.EXTRA_HYMN_PAGE, 0)
                    ?.takeIf { it > 0 } ?: (fallbackHymn?.pageNumber ?: 0),
                isPreparing = isPreparing,
                isPlaying = ctrl.isPlaying,
                isOffline = extras?.getBoolean(HymnPlaybackService.EXTRA_IS_OFFLINE, true)
                    ?: (fallbackHymn?.isOfflineAudio ?: true),
                positionMs = if (duration > 0) position.coerceIn(0, duration) else position,
                durationMs = if (duration > 0) duration else if (prev.activeHymnId == hymnId) prev.durationMs else 0,
                errorMessage = if (ctrl.playerError != null) "Unable to play audio" else null
            )
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val ctrl = controller
                if (ctrl != null && ctrl.isPlaying) {
                    val pos = ctrl.currentPosition.coerceAtLeast(0L).toInt()
                    val dur = ctrl.duration.takeIf { it > 0L }?.toInt() ?: 0
                    _state.update {
                        it.copy(
                            positionMs = if (dur > 0) pos.coerceIn(0, dur) else pos,
                            durationMs = if (dur > 0) dur else it.durationMs
                        )
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }
}

fun formatDurationMs(ms: Int): String {
    val totalSeconds = (ms.coerceAtLeast(0)) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
