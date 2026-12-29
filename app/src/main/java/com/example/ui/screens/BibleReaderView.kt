package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zafm.worship.R
import com.example.data.BibleBook
import com.example.data.BibleRepository
import com.example.data.BibleTranslation
import com.example.data.BibleVerse
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neumorphicRaised
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun BibleChapterReaderView(
    translation: BibleTranslation,
    availableTranslations: List<BibleTranslation>,
    allBooks: List<BibleBook>,
    book: BibleBook,
    chapter: Int,
    verses: List<BibleVerse>,
    isLoading: Boolean,
    loadError: String?,
    highlightVerse: Int?,
    listState: LazyListState,
    fontSizeSp: Float,
    lineSpacingMultiplier: Float,
    readerToneKey: String,
    paragraphMode: Boolean,
    keepScreenOn: Boolean,
    autoScrollSpeed: Float,
    autoAdvanceChapter: Boolean,
    bookmarkedKeys: Set<String>,
    floatingBarBottomSpace: Boolean,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    nextChapterLabel: String?,
    isFullScreen: Boolean,
    onFullScreenChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSwitchTranslation: (BibleTranslation) -> Unit,
    onOpenDownloads: () -> Unit,
    onJumpToPassage: (BibleBook, Int, Int?) -> Unit,
    onPrevChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onRetry: () -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetLineSpacing: (Float) -> Unit,
    onSetReaderTone: (String) -> Unit,
    onSetParagraphMode: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetAutoScrollSpeed: (Float) -> Unit,
    onSetAutoAdvanceChapter: (Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val gold = NeuTheme.colors.goldHighlight
    val readerSize = fontSizeSp.coerceIn(15f, 28f)
    val readerSpacing = lineSpacingMultiplier.coerceIn(1.3f, 2.0f)
    val tone = BibleReaderTone.fromKey(readerToneKey)

    val pageBg = when (tone) {
        BibleReaderTone.DEFAULT -> NeuTheme.colors.surface
        BibleReaderTone.SEPIA -> Color(0xFFF6EEDC)
        BibleReaderTone.NIGHT -> Color(0xFF0A120D)
    }
    val inkPrimary = when (tone) {
        BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.onSurface
        BibleReaderTone.SEPIA -> Color(0xFF2E2417)
        BibleReaderTone.NIGHT -> Color(0xFFE6EEE7)
    }
    val inkMuted = when (tone) {
        BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.onSurfaceVariant
        BibleReaderTone.SEPIA -> Color(0xFF6B583E)
        BibleReaderTone.NIGHT -> Color(0xFF9EB3A3)
    }
    val accentGold = when (tone) {
        BibleReaderTone.DEFAULT -> if (NeuTheme.colors.isDark) gold else Color(0xFF7D5804)
        BibleReaderTone.SEPIA -> Color(0xFF8A5E08)
        BibleReaderTone.NIGHT -> gold
    }

    val totalChapters = book.chapterCountFor(translation)

    // UI overlays & reader tools
    var showAutoScrollBar by remember { mutableStateOf(false) }
    var isAutoScrolling by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showJumpSheet by remember { mutableStateOf(false) }
    var jumpSheetInitialTab by remember { mutableIntStateOf(1) }
    var selectedVerseForSheet by remember { mutableStateOf<BibleVerse?>(null) }

    // Fullscreen overlay quick pill
    var showFullScreenChrome by remember { mutableStateOf(true) }

    // In-chapter find
    var showChapterSearch by remember { mutableStateOf(false) }
    var chapterQuery by remember { mutableStateOf("") }
    var activeMatchCursor by remember { mutableIntStateOf(0) }

    val matchingVerseNumbers = remember(verses, chapterQuery) {
        val q = chapterQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else verses.filter { it.text.lowercase().contains(q) }.map { it.verse }
    }

    LaunchedEffect(chapterQuery, verses.size) {
        activeMatchCursor = 0
    }

    // Sleep / Scroll Timer
    var selectedTimerMinutes by remember { mutableIntStateOf(0) }
    var timerSecondsRemaining by remember { mutableIntStateOf(0) }

    // Auto-advance countdown (seconds remaining, null when inactive)
    var advanceCountdownSeconds by remember { mutableStateOf<Int?>(null) }

    val verseCopiedMsg = stringResource(R.string.bible_verse_copied)
    val timerDoneMsg = stringResource(R.string.bible_timer_done)
    val endOfBibleMsg = stringResource(R.string.bible_auto_scroll_end)

    // Keep screen awake while reading setting is on OR auto-scroll is actively running
    DisposableEffect(view, keepScreenOn, isAutoScrolling) {
        val prev = view.keepScreenOn
        view.keepScreenOn = keepScreenOn || isAutoScrolling
        onDispose {
            view.keepScreenOn = prev
        }
    }

    // Reset search & countdown when changing chapters
    LaunchedEffect(book.number, chapter, translation) {
        advanceCountdownSeconds = null
        activeMatchCursor = 0
    }

    // Live scroll progress (0f..1f) computed cleanly via derivedStateOf
    val readProgress by remember(listState, verses.size, paragraphMode) {
        derivedStateOf {
            if (isLoading || verses.isEmpty()) 0f
            else if (!listState.canScrollForward && listState.firstVisibleItemIndex >= 0) 1f
            else {
                val totalItems = listState.layoutInfo.totalItemsCount.coerceAtLeast(1)
                val visible = listState.layoutInfo.visibleItemsInfo
                val lastVisibleIndex = visible.lastOrNull()?.index ?: 0
                (lastVisibleIndex.toFloat() / (totalItems - 1).coerceAtLeast(1)).coerceIn(0.02f, 1f)
            }
        }
    }

    // Keep updated references for auto-scroll frame loop
    val latestCanGoNext by rememberUpdatedState(canGoNext)
    val latestAutoAdvance by rememberUpdatedState(autoAdvanceChapter)
    val latestOnNextChapter by rememberUpdatedState(onNextChapter)
    val latestSpeed by rememberUpdatedState(autoScrollSpeed)

    // Pause auto-scroll automatically when the user drags manually
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start && isAutoScrolling) {
                isAutoScrolling = false
                advanceCountdownSeconds = null
            }
        }
    }

    // Sleep timer countdown while auto-scrolling
    LaunchedEffect(isAutoScrolling, timerSecondsRemaining > 0) {
        if (!isAutoScrolling || timerSecondsRemaining <= 0) return@LaunchedEffect
        while (isAutoScrolling && timerSecondsRemaining > 0) {
            delay(1000L)
            timerSecondsRemaining = (timerSecondsRemaining - 1).coerceAtLeast(0)
            if (timerSecondsRemaining == 0) {
                isAutoScrolling = false
                advanceCountdownSeconds = null
                selectedTimerMinutes = 0
                snackbarHostState.showSnackbar(timerDoneMsg)
                break
            }
        }
    }

    // Auto-scroll frame loop
    LaunchedEffect(isAutoScrolling, isLoading, verses.size, book.number, chapter) {
        if (!isAutoScrolling || isLoading || verses.isEmpty()) return@LaunchedEffect
        advanceCountdownSeconds = null
        val basePxPerSec = with(density) { 30.dp.toPx() }
        var lastFrameNs = 0L

        while (isAutoScrolling) {
            val dtSec = withFrameNanos { frameNs ->
                if (lastFrameNs == 0L) {
                    lastFrameNs = frameNs
                    0f
                } else {
                    val delta = (frameNs - lastFrameNs) / 1_000_000_000f
                    lastFrameNs = frameNs
                    delta.coerceIn(0f, 0.08f)
                }
            }
            if (dtSec <= 0f) continue
            val deltaPx = basePxPerSec * latestSpeed * dtSec
            val consumed = listState.scrollBy(deltaPx)
            if (consumed < deltaPx * 0.25f && !listState.canScrollForward) {
                if (latestAutoAdvance && latestCanGoNext) {
                    // Brief gentle countdown before turning to the next chapter
                    for (sec in 3 downTo 1) {
                        if (!isAutoScrolling) break
                        advanceCountdownSeconds = sec
                        delay(1000L)
                    }
                    if (isAutoScrolling) {
                        advanceCountdownSeconds = null
                        latestOnNextChapter()
                    }
                    break
                } else {
                    isAutoScrolling = false
                    advanceCountdownSeconds = null
                    if (!latestCanGoNext) {
                        snackbarHostState.showSnackbar(endOfBibleMsg)
                    }
                    break
                }
            }
        }
    }

    // Auto-hide fullscreen floating exit pill after 3.5s while reading
    LaunchedEffect(isFullScreen, showFullScreenChrome) {
        if (isFullScreen && showFullScreenChrome) {
            delay(3500L)
            showFullScreenChrome = false
        }
    }

    val scrollToVerse: (Int) -> Unit = { verseNum ->
        val idx = verses.indexOfFirst { it.verse == verseNum }
        if (idx >= 0) {
            scope.launch {
                val targetItem = if (paragraphMode) 1 else idx + 2 // header + ornament
                listState.animateScrollToItem(targetItem)
            }
        }
    }

    val copyVerse: (BibleVerse) -> Unit = { verse ->
        val formatted = "\"${verse.text}\" — ${book.nameFor(translation)} ${verse.chapter}:${verse.verse} (${translation.shortLabel})"
        clipboard.setText(AnnotatedString(formatted))
        scope.launch { snackbarHostState.showSnackbar(verseCopiedMsg) }
    }

    val shareVerse: (BibleVerse) -> Unit = { verse ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "\"${verse.text}\" — ${book.nameFor(translation)} ${verse.chapter}:${verse.verse} (${translation.shortLabel})"
            )
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share scripture"))
    }

    val cycleTimer: () -> Unit = {
        val currentIdx = SCROLL_TIMER_MINUTES.indexOf(selectedTimerMinutes).let { if (it < 0) 0 else it }
        val nextMins = SCROLL_TIMER_MINUTES[(currentIdx + 1) % SCROLL_TIMER_MINUTES.size]
        selectedTimerMinutes = nextMins
        timerSecondsRemaining = nextMins * 60
    }

    BackHandler(enabled = showChapterSearch) {
        showChapterSearch = false
        chapterQuery = ""
    }
    BackHandler(enabled = !showChapterSearch && isFullScreen) {
        onFullScreenChange(false)
    }

    val nextCountdownText = advanceCountdownSeconds?.let { sec ->
        val target = nextChapterLabel ?: stringResource(R.string.bible_next_chapter)
        stringResource(R.string.bible_auto_advance_countdown, target, sec)
    }

    val bottomPadding = when {
        showAutoScrollBar && isFullScreen -> 160.dp
        showAutoScrollBar && floatingBarBottomSpace -> 228.dp
        showAutoScrollBar -> 160.dp
        isFullScreen -> 48.dp
        floatingBarBottomSpace -> 128.dp
        else -> 44.dp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Animated header (collapses cleanly in Whole-Screen / Fullscreen mode)
            AnimatedVisibility(
                visible = !isFullScreen,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it }
            ) {
                val isReaderDark = tone == BibleReaderTone.NIGHT || (tone == BibleReaderTone.DEFAULT && NeuTheme.colors.isDark)
                val controlSurface = when (tone) {
                    BibleReaderTone.SEPIA -> Color(0xFFEDE2CB)
                    BibleReaderTone.NIGHT -> Color.White.copy(alpha = 0.08f)
                    BibleReaderTone.DEFAULT -> if (NeuTheme.colors.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.85f)
                }
                val controlBorder = when (tone) {
                    BibleReaderTone.SEPIA -> Color(0xFFCCBA98)
                    BibleReaderTone.NIGHT -> Color.White.copy(alpha = 0.14f)
                    BibleReaderTone.DEFAULT -> if (NeuTheme.colors.isDark) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
                }
                val activeFill = when (tone) {
                    BibleReaderTone.SEPIA -> Color(0xFF0E6029)
                    BibleReaderTone.NIGHT -> gold
                    BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.primary
                }
                val activeFg = when (tone) {
                    BibleReaderTone.SEPIA -> Color.White
                    BibleReaderTone.NIGHT -> Color(0xFF0A2411)
                    BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.onPrimary
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pageBg)
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    // Top bar: Back | Book & Chapter (Quick Jump) | EN/SN Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptics.lightTap()
                                isAutoScrolling = false
                                onBack()
                            },
                            modifier = Modifier.testTag("bible_reader_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(controlSurface)
                                    .border(0.85.dp, controlBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.navigate_back),
                                    tint = inkPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.lightTap()
                                    jumpSheetInitialTab = 1
                                    showJumpSheet = true
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("bible_reader_title_jump"),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${book.nameFor(translation)} $chapter",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    ),
                                    color = inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = stringResource(R.string.bible_jump_title),
                                    tint = accentGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "${translation.shortLabel} · Ch. $chapter of $totalChapters",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = LoraFontFamily,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = inkMuted
                            )
                        }

                        // Live translation switcher (supports EN, SN, Ndebele & any downloaded Bible)
                        var showTrMenu by remember { mutableStateOf(false) }
                        Box {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(controlSurface)
                                    .border(0.85.dp, controlBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptics.lightTap()
                                        showTrMenu = true
                                    }
                                    .padding(horizontal = 11.dp)
                                    .testTag("bible_reader_lang_picker"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = translation.languageCode.ifBlank { translation.code }.take(3).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = activeFill
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.bible_switch_lang_desc),
                                    tint = inkMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showTrMenu,
                                onDismissRequest = { showTrMenu = false },
                                shape = RoundedCornerShape(18.dp),
                                containerColor = NeuTheme.colors.surface
                            ) {
                                availableTranslations.forEach { tr ->
                                    val active = tr.code == translation.code
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = tr.shortLabel,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            showTrMenu = false
                                            if (!active) {
                                                haptics.lightTap()
                                                onSwitchTranslation(tr)
                                            }
                                        },
                                        modifier = Modifier.testTag("bible_reader_lang_${tr.code}")
                                    )
                                }
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.CloudDownload,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    text = {
                                        Text(
                                            text = stringResource(R.string.bible_manage_downloads),
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        showTrMenu = false
                                        haptics.lightTap()
                                        onOpenDownloads()
                                    }
                                )
                            }
                        }
                    }

                    // Clean Reader Toolbar: Auto-Scroll | Find | Fullscreen | Aa
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReaderToolbarPill(
                            icon = if (isAutoScrolling) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            label = stringResource(R.string.bible_auto_scroll),
                            active = showAutoScrollBar || isAutoScrolling,
                            activeFill = activeFill,
                            activeFg = activeFg,
                            surface = controlSurface,
                            border = controlBorder,
                            ink = inkPrimary,
                            onClick = {
                                haptics.lightTap()
                                if (!showAutoScrollBar) {
                                    showAutoScrollBar = true
                                    isAutoScrolling = true
                                } else {
                                    isAutoScrolling = !isAutoScrolling
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bible_toolbar_autoscroll")
                        )
                        ReaderToolbarIcon(
                            icon = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.bible_find_in_chapter),
                            active = showChapterSearch,
                            activeFill = activeFill,
                            activeFg = activeFg,
                            surface = controlSurface,
                            border = controlBorder,
                            ink = inkPrimary,
                            onClick = {
                                haptics.lightTap()
                                showChapterSearch = !showChapterSearch
                                if (!showChapterSearch) chapterQuery = ""
                            },
                            testTag = "bible_toolbar_find"
                        )
                        ReaderToolbarIcon(
                            icon = Icons.Filled.OpenInFull,
                            contentDescription = stringResource(R.string.bible_fullscreen_enter),
                            active = false,
                            activeFill = activeFill,
                            activeFg = activeFg,
                            surface = controlSurface,
                            border = controlBorder,
                            ink = inkPrimary,
                            onClick = {
                                haptics.lightTap()
                                showFullScreenChrome = true
                                onFullScreenChange(true)
                            },
                            testTag = "bible_toolbar_fullscreen"
                        )
                        ReaderToolbarIcon(
                            icon = Icons.Filled.FormatSize,
                            contentDescription = stringResource(R.string.bible_reading_settings),
                            active = showSettingsSheet,
                            activeFill = activeFill,
                            activeFg = activeFg,
                            surface = controlSurface,
                            border = controlBorder,
                            ink = inkPrimary,
                            onClick = {
                                haptics.lightTap()
                                showSettingsSheet = true
                            },
                            testTag = "bible_toolbar_settings"
                        )
                    }

                    // Inline Find-in-Chapter Bar
                    AnimatedVisibility(visible = showChapterSearch) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 10.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(controlSurface)
                                .border(0.85.dp, controlBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = accentGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (chapterQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.bible_find_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = inkMuted.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = chapterQuery,
                                    onValueChange = { chapterQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = inkPrimary),
                                    cursorBrush = SolidColor(activeFill),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bible_find_input")
                                )
                            }
                            if (chapterQuery.trim().length >= 2) {
                                Text(
                                    text = if (matchingVerseNumbers.isEmpty()) {
                                        stringResource(R.string.bible_find_no_matches)
                                    } else {
                                        stringResource(
                                            R.string.bible_find_matches,
                                            activeMatchCursor + 1,
                                            matchingVerseNumbers.size
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accentGold,
                                    maxLines = 1
                                )
                                if (matchingVerseNumbers.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            val prev = (activeMatchCursor - 1 + matchingVerseNumbers.size) % matchingVerseNumbers.size
                                            activeMatchCursor = prev
                                            scrollToVerse(matchingVerseNumbers[prev])
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowUp,
                                            contentDescription = "Previous match",
                                            tint = inkPrimary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val next = (activeMatchCursor + 1) % matchingVerseNumbers.size
                                            activeMatchCursor = next
                                            scrollToVerse(matchingVerseNumbers[next])
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = "Next match",
                                            tint = inkPrimary
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = {
                                    showChapterSearch = false
                                    chapterQuery = ""
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.clear),
                                    tint = inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Chapter Reading Progress Hairline
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(
                                if (isReaderDark) Color.White.copy(alpha = 0.08f)
                                else controlBorder.copy(alpha = 0.55f)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(readProgress)
                                .height(2.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(NeuTheme.colors.brandStart, gold)
                                    )
                                )
                        )
                    }
                }
            }

            // Fullscreen slim top reading progress line
            if (isFullScreen) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(3.dp)
                        .background(inkMuted.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(readProgress)
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(NeuTheme.colors.brandStart, gold)
                                )
                            )
                    )
                }
            }

            // Scripture reading canvas
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable(enabled = isFullScreen) {
                        showFullScreenChrome = !showFullScreenChrome
                    },
                contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isLoading) {
                    item(key = "reader_loading") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 72.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.bible_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = inkMuted
                            )
                        }
                    }
                } else if (loadError != null) {
                    item(key = "reader_error") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                                .neumorphicRaised(cornerRadius = 22.dp)
                                .clickable(onClick = onRetry)
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = stringResource(R.string.bible_load_error),
                                style = MaterialTheme.typography.bodyMedium,
                                color = inkPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Architectural Fine-Print Chapter Masthead
                    item(key = "reader_chapter_ornament") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptics.lightTap()
                                    jumpSheetInitialTab = 2
                                    showJumpSheet = true
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${book.nameFor(translation).uppercase()} · ${if (book.isOldTestament) "OLD TESTAMENT" else "NEW TESTAMENT"}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp
                                ),
                                color = accentGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(0.75.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color.Transparent, gold.copy(alpha = 0.55f))
                                            )
                                        )
                                )
                                Text(
                                    text = chapter.toString(),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 44.sp,
                                        lineHeight = 48.sp
                                    ),
                                    color = inkPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(0.75.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(gold.copy(alpha = 0.55f), Color.Transparent)
                                            )
                                        )
                                )
                            }
                            Text(
                                text = "${verses.size} ${if (verses.size == 1) "verse" else "verses"} · Tap any verse to save or share",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = LoraFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 11.5.sp
                                ),
                                color = inkMuted.copy(alpha = 0.85f)
                            )
                        }
                    }

                    if (paragraphMode) {
                        // Whole-Chapter continuous reading layout
                        item(key = "reader_whole_chapter_${book.number}_$chapter") {
                            val queryTrimmed = chapterQuery.trim()
                            val brandStart = NeuTheme.colors.brandStart
                            val paragraphText = remember(
                                verses,
                                translation,
                                book.number,
                                bookmarkedKeys,
                                highlightVerse,
                                queryTrimmed,
                                accentGold,
                                gold,
                                brandStart
                            ) {
                                buildAnnotatedString {
                                    verses.forEachIndexed { idx, v ->
                                        val key = BibleRepository.bookmarkKey(translation, book.number, v.chapter, v.verse)
                                        val isSaved = key in bookmarkedKeys
                                        val isHighlight = highlightVerse == v.verse
                                        withStyle(
                                            SpanStyle(
                                                fontSize = (readerSize * 0.62f).sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = accentGold,
                                                baselineShift = BaselineShift.Superscript
                                            )
                                        ) {
                                            append("${v.verse} ")
                                        }
                                        val verseBg = when {
                                            isHighlight -> brandStart.copy(alpha = 0.22f)
                                            isSaved -> gold.copy(alpha = 0.22f)
                                            else -> Color.Transparent
                                        }
                                        withStyle(SpanStyle(background = verseBg)) {
                                            appendHighlighted(v.text, queryTrimmed, gold.copy(alpha = 0.48f))
                                        }
                                        if (idx < verses.lastIndex) append("  ")
                                    }
                                }
                            }

                            Text(
                                text = paragraphText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = LoraFontFamily,
                                    fontSize = readerSize.sp,
                                    lineHeight = (readerSize * readerSpacing).sp
                                ),
                                color = inkPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 22.dp, vertical = 6.dp)
                                    .clickable {
                                        if (isFullScreen) showFullScreenChrome = !showFullScreenChrome
                                    }
                            )
                        }
                    } else {
                        // Serene Fine-Print Verse-by-Verse Layout (clean left margin numerals + gold ribbon when saved)
                        val queryTrimmed = chapterQuery.trim()
                        items(
                            items = verses,
                            key = { "${translation.code}_${book.number}_${it.chapter}_${it.verse}" }
                        ) { verse ->
                            val key = BibleRepository.bookmarkKey(translation, book.number, verse.chapter, verse.verse)
                            val isSaved = key in bookmarkedKeys
                            val isHighlighted = highlightVerse == verse.verse ||
                                (matchingVerseNumbers.getOrNull(activeMatchCursor) == verse.verse && queryTrimmed.length >= 2)
                            val rowBg = when {
                                isHighlighted -> NeuTheme.colors.brandStart.copy(alpha = if (NeuTheme.colors.isDark || tone == BibleReaderTone.NIGHT) 0.22f else 0.10f)
                                isSaved -> gold.copy(alpha = if (NeuTheme.colors.isDark || tone == BibleReaderTone.NIGHT) 0.14f else 0.15f)
                                else -> Color.Transparent
                            }
                            val numeralColor = when {
                                isHighlighted -> if (tone == BibleReaderTone.NIGHT || NeuTheme.colors.isDark) gold else NeuTheme.colors.brandStart
                                isSaved -> accentGold
                                else -> accentGold.copy(alpha = 0.85f)
                            }

                            val styledVerse = remember(verse.text, queryTrimmed, gold) {
                                buildAnnotatedString {
                                    appendHighlighted(verse.text, queryTrimmed, gold.copy(alpha = 0.48f))
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(rowBg)
                                    .clickable {
                                        if (isFullScreen) {
                                            showFullScreenChrome = !showFullScreenChrome
                                        } else {
                                            haptics.lightTap()
                                            selectedVerseForSheet = verse
                                        }
                                    }
                                    .testTag("bible_verse_row_${verse.verse}"),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (isSaved || isHighlighted) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .fillMaxHeight()
                                            .background(if (isHighlighted) NeuTheme.colors.brandStart else gold)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(3.dp))
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = verse.verse.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (readerSize * 0.72f).coerceIn(11f, 16f).sp
                                        ),
                                        color = numeralColor,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier
                                            .width(28.dp)
                                            .padding(top = 3.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = styledVerse,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = LoraFontFamily,
                                            fontSize = readerSize.sp,
                                            lineHeight = (readerSize * readerSpacing).sp
                                        ),
                                        color = inkPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSaved) {
                                        Icon(
                                            imageVector = Icons.Filled.Bookmark,
                                            contentDescription = "Bookmarked",
                                            tint = gold,
                                            modifier = Modifier
                                                .padding(start = 8.dp, top = 4.dp)
                                                .size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Prev / Chapter Picker / Next Chapter Navigation Bar
                    item(key = "reader_chapter_pager") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChapterNavPill(
                                label = stringResource(R.string.bible_prev_chapter),
                                enabled = canGoPrev,
                                isNext = false,
                                onClick = {
                                    haptics.lightTap()
                                    onPrevChapter()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bible_prev_chapter")
                            )
                            ChapterNavPill(
                                label = "Ch. $chapter / $totalChapters",
                                enabled = true,
                                isNext = null,
                                onClick = {
                                    haptics.lightTap()
                                    jumpSheetInitialTab = 1
                                    showJumpSheet = true
                                },
                                modifier = Modifier
                                    .weight(1.15f)
                                    .testTag("bible_chapter_picker_pill")
                            )
                            ChapterNavPill(
                                label = nextChapterLabel ?: stringResource(R.string.bible_next_chapter),
                                enabled = canGoNext,
                                isNext = true,
                                onClick = {
                                    haptics.lightTap()
                                    onNextChapter()
                                },
                                modifier = Modifier
                                    .weight(1.15f)
                                    .testTag("bible_next_chapter")
                            )
                        }
                    }

                    // Translation attribution colophon
                    item(key = "reader_attribution") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.width(120.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(0.8.dp)
                                        .background(gold.copy(alpha = 0.45f))
                                )
                                Text(text = "✦", fontSize = 10.sp, color = accentGold)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(0.8.dp)
                                        .background(gold.copy(alpha = 0.45f))
                                )
                            }
                            Text(
                                text = "${translation.fullName}\n${translation.attribution}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = LoraFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 18.sp
                                ),
                                color = inkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen floating control pill (tap anywhere to reveal/hide)
        AnimatedVisibility(
            visible = isFullScreen && showFullScreenChrome,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xDC062813),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(0.8.dp, gold.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${book.nameFor(translation)} $chapter",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp)
                    )
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            showAutoScrollBar = true
                            isAutoScrolling = !isAutoScrolling
                        }
                    ) {
                        Icon(
                            imageVector = if (isAutoScrolling) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.bible_auto_scroll),
                            tint = gold
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onFullScreenChange(false)
                        },
                        modifier = Modifier.testTag("bible_fullscreen_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloseFullscreen,
                            contentDescription = stringResource(R.string.bible_fullscreen_exit),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Floating Auto-Scroll Console
        AnimatedVisibility(
            visible = showAutoScrollBar && !isLoading,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 560.dp)
                .navigationBarsPadding()
                .padding(bottom = if (!isFullScreen && floatingBarBottomSpace) 98.dp else 14.dp)
        ) {
            BibleAutoScrollBar(
                isPlaying = isAutoScrolling,
                speed = autoScrollSpeed,
                autoAdvanceChapter = autoAdvanceChapter,
                timerSecondsRemaining = timerSecondsRemaining,
                nextChapterCountdownLabel = nextCountdownText,
                onTogglePlay = {
                    isAutoScrolling = !isAutoScrolling
                    advanceCountdownSeconds = null
                },
                onSelectSpeed = onSetAutoScrollSpeed,
                onToggleAutoAdvance = { onSetAutoAdvanceChapter(!autoAdvanceChapter) },
                onCycleTimer = cycleTimer,
                onCancelAdvance = {
                    advanceCountdownSeconds = null
                    isAutoScrolling = false
                },
                onClose = {
                    isAutoScrolling = false
                    advanceCountdownSeconds = null
                    showAutoScrollBar = false
                }
            )
        }

        // Subtle Snackbar Host
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    bottom = when {
                        showAutoScrollBar && !isFullScreen && floatingBarBottomSpace -> 208.dp
                        showAutoScrollBar -> 128.dp
                        !isFullScreen && floatingBarBottomSpace -> 96.dp
                        else -> 16.dp
                    }
                )
        )
    }

    // Modal: Reading Settings (Aa)
    if (showSettingsSheet) {
        BibleReadingSettingsSheet(
            fontSizeSp = readerSize,
            lineSpacing = readerSpacing,
            readerTone = tone,
            paragraphMode = paragraphMode,
            keepScreenOn = keepScreenOn,
            autoAdvanceChapter = autoAdvanceChapter,
            selectedTimerMinutes = selectedTimerMinutes,
            onSetFontSize = onSetFontSize,
            onSetLineSpacing = onSetLineSpacing,
            onSetReaderTone = { onSetReaderTone(it.key) },
            onSetParagraphMode = onSetParagraphMode,
            onSetKeepScreenOn = onSetKeepScreenOn,
            onSetAutoAdvanceChapter = onSetAutoAdvanceChapter,
            onSelectTimerMinutes = { mins ->
                selectedTimerMinutes = mins
                timerSecondsRemaining = mins * 60
                if (mins > 0 && !showAutoScrollBar) {
                    showAutoScrollBar = true
                }
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    // Modal: Quick Jump (Book / Chapter / Verse)
    if (showJumpSheet) {
        BibleQuickJumpSheet(
            translation = translation,
            allBooks = allBooks,
            currentBook = book,
            currentChapter = chapter,
            verseCount = verses.size,
            initialTab = jumpSheetInitialTab,
            onJump = { targetBook, targetCh, targetVerse ->
                showJumpSheet = false
                isAutoScrolling = false
                advanceCountdownSeconds = null
                onJumpToPassage(targetBook, targetCh, targetVerse)
            },
            onDismiss = { showJumpSheet = false }
        )
    }

    // Modal: Verse Action Sheet
    selectedVerseForSheet?.let { verse ->
        val key = BibleRepository.bookmarkKey(translation, book.number, verse.chapter, verse.verse)
        BibleVerseActionSheet(
            translation = translation,
            availableTranslations = availableTranslations,
            book = book,
            verse = verse,
            isBookmarked = key in bookmarkedKeys,
            onToggleBookmark = { onToggleBookmark(key) },
            onCopy = { copyVerse(verse) },
            onShare = { shareVerse(verse) },
            onSwitchTranslation = {
                val other = availableTranslations.firstOrNull { it.code != translation.code }
                    ?: if (translation.code == BibleTranslation.ENGLISH.code) BibleTranslation.SHONA else BibleTranslation.ENGLISH
                onSwitchTranslation(other)
            },
            onAutoScrollFromHere = {
                scrollToVerse(verse.verse)
                showAutoScrollBar = true
                isAutoScrolling = true
            },
            onDismiss = { selectedVerseForSheet = null }
        )
    }
}

private fun AnnotatedString.Builder.appendHighlighted(
    text: String,
    query: String,
    highlightColor: Color
) {
    if (query.length < 2) {
        append(text)
        return
    }
    val lower = text.lowercase()
    val qLower = query.lowercase()
    var start = 0
    while (start < text.length) {
        val hit = lower.indexOf(qLower, start)
        if (hit < 0) {
            append(text.substring(start))
            break
        }
        if (hit > start) append(text.substring(start, hit))
        withStyle(SpanStyle(background = highlightColor, fontWeight = FontWeight.Bold)) {
            append(text.substring(hit, hit + qLower.length))
        }
        start = hit + qLower.length
    }
}

@Composable
private fun ReaderToolbarPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeFill: Color,
    activeFg: Color,
    surface: Color,
    border: Color,
    ink: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) activeFill else surface)
            .border(
                width = 0.85.dp,
                color = if (active) activeFill else border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) activeFg else ink,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            ),
            color = if (active) activeFg else ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ReaderToolbarIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    activeFill: Color,
    activeFg: Color,
    surface: Color,
    border: Color,
    ink: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) activeFill else surface)
            .border(
                width = 0.85.dp,
                color = if (active) activeFill else border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) activeFg else ink,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ChapterNavPill(
    label: String,
    enabled: Boolean,
    isNext: Boolean?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = when {
        !enabled -> Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        )
        isNext == true -> Brush.horizontalGradient(
            listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
        )
        else -> null
    }
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        isNext == true -> Color.White
        else -> MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = modifier
            .height(48.dp)
            .then(
                if (bgBrush == null) {
                    Modifier.neumorphicRaised(cornerRadius = 15.dp, offset = 3.dp, blurRadius = 7.dp)
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(15.dp))
            .then(if (bgBrush != null) Modifier.background(bgBrush) else Modifier)
            .then(
                when {
                    enabled && isNext == true -> Modifier.border(
                        width = 0.75.dp,
                        color = NeuTheme.colors.goldHighlight.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(15.dp)
                    )
                    enabled && isNext == null -> Modifier.border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(15.dp)
                    )
                    else -> Modifier
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isNext == false) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isNext == true) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
