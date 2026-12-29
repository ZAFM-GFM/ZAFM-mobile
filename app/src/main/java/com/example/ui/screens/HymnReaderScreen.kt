package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zafm.worship.R
import com.example.audio.HymnAudioState
import com.example.audio.formatDurationMs
import com.example.data.UserPreferences
import com.example.model.Hymn
import com.example.model.HymnBookContent
import com.example.model.HymnSection
import com.example.model.SectionType
import com.example.model.ThemeMode
import com.example.ui.components.FontSizeStepperSlider
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.components.ZafmLogoBadge
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised
import kotlinx.coroutines.launch

private val REPEAT_SUFFIX_REGEX = Regex("""\s*\(\s*[xX×]?\s*\d+\s*\)""")

private enum class ReaderSheetTab {
    LYRICS,
    INFO,
    NOTES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HymnReaderScreen(
    hymns: List<Hymn>,
    initialHymnId: Int,
    preferences: UserPreferences,
    audioState: HymnAudioState,
    onBack: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onOpenJumpDialog: () -> Unit,
    onToggleAudio: (Hymn) -> Unit,
    onSeekAudio: (Int) -> Unit,
    onSkipAudio: (Int) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetHighlightChorus: (Boolean) -> Unit,
    onSetCenterLyrics: (Boolean) -> Unit,
    onSaveHymnNote: (Int, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    if (hymns.isEmpty()) return

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showTextSheet by remember { mutableStateOf(false) }
    var overflowExpanded by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(ReaderSheetTab.LYRICS) }
    var isHeaderElevated by remember { mutableStateOf(false) }
    val copiedMessage = stringResource(R.string.lyrics_copied)

    val initialIndex = remember(hymns, initialHymnId) {
        hymns.indexOfFirst { it.id == initialHymnId }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { hymns.size }
    )

    LaunchedEffect(initialHymnId, hymns) {
        val target = hymns.indexOfFirst { it.id == initialHymnId }
        if (target >= 0 && target != pagerState.currentPage) {
            pagerState.animateScrollToPage(target)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        isHeaderElevated = false
        hymns.getOrNull(pagerState.currentPage)?.let { current ->
            onPageChanged(current.id)
        }
    }

    BackHandler(onBack = onBack)

    DisposableEffect(preferences.keepScreenOn, context) {
        val window = (context as? Activity)?.window
        if (preferences.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val currentHymn = hymns.getOrElse(pagerState.currentPage) { hymns.first() }
    val isFavorite = currentHymn.id in preferences.favoriteIds

    val shareHymn: (Hymn) -> Unit = { target ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, target.title)
            putExtra(Intent.EXTRA_TEXT, target.toShareText())
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share ${target.title}"))
    }

    val copyHymn: (Hymn) -> Unit = { target ->
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText(target.title, target.toShareText()))
        scope.launch {
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NeuTheme.colors.canopyDark,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .background(NeuTheme.colors.surface)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = NeuTheme.colors.goldHighlight.copy(alpha = 0.28f)
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                val progress = (pagerState.currentPage + 1).toFloat() / hymns.size.coerceAtLeast(1)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NeuTheme.colors.brandStart,
                                        NeuTheme.colors.goldHighlight
                                    )
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val hasPrev = pagerState.currentPage > 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .then(
                                if (hasPrev) {
                                    Modifier.neumorphicRaised(cornerRadius = 15.dp, offset = 2.5.dp, blurRadius = 6.dp)
                                } else {
                                    Modifier.neumorphicInset(cornerRadius = 15.dp)
                                }
                            )
                            .clip(RoundedCornerShape(15.dp))
                            .clickable(enabled = hasPrev) {
                                haptics.lightTap()
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                            .testTag("reader_prev_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (hasPrev) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Text(
                                text = stringResource(R.string.previous_hymn),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (hasPrev) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                                )
                            )
                            .clickable {
                                haptics.lightTap()
                                onOpenJumpDialog()
                            }
                            .padding(horizontal = 16.dp)
                            .testTag("reader_jump_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Dialpad,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = NeuTheme.colors.goldHighlight
                            )
                            Text(
                                text = "${pagerState.currentPage + 1}/${hymns.size}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    val hasNext = pagerState.currentPage < hymns.lastIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .then(
                                if (hasNext) {
                                    Modifier.neumorphicRaised(cornerRadius = 15.dp, offset = 2.5.dp, blurRadius = 6.dp)
                                } else {
                                    Modifier.neumorphicInset(cornerRadius = 15.dp)
                                }
                            )
                            .clip(RoundedCornerShape(15.dp))
                            .clickable(enabled = hasNext) {
                                haptics.lightTap()
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                            .testTag("reader_next_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.next_hymn),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (hasNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .background(NeuTheme.colors.canopyDark)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val pageHymn = hymns[pageIndex]
                val pageIsFav = pageHymn.id in preferences.favoriteIds
                HymnWorshipSheetPage(
                    hymn = pageHymn,
                    isCurrentPage = pageIndex == pagerState.currentPage,
                    isFavorite = pageIsFav,
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it },
                    audioState = audioState,
                    onToggleFavorite = { onToggleFavorite(pageHymn.id) },
                    onToggleAudio = { onToggleAudio(pageHymn) },
                    onSeekAudio = onSeekAudio,
                    onSkipAudio = onSkipAudio,
                    onShare = { shareHymn(pageHymn) },
                    onCopy = { copyHymn(pageHymn) },
                    onScrolledPastHero = { elevated ->
                        if (pageIndex == pagerState.currentPage) {
                            isHeaderElevated = elevated
                        }
                    },
                    fontSizeSp = preferences.fontSizeSp,
                    highlightChorus = preferences.highlightChorus,
                    centerLyrics = preferences.centerLyrics,
                    personalNote = preferences.hymnNotes[pageHymn.id].orEmpty(),
                    onSavePersonalNote = { note -> onSaveHymnNote(pageHymn.id, note) }
                )
            }

            // Pinned editorial top bar: seamless over the emerald stage, solid with title & gold hairline when scrolled
            val topBarBg by animateColorAsState(
                targetValue = if (isHeaderElevated) NeuTheme.colors.canopyDark.copy(alpha = 0.96f) else Color.Transparent,
                label = "reader_topbar_bg"
            )
            val topBarDividerAlpha = if (isHeaderElevated) 0.35f else 0f
            val topChipBg by animateColorAsState(
                targetValue = if (isHeaderElevated) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.28f),
                label = "reader_topchip_bg"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarBg)
                    .align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onBack()
                        },
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(topChipBg)
                                .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.navigate_back),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isHeaderElevated,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "HYMN %03d".format(currentHymn.pageNumber),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 10.sp
                                ),
                                color = NeuTheme.colors.goldHighlight,
                                maxLines = 1
                            )
                            Text(
                                text = currentHymn.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (!isHeaderElevated) {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptics.lightTap()
                                showTextSheet = true
                            },
                            modifier = Modifier.testTag("reader_text_settings_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(topChipBg)
                                    .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FormatSize,
                                    contentDescription = stringResource(R.string.text_settings),
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Box {
                            IconButton(
                                onClick = {
                                    haptics.lightTap()
                                    overflowExpanded = true
                                },
                                modifier = Modifier.testTag("reader_overflow_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(topChipBg)
                                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = stringResource(R.string.more_options),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        DropdownMenu(
                            expanded = overflowExpanded,
                            onDismissRequest = { overflowExpanded = false },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = NeuTheme.colors.surface
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.share_hymn), style = MaterialTheme.typography.labelLarge) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Share, null, tint = MaterialTheme.colorScheme.primary)
                                },
                                onClick = {
                                    overflowExpanded = false
                                    haptics.lightTap()
                                    shareHymn(currentHymn)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.copy_lyrics), style = MaterialTheme.typography.labelLarge) },
                                leadingIcon = {
                                    Icon(Icons.Filled.ContentCopy, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                },
                                onClick = {
                                    overflowExpanded = false
                                    haptics.lightTap()
                                    copyHymn(currentHymn)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(R.string.keep_screen_on_label), style = MaterialTheme.typography.labelLarge)
                                },
                                trailingIcon = {
                                    if (preferences.keepScreenOn) {
                                        Icon(Icons.Filled.Check, "Enabled", tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                onClick = {
                                    overflowExpanded = false
                                    haptics.lightTap()
                                    onSetKeepScreenOn(!preferences.keepScreenOn)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.jump_to_page_title), style = MaterialTheme.typography.labelLarge) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Dialpad, null, tint = MaterialTheme.colorScheme.secondary)
                                },
                                onClick = {
                                    overflowExpanded = false
                                    haptics.lightTap()
                                    onOpenJumpDialog()
                                }
                            )
                        }
                    }
                }
                }
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = NeuTheme.colors.goldHighlight.copy(alpha = topBarDividerAlpha)
                )
            }
        }
    }

    if (showTextSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTextSheet = false },
            sheetState = sheetState,
            containerColor = NeuTheme.colors.surface,
            dragHandle = { NeuSheetGrabber() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Reading Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                FontSizeStepperSlider(
                    fontSizeSp = preferences.fontSizeSp,
                    onSetFontSize = onSetFontSize,
                    testTagPrefix = "reader_font_size"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neumorphicInset(cornerRadius = 16.dp)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val options = listOf(
                        ThemeMode.SYSTEM to "System",
                        ThemeMode.LIGHT to "Soft Light",
                        ThemeMode.DARK to "Forest"
                    )
                    options.forEach { (mode, label) ->
                        val selected = preferences.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .then(
                                    if (selected) {
                                        Modifier.neumorphicRaised(cornerRadius = 12.dp, offset = 2.dp, blurRadius = 5.dp)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.lightTap()
                                    onSetThemeMode(mode)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                ReaderToggleRow(
                    title = stringResource(R.string.keep_screen_on_label),
                    subtitle = stringResource(R.string.keep_screen_on_desc),
                    checked = preferences.keepScreenOn,
                    onCheckedChange = onSetKeepScreenOn
                )
                ReaderToggleRow(
                    title = stringResource(R.string.highlight_chorus_label),
                    subtitle = stringResource(R.string.highlight_chorus_desc),
                    checked = preferences.highlightChorus,
                    onCheckedChange = onSetHighlightChorus
                )
                ReaderToggleRow(
                    title = stringResource(R.string.center_lyrics_label),
                    subtitle = stringResource(R.string.center_lyrics_desc),
                    checked = preferences.centerLyrics,
                    onCheckedChange = onSetCenterLyrics
                )
            }
        }
    }
}

@Composable
private fun HymnWorshipSheetPage(
    hymn: Hymn,
    isCurrentPage: Boolean,
    isFavorite: Boolean,
    activeTab: ReaderSheetTab,
    onSelectTab: (ReaderSheetTab) -> Unit,
    audioState: HymnAudioState,
    onToggleFavorite: () -> Unit,
    onToggleAudio: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onSkipAudio: (Int) -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onScrolledPastHero: (Boolean) -> Unit,
    fontSizeSp: Float,
    highlightChorus: Boolean,
    centerLyrics: Boolean,
    personalNote: String,
    onSavePersonalNote: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val scrolledPastHero by remember { derivedStateOf { scrollState.value > 150 } }
    LaunchedEffect(isCurrentPage, scrolledPastHero) {
        if (isCurrentPage) {
            onScrolledPastHero(scrolledPastHero)
        }
    }
    val gold = NeuTheme.colors.goldHighlight
    val favBg by animateColorAsState(
        targetValue = if (isFavorite) gold else Color.White.copy(alpha = 0.14f),
        label = "worship_fav_bg"
    )
    val favTint by animateColorAsState(
        targetValue = if (isFavorite) Color(0xFF0A2814) else Color.White,
        label = "worship_fav_tint"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(NeuTheme.colors.surface)
    ) {
        // Serene, photo-free emerald-and-gold editorial hymn stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0C4F23),
                            NeuTheme.colors.brandEnd,
                            NeuTheme.colors.canopyDark
                        )
                    )
                )
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                gold.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.18f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.88f, size.height * 0.18f)
                    )
                }
        ) {
            Text(
                text = "%03d".format(hymn.pageNumber),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 112.sp,
                    lineHeight = 112.sp
                ),
                color = gold.copy(alpha = 0.08f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 6.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.Center)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp)
                    .padding(top = 66.dp, bottom = 36.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HYMN %03d · PAGE %d".format(hymn.pageNumber, hymn.pageNumber),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                fontSize = 11.sp
                            ),
                            color = gold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = hymn.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 27.sp,
                                lineHeight = 32.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${hymn.category} · ${hymn.verseCountLabel}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp
                            ),
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }

                    // Sculpted antique-gold circular Favorite action
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(favBg)
                            .border(
                                width = 1.dp,
                                color = if (isFavorite) gold else Color.White.copy(alpha = 0.35f),
                                shape = CircleShape
                            )
                            .clickable {
                                haptics.lightTap()
                                onToggleFavorite()
                            }
                            .testTag("reader_favorite_button")
                            .semantics { contentDescription = "Toggle favorite" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = favTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Inline Worship Audio Console inside the emerald stage strictly for hymns with audio
                if (hymn.hasAudio) {
                    Spacer(modifier = Modifier.height(18.dp))
                    InlineWorshipAudioConsole(
                        hymn = hymn,
                        audioState = audioState,
                        onTogglePlayPause = onToggleAudio,
                        onSeekTo = onSeekAudio,
                        onSkipBy = onSkipAudio
                    )
                }
            }
        }

        // Crisp rounded sheet rising smoothly over the worship stage with subtle gold top rim
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NeuTheme.colors.canopyDark)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(NeuTheme.colors.surface)
                .border(
                    width = 0.85.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            gold.copy(alpha = 0.42f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Editorial typographic underline tab switcher matching the hymnal aesthetic
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            ReaderSheetTab.LYRICS to stringResource(R.string.reader_tab_lyrics),
                            ReaderSheetTab.INFO to stringResource(R.string.reader_tab_info),
                            ReaderSheetTab.NOTES to stringResource(R.string.reader_tab_notes)
                        )
                        tabs.forEach { (tab, label) ->
                            val selected = activeTab == tab
                            val labelColor by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "reader_tab_color"
                            )
                            val indicatorColor by animateColorAsState(
                                targetValue = if (selected) gold else Color.Transparent,
                                label = "reader_tab_indicator"
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable {
                                        haptics.lightTap()
                                        onSelectTab(tab)
                                    }
                                    .testTag("reader_tab_${tab.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = if (selected) PlayfairDisplayFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        letterSpacing = if (selected) 0.2.sp else 0.4.sp
                                    ),
                                    color = labelColor,
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.68f)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(indicatorColor)
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "reader_sheet_tab"
                ) { tab ->
                    when (tab) {
                        ReaderSheetTab.LYRICS -> LyricsTabBody(
                            hymn = hymn,
                            fontSizeSp = fontSizeSp,
                            highlightChorus = highlightChorus,
                            centerLyrics = centerLyrics
                        )
                        ReaderSheetTab.INFO -> InfoTabBody(
                            hymn = hymn,
                            onShare = onShare,
                            onCopy = onCopy
                        )
                        ReaderSheetTab.NOTES -> NotesTabBody(
                            hymn = hymn,
                            savedNote = personalNote,
                            onSaveNote = onSavePersonalNote
                        )
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                // ZAFM colophon with unobstructed floating crest
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.width(120.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                        )
                        Text(text = "✦", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    ZafmLogoBadge(size = 54.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.church_name),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.church_motto),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontFamily = LoraFontFamily
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun InlineWorshipAudioConsole(
    hymn: Hymn,
    audioState: HymnAudioState,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSkipBy: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val isCurrentTrack = audioState.activeHymnId == hymn.id
    val isPlaying = isCurrentTrack && audioState.isPlaying
    val isPreparing = isCurrentTrack && audioState.isPreparing
    val durationMs = if (isCurrentTrack) audioState.durationMs else 0
    val positionMs = if (isCurrentTrack) audioState.positionMs else 0
    val errorMsg = if (isCurrentTrack) audioState.errorMessage else null
    val gold = NeuTheme.colors.goldHighlight

    var isScrubbing by remember(hymn.id) { mutableStateOf(false) }
    var scrubValue by remember(hymn.id) { mutableFloatStateOf(0f) }

    val sliderValue = when {
        durationMs <= 0 -> 0f
        isScrubbing -> scrubValue
        else -> positionMs.toFloat().coerceIn(0f, durationMs.toFloat())
    }
    val playDesc = stringResource(if (isPlaying) R.string.audio_pause else R.string.audio_play)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hymn_audio_player_card")
    ) {
        Slider(
            value = sliderValue,
            onValueChange = {
                isScrubbing = true
                scrubValue = it
            },
            onValueChangeFinished = {
                val target = scrubValue.toInt()
                isScrubbing = false
                onSeekTo(target)
            },
            valueRange = 0f..durationMs.coerceAtLeast(1).toFloat(),
            enabled = durationMs > 0,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("audio_seek_slider"),
            colors = SliderDefaults.colors(
                thumbColor = gold,
                activeTrackColor = gold,
                inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                disabledThumbColor = Color.White.copy(alpha = 0.6f),
                disabledInactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatDurationMs(sliderValue.toInt()),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.9f)
            )
            if (errorMsg != null) {
                Text(
                    text = stringResource(R.string.audio_error),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFFB4AB)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = gold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isPlaying) "NOW PLAYING · OFFLINE" else "OFFLINE RECORDING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = gold
                    )
                }
            }
            Text(
                text = if (durationMs > 0) formatDurationMs(durationMs) else "--:--",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptics.lightTap()
                    onSkipBy(-10_000)
                },
                enabled = durationMs > 0,
                modifier = Modifier.testTag("audio_rewind_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay10,
                    contentDescription = stringResource(R.string.audio_rewind_10),
                    tint = if (durationMs > 0) Color.White else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(22.dp))

            // Iconic crisp white circular Play/Pause focal button (matches Screen 4!)
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable {
                        haptics.lightTap()
                        onTogglePlayPause()
                    }
                    .testTag("audio_play_pause_button")
                    .semantics { contentDescription = playDesc },
                contentAlignment = Alignment.Center
            ) {
                if (isPreparing) {
                    CircularProgressIndicator(
                        color = NeuTheme.colors.brandStart,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(26.dp)
                    )
                } else {
                    AnimatedContent(
                        targetState = isPlaying,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "stage_play_pause"
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = NeuTheme.colors.brandEnd,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(22.dp))

            IconButton(
                onClick = {
                    haptics.lightTap()
                    onSkipBy(10_000)
                },
                enabled = durationMs > 0,
                modifier = Modifier.testTag("audio_forward_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Forward10,
                    contentDescription = stringResource(R.string.audio_forward_10),
                    tint = if (durationMs > 0) Color.White else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun LyricsTabBody(
    hymn: Hymn,
    fontSizeSp: Float,
    highlightChorus: Boolean,
    centerLyrics: Boolean
) {
    val align = if (centerLyrics) TextAlign.Center else TextAlign.Start
    var hasRenderedDropCap = false
    var verseCounter = 0
    val totalVerses = hymn.sections.count { it.type == SectionType.VERSE }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (centerLyrics) Alignment.CenterHorizontally else Alignment.Start
    ) {
        hymn.sections.forEachIndexed { sectionIndex, section ->
            val currentVerseNum = if (section.type == SectionType.VERSE) {
                verseCounter += 1
                verseCounter
            } else {
                null
            }
            val isFirstVerseWithDropCap = !hasRenderedDropCap &&
                section.type == SectionType.VERSE &&
                !centerLyrics &&
                section.lines.isNotEmpty()
            if (isFirstVerseWithDropCap) hasRenderedDropCap = true

            HymnSectionBlock(
                section = section,
                verseNumber = if (totalVerses > 1) currentVerseNum else null,
                useDropCap = isFirstVerseWithDropCap,
                fontSizeSp = fontSizeSp,
                highlightChorus = highlightChorus,
                centerLyrics = centerLyrics,
                textAlign = align
            )
            if (sectionIndex < hymn.sections.lastIndex) {
                val nextIsChorus = hymn.sections[sectionIndex + 1].type == SectionType.CHORUS
                if (section.type == SectionType.VERSE && !nextIsChorus) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "·",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 18.sp,
                        color = NeuTheme.colors.goldHighlight.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoTabBody(
    hymn: Hymn,
    onShare: () -> Unit,
    onCopy: () -> Unit
) {
    val verses = hymn.sections.count { it.type == SectionType.VERSE }
    val choruses = hymn.sections.count { it.type == SectionType.CHORUS }
    val gold = NeuTheme.colors.goldHighlight
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 20.dp, offset = 4.dp, blurRadius = 10.dp)
                .border(
                    width = 0.75.dp,
                    color = gold.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.canopyDark)
                        )
                    )
                    .border(1.dp, gold.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "%03d".format(hymn.pageNumber),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = gold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HYMN %03d".format(hymn.pageNumber),
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = hymn.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Consolidated editorial ledger card separated by crisp hairlines
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 20.dp, offset = 3.dp, blurRadius = 8.dp)
                .border(
                    width = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            InfoMetricRow(label = "Page Number", value = "Page ${hymn.pageNumber}")
            HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            InfoMetricRow(label = "Category", value = hymn.category)
            HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            InfoMetricRow(
                label = "Structure",
                value = buildString {
                    append("$verses verse")
                    if (verses != 1) append("s")
                    if (choruses > 0) append(" · $choruses chorus")
                }
            )
            HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            InfoMetricRow(
                label = "Audio",
                value = when {
                    hymn.isOfflineAudio -> "Included (plays offline)"
                    hymn.hasAudio -> "Available online"
                    else -> "Lyrics only"
                }
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                        )
                    )
                    .clickable(onClick = onShare),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Share, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    Text(
                        text = stringResource(R.string.share_hymn),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .neumorphicRaised(cornerRadius = 15.dp, offset = 3.dp, blurRadius = 7.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .clickable(onClick = onCopy),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    Text(
                        text = stringResource(R.string.copy_lyrics),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun NotesTabBody(
    hymn: Hymn,
    savedNote: String,
    onSaveNote: (String) -> Unit
) {
    val scripture = remember(hymn.id) {
        HymnBookContent.scriptureNotes[hymn.id % HymnBookContent.scriptureNotes.size]
    }
    val cleanQuote = remember(scripture.quote) { scripture.quote.trim().trim('"') }
    var draftNote by remember(hymn.id, savedNote) { mutableStateOf(savedNote) }
    var justSaved by remember(hymn.id) { mutableStateOf(false) }
    val gold = NeuTheme.colors.goldHighlight
    val isPreview = LocalInspectionMode.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .neumorphicRaised(cornerRadius = 20.dp, offset = 4.dp, blurRadius = 10.dp)
                .border(
                    width = 0.75.dp,
                    color = gold.copy(alpha = 0.30f),
                    shape = RoundedCornerShape(20.dp)
                )
                .clip(RoundedCornerShape(20.dp))
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(gold, NeuTheme.colors.brandStart)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(0.8.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    ) {
                        AsyncImage(
                            model = R.drawable.img_open_bible,
                            contentDescription = "Worship Scripture",
                            contentScale = ContentScale.Crop,
                            placeholder = if (isPreview) painterResource(R.drawable.img_open_bible) else null,
                            error = if (isPreview) painterResource(R.drawable.img_open_bible) else null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text(
                            text = "WORSHIP SCRIPTURE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = scripture.reference,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "“$cleanQuote”",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 25.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Personal Reflection & Choir Notes (saved locally via DataStore)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 20.dp, offset = 4.dp, blurRadius = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(0.75.dp, gold.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "PERSONAL REFLECTION NOTE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            androidx.compose.material3.OutlinedTextField(
                value = draftNote,
                onValueChange = {
                    draftNote = it
                    justSaved = false
                },
                placeholder = { Text("Write a reflection, prayer, or choir key note…") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reader_personal_note_input")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        justSaved -> "Saved on this device"
                        draftNote.trim() == savedNote.trim() && savedNote.isNotBlank() -> "Note saved"
                        else -> "Stored privately on device"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.material3.Button(
                    onClick = {
                        onSaveNote(draftNote)
                        justSaved = true
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = NeuTheme.colors.brandStart
                    ),
                    modifier = Modifier.testTag("reader_save_note_button")
                ) {
                    Text("Save Note", color = Color.White)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = androidx.compose.foundation.BorderStroke(
                0.75.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "From the ZAFM Global Faith Ministries Hymn Book (Page ${hymn.pageNumber}). Lift your voice in faith and unity.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = LoraFontFamily,
                    lineHeight = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun HymnSectionBlock(
    section: HymnSection,
    verseNumber: Int?,
    useDropCap: Boolean,
    fontSizeSp: Float,
    highlightChorus: Boolean,
    centerLyrics: Boolean,
    textAlign: TextAlign
) {
    val isChorus = section.type == SectionType.CHORUS
    val styledChorus = isChorus && highlightChorus
    val lineHeightSp = fontSizeSp * 1.54f
    val baseColor = MaterialTheme.colorScheme.onBackground

    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (centerLyrics) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isChorus) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 3.dp)
                ) {
                    Text(text = "✦", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = stringResource(R.string.chorus_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            } else if (verseNumber != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (centerLyrics) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(0.6.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            NeuTheme.colors.goldHighlight.copy(alpha = 0.45f)
                                        )
                                    )
                                )
                        )
                    }
                    Text(
                        text = "VERSE $verseNumber",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(0.6.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NeuTheme.colors.goldHighlight.copy(alpha = 0.45f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }

            if (useDropCap && section.lines.first().isNotEmpty()) {
                val firstLine = section.lines.first()
                val dropLetter = firstLine.first().toString()
                val remainder = firstLine.drop(1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height((fontSizeSp * 1.42f).dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            NeuTheme.colors.goldHighlight,
                                            NeuTheme.colors.brandStart
                                        )
                                    )
                                )
                        )
                        Text(
                            text = dropLetter,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (fontSizeSp * 1.85f).sp,
                                lineHeight = (fontSizeSp * 1.85f).sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LyricLineText(
                        rawLine = remainder.trimStart(),
                        fontSizeSp = fontSizeSp,
                        lineHeightSp = lineHeightSp,
                        isItalic = false,
                        textColor = baseColor,
                        textAlign = textAlign
                    )
                }
                section.lines.drop(1).forEach { line ->
                    LyricLineText(
                        rawLine = line,
                        fontSizeSp = fontSizeSp,
                        lineHeightSp = lineHeightSp,
                        isItalic = false,
                        textColor = baseColor,
                        textAlign = textAlign
                    )
                }
            } else {
                section.lines.forEach { line ->
                    LyricLineText(
                        rawLine = line,
                        fontSizeSp = fontSizeSp,
                        lineHeightSp = lineHeightSp,
                        isItalic = isChorus,
                        textColor = baseColor,
                        textAlign = textAlign
                    )
                }
            }
        }
    }

    if (styledChorus) {
        val chorusShape = RoundedCornerShape(18.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(chorusShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
                .border(
                    width = 0.85.dp,
                    color = NeuTheme.colors.goldHighlight.copy(alpha = 0.34f),
                    shape = chorusShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NeuTheme.colors.goldHighlight,
                                    NeuTheme.colors.brandStart
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 15.dp)
                ) {
                    content()
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun LyricLineText(
    rawLine: String,
    fontSizeSp: Float,
    lineHeightSp: Float,
    isItalic: Boolean,
    textColor: Color,
    textAlign: TextAlign
) {
    val cleanedLine = remember(rawLine) {
        REPEAT_SUFFIX_REGEX.replace(rawLine, "").trim()
    }
    Text(
        text = cleanedLine,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = LoraFontFamily,
            fontSize = fontSizeSp.sp,
            lineHeight = lineHeightSp.sp,
            fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal
        ),
        color = textColor,
        textAlign = textAlign
    )
}

@Composable
private fun ReaderToggleRow(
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
