package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.bible.BibleUiState
import com.example.bible.BibleViewModel
import com.example.home.HomeHymnSnapshot
import com.example.home.HomeUiState
import com.example.home.HomeViewModel
import com.example.model.SortMode
import com.example.programs.ProgramsUiState
import com.example.programs.ProgramsViewModel
import com.example.ui.components.JumpToPageDialog
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.navigation.FloatingNavItem
import com.example.ui.navigation.FloatingNeuNavBar
import com.example.ui.navigation.TabShortcut
import com.example.ui.navigation.lightTap
import com.example.ui.navigation.rememberFloatingBarScrollState
import com.example.ui.navigation.rememberReduceMotion
import com.example.ui.screens.BibleScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HymnReaderScreen
import com.example.ui.screens.HymnsScreen
import com.example.ui.screens.ProgramsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NeuTheme
import kotlinx.coroutines.launch

private val NAV_ITEMS = listOf(
    FloatingNavItem(
        tab = AppTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    FloatingNavItem(
        tab = AppTab.HYMNS,
        labelRes = R.string.nav_hymns,
        selectedIcon = Icons.Filled.MusicNote,
        unselectedIcon = Icons.Outlined.MusicNote,
        testTag = "nav_hymns"
    ),
    FloatingNavItem(
        tab = AppTab.BIBLE,
        labelRes = R.string.nav_bible,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_bible"
    ),
    FloatingNavItem(
        tab = AppTab.PROGRAMS,
        labelRes = R.string.nav_programs,
        selectedIcon = Icons.Filled.CalendarToday,
        unselectedIcon = Icons.Outlined.CalendarToday,
        testTag = "nav_programs"
    ),
    FloatingNavItem(
        tab = AppTab.FAVORITES,
        labelRes = R.string.nav_favorites,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favorites"
    )
)

@Composable
fun ZafmHymnsApp(
    uiState: HymnUiState,
    viewModel: HymnViewModel,
    homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory()),
    bibleViewModel: BibleViewModel = viewModel(),
    programsViewModel: ProgramsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val activeReaderId = uiState.activeReaderHymnId
    val reduceMotion = rememberReduceMotion()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val bibleState by bibleViewModel.uiState.collectAsStateWithLifecycle()
    val programsState by programsViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.allHymns, uiState.favoriteHymns, uiState.recentHymns) {
        homeViewModel.updateHymnSnapshot(
            HomeHymnSnapshot(
                totalHymns = uiState.allHymns.size,
                offlineAudioCount = uiState.allHymns.count { it.isOfflineAudio },
                favoriteCount = uiState.favoriteHymns.size,
                recentHymns = uiState.recentHymns
            )
        )
    }

    val homeListState = rememberLazyListState()
    val hymnsListState = rememberLazyListState()
    val bibleListState = rememberLazyListState()
    val favoritesListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()

    val floatingBarScrollState = rememberFloatingBarScrollState()

    LaunchedEffect(uiState.selectedTab) {
        floatingBarScrollState.show()
    }

    val onReselectTab: (AppTab) -> Unit = { tab ->
        floatingBarScrollState.show()
        val stateForTab = when (tab) {
            AppTab.HOME -> homeListState
            AppTab.HYMNS -> hymnsListState
            AppTab.BIBLE -> bibleListState
            AppTab.PROGRAMS -> null
            AppTab.FAVORITES -> favoritesListState
            AppTab.SETTINGS -> settingsListState
        }
        if (stateForTab != null) {
            val atTop = stateForTab.firstVisibleItemIndex == 0 && stateForTab.firstVisibleItemScrollOffset == 0
            if (!atTop) {
                scope.launch {
                    if (reduceMotion) stateForTab.scrollToItem(0)
                    else stateForTab.animateScrollToItem(0)
                }
            } else if (tab == AppTab.HYMNS && (uiState.searchQuery.isNotEmpty() || uiState.selectedCategory != "All" || uiState.isBottomSearchVisible)) {
                viewModel.clearHymnFilters()
            }
        }
    }

    val toggleSort: () -> Unit = {
        val next = if (uiState.preferences.sortMode == SortMode.NUMERICAL) {
            SortMode.ALPHABETICAL
        } else {
            SortMode.NUMERICAL
        }
        viewModel.setSortMode(next)
    }

    val shortcutsForTab: (AppTab) -> List<TabShortcut> = { tab ->
        when (tab) {
            AppTab.HOME -> listOf(
                TabShortcut(
                    label = "Audio Hymns",
                    icon = Icons.Filled.Headphones,
                    onSelect = viewModel::openAudioHymns
                ),
                TabShortcut(
                    label = "Jump to Page #",
                    icon = Icons.Filled.Dialpad,
                    onSelect = viewModel::openJumpDialog
                )
            )
            AppTab.HYMNS -> listOf(
                TabShortcut(
                    label = "Jump to Page #",
                    icon = Icons.Filled.Dialpad,
                    onSelect = viewModel::openJumpDialog
                ),
                TabShortcut(
                    label = if (uiState.preferences.sortMode == SortMode.NUMERICAL) {
                        "Sort A–Z"
                    } else {
                        "Sort by Page #"
                    },
                    icon = Icons.Filled.SortByAlpha,
                    onSelect = toggleSort
                )
            )
            AppTab.FAVORITES -> buildList {
                uiState.favoriteHymns.firstOrNull()?.let { firstFav ->
                    add(
                        TabShortcut(
                            label = "Open ${firstFav.title}",
                            icon = Icons.Filled.Favorite,
                            onSelect = { viewModel.openHymn(firstFav.id) }
                        )
                    )
                }
                add(
                    TabShortcut(
                        label = "Browse All Hymns",
                        icon = Icons.Filled.MusicNote,
                        onSelect = viewModel::openAllHymns
                    )
                )
            }
            AppTab.BIBLE, AppTab.PROGRAMS, AppTab.SETTINGS -> emptyList()
        }
    }

    AnimatedContent(
        targetState = activeReaderId != null,
        transitionSpec = {
            if (reduceMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            else fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
        },
        label = "reader_transition",
        modifier = modifier.fillMaxSize()
    ) { isReading ->
        if (isReading && activeReaderId != null) {
            HymnReaderScreen(
                hymns = uiState.activeReaderList,
                initialHymnId = activeReaderId,
                preferences = uiState.preferences,
                audioState = uiState.audioState,
                isOnline = uiState.isOnline,
                downloadProgressByHymnId = uiState.downloadProgressByHymnId,
                audioMessage = uiState.audioMessage,
                onBack = viewModel::closeReader,
                onPageChanged = viewModel::onReaderPageChanged,
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenJumpDialog = viewModel::openJumpDialog,
                onToggleAudio = viewModel::toggleAudioPlayback,
                onSeekAudio = viewModel::seekAudioTo,
                onSkipAudio = viewModel::skipAudioBy,
                onDownloadAudio = viewModel::downloadHymnAudio,
                onRemoveDownloadedAudio = viewModel::removeDownloadedAudio,
                onClearAudioMessage = viewModel::clearAudioMessage,
                onSetFontSize = viewModel::setFontSize,
                onSetThemeMode = viewModel::setThemeMode,
                onSetKeepScreenOn = viewModel::setKeepScreenOn,
                onSetHighlightChorus = viewModel::setHighlightChorus,
                onSetCenterLyrics = viewModel::setCenterLyrics
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                if (useNavRail) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NeuTheme.colors.surface)
                    ) {
                        NavigationRail(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                            containerColor = NeuTheme.colors.surface
                        ) {
                            NAV_ITEMS.forEach { item ->
                                val selected = uiState.selectedTab == item.tab
                                val badgeCount = if (item.tab == AppTab.FAVORITES) {
                                    uiState.favoriteHymns.size
                                } else {
                                    0
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        haptics.lightTap()
                                        if (selected) onReselectTab(item.tab)
                                        else viewModel.selectTab(item.tab)
                                    },
                                    modifier = Modifier.testTag(item.testTag),
                                    icon = {
                                        if (badgeCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                                        Text(badgeCount.toString())
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = stringResource(item.labelRes)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        }
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            TabContentHost(
                                uiState = uiState,
                                homeState = homeState,
                                bibleState = bibleState,
                                programsState = programsState,
                                viewModel = viewModel,
                                bibleViewModel = bibleViewModel,
                                programsViewModel = programsViewModel,
                                onRetryHome = homeViewModel::retry,
                                homeListState = homeListState,
                                hymnsListState = hymnsListState,
                                bibleListState = bibleListState,
                                favoritesListState = favoritesListState,
                                settingsListState = settingsListState,
                                isBottomBarVisible = true,
                                floatingBarBottomSpace = false,
                                onToggleSort = toggleSort
                            )

                            MiniAudioPlayerBar(
                                audioState = uiState.audioState,
                                onOpenHymn = viewModel::openHymn,
                                onTogglePlayPause = viewModel::toggleMiniPlayerPlayPause,
                                onClose = viewModel::stopAudio,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .widthIn(max = 560.dp)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NeuTheme.colors.surface)
                            .nestedScroll(floatingBarScrollState.nestedScrollConnection)
                    ) {
                        TabContentHost(
                            uiState = uiState,
                            homeState = homeState,
                            bibleState = bibleState,
                            programsState = programsState,
                            viewModel = viewModel,
                            bibleViewModel = bibleViewModel,
                            programsViewModel = programsViewModel,
                            onRetryHome = homeViewModel::retry,
                            homeListState = homeListState,
                            hymnsListState = hymnsListState,
                            bibleListState = bibleListState,
                            favoritesListState = favoritesListState,
                            settingsListState = settingsListState,
                            isBottomBarVisible = floatingBarScrollState.isVisible,
                            floatingBarBottomSpace = true,
                            onToggleSort = toggleSort
                        )

                        Column(
                            modifier = Modifier.align(Alignment.BottomCenter),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MiniAudioPlayerBar(
                                audioState = uiState.audioState,
                                onOpenHymn = viewModel::openHymn,
                                onTogglePlayPause = viewModel::toggleMiniPlayerPlayPause,
                                onClose = viewModel::stopAudio,
                                modifier = Modifier
                                    .widthIn(max = 520.dp)
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                            FloatingNeuNavBar(
                                items = NAV_ITEMS,
                                selectedTab = uiState.selectedTab,
                                isBarVisible = floatingBarScrollState.isVisible,
                                favoriteCount = uiState.favoriteHymns.size,
                                shortcutsForTab = shortcutsForTab,
                                onSelectTab = viewModel::selectTab,
                                onReselectTab = onReselectTab
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showJumpDialog) {
        JumpToPageDialog(
            allHymns = uiState.allHymns,
            errorText = uiState.jumpError,
            onDismiss = viewModel::dismissJumpDialog,
            onSubmit = viewModel::jumpToPageNumber
        )
    }
}

@Composable
private fun TabContentHost(
    uiState: HymnUiState,
    homeState: HomeUiState,
    bibleState: BibleUiState,
    programsState: ProgramsUiState,
    viewModel: HymnViewModel,
    bibleViewModel: BibleViewModel,
    programsViewModel: ProgramsViewModel,
    onRetryHome: () -> Unit,
    homeListState: LazyListState,
    hymnsListState: LazyListState,
    bibleListState: LazyListState,
    favoritesListState: LazyListState,
    settingsListState: LazyListState,
    isBottomBarVisible: Boolean,
    floatingBarBottomSpace: Boolean,
    onToggleSort: () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val audioHymns = remember(uiState.allHymns) { uiState.allHymns.filter { it.hasAudio } }

    AnimatedContent(
        targetState = uiState.selectedTab,
        transitionSpec = {
            if (reduceMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            else fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
        },
        label = "tab_content"
    ) { tab ->
        when (tab) {
            AppTab.HOME -> HomeScreen(
                homeState = homeState,
                listState = homeListState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onRetry = onRetryHome,
                onOpenHymns = viewModel::openAllHymns,
                onOpenAudioHymns = viewModel::openAudioHymns,
                onOpenBible = { viewModel.selectTab(AppTab.BIBLE) },
                onOpenPrograms = { viewModel.selectTab(AppTab.PROGRAMS) },
                onOpenFavorites = { viewModel.selectTab(AppTab.FAVORITES) },
                onOpenProfileSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                onHymnClick = viewModel::openHymn
            )

            AppTab.HYMNS -> HymnsScreen(
                uiState = uiState,
                listState = hymnsListState,
                isBottomBarVisible = isBottomBarVisible,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                onSearchChange = viewModel::updateSearchQuery,
                onSetBottomSearchVisible = viewModel::setBottomSearchVisible,
                onCategorySelected = viewModel::selectCategory,
                onClearFilters = viewModel::clearHymnFilters,
                onRetryLoad = viewModel::retryLoadHymns,
                onHymnClick = viewModel::openHymn,
                onToggleFavorite = viewModel::toggleFavorite,
                onToggleSortMode = onToggleSort,
                onOpenJumpDialog = viewModel::openJumpDialog
            )

            AppTab.BIBLE -> BibleScreen(
                uiState = bibleState,
                listState = bibleListState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                onRetry = bibleViewModel::retry,
                onSelectTranslation = bibleViewModel::selectTranslation,
                onSelectTestament = bibleViewModel::selectTestament,
                onSelectHubTab = bibleViewModel::selectHubTab,
                onSearchQueryChange = bibleViewModel::updateSearchQuery,
                onOpenChapter = bibleViewModel::openChapter,
                onCloseReader = bibleViewModel::closeReader,
                onPreviousChapter = bibleViewModel::openPreviousChapter,
                onNextChapter = bibleViewModel::openNextChapter,
                onToggleBookmark = bibleViewModel::toggleBookmark,
                onRemoveBookmark = bibleViewModel::removeBookmark,
                onToggleFavorite = bibleViewModel::toggleFavorite,
                onRemoveFavorite = bibleViewModel::removeFavorite,
                onClearHistory = bibleViewModel::clearHistory,
                onSetFontSize = bibleViewModel::setFontSize,
                onSetLineSpacing = bibleViewModel::setLineSpacing,
                onSetShowVerseNumbers = bibleViewModel::setShowVerseNumbers,
                onClearStatusMessage = bibleViewModel::clearStatusMessage
            )

            AppTab.PROGRAMS -> ProgramsScreen(
                uiState = programsState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                onOpenHymns = viewModel::openAllHymns,
                onRefresh = { programsViewModel.refreshPrograms(initial = false) },
                onSelectStatus = programsViewModel::selectStatus,
                onSelectCategory = programsViewModel::selectCategory,
                onSelectDayKey = programsViewModel::selectDayKey,
                onClearFilters = programsViewModel::clearFilters,
                onOpenDetails = programsViewModel::openProgramDetails,
                onDismissDetails = programsViewModel::dismissProgramDetails,
                onToggleReminder = programsViewModel::toggleReminder,
                onClearStatusMessage = programsViewModel::clearStatusMessage
            )

            AppTab.FAVORITES -> FavoritesScreen(
                uiState = uiState,
                listState = favoritesListState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                onSearchQueryChange = viewModel::updateFavoritesSearchQuery,
                onHymnClick = viewModel::openHymn,
                onToggleFavorite = viewModel::toggleFavorite,
                onBrowseHymns = viewModel::openAllHymns
            )

            AppTab.SETTINGS -> SettingsScreen(
                hymnCount = uiState.allHymns.size,
                favoriteCount = uiState.favoriteHymns.size,
                audioHymns = audioHymns,
                recentCount = uiState.recentHymns.size,
                preferences = uiState.preferences,
                listState = settingsListState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                onOpenFavorites = { viewModel.selectTab(AppTab.FAVORITES) },
                onOpenHymn = viewModel::openHymn,
                onSetThemeMode = viewModel::setThemeMode,
                onSetFontSize = viewModel::setFontSize,
                onSetKeepScreenOn = viewModel::setKeepScreenOn,
                onSetHighlightChorus = viewModel::setHighlightChorus,
                onSetCenterLyrics = viewModel::setCenterLyrics,
                onClearRecents = viewModel::clearRecents,
                onRestoreRecents = viewModel::restoreRecents
            )
        }
    }
}
