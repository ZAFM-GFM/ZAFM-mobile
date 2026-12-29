package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.zafm.worship.R
import com.example.model.Hymn
import com.example.model.SortMode
import com.example.ui.components.AppUpdatePromptDialog
import com.example.ui.components.JumpToPageDialog
import com.example.ui.components.NowPlayingMiniBar
import com.example.ui.navigation.FloatingNavItem
import com.example.ui.navigation.FloatingNeuNavBar
import com.example.ui.navigation.SyncFloatingBarWithList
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
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_bible"
    ),
    FloatingNavItem(
        tab = AppTab.PROGRAMS,
        labelRes = R.string.nav_programs,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_programs"
    ),
    FloatingNavItem(
        tab = AppTab.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun ZafmHymnsApp(
    uiState: HymnUiState,
    viewModel: HymnViewModel,
    ministryState: MinistryUiState = MinistryUiState(),
    ministryViewModel: MinistryViewModel? = null,
    updateState: AppUpdateUiState = AppUpdateUiState(),
    updateViewModel: AppUpdateViewModel? = null,
    modifier: Modifier = Modifier
) {
    val activeReaderId = uiState.activeReaderHymnId
    val reduceMotion = rememberReduceMotion()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0

    // Request POST_NOTIFICATIONS lazily on first audio playback on Android 13+
    // without blocking playback if the user denies or dismisses.
    var hasAskedNotificationPermission by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Media playback continues regardless of notification permission result. */ }

    val toggleAudioWithPermission: (Hymn) -> Unit = { hymn ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasAskedNotificationPermission) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                hasAskedNotificationPermission = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        viewModel.toggleAudioPlayback(hymn)
    }

    // Hoisted per-destination scroll states so every tab remembers its exact position
    val homeListState = rememberLazyListState()
    val hymnsListState = rememberLazyListState()
    val bibleListState = rememberLazyListState()
    val programsListState = rememberLazyListState()
    val favoritesListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()

    val floatingBarScrollState = rememberFloatingBarScrollState()
    var isBibleFullScreen by remember { mutableStateOf(false) }

    val activeListState = when {
        uiState.showFavorites -> favoritesListState
        else -> when (uiState.selectedTab) {
            AppTab.HOME -> homeListState
            AppTab.HYMNS -> hymnsListState
            AppTab.BIBLE -> bibleListState
            AppTab.PROGRAMS -> programsListState
            AppTab.SETTINGS -> settingsListState
        }
    }

    // Keep auto-hiding bar intelligently synced with top/bottom bounds of the active screen
    SyncFloatingBarWithList(
        scrollState = floatingBarScrollState,
        listState = activeListState
    )

    // Reveal navigation cleanly whenever user switches tabs or opens/closes Favorites
    LaunchedEffect(uiState.selectedTab, uiState.showFavorites) {
        if (uiState.selectedTab != AppTab.BIBLE) {
            isBibleFullScreen = false
        }
        floatingBarScrollState.show()
    }

    val onReselectTab: (AppTab) -> Unit = { tab ->
        floatingBarScrollState.show()
        val stateForTab = when (tab) {
            AppTab.HOME -> homeListState
            AppTab.HYMNS -> hymnsListState
            AppTab.BIBLE -> bibleListState
            AppTab.PROGRAMS -> programsListState
            AppTab.SETTINGS -> settingsListState
        }
        val atTop = stateForTab.firstVisibleItemIndex == 0 && stateForTab.firstVisibleItemScrollOffset == 0
        if (!atTop) {
            scope.launch {
                if (reduceMotion) {
                    stateForTab.scrollToItem(0)
                } else {
                    stateForTab.animateScrollToItem(0)
                }
            }
        } else if (tab == AppTab.HYMNS && (uiState.searchQuery.isNotEmpty() || uiState.selectedCategory != "All" || uiState.isBottomSearchVisible)) {
            viewModel.clearHymnFilters()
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

    val openSearchFromHome: () -> Unit = {
        viewModel.selectTab(AppTab.HYMNS)
        viewModel.setBottomSearchVisible(true)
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
                    label = "Favourites",
                    icon = Icons.Filled.Favorite,
                    onSelect = viewModel::openFavorites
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
            AppTab.BIBLE -> emptyList()
            AppTab.PROGRAMS -> emptyList()
            AppTab.SETTINGS -> listOf(
                TabShortcut(
                    label = "Saved Favourites",
                    icon = Icons.Filled.Favorite,
                    onSelect = viewModel::openFavorites
                ),
                TabShortcut(
                    label = "Audio Hymns",
                    icon = Icons.Filled.Headphones,
                    onSelect = viewModel::openAudioHymns
                )
            )
        }
    }

    AnimatedContent(
        targetState = if (activeReaderId != null) "READER" else "MAIN",
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            }
        },
        label = "reader_transition",
        modifier = modifier.fillMaxSize()
    ) { mode ->
        if (mode == "READER" && activeReaderId != null) {
            HymnReaderScreen(
                hymns = uiState.activeReaderList,
                initialHymnId = activeReaderId,
                preferences = uiState.preferences,
                audioState = uiState.audioState,
                onBack = viewModel::closeReader,
                onPageChanged = viewModel::onReaderPageChanged,
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenJumpDialog = viewModel::openJumpDialog,
                onToggleAudio = toggleAudioWithPermission,
                onSeekAudio = viewModel::seekAudioTo,
                onSkipAudio = viewModel::skipAudioBy,
                onSetFontSize = viewModel::setFontSize,
                onSetThemeMode = viewModel::setThemeMode,
                onSetKeepScreenOn = viewModel::setKeepScreenOn,
                onSetHighlightChorus = viewModel::setHighlightChorus,
                onSetCenterLyrics = viewModel::setCenterLyrics,
                onSaveHymnNote = viewModel::saveHymnNote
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
                                val selected = !uiState.showFavorites && uiState.selectedTab == item.tab
                                val badgeCount = if (item.tab == AppTab.SETTINGS) {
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
                                                    Badge(containerColor = NeuTheme.colors.goldHighlight) {
                                                        Text(
                                                            badgeCount.toString(),
                                                            color = Color(0xFF0A2411)
                                                        )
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
                                    label = { Text(stringResource(item.labelRes), maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = NeuTheme.colors.brandStart,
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
                                viewModel = viewModel,
                                ministryState = ministryState,
                                updateState = updateState,
                                updateViewModel = updateViewModel,
                                onRefreshMinistry = { ministryViewModel?.refreshPublic() },
                                onSubmitFeedback = { cat, name, contact, subj, msg, rating, ok, err ->
                                    val vm = ministryViewModel
                                    if (vm == null) err("Live feedback is unavailable right now.")
                                    else vm.submitFeedback(cat, name, contact, subj, msg, rating, ok, err)
                                },
                                homeListState = homeListState,
                                hymnsListState = hymnsListState,
                                bibleListState = bibleListState,
                                programsListState = programsListState,
                                favoritesListState = favoritesListState,
                                settingsListState = settingsListState,
                                isBottomBarVisible = true,
                                floatingBarBottomSpace = false,
                                isBibleFullScreen = isBibleFullScreen,
                                onBibleFullScreenChange = { isBibleFullScreen = it },
                                onToggleSort = toggleSort,
                                onOpenSearchFromHome = openSearchFromHome
                            )

                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.audioState.activeHymnId != null && !isImeOpen && !isBibleFullScreen,
                                enter = slideInVertically(tween(if (reduceMotion) 0 else 220)) { it } + fadeIn(tween(if (reduceMotion) 0 else 180)),
                                exit = slideOutVertically(tween(if (reduceMotion) 0 else 180)) { it } + fadeOut(tween(if (reduceMotion) 0 else 140)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                NowPlayingMiniBar(
                                    audioState = uiState.audioState,
                                    onOpenHymn = viewModel::openActiveAudioHymn,
                                    onTogglePlayPause = viewModel::toggleActiveAudioPlayback,
                                    onStop = viewModel::stopAudio
                                )
                            }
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
                            viewModel = viewModel,
                            ministryState = ministryState,
                            updateState = updateState,
                            updateViewModel = updateViewModel,
                            onRefreshMinistry = { ministryViewModel?.refreshPublic() },
                            onSubmitFeedback = { cat, name, contact, subj, msg, rating, ok, err ->
                                val vm = ministryViewModel
                                if (vm == null) err("Live feedback is unavailable right now.")
                                else vm.submitFeedback(cat, name, contact, subj, msg, rating, ok, err)
                            },
                            homeListState = homeListState,
                            hymnsListState = hymnsListState,
                            bibleListState = bibleListState,
                            programsListState = programsListState,
                            favoritesListState = favoritesListState,
                            settingsListState = settingsListState,
                            isBottomBarVisible = floatingBarScrollState.isVisible && !isImeOpen && !uiState.showFavorites && !isBibleFullScreen,
                            floatingBarBottomSpace = !uiState.showFavorites && !isBibleFullScreen,
                            isBibleFullScreen = isBibleFullScreen,
                            onBibleFullScreenChange = { isBibleFullScreen = it },
                            onToggleSort = toggleSort,
                            onOpenSearchFromHome = openSearchFromHome
                        )

                        val miniPlayerBottomOffset by animateDpAsState(
                            targetValue = when {
                                uiState.showFavorites -> 10.dp
                                floatingBarScrollState.isVisible -> 88.dp
                                else -> 28.dp
                            },
                            animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200),
                            label = "mini_player_bottom_offset"
                        )

                        AnimatedVisibility(
                            visible = uiState.audioState.activeHymnId != null && !isImeOpen && !isBibleFullScreen,
                            enter = slideInVertically(tween(if (reduceMotion) 0 else 220)) { it } + fadeIn(tween(if (reduceMotion) 0 else 180)),
                            exit = slideOutVertically(tween(if (reduceMotion) 0 else 180)) { it } + fadeOut(tween(if (reduceMotion) 0 else 140)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(start = 12.dp, end = 12.dp, bottom = miniPlayerBottomOffset)
                        ) {
                            NowPlayingMiniBar(
                                audioState = uiState.audioState,
                                onOpenHymn = viewModel::openActiveAudioHymn,
                                onTogglePlayPause = viewModel::toggleActiveAudioPlayback,
                                onStop = viewModel::stopAudio
                            )
                        }

                        // Hide floating bar & peek completely while typing, browsing Favorites, or reading Bible fullscreen
                        if (!isImeOpen && !uiState.showFavorites && !isBibleFullScreen) {
                            FloatingNeuNavBar(
                                items = NAV_ITEMS,
                                selectedTab = uiState.selectedTab,
                                isBarVisible = floatingBarScrollState.isVisible,
                                settingsBadgeCount = uiState.favoriteHymns.size,
                                shortcutsForTab = shortcutsForTab,
                                onSelectTab = viewModel::selectTab,
                                onReselectTab = onReselectTab,
                                onRevealBar = floatingBarScrollState::show,
                                modifier = Modifier.align(Alignment.BottomCenter)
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

    if (updateViewModel != null) {
        AppUpdatePromptDialog(
            state = updateState,
            onDownload = updateViewModel::downloadUpdate,
            onCancelDownload = updateViewModel::cancelDownload,
            onInstallOrPermission = updateViewModel::installOrRequestPermission,
            onRetryCheck = { updateViewModel.checkForUpdates(userInitiated = true) },
            onOpenInBrowser = updateViewModel::openReleaseInBrowser,
            onDismiss = updateViewModel::dismissPromptDialog
        )
    }
}

@Composable
private fun TabContentHost(
    uiState: HymnUiState,
    viewModel: HymnViewModel,
    ministryState: MinistryUiState,
    updateState: AppUpdateUiState,
    updateViewModel: AppUpdateViewModel?,
    onRefreshMinistry: () -> Unit,
    onSubmitFeedback: (String, String, String, String, String, Int?, () -> Unit, (String) -> Unit) -> Unit,
    homeListState: LazyListState,
    hymnsListState: LazyListState,
    bibleListState: LazyListState,
    programsListState: LazyListState,
    favoritesListState: LazyListState,
    settingsListState: LazyListState,
    isBottomBarVisible: Boolean,
    floatingBarBottomSpace: Boolean,
    isBibleFullScreen: Boolean,
    onBibleFullScreenChange: (Boolean) -> Unit,
    onToggleSort: () -> Unit,
    onOpenSearchFromHome: () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val audioHymns = remember(uiState.allHymns) { uiState.allHymns.filter { it.hasAudio } }

    AnimatedContent(
        targetState = if (uiState.showFavorites) "FAVORITES" else uiState.selectedTab.name,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                fadeIn(animationSpec = tween(190)) togetherWith fadeOut(animationSpec = tween(140))
            }
        },
        label = "tab_content"
    ) { destination ->
        when (destination) {
            "FAVORITES" -> FavoritesScreen(
                uiState = uiState,
                listState = favoritesListState,
                floatingBarBottomSpace = false,
                onBackToHome = viewModel::closeFavorites,
                onSearchQueryChange = viewModel::updateFavoritesSearchQuery,
                onHymnClick = viewModel::openHymn,
                onToggleFavorite = viewModel::toggleFavorite,
                onBrowseHymns = viewModel::openAllHymns
            )

            AppTab.HOME.name -> HomeScreen(
                uiState = uiState,
                ministryState = ministryState,
                listState = homeListState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onOpenAllHymns = viewModel::openAllHymns,
                onOpenAudioHymns = viewModel::openAudioHymns,
                onOpenBible = { viewModel.selectTab(AppTab.BIBLE) },
                onOpenPrograms = { viewModel.selectTab(AppTab.PROGRAMS) },
                onOpenFavorites = viewModel::openFavorites,
                onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                onOpenJumpDialog = viewModel::openJumpDialog,
                onOpenSearch = onOpenSearchFromHome,
                onHymnClick = viewModel::openHymn
            )

            AppTab.HYMNS.name -> HymnsScreen(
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

            AppTab.BIBLE.name -> BibleScreen(
                listState = bibleListState,
                preferences = uiState.preferences,
                floatingBarBottomSpace = floatingBarBottomSpace,
                isFullScreen = isBibleFullScreen,
                onFullScreenChange = onBibleFullScreenChange,
                onToggleBookmark = viewModel::toggleBibleBookmark,
                onSetFontSize = viewModel::setFontSize,
                onSaveLastRead = viewModel::saveBibleLastRead,
                onSetLineSpacing = viewModel::setBibleLineSpacing,
                onSetReaderTone = viewModel::setBibleReaderTone,
                onSetParagraphMode = viewModel::setBibleParagraphMode,
                onSetKeepScreenOn = viewModel::setKeepScreenOn,
                onSetAutoScrollSpeed = viewModel::setBibleAutoScrollSpeed,
                onSetAutoAdvanceChapter = viewModel::setBibleAutoAdvanceChapter,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) }
            )

            AppTab.PROGRAMS.name -> ProgramsScreen(
                ministryState = ministryState,
                savedProgramIds = uiState.preferences.savedProgramIds,
                listState = programsListState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onRefresh = onRefreshMinistry,
                onToggleSaveProgram = viewModel::toggleSavedProgram,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) }
            )

            else -> SettingsScreen(
                hymnCount = uiState.allHymns.size,
                favoriteCount = uiState.favoriteHymns.size,
                audioHymns = audioHymns,
                recentCount = uiState.recentHymns.size,
                preferences = uiState.preferences,
                listState = settingsListState,
                floatingBarBottomSpace = floatingBarBottomSpace,
                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                onOpenBible = { viewModel.selectTab(AppTab.BIBLE) },
                onOpenPrograms = { viewModel.selectTab(AppTab.PROGRAMS) },
                onOpenFavorites = viewModel::openFavorites,
                onOpenHymn = viewModel::openHymn,
                onSetThemeMode = viewModel::setThemeMode,
                onSetFontSize = viewModel::setFontSize,
                onSetKeepScreenOn = viewModel::setKeepScreenOn,
                onSetHighlightChorus = viewModel::setHighlightChorus,
                onSetCenterLyrics = viewModel::setCenterLyrics,
                onSetBibleLineSpacing = viewModel::setBibleLineSpacing,
                onSetBibleReaderTone = viewModel::setBibleReaderTone,
                onSetBibleParagraphMode = viewModel::setBibleParagraphMode,
                onSetBibleAutoAdvanceChapter = viewModel::setBibleAutoAdvanceChapter,
                onClearRecents = viewModel::clearRecents,
                onRestoreRecents = viewModel::restoreRecents,
                isSubmittingFeedback = ministryState.isSubmittingFeedback,
                onSubmitFeedback = onSubmitFeedback,
                updateState = updateState,
                onCheckForUpdates = { updateViewModel?.checkForUpdates(userInitiated = true) },
                onOpenUpdateDialog = { updateViewModel?.openPromptDialog() }
            )
        }
    }
}
