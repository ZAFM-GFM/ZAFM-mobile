package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zafm.worship.BuildConfig
import com.zafm.worship.R
import com.example.data.UserPreferences
import com.example.model.Hymn
import com.example.model.ThemeMode
import com.example.ui.AppUpdateStatus
import com.example.ui.AppUpdateUiState
import com.example.ui.components.FontSizeStepperSlider
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.components.ZafmLogoBadge
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    hymnCount: Int,
    favoriteCount: Int,
    audioHymns: List<Hymn>,
    recentCount: Int,
    preferences: UserPreferences,
    listState: LazyListState,
    floatingBarBottomSpace: Boolean,
    onBackToHome: () -> Unit,
    onOpenBible: () -> Unit,
    onOpenPrograms: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenHymn: (Int) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetHighlightChorus: (Boolean) -> Unit,
    onSetCenterLyrics: (Boolean) -> Unit,
    onSetBibleLineSpacing: (Float) -> Unit,
    onSetBibleReaderTone: (String) -> Unit,
    onSetBibleParagraphMode: (Boolean) -> Unit,
    onSetBibleAutoAdvanceChapter: (Boolean) -> Unit,
    onClearRecents: () -> Unit,
    onRestoreRecents: (List<Int>) -> Unit,
    isSubmittingFeedback: Boolean = false,
    onSubmitFeedback: (
        category: String,
        senderName: String,
        contactInfo: String,
        subject: String,
        message: String,
        rating: Int?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    updateState: AppUpdateUiState = AppUpdateUiState(),
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val emerald = NeuTheme.colors.brandStart
    val isDark = NeuTheme.colors.isDark
    val iconEmerald = if (isDark) Color(0xFF66C783) else emerald
    val iconGold = if (isDark) gold else Color(0xFF9C6D07)
    val activeTranslationLabel = when (preferences.bibleLastTranslation.lowercase()) {
        "en" -> "KJV"
        "sn" -> "SHONA"
        else -> preferences.bibleLastTranslation.uppercase()
    }
    var showClearActionSheet by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }
    var showLordsPrayerSheet by remember { mutableStateOf(false) }
    var showWorshipNotesSheet by remember { mutableStateOf(false) }
    var showFeedbackSheet by remember { mutableStateOf(false) }

    BackHandler(onBack = onBackToHome)

    val clearedMessage = stringResource(R.string.clear_recent_confirm)
    val undoLabel = stringResource(R.string.undo)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeuTheme.colors.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pinned editorial masthead matching Home, Hymns & Bible
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeuTheme.colors.surface)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onBackToHome()
                        },
                        modifier = Modifier.testTag("more_back_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.church_name).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.nav_settings),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 26.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = gold.copy(alpha = 0.35f)
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(
                    top = 14.dp,
                    bottom = if (floatingBarBottomSpace) 118.dp else 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "settings_identity_card") {
                    SanctuaryIdentityCard(
                        hymnCount = hymnCount,
                        favoriteCount = favoriteCount,
                        bookmarkCount = preferences.bibleBookmarkKeys.size,
                        onOpenFavorites = {
                            haptics.lightTap()
                            onOpenFavorites()
                        },
                        onOpenBible = {
                            haptics.lightTap()
                            onOpenBible()
                        }
                    )
                }

                item(key = "appearance") {
                    SanctuarySettingsCard(title = stringResource(R.string.section_appearance)) {
                        ThemeSwatchGrid(
                            selectedMode = preferences.themeMode,
                            onSelect = onSetThemeMode
                        )
                    }
                }

                item(key = "reading_studio") {
                    SanctuarySettingsCard(title = stringResource(R.string.section_reading)) {
                        ReadingLivePreviewCard(
                            fontSizeSp = preferences.fontSizeSp,
                            lineSpacingMultiplier = preferences.bibleLineSpacing,
                            readerToneKey = preferences.bibleReaderTone,
                            highlightChorus = preferences.highlightChorus,
                            centerLyrics = preferences.centerLyrics
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        FontSizeStepperSlider(
                            fontSizeSp = preferences.fontSizeSp,
                            onSetFontSize = onSetFontSize,
                            testTagPrefix = "font_size"
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        PaperToneSelector(
                            selectedToneKey = preferences.bibleReaderTone,
                            onSelectTone = onSetBibleReaderTone
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        LineSpacingSelector(
                            lineSpacingMultiplier = preferences.bibleLineSpacing,
                            onSelectSpacing = onSetBibleLineSpacing
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        SanctuarySubsectionLabel(stringResource(R.string.settings_section_hymn_lyrics))
                        SanctuaryToggleRow(
                            title = stringResource(R.string.keep_screen_on_label),
                            subtitle = stringResource(R.string.keep_screen_on_desc),
                            checked = preferences.keepScreenOn,
                            onCheckedChange = onSetKeepScreenOn,
                            testTag = "toggle_keep_screen_on"
                        )
                        SanctuaryToggleRow(
                            title = stringResource(R.string.highlight_chorus_label),
                            subtitle = stringResource(R.string.highlight_chorus_desc),
                            checked = preferences.highlightChorus,
                            onCheckedChange = onSetHighlightChorus,
                            testTag = "toggle_highlight_chorus"
                        )
                        SanctuaryToggleRow(
                            title = stringResource(R.string.center_lyrics_label),
                            subtitle = stringResource(R.string.center_lyrics_desc),
                            checked = preferences.centerLyrics,
                            onCheckedChange = onSetCenterLyrics,
                            testTag = "toggle_center_lyrics"
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        SanctuarySubsectionLabel(stringResource(R.string.settings_section_scripture))
                        SanctuaryToggleRow(
                            title = stringResource(R.string.settings_paragraph_mode_label),
                            subtitle = stringResource(R.string.settings_paragraph_mode_desc),
                            checked = preferences.bibleParagraphMode,
                            onCheckedChange = onSetBibleParagraphMode,
                            testTag = "toggle_bible_paragraph_mode"
                        )
                        SanctuaryToggleRow(
                            title = stringResource(R.string.bible_auto_advance),
                            subtitle = stringResource(R.string.bible_auto_advance_desc),
                            checked = preferences.bibleAutoAdvanceChapter,
                            onCheckedChange = onSetBibleAutoAdvanceChapter,
                            testTag = "toggle_bible_auto_advance"
                        )
                    }
                }

                item(key = "quick_library_menu") {
                    SanctuarySettingsCard(title = stringResource(R.string.section_quick_menu)) {
                        SanctuaryMenuRow(
                            icon = Icons.Filled.Favorite,
                            iconTint = iconGold,
                            title = stringResource(R.string.favorites_title),
                            subtitle = stringResource(R.string.more_favorites_sub),
                            badgeText = if (favoriteCount > 0) {
                                stringResource(R.string.settings_library_saved_format, favoriteCount)
                            } else {
                                null
                            },
                            onClick = {
                                haptics.lightTap()
                                onOpenFavorites()
                            },
                            testTag = "more_favorites_row"
                        )
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                        SanctuaryMenuRow(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            iconTint = iconEmerald,
                            title = stringResource(R.string.tile_bible_title),
                            subtitle = stringResource(
                                R.string.settings_library_bible_sub,
                                activeTranslationLabel,
                                preferences.bibleBookmarkKeys.size
                            ),
                            badgeText = activeTranslationLabel,
                            onClick = {
                                haptics.lightTap()
                                onOpenBible()
                            },
                            testTag = "more_bible_row"
                        )
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                        SanctuaryMenuRow(
                            icon = Icons.Filled.CalendarMonth,
                            iconTint = iconEmerald,
                            title = stringResource(R.string.tile_programs_title),
                            subtitle = stringResource(R.string.tile_programs_sub),
                            onClick = {
                                haptics.lightTap()
                                onOpenPrograms()
                            },
                            testTag = "more_programs_row"
                        )
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                        SanctuaryMenuRow(
                            icon = Icons.Filled.VolunteerActivism,
                            iconTint = iconGold,
                            title = "The Lord's Prayer",
                            subtitle = "Baba Wedu (ChiShona · Matt 6:9–13)",
                            onClick = {
                                haptics.lightTap()
                                showLordsPrayerSheet = true
                            },
                            testTag = "more_lords_prayer_row"
                        )
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                        SanctuaryMenuRow(
                            icon = Icons.Filled.AutoAwesome,
                            iconTint = iconEmerald,
                            title = "Worship Notes & Foreword",
                            subtitle = "Ministry preface & 12 scripture notes",
                            onClick = {
                                haptics.lightTap()
                                showWorshipNotesSheet = true
                            },
                            testTag = "more_worship_notes_row"
                        )
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                        SanctuaryMenuRow(
                            icon = Icons.Filled.Forum,
                            iconTint = iconEmerald,
                            title = "Send Feedback & Prayer",
                            subtitle = "Suggestions, prayer requests, or app support",
                            onClick = {
                                haptics.lightTap()
                                showFeedbackSheet = true
                            },
                            testTag = "more_feedback_row"
                        )
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                        val updateSubtitle = when (val st = updateState.status) {
                            AppUpdateStatus.Idle -> "Version ${updateState.currentVersion} · Tap to check"
                            AppUpdateStatus.NotConfigured -> "Version ${updateState.currentVersion} · Auto-updates on GitHub builds"
                            AppUpdateStatus.Checking -> "Checking GitHub Releases…"
                            is AppUpdateStatus.UpToDate -> "Up to date (v${st.version})"
                            is AppUpdateStatus.Available -> "New version v${st.release.version} ready to download"
                            is AppUpdateStatus.Downloading -> "Downloading v${st.release.version}…"
                            is AppUpdateStatus.Verifying -> "Verifying update integrity…"
                            is AppUpdateStatus.ReadyToInstall -> "Ready to install v${st.release.version}"
                            is AppUpdateStatus.Error -> st.message
                        }
                        val updateBadge = when (val st = updateState.status) {
                            is AppUpdateStatus.Available -> "v${st.release.version}"
                            is AppUpdateStatus.ReadyToInstall -> "Install"
                            is AppUpdateStatus.Downloading -> st.progress.percent?.let { "$it%" } ?: "…"
                            else -> null
                        }
                        SanctuaryMenuRow(
                            icon = Icons.Filled.SystemUpdate,
                            iconTint = if (updateState.hasUpdateBadge) iconGold else iconEmerald,
                            title = stringResource(R.string.update_menu_title),
                            subtitle = updateSubtitle,
                            badgeText = updateBadge,
                            onClick = {
                                haptics.lightTap()
                                if (updateState.hasUpdateBadge || updateState.status is AppUpdateStatus.NotConfigured) {
                                    onOpenUpdateDialog()
                                } else {
                                    onCheckForUpdates()
                                }
                            },
                            testTag = "more_updates_row"
                        )
                        HorizontalDivider(
                            thickness = 0.6.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                        SanctuaryMenuRow(
                            icon = Icons.Filled.Info,
                            iconTint = iconGold,
                            title = stringResource(R.string.about_zafm_title),
                            subtitle = stringResource(R.string.about_zafm_sub),
                            onClick = {
                                haptics.lightTap()
                                showAboutSheet = true
                            },
                            testTag = "more_about_row"
                        )
                    }
                }

                if (audioHymns.isNotEmpty()) {
                    item(key = "offline_audio_recordings") {
                        SanctuarySettingsCard(
                            title = stringResource(R.string.more_offline_audio),
                            trailingBadge = stringResource(R.string.settings_track_count_format, audioHymns.size)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                val headphonesPreview = if (LocalInspectionMode.current) {
                                    painterResource(id = R.drawable.img_3d_audio_headphones)
                                } else {
                                    null
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(0.9.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = R.drawable.img_3d_audio_headphones,
                                        contentDescription = stringResource(R.string.more_offline_audio),
                                        placeholder = headphonesPreview,
                                        error = headphonesPreview,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.more_offline_audio_sub),
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                audioHymns.forEach { hymn ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                                            .border(0.7.dp, gold.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                            .clickable {
                                                haptics.lightTap()
                                                onOpenHymn(hymn.id)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("more_audio_track_${hymn.id}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(gold),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = stringResource(R.string.audio_play),
                                                tint = Color(0xFF0A2814),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = hymn.title,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = PlayfairDisplayFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Page ${hymn.pageNumber} · ${stringResource(R.string.audio_offline_label)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "%03d".format(hymn.pageNumber),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = PlayfairDisplayFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "history") {
                    SanctuarySettingsCard(title = stringResource(R.string.settings_section_storage)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = recentCount > 0) {
                                    haptics.lightTap()
                                    showClearActionSheet = true
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                .testTag("clear_recents_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (recentCount > 0) {
                                            MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = if (recentCount > 0) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.clear_recent_label),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (recentCount > 0) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
                                    }
                                )
                                Text(
                                    text = if (recentCount > 0) {
                                        stringResource(R.string.settings_clear_count_format, recentCount)
                                    } else {
                                        stringResource(R.string.settings_clear_none)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item(key = "brand_wave_footer") {
                    SanctuaryBrandFooter(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (floatingBarBottomSpace) 96.dp else 16.dp)
        )
    }

    if (showClearActionSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showClearActionSheet = false },
            sheetState = sheetState,
            containerColor = NeuTheme.colors.surface,
            dragHandle = { NeuSheetGrabber() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.clear_recents_sheet_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.clear_recents_sheet_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.error)
                        .clickable {
                            haptics.lightTap()
                            val snapshot = preferences.recentIds
                            showClearActionSheet = false
                            onClearRecents()
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = clearedMessage,
                                    actionLabel = undoLabel,
                                    duration = SnackbarDuration.Long
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    onRestoreRecents(snapshot)
                                }
                            }
                        }
                        .testTag("confirm_clear_recents_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.clear_recents_confirm_action),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onError
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .clickable { showClearActionSheet = false }
                        .testTag("cancel_clear_recents_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    if (showAboutSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAboutSheet = false },
            sheetState = sheetState,
            containerColor = NeuTheme.colors.surface,
            dragHandle = { NeuSheetGrabber() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(emerald.copy(alpha = if (isDark) 0.22f else 0.08f))
                        .border(1.dp, gold.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ZafmLogoBadge(size = 66.dp)
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.church_name),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.church_motto),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = stringResource(R.string.settings_version_format, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .width(120.dp)
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(0.8.dp)
                            .background(gold.copy(alpha = 0.45f))
                    )
                    Text(text = "✦", fontSize = 10.sp, color = gold)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(0.8.dp)
                            .background(gold.copy(alpha = 0.45f))
                    )
                }
                Text(
                    text = stringResource(R.string.about_zafm_body),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = LoraFontFamily,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                            )
                        )
                        .border(0.75.dp, gold.copy(alpha = 0.48f), RoundedCornerShape(14.dp))
                        .testTag("about_close_button")
                        .clickable { showAboutSheet = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.about_close),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }

    if (showLordsPrayerSheet) {
        LordsPrayerSheet(onDismiss = { showLordsPrayerSheet = false })
    }

    if (showWorshipNotesSheet) {
        WorshipNotesLibrarySheet(onDismiss = { showWorshipNotesSheet = false })
    }

    if (showFeedbackSheet) {
        FeedbackSubmitSheet(
            isSubmitting = isSubmittingFeedback,
            onSubmit = onSubmitFeedback,
            onSent = {
                showFeedbackSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("Thank you! Your message was sent privately to ZAFM leaders.")
                }
            },
            onDismiss = { showFeedbackSheet = false }
        )
    }
}
