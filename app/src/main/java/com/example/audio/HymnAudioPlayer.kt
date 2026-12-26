package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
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

data class HymnAudioState(
    val activeHymnId: Int? = null,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val isOffline: Boolean = true,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

/**
 * Hybrid-ready hymn audio player supporting bundled offline assets (assets/audio/)
 * and optional future online URLs without extra dependencies.
 */
class HymnAudioPlayer(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null
    private var focusRequest: AudioFocusRequest? = null

    private val _state = MutableStateFlow(HymnAudioState())
    val state: StateFlow<HymnAudioState> = _state.asStateFlow()

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pause()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                mediaPlayer?.setVolume(0.25f, 0.25f)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                mediaPlayer?.setVolume(1f, 1f)
            }
        }
    }

    fun togglePlayPause(hymn: Hymn) {
        if (!hymn.hasAudio) return

        val current = _state.value
        val player = mediaPlayer

        if (current.activeHymnId == hymn.id && player != null && !current.isPreparing) {
            if (current.isPlaying) {
                pause()
            } else {
                startPlayback()
            }
            return
        }

        prepareAndPlay(hymn)
    }

    private fun prepareAndPlay(hymn: Hymn) {
        releasePlayerOnly()
        val offlinePath = hymn.audioAsset?.takeIf { it.isNotBlank() }
        val remoteUrl = hymn.audioUrl?.takeIf { it.isNotBlank() }

        _state.value = HymnAudioState(
            activeHymnId = hymn.id,
            isPreparing = true,
            isPlaying = false,
            isOffline = offlinePath != null,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null
        )

        val mp = MediaPlayer()
        mediaPlayer = mp

        runCatching {
            mp.setAudioAttributes(audioAttributes)
            mp.setOnPreparedListener { prepared ->
                if (mediaPlayer !== prepared) return@setOnPreparedListener
                _state.update {
                    it.copy(
                        isPreparing = false,
                        durationMs = prepared.duration.coerceAtLeast(0),
                        positionMs = 0,
                        errorMessage = null
                    )
                }
                startPlayback()
            }
            mp.setOnCompletionListener { completed ->
                if (mediaPlayer !== completed) return@setOnCompletionListener
                stopTicker()
                abandonAudioFocus()
                runCatching { completed.seekTo(0) }
                _state.update {
                    it.copy(
                        isPlaying = false,
                        positionMs = 0
                    )
                }
            }
            mp.setOnErrorListener { errored, _, _ ->
                if (mediaPlayer !== errored) return@setOnErrorListener true
                stopTicker()
                abandonAudioFocus()
                _state.update {
                    it.copy(
                        isPreparing = false,
                        isPlaying = false,
                        errorMessage = "Unable to play audio"
                    )
                }
                true
            }

            if (offlinePath != null) {
                context.assets.openFd(offlinePath).use { afd ->
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
            } else if (remoteUrl != null) {
                mp.setDataSource(remoteUrl)
            } else {
                throw IllegalStateException("No audio source configured")
            }

            mp.prepareAsync()
        }.onFailure {
            releasePlayerOnly()
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "Unable to play audio"
                )
            }
        }
    }

    private fun startPlayback() {
        val mp = mediaPlayer ?: return
        if (!requestAudioFocus()) return
        runCatching {
            mp.setVolume(1f, 1f)
            mp.start()
            _state.update { it.copy(isPlaying = true, errorMessage = null) }
            startTicker()
        }.onFailure {
            _state.update { it.copy(isPlaying = false, errorMessage = "Unable to play audio") }
        }
    }

    fun pause() {
        val mp = mediaPlayer ?: return
        if (runCatching { mp.isPlaying }.getOrDefault(false)) {
            runCatching { mp.pause() }
        }
        stopTicker()
        abandonAudioFocus()
        _state.update {
            it.copy(
                isPlaying = false,
                positionMs = runCatching { mp.currentPosition }.getOrDefault(it.positionMs)
            )
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
        runCatching { mp.seekTo(clamped) }
        _state.update { it.copy(positionMs = clamped) }
    }

    fun skipBy(deltaMs: Int) {
        val current = _state.value
        if (current.activeHymnId == null || current.durationMs <= 0) return
        seekTo(current.positionMs + deltaMs)
    }

    fun stop() {
        releasePlayerOnly()
        abandonAudioFocus()
        _state.value = HymnAudioState()
    }

    fun release() {
        stop()
    }

    private fun releasePlayerOnly() {
        stopTicker()
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching { mp.setOnPreparedListener(null) }
            runCatching { mp.setOnCompletionListener(null) }
            runCatching { mp.setOnErrorListener(null) }
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && runCatching { mp.isPlaying }.getOrDefault(false)) {
                    val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                    val dur = runCatching { mp.duration }.getOrDefault(0)
                    _state.update {
                        it.copy(
                            positionMs = pos.coerceAtLeast(0),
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

    private fun requestAudioFocus(): Boolean {
        val manager = audioManager ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(audioAttributes)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
                .also { focusRequest = it }
            manager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            manager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        val manager = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { manager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            manager.abandonAudioFocus(focusChangeListener)
        }
    }
}

fun formatDurationMs(ms: Int): String {
    val totalSeconds = (ms.coerceAtLeast(0)) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
