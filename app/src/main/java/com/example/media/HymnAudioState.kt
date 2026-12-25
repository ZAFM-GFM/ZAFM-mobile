package com.example.media

enum class AudioSourceMode {
    NONE,
    BUNDLED_OFFLINE,
    DOWNLOADED_OFFLINE,
    STREAMING_ONLINE
}

data class HymnAudioState(
    val activeHymnId: Int? = null,
    val activeHymnTitle: String? = null,
    val activeHymnPage: Int? = null,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val isOffline: Boolean = true,
    val sourceMode: AudioSourceMode = AudioSourceMode.NONE,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
    val isConnectedToService: Boolean = false
)

fun formatDurationMs(ms: Int): String {
    val totalSeconds = (ms.coerceAtLeast(0)) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
