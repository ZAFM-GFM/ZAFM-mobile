package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zafm.worship.R
import com.example.data.BibleBook
import com.example.data.BibleTranslation
import com.example.data.BibleVerse
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised

internal val AUTO_SCROLL_SPEEDS = listOf(
    0.5f to "0.5×",
    1.0f to "1×",
    1.6f to "1.6×",
    2.3f to "2.3×"
)

internal val SCROLL_TIMER_MINUTES = listOf(0, 5, 10, 15, 30)

internal enum class BibleReaderTone(val key: String, val labelRes: Int) {
    DEFAULT("DEFAULT", R.string.bible_tone_default),
    SEPIA("SEPIA", R.string.bible_tone_sepia),
    NIGHT("NIGHT", R.string.bible_tone_night);

    companion object {
        fun fromKey(key: String): BibleReaderTone =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DEFAULT
    }
}

internal fun formatCountdown(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%d:%02d".format(m, s)
}

@Composable
internal fun BibleAutoScrollBar(
    isPlaying: Boolean,
    speed: Float,
    autoAdvanceChapter: Boolean,
    timerSecondsRemaining: Int,
    nextChapterCountdownLabel: String?,
    onTogglePlay: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onCycleTimer: () -> Unit,
    onCancelAdvance: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val surfaceBg = Color(0xEC062813)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(24.dp),
        color = surfaceBg,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 0.9.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(gold.copy(alpha = 0.45f), Color.White.copy(alpha = 0.16f), gold.copy(alpha = 0.45f))
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Countdown banner when transitioning cleanly to the next chapter
            if (nextChapterCountdownLabel != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(gold.copy(alpha = 0.18f))
                        .border(0.7.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = null,
                            tint = gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = nextChapterCountdownLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = stringResource(R.string.cancel),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = gold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.lightTap()
                                onCancelAdvance()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Play / Pause circle
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = if (isPlaying) listOf(gold, Color(0xFFD99A14))
                                else listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                            )
                        )
                        .clickable {
                            haptics.lightTap()
                            onTogglePlay()
                        }
                        .testTag("bible_autoscroll_play_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(
                            if (isPlaying) R.string.bible_auto_scroll_pause else R.string.bible_auto_scroll_play
                        ),
                        tint = if (isPlaying) Color(0xFF092211) else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Speed chips row
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AUTO_SCROLL_SPEEDS.forEach { (value, label) ->
                        val active = kotlin.math.abs(speed - value) < 0.2f
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (active) gold else Color.Transparent)
                                .clickable {
                                    haptics.lightTap()
                                    onSelectSpeed(value)
                                }
                                .testTag("bible_speed_${label.replace("×", "x").replace(".", "_")}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                ),
                                color = if (active) Color(0xFF092211) else Color.White.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Close button
                IconButton(
                    onClick = {
                        haptics.lightTap()
                        onClose()
                    },
                    modifier = Modifier.testTag("bible_autoscroll_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.bible_auto_scroll_close),
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Secondary compact controls: Auto-Next Chapter & Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (autoAdvanceChapter) NeuTheme.colors.brandStart.copy(alpha = 0.45f)
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (autoAdvanceChapter) gold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            haptics.lightTap()
                            onToggleAutoAdvance()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("bible_auto_advance_chip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = null,
                        tint = if (autoAdvanceChapter) gold else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.bible_auto_advance),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (timerSecondsRemaining > 0) gold.copy(alpha = 0.22f)
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (timerSecondsRemaining > 0) gold.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            haptics.lightTap()
                            onCycleTimer()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("bible_timer_chip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = if (timerSecondsRemaining > 0) gold else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (timerSecondsRemaining > 0) formatCountdown(timerSecondsRemaining)
                        else "${stringResource(R.string.bible_sleep_timer)}: ${stringResource(R.string.bible_timer_off)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (timerSecondsRemaining > 0) gold else Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BibleReadingSettingsSheet(
    fontSizeSp: Float,
    lineSpacing: Float,
    readerTone: BibleReaderTone,
    paragraphMode: Boolean,
    keepScreenOn: Boolean,
    autoAdvanceChapter: Boolean,
    selectedTimerMinutes: Int,
    onSetFontSize: (Float) -> Unit,
    onSetLineSpacing: (Float) -> Unit,
    onSetReaderTone: (BibleReaderTone) -> Unit,
    onSetParagraphMode: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetAutoAdvanceChapter: (Boolean) -> Unit,
    onSelectTimerMinutes: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { NeuSheetGrabber() },
        containerColor = NeuTheme.colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.bible_reading_settings),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.about_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Font size slider + A- / A+
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.bible_font_size),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${fontSizeSp.toInt()} sp",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onSetFontSize((fontSizeSp - 1f).coerceAtLeast(15f))
                        },
                        enabled = fontSizeSp > 15f
                    ) {
                        Text(
                            text = "A-",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = fontSizeSp,
                        onValueChange = onSetFontSize,
                        valueRange = 15f..28f,
                        steps = 12,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bible_settings_font_slider")
                    )
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onSetFontSize((fontSizeSp + 1f).coerceAtMost(28f))
                        },
                        enabled = fontSizeSp < 28f
                    ) {
                        Text(
                            text = "A+",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Line Spacing
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.bible_line_spacing),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        1.38f to R.string.bible_spacing_compact,
                        1.58f to R.string.bible_spacing_normal,
                        1.85f to R.string.bible_spacing_relaxed
                    ).forEach { (value, labelRes) ->
                        val active = kotlin.math.abs(lineSpacing - value) < 0.1f
                        SheetOptionPill(
                            label = stringResource(labelRes),
                            selected = active,
                            onClick = {
                                haptics.lightTap()
                                onSetLineSpacing(value)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Reading Theme / Paper Tone
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.bible_paper_tone),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BibleReaderTone.entries.forEach { tone ->
                        val active = readerTone == tone
                        val swatchColor = when (tone) {
                            BibleReaderTone.DEFAULT -> NeuTheme.colors.surface
                            BibleReaderTone.SEPIA -> Color(0xFFF6EEDC)
                            BibleReaderTone.NIGHT -> Color(0xFF0C150F)
                        }
                        val swatchInk = when (tone) {
                            BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.onSurface
                            BibleReaderTone.SEPIA -> Color(0xFF332717)
                            BibleReaderTone.NIGHT -> Color(0xFFE6EEE7)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(swatchColor)
                                .border(
                                    width = if (active) 2.dp else 0.9.dp,
                                    color = if (active) gold else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    haptics.lightTap()
                                    onSetReaderTone(tone)
                                }
                                .testTag("bible_tone_${tone.key.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(tone.labelRes),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = swatchInk
                            )
                        }
                    }
                }
            }

            // Layout mode: Verse-by-Verse vs Whole Chapter prose
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.bible_layout_label),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SheetOptionPill(
                        label = stringResource(R.string.bible_layout_verses),
                        selected = !paragraphMode,
                        onClick = {
                            haptics.lightTap()
                            onSetParagraphMode(false)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bible_layout_verses")
                    )
                    SheetOptionPill(
                        label = stringResource(R.string.bible_layout_paragraph),
                        selected = paragraphMode,
                        onClick = {
                            haptics.lightTap()
                            onSetParagraphMode(true)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bible_layout_paragraph")
                    )
                }
            }

            // Auto-Scroll Timer
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.bible_sleep_timer),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SCROLL_TIMER_MINUTES.forEach { mins ->
                        val active = selectedTimerMinutes == mins
                        SheetOptionPill(
                            label = if (mins == 0) stringResource(R.string.bible_timer_off) else "${mins}m",
                            selected = active,
                            onClick = {
                                haptics.lightTap()
                                onSelectTimerMinutes(mins)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Switches
            SheetToggleRow(
                title = stringResource(R.string.bible_auto_advance),
                subtitle = stringResource(R.string.bible_auto_advance_desc),
                checked = autoAdvanceChapter,
                onCheckedChange = onSetAutoAdvanceChapter
            )
            SheetToggleRow(
                title = stringResource(R.string.keep_screen_on_label),
                subtitle = stringResource(R.string.keep_screen_on_desc),
                checked = keepScreenOn,
                onCheckedChange = onSetKeepScreenOn
            )
        }
    }
}

@Composable
private fun SheetOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .then(
                if (!selected) Modifier.neumorphicInset(cornerRadius = 13.dp)
                else Modifier
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                        )
                    )
                    .border(0.75.dp, NeuTheme.colors.goldHighlight.copy(alpha = 0.45f), RoundedCornerShape(13.dp))
            )
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SheetToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BibleQuickJumpSheet(
    translation: BibleTranslation,
    allBooks: List<BibleBook>,
    currentBook: BibleBook,
    currentChapter: Int,
    verseCount: Int,
    initialTab: Int = 1,
    onJump: (BibleBook, Int, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var pickedBook by remember { mutableStateOf(currentBook) }
    var bookSearch by remember { mutableStateOf("") }

    val filteredBooks = remember(allBooks, bookSearch) {
        val q = bookSearch.trim().lowercase()
        if (q.isEmpty()) allBooks
        else allBooks.filter {
            it.englishName.lowercase().contains(q) ||
                it.shonaName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { NeuSheetGrabber() },
        containerColor = NeuTheme.colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 560.dp)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.bible_jump_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${pickedBook.nameFor(translation)} · Ch. $currentChapter",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.about_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tabs: Book | Chapter | Verse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = 14.dp)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    0 to R.string.bible_tab_book,
                    1 to R.string.bible_tab_chapter,
                    2 to R.string.bible_tab_verse
                ).forEach { (tabIdx, labelRes) ->
                    val active = activeTab == tabIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable {
                                haptics.lightTap()
                                activeTab = tabIdx
                            }
                            .testTag("bible_jump_tab_$tabIdx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    // Search books
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .neumorphicInset(cornerRadius = 14.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (bookSearch.isEmpty()) {
                                Text(
                                    text = "Filter 66 books…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            BasicTextField(
                                value = bookSearch,
                                onValueChange = { bookSearch = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(filteredBooks, key = { it.number }) { book ->
                            val selected = book.number == pickedBook.number
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        haptics.lightTap()
                                        pickedBook = book
                                        activeTab = 1
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = book.nameFor(translation),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${book.chapterCountFor(translation)} ch",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                1 -> {
                    val maxCh = pickedBook.chapterCountFor(translation)
                    NumberGridPicker(
                        count = maxCh,
                        selectedNumber = if (pickedBook.number == currentBook.number) currentChapter else -1,
                        onPick = { ch ->
                            haptics.lightTap()
                            onJump(pickedBook, ch, null)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                else -> {
                    NumberGridPicker(
                        count = verseCount.coerceAtLeast(1),
                        selectedNumber = -1,
                        onPick = { v ->
                            haptics.lightTap()
                            onJump(currentBook, currentChapter, v)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberGridPicker(
    count: Int,
    selectedNumber: Int,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 440.dp) 6 else 5
        val rows = remember(count, columns) { (1..count).chunked(columns) }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(rows) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { n ->
                        val active = n == selectedNumber
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .then(
                                    if (!active) Modifier.neumorphicRaised(cornerRadius = 12.dp, offset = 2.dp, blurRadius = 5.dp)
                                    else Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPick(n) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = n.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    repeat(columns - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BibleVerseActionSheet(
    translation: BibleTranslation,
    availableTranslations: List<BibleTranslation> = BibleTranslation.BUNDLED,
    book: BibleBook,
    verse: BibleVerse,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onSwitchTranslation: () -> Unit,
    onAutoScrollFromHere: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    val otherTranslation = availableTranslations.firstOrNull { it.code != translation.code }
        ?: if (translation.code == BibleTranslation.ENGLISH.code) BibleTranslation.SHONA else BibleTranslation.ENGLISH
    val gold = NeuTheme.colors.goldHighlight

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { NeuSheetGrabber() },
        containerColor = NeuTheme.colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Scripture quote preview with gold-to-emerald leading spine
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f))
                    .border(0.8.dp, gold.copy(alpha = 0.38f), RoundedCornerShape(18.dp))
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(listOf(gold, NeuTheme.colors.brandStart))
                        )
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${book.nameFor(translation)} ${verse.chapter}:${verse.verse} · ${translation.shortLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = if (NeuTheme.colors.isDark) gold else Color(0xFF7D5804)
                    )
                    Text(
                        text = "“${verse.text}”",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = LoraFontFamily,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 23.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Action row 1: Bookmark, Copy, Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VerseSheetActionTile(
                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    label = stringResource(
                        if (isBookmarked) R.string.bible_remove_bookmark else R.string.bible_bookmark_verse
                    ),
                    tint = if (isBookmarked) gold else MaterialTheme.colorScheme.primary,
                    onClick = {
                        haptics.lightTap()
                        onToggleBookmark()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                VerseSheetActionTile(
                    icon = Icons.Filled.ContentCopy,
                    label = stringResource(R.string.bible_copy_verse),
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        haptics.lightTap()
                        onCopy()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                VerseSheetActionTile(
                    icon = Icons.Filled.Share,
                    label = stringResource(R.string.bible_share_verse),
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        haptics.lightTap()
                        onShare()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Action row 2: Read in other translation + Auto-scroll from here
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VerseSheetActionTile(
                    icon = Icons.Filled.Translate,
                    label = stringResource(R.string.bible_read_in_lang, otherTranslation.shortLabel),
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        haptics.lightTap()
                        onSwitchTranslation()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                VerseSheetActionTile(
                    icon = Icons.Filled.AutoAwesome,
                    label = stringResource(R.string.bible_scroll_from_here),
                    tint = NeuTheme.colors.brandStart,
                    onClick = {
                        haptics.lightTap()
                        onAutoScrollFromHere()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VerseSheetActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 66.dp)
            .neumorphicRaised(cornerRadius = 15.dp, offset = 3.dp, blurRadius = 7.dp)
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
