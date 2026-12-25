package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.media.AudioSourceMode
import com.example.media.HymnAudioState
import com.example.ui.theme.NeuTheme

/**
 * Compact now-playing mini bar keeping background Media3 playback accessible
 * while browsing Home, Hymns, Bible, Programs, or Favourites.
 */
@Composable
fun MiniAudioPlayerBar(
    audioState: HymnAudioState,
    onOpenHymn: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeId = audioState.activeHymnId
    val visible = activeId != null && audioState.activeHymnTitle != null

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        val openDesc = stringResource(R.string.mini_player_open)
        val playPauseDesc = stringResource(
            if (audioState.isPlaying) R.string.audio_pause else R.string.audio_play
        )
        val closeDesc = stringResource(R.string.mini_player_close)
        val progress = if (audioState.durationMs > 0) {
            (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val subtitle = when (audioState.sourceMode) {
            AudioSourceMode.BUNDLED_OFFLINE -> "Page ${audioState.activeHymnPage ?: 0} · Offline"
            AudioSourceMode.DOWNLOADED_OFFLINE -> "Page ${audioState.activeHymnPage ?: 0} · Saved"
            AudioSourceMode.STREAMING_ONLINE -> "Page ${audioState.activeHymnPage ?: 0} · Streaming"
            AudioSourceMode.NONE -> "Page ${audioState.activeHymnPage ?: 0}"
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 8.dp,
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mini_audio_player_bar")
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0A4D20),
                                NeuTheme.colors.brandEnd
                            )
                        )
                    )
                    .clickable { activeId?.let(onOpenHymn) }
                    .semantics { contentDescription = openDesc }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = NeuTheme.colors.goldHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = audioState.activeHymnTitle.orEmpty(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier.testTag("mini_player_play_pause_button")
                    ) {
                        if (audioState.isPreparing) {
                            CircularProgressIndicator(
                                color = NeuTheme.colors.limeAccent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = playPauseDesc,
                                tint = NeuTheme.colors.limeAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("mini_player_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = closeDesc,
                            tint = Color.White.copy(alpha = 0.82f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (audioState.durationMs > 0) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = NeuTheme.colors.limeAccent,
                        trackColor = Color.White.copy(alpha = 0.16f)
                    )
                }
            }
        }
    }
}
