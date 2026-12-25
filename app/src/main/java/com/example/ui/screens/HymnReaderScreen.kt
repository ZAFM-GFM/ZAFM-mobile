package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.R
import com.example.media.HymnAudioState
import com.example.media.formatDurationMs
import com.example.data.UserPreferences
import com.example.model.AudioDownloadStatus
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
    isOnline: Boolean = true,
    downloadProgressByHymnId: Map<Int, Int> = emptyMap(),
    audioMessage: String? = null,
    onBack: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onOpenJumpDialog: () -> Unit,
    onToggleAudio: (Hymn) -> Unit,
    onSeekAudio: (Int) -> Unit,
    onSkipAudio: (Int) -> Unit,
    onDownloadAudio: (Hymn) -> Unit = {},
    onRemoveDownloadedAudio: (Hymn) -> Unit = {},
    onClearAudioMessage: () -> Unit = {},
    onSetFontSize: (Float) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetHighlightChorus: (Boolean) -> Unit,
    onSetCenterLyrics: (Boolean) -> Unit,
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
    val copiedMessage = stringResource(R.string.lyrics_copied)
    var pendingNotificationPlayHymn by remember { mutableStateOf<Hymn?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        val hymn = pendingNotificationPlayHymn
        pendingNotificationPlayHymn = null
        if (hymn != null) {
            onToggleAudio(hymn)
        }
    }

    val handleToggleAudio: (Hymn) -> Unit = { targetHymn ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED &&
            audioState.activeHymnId != targetHymn.id
        ) {
            pendingNotificationPlayHymn = targetHymn
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onToggleAudio(targetHymn)
        }
    }

    LaunchedEffect(audioMessage) {
        if (!audioMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(audioMessage)
            onClearAudioMessage()
        }
    }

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
                    .padding(horizontal = 16.dp, vertical = 10.dp)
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
                                        NeuTheme.colors.limeAccent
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
                    isFavorite = pageIsFav,
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it },
                    audioState = audioState,
                    isOnline = isOnline,
                    downloadProgress = downloadProgressByHymnId[pageHymn.id],
                    onToggleFavorite = { onToggleFavorite(pageHymn.id) },
                    onToggleAudio = { handleToggleAudio(pageHymn) },
                    onSeekAudio = onSeekAudio,
                    onSkipAudio = onSkipAudio,
                    onDownloadAudio = { onDownloadAudio(pageHymn) },
                    onRemoveDownloadedAudio = { onRemoveDownloadedAudio(pageHymn) },
                    onShare = { shareHymn(pageHymn) },
                    onCopy = { copyHymn(pageHymn) },
                    fontSizeSp = preferences.fontSizeSp,
                    highlightChorus = preferences.highlightChorus,
                    centerLyrics = preferences.centerLyrics
                )
            }

            // Floating transparent top chrome over the atmospheric worship hands hero
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .align(Alignment.TopCenter),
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
                            .background(Color.Black.copy(alpha = 0.32f)),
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
                                .background(Color.Black.copy(alpha = 0.32f)),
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
                                    .background(Color.Black.copy(alpha = 0.32f)),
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
    isFavorite: Boolean,
    activeTab: ReaderSheetTab,
    onSelectTab: (ReaderSheetTab) -> Unit,
    audioState: HymnAudioState,
    isOnline: Boolean,
    downloadProgress: Int?,
    onToggleFavorite: () -> Unit,
    onToggleAudio: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onSkipAudio: (Int) -> Unit,
    onDownloadAudio: () -> Unit,
    onRemoveDownloadedAudio: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    fontSizeSp: Float,
    highlightChorus: Boolean,
    centerLyrics: Boolean
) {
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val lime = NeuTheme.colors.limeAccent
    val limeInk = NeuTheme.colors.limeInk
    val gold = NeuTheme.colors.goldHighlight
    val favBg by animateColorAsState(
        targetValue = if (isFavorite) lime else Color.White.copy(alpha = 0.16f),
        label = "worship_fav_bg"
    )
    val favTint by animateColorAsState(
        targetValue = if (isFavorite) limeInk else Color.White,
        label = "worship_fav_tint"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(NeuTheme.colors.surface)
    ) {
        // Atmospheric worship-hands stage inspired by Screen 4
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NeuTheme.colors.canopyDark)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_worship_hands),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x88031A0C),
                                Color(0x38052210),
                                Color(0xC8052E14),
                                Color(0xFA042410)
                            )
                        )
                    )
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

                    // Iconic circular lime-green Heart button (exact inspiration focal point!)
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(favBg)
                            .border(
                                width = 1.dp,
                                color = if (isFavorite) lime else Color.White.copy(alpha = 0.35f),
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
                        isOnline = isOnline,
                        downloadProgress = downloadProgress,
                        onTogglePlayPause = onToggleAudio,
                        onSeekTo = onSeekAudio,
                        onSkipBy = onSkipAudio,
                        onDownloadAudio = onDownloadAudio,
                        onRemoveDownloadedAudio = onRemoveDownloadedAudio
                    )
                }
            }
        }

        // Crisp rounded sheet rising smoothly over the worship stage
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NeuTheme.colors.canopyDark)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(NeuTheme.colors.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Segmented Lyrics | Info | Notes pill switcher inspired by Screen 4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val tabs = listOf(
                        ReaderSheetTab.LYRICS to stringResource(R.string.reader_tab_lyrics),
                        ReaderSheetTab.INFO to stringResource(R.string.reader_tab_info),
                        ReaderSheetTab.NOTES to stringResource(R.string.reader_tab_notes)
                    )
                    tabs.forEach { (tab, label) ->
                        val selected = activeTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .then(
                                    if (selected) {
                                        Modifier.background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF147D33), NeuTheme.colors.brandEnd)
                                            )
                                        )
                                    } else {
                                        Modifier
                                            .neumorphicInset(cornerRadius = 24.dp)
                                    }
                                )
                                .clickable {
                                    haptics.lightTap()
                                    onSelectTab(tab)
                                }
                                .testTag("reader_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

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
                        ReaderSheetTab.NOTES -> NotesTabBody(hymn = hymn)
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
    isOnline: Boolean,
    downloadProgress: Int?,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSkipBy: (Int) -> Unit,
    onDownloadAudio: () -> Unit,
    onRemoveDownloadedAudio: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val isCurrentTrack = audioState.activeHymnId == hymn.id
    val isPlaying = isCurrentTrack && audioState.isPlaying
    val isPreparing = isCurrentTrack && audioState.isPreparing
    val durationMs = if (isCurrentTrack) audioState.durationMs else 0
    val positionMs = if (isCurrentTrack) audioState.positionMs else 0
    val errorMsg = if (isCurrentTrack) audioState.errorMessage else null
    val isDownloading = hymn.downloadStatus == AudioDownloadStatus.DOWNLOADING || downloadProgress != null
    val lime = NeuTheme.colors.limeAccent
    val gold = NeuTheme.colors.goldHighlight

    var isScrubbing by remember(hymn.id) { mutableStateOf(false) }
    var scrubValue by remember(hymn.id) { mutableFloatStateOf(0f) }

    val sliderValue = when {
        durationMs <= 0 -> 0f
        isScrubbing -> scrubValue
        else -> positionMs.toFloat().coerceIn(0f, durationMs.toFloat())
    }
    val playDesc = stringResource(if (isPlaying) R.string.audio_pause else R.string.audio_play)
    val statusBadgeText = when {
        isPlaying && hymn.isBundledAudio -> "NOW PLAYING · BUNDLED OFFLINE"
        isPlaying && hymn.isDownloadedOffline -> "NOW PLAYING · SAVED OFFLINE"
        isPlaying -> "NOW PLAYING · STREAMING"
        hymn.isBundledAudio -> "BUNDLED OFFLINE"
        hymn.isDownloadedOffline -> "SAVED OFFLINE"
        !isOnline -> "OFFLINE · DOWNLOAD NEEDED"
        else -> "ONLINE RECORDING"
    }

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
                thumbColor = lime,
                activeTrackColor = lime,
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
                    text = errorMsg,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFFB4AB),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .testTag("audio_error_text")
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isPlaying -> Icons.Filled.GraphicEq
                            hymn.isOfflineAudio -> Icons.Filled.CloudDone
                            !isOnline -> Icons.Filled.CloudOff
                            else -> Icons.Filled.MusicNote
                        },
                        contentDescription = null,
                        tint = gold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = statusBadgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.7.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = gold,
                        modifier = Modifier.testTag("audio_status_badge")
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

        if (hymn.canDownloadAudio) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isDownloading -> {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 18.dp)
                                .testTag("audio_downloading_indicator"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = lime,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            val pctText = if (downloadProgress != null && downloadProgress >= 0) {
                                "Downloading $downloadProgress%"
                            } else {
                                stringResource(R.string.audio_downloading_action)
                            }
                            Text(
                                text = pctText,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                    hymn.isDownloadedOffline -> {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable {
                                    haptics.lightTap()
                                    onRemoveDownloadedAudio()
                                }
                                .padding(horizontal = 16.dp)
                                .testTag("audio_remove_download_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = null,
                                tint = gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.audio_remove_download),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                    else -> {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .clickable {
                                    haptics.lightTap()
                                    onDownloadAudio()
                                }
                                .padding(horizontal = 18.dp)
                                .testTag("audio_download_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                tint = lime,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.audio_download_action),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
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
                Spacer(modifier = Modifier.height(22.dp))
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
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoMetricRow(label = "Hymn Title", value = hymn.title)
        InfoMetricRow(label = "Page Number", value = "Page ${hymn.pageNumber}")
        InfoMetricRow(label = "Category", value = hymn.category)
        InfoMetricRow(
            label = "Structure",
            value = buildString {
                append("$verses verse")
                if (verses != 1) append("s")
                if (choruses > 0) append(" · $choruses chorus")
            }
        )
        InfoMetricRow(
            label = "Audio",
            value = when {
                hymn.isBundledAudio -> "Bundled in app (plays offline)"
                hymn.isDownloadedOffline -> "Downloaded for offline playback"
                hymn.hasAudio -> "Available online (downloadable)"
                else -> "Lyrics only"
            }
        )

        Spacer(modifier = Modifier.height(6.dp))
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
            .neumorphicRaised(cornerRadius = 16.dp, offset = 3.dp, blurRadius = 7.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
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
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun NotesTabBody(hymn: Hymn) {
    val scripture = remember(hymn.id) {
        HymnBookContent.scriptureNotes[hymn.id % HymnBookContent.scriptureNotes.size]
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 20.dp, offset = 4.dp, blurRadius = 10.dp)
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "WORSHIP SCRIPTURE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = scripture.quote,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "— ${scripture.reference}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = NeuTheme.colors.numberBadgeBg.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "From the ZAFM Global Faith Ministries Hymn Book (Page ${hymn.pageNumber}). Lift your voice in faith and unity.",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = MaterialTheme.colorScheme.onSurface,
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
                Text(
                    text = "VERSE $verseNumber",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        fontSize = 10.sp
                    ),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            if (useDropCap && section.lines.first().isNotEmpty()) {
                val firstLine = section.lines.first()
                val dropLetter = firstLine.first().toString()
                val remainder = firstLine.drop(1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeuTheme.colors.numberBadgeBg)
                            .padding(horizontal = 11.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dropLetter,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (fontSizeSp * 1.5f).sp,
                                lineHeight = (fontSizeSp * 1.55f).sp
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
        val chorusShape = RoundedCornerShape(20.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 20.dp, offset = 4.dp, blurRadius = 10.dp)
                .border(
                    width = 0.9.dp,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.32f),
                    shape = chorusShape
                )
                .clip(chorusShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.5.dp)
                        .fillMaxHeight()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NeuTheme.colors.limeAccent,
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
