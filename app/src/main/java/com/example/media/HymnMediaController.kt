package com.example.media

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.model.Hymn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * UI-facing controller connecting to [HymnPlaybackService] via Media3 [MediaController]
 * and exposing playback state as a [StateFlow] for Compose screens and mini player.
 */
class HymnMediaController(
    context: Context,
    private val scope: CoroutineScope,
    private val downloadManager: HymnAudioDownloadManager,
    private val onHymnPlayed: (Int) -> Unit = {}
) {
    private val appContext = context.applicationContext
    private var controller: MediaController? = null
    private var controllerFuture: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
    private var tickerJob: Job? = null
    private var pendingAction: ((MediaController) -> Unit)? = null

    private val _state = MutableStateFlow(HymnAudioState())
    val state: StateFlow<HymnAudioState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncFromPlayer()
            val id = mediaItem?.mediaId?.toIntOrNull()
            if (id != null) {
                onHymnPlayed(id)
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncFromPlayer()
            if (isPlaying) startTicker() else stopTicker()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncFromPlayer()
            if (playbackState == Player.STATE_ENDED) {
                stopTicker()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopTicker()
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "Unable to play audio. Check your connection or try again."
                )
            }
        }
    }

    init {
        connectIfNeeded()
    }

    private fun connectIfNeeded() {
        if (controller != null || controllerFuture != null) return
        runCatching {
            val token = SessionToken(
                appContext,
                ComponentName(appContext, HymnPlaybackService::class.java)
            )
            val future = MediaController.Builder(appContext, token).buildAsync()
            controllerFuture = future
            future.addListener(
                {
                    runCatching {
                        val connected = future.get()
                        controller = connected
                        connected.addListener(playerListener)
                        _state.update { it.copy(isConnectedToService = true) }
                        syncFromPlayer()
                        pendingAction?.let { action ->
                            pendingAction = null
                            action(connected)
                        }
                    }.onFailure {
                        controllerFuture = null
                        _state.update { it.copy(isConnectedToService = false) }
                    }
                },
                ContextCompat.getMainExecutor(appContext)
            )
        }
    }

    private fun withController(action: (MediaController) -> Unit) {
        val current = controller
        if (current != null) {
            action(current)
        } else {
            pendingAction = action
            connectIfNeeded()
        }
    }

    fun togglePlayPause(
        hymn: Hymn,
        queue: List<Hymn>,
        isOnline: Boolean
    ) {
        if (!hymn.hasAudio) return
        val current = _state.value
        val activeController = controller
        if (current.activeHymnId == hymn.id && activeController != null && current.errorMessage == null) {
            if (activeController.isPlaying) {
                activeController.pause()
            } else {
                if (activeController.playbackState == Player.STATE_ENDED) {
                    activeController.seekTo(0L)
                }
                activeController.play()
            }
            syncFromPlayer()
            return
        }
        playHymn(hymn, queue, isOnline)
    }

    fun playHymn(
        hymn: Hymn,
        queue: List<Hymn>,
        isOnline: Boolean
    ) {
        val verifiedLocal = hymn.localAudioPath?.takeIf { downloadManager.hasValidLocalFile(it) }
        val resolved = HymnPlaybackService.resolveAudioSource(hymn, verifiedLocal)
        if (resolved == null) {
            _state.update {
                it.copy(
                    activeHymnId = hymn.id,
                    activeHymnTitle = hymn.title,
                    activeHymnPage = hymn.pageNumber,
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "No audio recording is available for this hymn."
                )
            }
            return
        }

        val (_, sourceMode) = resolved
        if (sourceMode == AudioSourceMode.STREAMING_ONLINE && !isOnline) {
            _state.update {
                it.copy(
                    activeHymnId = hymn.id,
                    activeHymnTitle = hymn.title,
                    activeHymnPage = hymn.pageNumber,
                    isPreparing = false,
                    isPlaying = false,
                    isOffline = false,
                    sourceMode = sourceMode,
                    errorMessage = "You're offline. Download this hymn or connect to stream."
                )
            }
            return
        }

        val audioQueue = queue.filter { candidate ->
            val candidateLocal = candidate.localAudioPath?.takeIf { downloadManager.hasValidLocalFile(it) }
            val candidateResolved = HymnPlaybackService.resolveAudioSource(candidate, candidateLocal)
            candidateResolved != null && (candidateResolved.second != AudioSourceMode.STREAMING_ONLINE || isOnline)
        }.ifEmpty { listOf(hymn) }

        val mediaItems = audioQueue.mapNotNull { candidate ->
            val candidateLocal = candidate.localAudioPath?.takeIf { downloadManager.hasValidLocalFile(it) }
            HymnPlaybackService.buildMediaItem(candidate, candidateLocal)
        }
        val startIndex = mediaItems.indexOfFirst { it.mediaId == hymn.id.toString() }.coerceAtLeast(0)
        if (mediaItems.isEmpty()) return

        _state.value = HymnAudioState(
            activeHymnId = hymn.id,
            activeHymnTitle = hymn.title,
            activeHymnPage = hymn.pageNumber,
            isPreparing = true,
            isPlaying = false,
            isOffline = sourceMode != AudioSourceMode.STREAMING_ONLINE,
            sourceMode = sourceMode,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null,
            isConnectedToService = controller != null
        )

        onHymnPlayed(hymn.id)

        withController { mc ->
            mc.setMediaItems(mediaItems, startIndex, 0L)
            mc.prepare()
            mc.play()
            syncFromPlayer()
        }
    }

    fun seekTo(positionMs: Int) {
        val mc = controller ?: return
        val clamped = positionMs.toLong().coerceIn(0L, mc.duration.coerceAtLeast(0L))
        mc.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped.toInt()) }
    }

    fun skipBy(deltaMs: Int) {
        val mc = controller ?: return
        if (mc.duration <= 0L) return
        seekTo((mc.currentPosition + deltaMs).toInt())
    }

    fun skipToNext() {
        val mc = controller ?: return
        if (mc.hasNextMediaItem()) {
            mc.seekToNextMediaItem()
            syncFromPlayer()
        }
    }

    fun skipToPrevious() {
        val mc = controller ?: return
        if (mc.hasPreviousMediaItem()) {
            mc.seekToPreviousMediaItem()
            syncFromPlayer()
        } else {
            mc.seekTo(0L)
            syncFromPlayer()
        }
    }

    fun pause() {
        controller?.pause()
        syncFromPlayer()
    }

    fun stop() {
        stopTicker()
        controller?.stop()
        controller?.clearMediaItems()
        _state.value = HymnAudioState(isConnectedToService = controller != null)
    }

    /**
     * Releases the UI controller binding without stopping [HymnPlaybackService]
     * if background audio is intentionally playing.
     */
    fun releaseControllerBinding() {
        stopTicker()
        pendingAction = null
        controller?.removeListener(playerListener)
        controllerFuture?.let { future ->
            MediaController.releaseFuture(future)
        }
        controllerFuture = null
        controller = null
    }

    private fun syncFromPlayer() {
        val mc = controller ?: return
        val currentItem = mc.currentMediaItem
        val metadata = currentItem?.mediaMetadata
        val activeId = currentItem?.mediaId?.toIntOrNull()
        val sourceModeName = metadata?.extras?.getString(HymnPlaybackService.EXTRA_SOURCE_MODE)
        val sourceMode = AudioSourceMode.entries.firstOrNull { it.name == sourceModeName }
            ?: AudioSourceMode.NONE
        val duration = mc.duration.takeIf { it > 0L }?.toInt() ?: 0
        val position = mc.currentPosition.coerceAtLeast(0L).toInt()

        _state.update {
            it.copy(
                activeHymnId = activeId ?: it.activeHymnId,
                activeHymnTitle = metadata?.title?.toString() ?: it.activeHymnTitle,
                activeHymnPage = metadata?.extras?.getInt(HymnPlaybackService.EXTRA_HYMN_PAGE)
                    ?.takeIf { p -> p > 0 } ?: it.activeHymnPage,
                isPreparing = mc.playbackState == Player.STATE_BUFFERING,
                isPlaying = mc.isPlaying,
                isOffline = sourceMode != AudioSourceMode.STREAMING_ONLINE,
                sourceMode = sourceMode,
                positionMs = position,
                durationMs = if (duration > 0) duration else it.durationMs,
                errorMessage = if (mc.playerError != null) it.errorMessage else null,
                isConnectedToService = true
            )
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val mc = controller
                if (mc != null && mc.isPlaying) {
                    val pos = mc.currentPosition.coerceAtLeast(0L).toInt()
                    val dur = mc.duration.takeIf { it > 0L }?.toInt() ?: 0
                    _state.update {
                        it.copy(
                            positionMs = pos,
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
