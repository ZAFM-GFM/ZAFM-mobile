package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserPreferences
import com.example.model.Hymn
import com.example.model.ThemeMode
import com.example.ui.components.FontSizeStepperSlider
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.components.WorshipSticker
import com.example.ui.components.ZafmLogoBadge
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised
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
    onClearRecents: () -> Unit,
    onRestoreRecents: (List<Int>) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var showClearActionSheet by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }

    BackHandler(onBack = onBackToHome)

    val clearedMessage = stringResource(R.string.clear_recent_confirm)
    val undoLabel = stringResource(R.string.undo)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeuTheme.colors.surface)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                top = 0.dp,
                bottom = if (floatingBarBottomSpace) 118.dp else 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Deep emerald forest canopy header matching Reference Screen 8
            item(key = "settings_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF0E6A2C),
                                    NeuTheme.colors.brandStart,
                                    NeuTheme.colors.brandEnd,
                                    NeuTheme.colors.canopyDark
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(top = 6.dp, bottom = 22.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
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
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = stringResource(R.string.nav_settings),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp
                                ),
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZafmLogoBadge(size = 62.dp)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 21.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "$hymnCount Shona hymns · ${stringResource(R.string.more_member_sub)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                                Text(
                                    text = stringResource(R.string.church_motto),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = LoraFontFamily,
                                        fontStyle = FontStyle.Italic
                                    ),
                                    color = NeuTheme.colors.goldHighlight
                                )
                            }
                        }
                    }
                }
            }

            // Grouped Worship Library Menu Card (Favourites + Real Offline Recordings)
            item(key = "quick_library_menu") {
                NeuSettingsCard(title = stringResource(R.string.section_quick_menu)) {
                    MoreMenuRow(
                        icon = Icons.Filled.Favorite,
                        iconBg = listOf(Color(0xFFC22E5A), Color(0xFF7A1535)),
                        title = stringResource(R.string.favorites_title),
                        subtitle = if (favoriteCount > 0) {
                            "$favoriteCount saved hymns"
                        } else {
                            stringResource(R.string.more_favorites_sub)
                        },
                        onClick = {
                            haptics.lightTap()
                            onOpenFavorites()
                        },
                        testTag = "more_favorites_row"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(6.dp))
                    MoreMenuRow(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        iconBg = listOf(Color(0xFF7B3BC4), Color(0xFF421975)),
                        title = stringResource(R.string.tile_bible_title),
                        subtitle = stringResource(R.string.tile_bible_sub),
                        onClick = {
                            haptics.lightTap()
                            onOpenBible()
                        },
                        testTag = "more_bible_row"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(6.dp))
                    MoreMenuRow(
                        icon = Icons.Filled.CalendarMonth,
                        iconBg = listOf(Color(0xFFD99A14), Color(0xFF8C5B04)),
                        title = stringResource(R.string.tile_programs_title),
                        subtitle = stringResource(R.string.tile_programs_sub),
                        onClick = {
                            haptics.lightTap()
                            onOpenPrograms()
                        },
                        testTag = "more_programs_row"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(6.dp))
                    MoreMenuRow(
                        icon = Icons.Filled.Info,
                        iconBg = listOf(Color(0xFF158A3A), Color(0xFF0A5522)),
                        title = stringResource(R.string.about_zafm_title),
                        subtitle = stringResource(R.string.about_zafm_sub),
                        onClick = {
                            haptics.lightTap()
                            showAboutSheet = true
                        },
                        testTag = "more_about_row"
                    )

                    if (audioHymns.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF147E96), Color(0xFF0A4759))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Headphones,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.more_offline_audio),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.more_offline_audio_sub),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            audioHymns.forEach { hymn ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(NeuTheme.colors.numberBadgeBg.copy(alpha = if (NeuTheme.colors.isDark) 0.55f else 0.50f))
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
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(NeuTheme.colors.limeAccent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = stringResource(R.string.audio_play),
                                            tint = NeuTheme.colors.limeInk,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = hymn.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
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
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = NeuTheme.colors.brandStart.copy(alpha = if (NeuTheme.colors.isDark) 0.4f else 0.14f)
                                    ) {
                                        Text(
                                            text = "%03d".format(hymn.pageNumber),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = if (NeuTheme.colors.isDark) NeuTheme.colors.goldHighlight else NeuTheme.colors.brandEnd,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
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

            item(key = "appearance") {
                NeuSettingsCard(title = stringResource(R.string.section_appearance)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neumorphicInset(cornerRadius = 16.dp)
                            .padding(4.dp)
                            .testTag("theme_selector"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val options = listOf(
                            ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                            ThemeMode.LIGHT to stringResource(R.string.theme_light),
                            ThemeMode.DARK to stringResource(R.string.theme_dark)
                        )
                        options.forEach { (mode, label) ->
                            val selected = preferences.themeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .then(
                                        if (selected) {
                                            Modifier.neumorphicRaised(cornerRadius = 12.dp, offset = 2.dp, blurRadius = 6.dp)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptics.lightTap()
                                        onSetThemeMode(mode)
                                    }
                                    .testTag("theme_option_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            item(key = "reading") {
                NeuSettingsCard(title = stringResource(R.string.section_reading)) {
                    FontSizeStepperSlider(
                        fontSizeSp = preferences.fontSizeSp,
                        onSetFontSize = onSetFontSize,
                        testTagPrefix = "font_size"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neumorphicInset(cornerRadius = 16.dp)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Ishe Taungana\nMuno Mumba Yenyu",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = LoraFontFamily,
                                fontSize = preferences.fontSizeSp.sp,
                                lineHeight = (preferences.fontSizeSp * 1.45f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingsToggleItem(
                        title = stringResource(R.string.keep_screen_on_label),
                        subtitle = stringResource(R.string.keep_screen_on_desc),
                        checked = preferences.keepScreenOn,
                        onCheckedChange = onSetKeepScreenOn,
                        testTag = "toggle_keep_screen_on"
                    )
                    SettingsToggleItem(
                        title = stringResource(R.string.highlight_chorus_label),
                        subtitle = stringResource(R.string.highlight_chorus_desc),
                        checked = preferences.highlightChorus,
                        onCheckedChange = onSetHighlightChorus,
                        testTag = "toggle_highlight_chorus"
                    )
                    SettingsToggleItem(
                        title = stringResource(R.string.center_lyrics_label),
                        subtitle = stringResource(R.string.center_lyrics_desc),
                        checked = preferences.centerLyrics,
                        onCheckedChange = onSetCenterLyrics,
                        testTag = "toggle_center_lyrics"
                    )
                }
            }

            item(key = "history") {
                NeuSettingsCard(title = stringResource(R.string.section_history)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = recentCount > 0) {
                                haptics.lightTap()
                                showClearActionSheet = true
                            }
                            .padding(horizontal = 4.dp)
                            .testTag("clear_recents_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = if (recentCount > 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.clear_recent_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (recentCount > 0) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                }
                            )
                            Text(
                                text = if (recentCount > 0) {
                                    "$recentCount recently sung hymn(s) saved"
                                } else {
                                    "No recent history"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Emerald-and-gold decorative wave footer matching Reference Screen 8
            item(key = "brand_wave_footer") {
                BrandWaveFooter(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                )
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
                    style = MaterialTheme.typography.headlineSmall,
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
                        .height(52.dp)
                        .neumorphicRaised(cornerRadius = 16.dp, offset = 3.dp, blurRadius = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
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
                        .height(52.dp)
                        .neumorphicRaised(cornerRadius = 16.dp, offset = 3.dp, blurRadius = 7.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showClearActionSheet = false }
                        .testTag("cancel_clear_recents_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        style = MaterialTheme.typography.labelLarge,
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
                ZafmLogoBadge(size = 72.dp)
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.about_zafm_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                ) {
                    WorshipSticker(
                        drawableRes = R.drawable.img_sticker_hymnal_dove,
                        contentDescription = null,
                        size = 44.dp,
                        imageScale = 1.24f
                    )
                    WorshipSticker(
                        drawableRes = R.drawable.img_sticker_bible_lamp,
                        contentDescription = null,
                        size = 44.dp,
                        imageScale = 1.20f
                    )
                    WorshipSticker(
                        drawableRes = R.drawable.img_sticker_worship_heart,
                        contentDescription = null,
                        size = 44.dp,
                        imageScale = 1.28f
                    )
                    WorshipSticker(
                        drawableRes = R.drawable.img_sticker_calendar_faith,
                        contentDescription = null,
                        size = 44.dp,
                        imageScale = 1.26f
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                            )
                        )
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
}

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    iconBg: List<Color>,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(colors = iconBg)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun BrandWaveFooter(modifier: Modifier = Modifier) {
    val gold = NeuTheme.colors.goldHighlight
    val emeraldStart = NeuTheme.colors.brandStart
    val emeraldEnd = NeuTheme.colors.canopyDark

    Box(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(emeraldStart, emeraldEnd)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Radiant gold ribbon sweeping across the mountains
            val goldRibbon = Path().apply {
                moveTo(0f, h * 0.42f)
                cubicTo(w * 0.28f, h * 0.08f, w * 0.65f, h * 0.72f, w, h * 0.28f)
                lineTo(w, h * 0.42f)
                cubicTo(w * 0.62f, h * 0.86f, w * 0.28f, h * 0.22f, 0f, h * 0.56f)
                close()
            }
            drawPath(goldRibbon, color = gold.copy(alpha = 0.36f))

            // Stylized emerald mountain peaks matching "Faith Moves Mountains"
            val mountainPath = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.72f)
                lineTo(w * 0.24f, h * 0.52f)
                lineTo(w * 0.42f, h * 0.68f)
                lineTo(w * 0.62f, h * 0.46f)
                lineTo(w * 0.82f, h * 0.66f)
                lineTo(w, h * 0.55f)
                lineTo(w, h)
                close()
            }
            drawPath(mountainPath, color = Color(0xFF0A4D20).copy(alpha = 0.72f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ZafmLogoBadge(size = 54.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.church_name),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.church_motto),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = LoraFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.SemiBold
                ),
                color = gold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NeuSettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .neumorphicRaised(cornerRadius = 24.dp, offset = 6.dp, blurRadius = 14.dp)
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
private fun SettingsToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
