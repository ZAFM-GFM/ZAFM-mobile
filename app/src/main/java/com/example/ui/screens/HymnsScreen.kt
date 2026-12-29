package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import com.zafm.worship.R
import com.example.model.HymnBookContent
import com.example.model.SortMode
import com.example.ui.HymnUiState
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.EditorialSubScreenHeader
import com.example.ui.components.HymnListRowCard
import com.example.ui.navigation.BottomSearchDock
import com.example.ui.navigation.lightTap
import com.example.ui.navigation.rememberReduceMotion
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicRaised
import java.util.Calendar

@Composable
fun HymnsScreen(
    uiState: HymnUiState,
    listState: LazyListState,
    isBottomBarVisible: Boolean,
    floatingBarBottomSpace: Boolean,
    onBackToHome: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSetBottomSearchVisible: (Boolean) -> Unit,
    onCategorySelected: (String) -> Unit,
    onClearFilters: () -> Unit,
    onRetryLoad: () -> Unit,
    onHymnClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleSortMode: () -> Unit,
    onOpenJumpDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0
    val surfaceColor = NeuTheme.colors.surface

    if (uiState.isBottomSearchVisible) {
        BackHandler {
            onSearchChange("")
            onSetBottomSearchVisible(false)
        }
    } else {
        BackHandler(onBack = onBackToHome)
    }

    val sortLabel = if (uiState.preferences.sortMode == SortMode.NUMERICAL) {
        stringResource(R.string.sort_numerical)
    } else {
        stringResource(R.string.sort_alpha)
    }

    val hasActiveFilter = uiState.selectedCategory != "All" || uiState.searchQuery.isNotBlank()
    val filterBannerText = when {
        uiState.selectedCategory != "All" && uiState.searchQuery.isNotBlank() ->
            stringResource(
                R.string.filter_banner_both,
                uiState.selectedCategory,
                uiState.searchQuery.trim(),
                uiState.displayedHymns.size
            )
        uiState.selectedCategory != "All" ->
            stringResource(
                R.string.filter_banner_category,
                uiState.selectedCategory,
                uiState.displayedHymns.size
            )
        uiState.searchQuery.isNotBlank() ->
            stringResource(
                R.string.filter_banner_search,
                uiState.searchQuery.trim(),
                uiState.displayedHymns.size
            )
        else -> ""
    }

    val searchDockBottomPadding by animateDpAsState(
        targetValue = when {
            isImeOpen -> 12.dp
            !floatingBarBottomSpace -> 16.dp
            isBottomBarVisible -> 96.dp
            else -> 18.dp
        },
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "search_dock_bottom_pad"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val audioTrackCount = uiState.allHymns.count { it.hasAudio }
            val isDark = NeuTheme.colors.isDark

            // Clean, sticker-free sanctuary editorial header
            EditorialSubScreenHeader(
                eyebrow = stringResource(R.string.church_motto),
                title = stringResource(R.string.nav_hymns),
                subtitle = if (audioTrackCount > 0) {
                    "${uiState.allHymns.size} hymns · $audioTrackCount offline audio"
                } else {
                    "${uiState.allHymns.size} Shona hymns"
                },
                onBack = onBackToHome,
                backTestTag = "hymns_back_home_button",
                trailing = {
                    EditorialIconButton(
                        icon = Icons.Filled.Dialpad,
                        contentDescription = stringResource(R.string.jump_to_number),
                        onClick = {
                            haptics.lightTap()
                            onOpenJumpDialog()
                        },
                        testTag = "hymns_header_jump_button"
                    )
                    EditorialIconButton(
                        icon = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_hymns_desc),
                        isActive = uiState.isBottomSearchVisible,
                        onClick = {
                            haptics.lightTap()
                            onSetBottomSearchVisible(!uiState.isBottomSearchVisible)
                        },
                        testTag = "hymns_header_search_button"
                    )
                },
                belowBar = {
                    // Minimal typographic category tabs with animated antique-gold underline rule
                    val gold = NeuTheme.colors.goldHighlight
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 2.dp)
                    ) {
                        items(HymnBookContent.categories, key = { it }) { category ->
                            val selected = uiState.selectedCategory == category
                            val chipInteraction = remember { MutableInteractionSource() }
                            val underlineWidth by animateDpAsState(
                                targetValue = if (selected) 24.dp else 0.dp,
                                animationSpec = spring(
                                    dampingRatio = 0.78f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "hymn_tab_underline_$category"
                            )
                            val labelColor by animateColorAsState(
                                targetValue = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(if (reduceMotion) 0 else 180),
                                label = "hymn_tab_fg_$category"
                            )
                            Column(
                                modifier = Modifier
                                    .height(48.dp)
                                    .neuPressScale(chipInteraction, pressedScale = 0.94f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = chipInteraction,
                                        indication = null
                                    ) {
                                        haptics.lightTap()
                                        onCategorySelected(category)
                                    }
                                    .padding(horizontal = 12.dp)
                                    .testTag("category_chip_${category.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (category == "Audio") {
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = if (selected) {
                                                if (isDark) gold else MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = if (selected) PlayfairDisplayFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = if (selected) 15.sp else 13.5.sp
                                        ),
                                        color = labelColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(underlineWidth)
                                        .height(2.dp)
                                        .clip(CircleShape)
                                        .background(if (isDark) gold else MaterialTheme.colorScheme.secondary)
                                )
                            }
                        }
                    }
                }
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(
                        top = 12.dp,
                        bottom = if (uiState.isBottomSearchVisible) 186.dp else if (floatingBarBottomSpace) 118.dp else 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    if (uiState.loadError != null) {
                        item(key = "error_banner") {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                StatusBanner(
                                    icon = Icons.Filled.ErrorOutline,
                                    message = stringResource(R.string.hymns_load_error),
                                    actionLabel = stringResource(R.string.retry),
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                    testTag = "hymns_error_banner",
                                    onAction = onRetryLoad
                                )
                            }
                        }
                    }

                    // Active filter banner when category/search narrowed down
                    item(key = "filter_banner_slot") {
                        AnimatedVisibility(
                            visible = hasActiveFilter && uiState.loadError == null,
                            enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(180)) + expandVertically(tween(200)),
                            exit = if (reduceMotion) fadeOut(tween(0)) else fadeOut(tween(140)) + shrinkVertically(tween(160))
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                StatusBanner(
                                    icon = Icons.Filled.FilterList,
                                    message = filterBannerText,
                                    actionLabel = stringResource(R.string.clear_filter),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    testTag = "active_filter_banner",
                                    onAction = {
                                        haptics.lightTap()
                                        onClearFilters()
                                    }
                                )
                            }
                        }
                    }

                    // Featured Hymn of the Day banner (editorial photography + serif typography)
                    if (!hasActiveFilter && uiState.loadError == null && uiState.allHymns.isNotEmpty()) {
                        item(key = "hymn_of_the_day") {
                            val featuredHymn = remember(uiState.allHymns) {
                                val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                                uiState.allHymns[day % uiState.allHymns.size]
                            }
                            val gold = NeuTheme.colors.goldHighlight
                            val bannerInteraction = remember { MutableInteractionSource() }
                            val handsPreview = if (LocalInspectionMode.current) {
                                painterResource(id = R.drawable.img_worship_hands)
                            } else null

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(126.dp)
                                    .neuPressScale(bannerInteraction, pressedScale = 0.985f)
                                    .neumorphicRaised(cornerRadius = 24.dp, offset = 4.5.dp, blurRadius = 12.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(0.85.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(24.dp))
                                    .clickable(
                                        interactionSource = bannerInteraction,
                                        indication = null
                                    ) {
                                        haptics.lightTap()
                                        onHymnClick(featuredHymn.id)
                                    }
                                    .testTag("hymn_of_the_day_banner")
                            ) {
                                AsyncImage(
                                    model = R.drawable.img_worship_hands,
                                    contentDescription = featuredHymn.title,
                                    placeholder = handsPreview,
                                    error = handsPreview,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color(0xEB041B0D),
                                                    Color(0xBA062B14),
                                                    Color(0x45062B14)
                                                )
                                            )
                                        )
                                )
                                Text(
                                    text = "%03d".format(featuredHymn.pageNumber),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 56.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(end = 14.dp, top = 4.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(14.dp)
                                                    .height(1.5.dp)
                                                    .background(gold)
                                            )
                                            Text(
                                                text = "HYMN OF THE DAY · NO. %03d".format(featuredHymn.pageNumber),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 1.2.sp
                                                ),
                                                color = gold
                                            )
                                        }
                                        Text(
                                            text = featuredHymn.title,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = PlayfairDisplayFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 19.sp
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = featuredHymn.previewLine,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = LoraFontFamily,
                                                fontStyle = FontStyle.Italic
                                            ),
                                            color = Color.White.copy(alpha = 0.84f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(gold.copy(alpha = 0.22f))
                                            .border(0.8.dp, gold.copy(alpha = 0.65f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Open hymn",
                                            tint = gold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (audioTrackCount > 0) {
                            item(key = "hymns_audio_strip") {
                                val gold = NeuTheme.colors.goldHighlight
                                val audioInteraction = remember { MutableInteractionSource() }
                                val headphonesPreview = if (LocalInspectionMode.current) {
                                    painterResource(id = R.drawable.img_3d_audio_headphones)
                                } else null
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .neuPressScale(audioInteraction, pressedScale = 0.985f)
                                        .neumorphicRaised(cornerRadius = 18.dp, offset = 3.dp, blurRadius = 9.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(0.75.dp, gold.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                                        .clickable(
                                            interactionSource = audioInteraction,
                                            indication = null
                                        ) {
                                            haptics.lightTap()
                                            onCategorySelected("Audio")
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("hymns_audio_banner"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(0.8.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "SING ALONG OFFLINE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 1.1.sp
                                            ),
                                            color = if (isDark) gold else Color(0xFF8C5B04)
                                        )
                                        Text(
                                            text = "$audioTrackCount bundled worship recordings",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = PlayfairDisplayFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Editorial ledger index count & Sort toggle row
                    item(key = "count_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "INDEX · ${stringResource(R.string.hymn_count_format, uiState.displayedHymns.size).uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            )
                            val sortInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .padding(vertical = 7.dp)
                                    .neuPressScale(sortInteraction, pressedScale = 0.94f)
                                    .neumorphicRaised(
                                        cornerRadius = 12.dp,
                                        offset = 2.5.dp,
                                        blurRadius = 6.dp
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = sortInteraction,
                                        indication = null
                                    ) {
                                        haptics.lightTap()
                                        onToggleSortMode()
                                    }
                                    .padding(horizontal = 11.dp)
                                    .testTag("sort_toggle_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SortByAlpha,
                                        contentDescription = "Toggle sort mode",
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = sortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.displayedHymns.isEmpty()) {
                        item(key = "empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .neumorphicRaised(cornerRadius = 24.dp)
                                    .padding(vertical = 40.dp, horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val sunrisePreview = if (LocalInspectionMode.current) {
                                        painterResource(id = R.drawable.img_worship_sunrise)
                                    } else null
                                    Box(
                                        modifier = Modifier
                                            .size(104.dp)
                                            .clip(RoundedCornerShape(24.dp))
                                            .border(1.dp, NeuTheme.colors.goldHighlight.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                                    ) {
                                        AsyncImage(
                                            model = R.drawable.img_worship_sunrise,
                                            contentDescription = stringResource(R.string.search_empty_title),
                                            placeholder = sunrisePreview,
                                            error = sunrisePreview,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = stringResource(R.string.search_empty_title),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = stringResource(R.string.search_empty_body),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .neumorphicRaised(
                                                cornerRadius = 15.dp,
                                                offset = 4.dp,
                                                blurRadius = 9.dp
                                            )
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        NeuTheme.colors.brandStart,
                                                        NeuTheme.colors.brandEnd
                                                    )
                                                )
                                            )
                                            .testTag("empty_state_clear_button")
                                            .clickable {
                                                haptics.lightTap()
                                                onClearFilters()
                                            }
                                            .padding(horizontal = 24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.clear_search),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = uiState.displayedHymns,
                            key = { it.id }
                        ) { hymn ->
                            HymnListRowCard(
                                hymn = hymn,
                                isFavorite = hymn.id in uiState.preferences.favoriteIds,
                                onClick = { onHymnClick(hymn.id) },
                                onToggleFavorite = { onToggleFavorite(hymn.id) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Expandable bottom search dock — only shown when Search is toggled open so list rows stay completely unobstructed
        if (uiState.isBottomSearchVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .imePadding()
                    .then(
                        if (isImeOpen) {
                            Modifier
                        } else {
                            Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        }
                    )
                    .padding(start = 16.dp, end = 16.dp, bottom = searchDockBottomPadding)
            ) {
                BottomSearchDock(
                    visible = true,
                    query = uiState.searchQuery,
                    matchCount = uiState.displayedHymns.size,
                    onQueryChange = onSearchChange,
                    onClose = { onSetBottomSearchVisible(false) }
                )
            }
        }
    }
}

@Composable
private fun StatusBanner(
    icon: ImageVector,
    message: String,
    actionLabel: String,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = contentColor
                )
            }
        }
    }
}
