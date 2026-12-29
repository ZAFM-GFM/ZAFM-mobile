package com.example.audio

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.model.Hymn
import com.zafm.worship.R
import java.io.ByteArrayOutputStream

/**
 * Foreground Media3 [MediaSessionService] hosting ExoPlayer for offline Shona hymns.
 * Enables seamless background playback, lock screen controls, headset/Bluetooth media
 * buttons, and swipe-safe system media notifications.
 */
@OptIn(UnstableApi::class)
class HymnPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.audio_notification_channel_name)
            .setNotificationId(NOTIFICATION_ID)
            .build()
            .apply {
                setSmallIcon(R.drawable.ic_hymn_notification)
            }
        setMediaNotificationProvider(notificationProvider)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        val sessionActivityIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_AUDIO_HYMN, true)
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            sessionActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setId(SESSION_ID)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        val keepPlaying = player != null &&
            player.playWhenReady &&
            player.mediaItemCount > 0 &&
            player.playbackState != Player.STATE_ENDED
        if (!keepPlaying) {
            pauseAllPlayersAndStopSelf()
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
        const val CHANNEL_ID = "zafm_hymn_playback"
        const val NOTIFICATION_ID = 2538
        const val SESSION_ID = "zafm_worship_hymn_session"
        const val EXTRA_OPEN_AUDIO_HYMN = "extra_open_audio_hymn"
        const val EXTRA_HYMN_PAGE = "extra_hymn_page"
        const val EXTRA_IS_OFFLINE = "extra_is_offline"

        @Volatile
        private var cachedArtworkBytes: ByteArray? = null

        fun buildMediaItem(context: Context, hymn: Hymn): MediaItem? {
            val offlinePath = hymn.audioAsset?.takeIf { it.isNotBlank() }
            val remoteUrl = hymn.audioUrl?.takeIf { it.isNotBlank() }
            val mediaUri = when {
                offlinePath != null -> Uri.parse("asset:///$offlinePath")
                remoteUrl != null -> Uri.parse(remoteUrl)
                else -> return null
            }

            val extras = Bundle().apply {
                putInt(EXTRA_HYMN_PAGE, hymn.pageNumber)
                putBoolean(EXTRA_IS_OFFLINE, offlinePath != null)
            }

            val artwork = loadArtworkBytes(context)
            val metadataBuilder = MediaMetadata.Builder()
                .setTitle(hymn.title)
                .setDisplayTitle(hymn.title)
                .setArtist("ZAFM Global Faith Ministries")
                .setAlbumTitle("Shona Hymnal · Page ${hymn.pageNumber}")
                .setSubtitle(
                    if (offlinePath != null) "Page ${hymn.pageNumber} · Offline"
                    else "Page ${hymn.pageNumber}"
                )
                .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setExtras(extras)

            if (artwork != null) {
                metadataBuilder.setArtworkData(artwork, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
            }

            return MediaItem.Builder()
                .setMediaId(hymn.id.toString())
                .setUri(mediaUri)
                .setMediaMetadata(metadataBuilder.build())
                .build()
        }

        private fun loadArtworkBytes(context: Context): ByteArray? {
            cachedArtworkBytes?.let { return it }
            return runCatching {
                val bitmap = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
                    ?: return null
                val out = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
                out.toByteArray().also { cachedArtworkBytes = it }
            }.getOrNull()
        }
    }
}
