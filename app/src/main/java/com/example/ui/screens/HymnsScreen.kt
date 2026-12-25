package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HymnBookContent
import com.example.model.SortMode
import com.example.ui.HymnUiState
import com.example.ui.components.HymnListRowCard
import com.example.ui.navigation.BottomSearchDock
import com.example.ui.navigation.lightTap
import com.example.ui.navigation.rememberReduceMotion
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neumorphicRaised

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
            // Clean crisp deep emerald canopy header matching Reference Screen 3
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0E6A2C),
                                NeuTheme.colors.brandStart,
                                NeuTheme.colors.brandEnd
                            )
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 6.dp, bottom = 14.dp)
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
                        modifier = Modifier.testTag("hymns_back_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back),
                            tint = Color.White
                        )
                    }
                    Text(
                        text = stringResource(R.string.nav_hymns),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onOpenJumpDialog()
                        },
                        modifier = Modifier.testTag("hymns_header_jump_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Dialpad,
                                contentDescription = stringResource(R.string.jump_to_number),
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onSetBottomSearchVisible(!uiState.isBottomSearchVisible)
                        },
                        modifier = Modifier.testTag("hymns_header_search_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.isBottomSearchVisible) {
                                        NeuTheme.colors.limeAccent
                                    } else {
                                        Color.White.copy(alpha = 0.14f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.search_hymns_desc),
                                tint = if (uiState.isBottomSearchVisible) NeuTheme.colors.limeInk else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Category filter chips tucked cleanly inside the emerald header curve
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(HymnBookContent.categories, key = { it }) { category ->
                        val selected = uiState.selectedCategory == category
                        val lime = NeuTheme.colors.limeAccent
                        val limeInk = NeuTheme.colors.limeInk
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) {
                                        lime
                                    } else {
                                        Color.White.copy(alpha = 0.90f)
                                    }
                                )
                                .border(
                                    width = if (selected) 0.dp else 0.75.dp,
                                    color = if (selected) Color.Transparent else Color.White.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    haptics.lightTap()
                                    onCategorySelected(category)
                                }
                                .padding(horizontal = 16.dp)
                                .testTag("category_chip_${category.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (category == "Audio") {
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = if (selected) limeInk else NeuTheme.colors.brandStart,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    ),
                                    color = if (selected) limeInk else Color(0xFF0E2916)
                                )
                            }
                        }
                    }
                }
            }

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

                    if (!uiState.isOnline) {
                        item(key = "offline_banner") {
                            val offlineCount = uiState.allHymns.count { it.isOfflineAudio }
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = NeuTheme.colors.numberBadgeBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hymns_offline_banner")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudOff,
                                            contentDescription = null,
                                            tint = if (NeuTheme.colors.isDark) {
                                                NeuTheme.colors.goldHighlight
                                            } else {
                                                NeuTheme.colors.brandEnd
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.offline_banner_message, offlineCount),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = if (NeuTheme.colors.isDark) {
                                                Color.White.copy(alpha = 0.9f)
                                            } else {
                                                NeuTheme.colors.brandEnd
                                            },
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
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

                    // Compact count & Sort toggle row
                    item(key = "count_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.hymn_count_format, uiState.displayedHymns.size),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .padding(vertical = 5.dp)
                                    .neumorphicRaised(
                                        cornerRadius = 14.dp,
                                        offset = 2.5.dp,
                                        blurRadius = 6.dp
                                    )
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptics.lightTap()
                                        onToggleSortMode()
                                    }
                                    .padding(horizontal = 12.dp)
                                    .testTag("sort_toggle_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SortByAlpha,
                                        contentDescription = "Toggle sort mode",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = sortLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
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
                                val isCategoryOnlyEmpty = uiState.searchQuery.isBlank() &&
                                    uiState.selectedCategory != "All" &&
                                    uiState.selectedCategory != "Audio"
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = if (isCategoryOnlyEmpty) {
                                            stringResource(R.string.category_empty_title, uiState.selectedCategory)
                                        } else {
                                            stringResource(R.string.search_empty_title)
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isCategoryOnlyEmpty) {
                                            stringResource(R.string.category_empty_body, uiState.selectedCategory)
                                        } else {
                                            stringResource(R.string.search_empty_body)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .neumorphicRaised(
                                                cornerRadius = 14.dp,
                                                offset = 3.dp,
                                                blurRadius = 7.dp
                                            )
                                            .clip(RoundedCornerShape(14.dp))
                                            .testTag("empty_state_clear_button")
                                            .clickable(onClick = onClearFilters)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isCategoryOnlyEmpty) {
                                                stringResource(R.string.view_all_hymns)
                                            } else {
                                                stringResource(R.string.clear_search)
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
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
