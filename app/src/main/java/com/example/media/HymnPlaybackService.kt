package com.example.media

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.model.Hymn
import java.io.File

/**
 * Foreground-capable Media3 [MediaSessionService] providing background playback,
 * audio focus handling, becoming-noisy pausing, and automatic playback notification
 * / lock-screen controls.
 */
class HymnPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        val sessionActivityIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityIntent)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_HYMN_PAGE = "extra_hymn_page"
        const val EXTRA_SOURCE_MODE = "extra_source_mode"

        fun resolveAudioSource(
            hymn: Hymn,
            verifiedLocalPath: String?
        ): Pair<Uri, AudioSourceMode>? {
            val asset = hymn.audioAsset?.trim()?.takeIf { it.isNotEmpty() }
            if (asset != null) {
                return Uri.parse("asset:///$asset") to AudioSourceMode.BUNDLED_OFFLINE
            }
            val localPath = verifiedLocalPath?.trim()?.takeIf { it.isNotEmpty() }
            if (localPath != null && File(localPath).exists()) {
                return Uri.fromFile(File(localPath)) to AudioSourceMode.DOWNLOADED_OFFLINE
            }
            val remote = hymn.audioUrl?.trim()?.takeIf { it.isNotEmpty() }
            if (remote != null) {
                return Uri.parse(remote) to AudioSourceMode.STREAMING_ONLINE
            }
            return null
        }

        fun buildMediaItem(
            hymn: Hymn,
            verifiedLocalPath: String?
        ): MediaItem? {
            val (uri, sourceMode) = resolveAudioSource(hymn, verifiedLocalPath) ?: return null
            val extras = Bundle().apply {
                putInt(EXTRA_HYMN_PAGE, hymn.pageNumber)
                putString(EXTRA_SOURCE_MODE, sourceMode.name)
            }
            val metadata = MediaMetadata.Builder()
                .setTitle(hymn.title)
                .setArtist("ZAFM Global Faith Ministries")
                .setAlbumTitle("Page ${hymn.pageNumber} · ${hymn.category}")
                .setDisplayTitle(hymn.title)
                .setSubtitle("Hymn %03d · %s".format(hymn.pageNumber, hymn.category))
                .setExtras(extras)
                .build()

            return MediaItem.Builder()
                .setMediaId(hymn.id.toString())
                .setUri(uri)
                .setMediaMetadata(metadata)
                .build()
        }
    }
}
