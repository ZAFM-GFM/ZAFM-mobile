package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HymnRepository
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.local.HymnLocalRepository
import com.example.data.local.ZafmDatabase
import com.example.media.AudioDownloadResult
import com.example.media.HymnAudioDownloadManager
import com.example.media.HymnAudioState
import com.example.media.HymnMediaController
import com.example.media.NetworkMonitor
import com.example.model.AudioDownloadStatus
import com.example.model.Hymn
import com.example.model.SortMode
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class AppTab {
    HOME,
    HYMNS,
    BIBLE,
    PROGRAMS,
    FAVORITES,
    SETTINGS
}

data class HymnUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val allHymns: List<Hymn> = emptyList(),
    val displayedHymns: List<Hymn> = emptyList(),
    val favoriteHymns: List<Hymn> = emptyList(),
    val filteredFavoriteHymns: List<Hymn> = emptyList(),
    val recentHymns: List<Hymn> = emptyList(),
    val searchQuery: String = "",
    val favoritesSearchQuery: String = "",
    val selectedCategory: String = "All",
    val isBottomSearchVisible: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val selectedTab: AppTab = AppTab.HOME,
    val activeReaderHymnId: Int? = null,
    val showJumpDialog: Boolean = false,
    val jumpError: String? = null,
    val audioState: HymnAudioState = HymnAudioState(),
    val isOnline: Boolean = true,
    val downloadProgressByHymnId: Map<Int, Int> = emptyMap(),
    val audioMessage: String? = null
) {
    val activeReaderList: List<Hymn>
        get() = when {
            activeReaderHymnId == null -> emptyList()
            selectedTab == AppTab.FAVORITES && favoriteHymns.any { it.id == activeReaderHymnId } -> favoriteHymns
            else -> allHymns
        }
}

class HymnViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val assetRepository = HymnRepository(appContext)
    private val prefsRepository = UserPreferencesRepository(appContext)
    private val database = ZafmDatabase.getInstance(appContext)
    private val localRepository = HymnLocalRepository(
        hymnDao = database.hymnDao(),
        seedLoader = { assetRepository.loadHymns() },
        legacyFavoritesProvider = { prefsRepository.preferences.first().favoriteIds },
        legacyRecentsProvider = { prefsRepository.preferences.first().recentIds }
    )
    private val networkMonitor = NetworkMonitor(appContext)
    private val downloadManager = HymnAudioDownloadManager(
        audioDirectory = File(appContext.filesDir, "hymn_audio")
    )
    private val mediaController = HymnMediaController(
        context = appContext,
        scope = viewModelScope,
        downloadManager = downloadManager,
        onHymnPlayed = { hymnId ->
            viewModelScope.launch {
                localRepository.recordRecent(hymnId)
            }
        }
    )

    private val _isLoading = MutableStateFlow(true)
    private val _loadError = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _favoritesSearchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _isBottomSearchVisible = MutableStateFlow(false)
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    private val _activeReaderHymnId = MutableStateFlow<Int?>(null)
    private val _showJumpDialog = MutableStateFlow(false)
    private val _jumpError = MutableStateFlow<String?>(null)
    private val _audioMessage = MutableStateFlow<String?>(null)

    private val _roomBundle = combine(
        localRepository.observeAllHymns(SortMode.NUMERICAL),
        localRepository.observeFavorites(),
        localRepository.observeRecentlyPlayed(HymnLocalRepository.MAX_RECENTS)
    ) { all, favs, recents ->
        RoomHymnBundle(all = all, favorites = favs, recents = recents)
    }

    private val _filterState = combine(
        _isLoading,
        _searchQuery,
        _favoritesSearchQuery,
        _selectedCategory,
        _selectedTab
    ) { loading, query, favQuery, category, tab ->
        FilterState(loading, query, favQuery, category, tab)
    }

    private val _modalState = combine(
        _activeReaderHymnId,
        _showJumpDialog,
        _jumpError,
        _isBottomSearchVisible,
        _loadError
    ) { activeId, showJump, jumpErr, searchVis, loadErr ->
        ModalState(activeId, showJump, jumpErr, searchVis, loadErr)
    }

    private val _connectivityBundle = combine(
        mediaController.state,
        networkMonitor.isOnline,
        downloadManager.progressByHymnId,
        _audioMessage
    ) { audio, online, progress, msg ->
        ConnectivityBundle(audio, online, progress, msg)
    }

    val uiState: StateFlow<HymnUiState> = combine(
        _roomBundle,
        _filterState,
        prefsRepository.preferences,
        _modalState,
        _connectivityBundle
    ) { room, filters, prefs, modal, conn ->
        val sortedAll = when (prefs.sortMode) {
            SortMode.NUMERICAL -> room.all.sortedWith(compareBy({ it.pageNumber }, { it.id }))
            SortMode.ALPHABETICAL -> room.all.sortedBy { it.title.lowercase() }
        }

        val queryTrimmed = filters.searchQuery.trim().lowercase()
        val filtered = sortedAll.filter { hymn ->
            val matchesCategory = when {
                filters.selectedCategory == "All" -> true
                filters.selectedCategory.equals("Audio", ignoreCase = true) -> hymn.hasAudio
                else -> hymn.category.equals(filters.selectedCategory, ignoreCase = true)
            }
            val matchesQuery = queryTrimmed.isEmpty() ||
                hymn.searchableText.contains(queryTrimmed) ||
                "page ${hymn.pageNumber}".contains(queryTrimmed)
            matchesCategory && matchesQuery
        }

        val favorites = when (prefs.sortMode) {
            SortMode.NUMERICAL -> room.favorites.sortedWith(compareBy({ it.pageNumber }, { it.id }))
            SortMode.ALPHABETICAL -> room.favorites.sortedBy { it.title.lowercase() }
        }
        val favQueryTrimmed = filters.favoritesSearchQuery.trim().lowercase()
        val filteredFavorites = if (favQueryTrimmed.isEmpty()) {
            favorites
        } else {
            favorites.filter { hymn ->
                hymn.searchableText.contains(favQueryTrimmed) ||
                    "page ${hymn.pageNumber}".contains(favQueryTrimmed)
            }
        }

        val syncedPrefs = prefs.copy(
            favoriteIds = room.favorites.map { it.id }.toSet(),
            recentIds = room.recents.map { it.id }
        )

        HymnUiState(
            isLoading = filters.isLoading,
            loadError = modal.loadError,
            allHymns = sortedAll,
            displayedHymns = filtered,
            favoriteHymns = favorites,
            filteredFavoriteHymns = filteredFavorites,
            recentHymns = room.recents,
            searchQuery = filters.searchQuery,
            favoritesSearchQuery = filters.favoritesSearchQuery,
            selectedCategory = filters.selectedCategory,
            isBottomSearchVisible = modal.isBottomSearchVisible || filters.searchQuery.isNotEmpty(),
            preferences = syncedPrefs,
            selectedTab = filters.selectedTab,
            activeReaderHymnId = modal.activeReaderHymnId,
            showJumpDialog = modal.showJumpDialog,
            jumpError = modal.jumpError,
            audioState = conn.audioState,
            isOnline = conn.isOnline,
            downloadProgressByHymnId = conn.downloadProgressByHymnId,
            audioMessage = conn.audioMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HymnUiState()
    )

    init {
        seedDatabase()
    }

    private fun seedDatabase() {
        viewModelScope.launch {
            _isLoading.value = true
            _loadError.value = null
            runCatching { localRepository.ensureSeeded() }
                .onFailure { err ->
                    _loadError.value = err.localizedMessage ?: "Failed to load hymns"
                }
            _isLoading.value = false
        }
    }

    fun retryLoadHymns() {
        seedDatabase()
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFavoritesSearchQuery(query: String) {
        _favoritesSearchQuery.value = query
    }

    fun setBottomSearchVisible(visible: Boolean) {
        _isBottomSearchVisible.value = visible
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun clearHymnFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = "All"
        _isBottomSearchVisible.value = false
    }

    fun openRandomHymn() {
        val pool = uiState.value.allHymns
        if (pool.isNotEmpty()) {
            openHymn(pool.random().id)
        }
    }

    fun openAudioHymns() {
        _searchQuery.value = ""
        _selectedCategory.value = "Audio"
        _isBottomSearchVisible.value = false
        _selectedTab.value = AppTab.HYMNS
    }

    fun openAllHymns() {
        _searchQuery.value = ""
        _selectedCategory.value = "All"
        _isBottomSearchVisible.value = false
        _selectedTab.value = AppTab.HYMNS
    }

    fun openHymn(hymnId: Int) {
        _activeReaderHymnId.value = hymnId
        viewModelScope.launch {
            localRepository.recordRecent(hymnId)
        }
    }

    fun openActiveAudioHymn() {
        val activeId = uiState.value.audioState.activeHymnId ?: return
        openHymn(activeId)
    }

    /**
     * Closes the reader UI while letting active Media3 [com.example.media.HymnPlaybackService]
     * continue background playback with notification controls and mini player.
     */
    fun closeReader() {
        _activeReaderHymnId.value = null
    }

    fun onReaderPageChanged(hymnId: Int) {
        if (_activeReaderHymnId.value != hymnId) {
            _activeReaderHymnId.value = hymnId
            viewModelScope.launch {
                localRepository.recordRecent(hymnId)
            }
        }
    }

    fun toggleAudioPlayback(hymn: Hymn) {
        _audioMessage.value = null
        mediaController.togglePlayPause(
            hymn = hymn,
            queue = uiState.value.allHymns,
            isOnline = networkMonitor.isOnline.value
        )
    }

    fun toggleMiniPlayerPlayPause() {
        val activeId = uiState.value.audioState.activeHymnId ?: return
        val hymn = uiState.value.allHymns.firstOrNull { it.id == activeId } ?: return
        toggleAudioPlayback(hymn)
    }

    fun seekAudioTo(positionMs: Int) {
        mediaController.seekTo(positionMs)
        val activeId = uiState.value.audioState.activeHymnId
        if (activeId != null) {
            viewModelScope.launch {
                localRepository.updatePlaybackPosition(activeId, positionMs)
            }
        }
    }

    fun skipAudioBy(deltaMs: Int) {
        mediaController.skipBy(deltaMs)
    }

    fun skipAudioToNext() {
        mediaController.skipToNext()
    }

    fun skipAudioToPrevious() {
        mediaController.skipToPrevious()
    }

    fun pauseAudio() {
        mediaController.pause()
    }

    fun stopAudio() {
        mediaController.stop()
    }

    fun downloadHymnAudio(hymn: Hymn) {
        viewModelScope.launch {
            _audioMessage.value = null
            when (
                val result = downloadManager.downloadHymnAudio(
                    hymn = hymn,
                    isOnline = networkMonitor.isOnline.value,
                    onStatusChanged = { status, path ->
                        localRepository.updateAudioDownload(hymn.id, status, path)
                    }
                )
            ) {
                is AudioDownloadResult.Success -> {
                    _audioMessage.value = "Saved \"${hymn.title}\" for offline playback."
                }
                AudioDownloadResult.AlreadyBundled -> {
                    _audioMessage.value = "\"${hymn.title}\" is already bundled for offline playback."
                }
                AudioDownloadResult.Offline -> {
                    _audioMessage.value = "You're offline. Connect to download this recording."
                }
                is AudioDownloadResult.Error -> {
                    _audioMessage.value = result.message
                }
            }
        }
    }

    fun removeDownloadedAudio(hymn: Hymn) {
        viewModelScope.launch {
            val activeId = uiState.value.audioState.activeHymnId
            if (activeId == hymn.id && !hymn.isBundledAudio) {
                mediaController.stop()
            }
            val removed = downloadManager.deleteOfflineAudio(
                hymn = hymn,
                onStatusChanged = { status, path ->
                    localRepository.updateAudioDownload(hymn.id, status, path)
                }
            )
            if (removed) {
                _audioMessage.value = "Removed offline download for \"${hymn.title}\"."
            }
        }
    }

    fun clearAudioMessage() {
        _audioMessage.value = null
    }

    override fun onCleared() {
        mediaController.releaseControllerBinding()
        networkMonitor.unregister()
        super.onCleared()
    }

    fun openJumpDialog() {
        _jumpError.value = null
        _showJumpDialog.value = true
    }

    fun dismissJumpDialog() {
        _jumpError.value = null
        _showJumpDialog.value = false
    }

    fun jumpToPageNumber(rawInput: String) {
        val page = rawInput.trim().toIntOrNull()
        if (page == null || page !in 1..49) {
            _jumpError.value = "Enter a page from 1 to 49"
            return
        }
        val match = uiState.value.allHymns.firstOrNull { it.pageNumber == page }
        if (match != null) {
            _showJumpDialog.value = false
            _jumpError.value = null
            openHymn(match.id)
        } else {
            _jumpError.value = "Page $page was not found"
        }
    }

    fun toggleFavorite(hymnId: Int) {
        viewModelScope.launch {
            localRepository.toggleFavorite(hymnId)
        }
    }

    fun setSortMode(mode: SortMode) {
        viewModelScope.launch {
            prefsRepository.setSortMode(mode)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun setFontSize(sp: Float) {
        viewModelScope.launch {
            prefsRepository.setFontSize(sp)
        }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setKeepScreenOn(enabled)
        }
    }

    fun setHighlightChorus(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setHighlightChorus(enabled)
        }
    }

    fun setCenterLyrics(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setCenterLyrics(enabled)
        }
    }

    fun clearRecents() {
        viewModelScope.launch {
            localRepository.clearRecents()
        }
    }

    fun restoreRecents(ids: List<Int>) {
        viewModelScope.launch {
            localRepository.restoreRecents(ids)
        }
    }

    fun markQuickActionsTipSeen() {
        viewModelScope.launch {
            prefsRepository.markQuickActionsTipSeen()
        }
    }

    private data class RoomHymnBundle(
        val all: List<Hymn>,
        val favorites: List<Hymn>,
        val recents: List<Hymn>
    )

    private data class FilterState(
        val isLoading: Boolean,
        val searchQuery: String,
        val favoritesSearchQuery: String,
        val selectedCategory: String,
        val selectedTab: AppTab
    )

    private data class ModalState(
        val activeReaderHymnId: Int?,
        val showJumpDialog: Boolean,
        val jumpError: String?,
        val isBottomSearchVisible: Boolean,
        val loadError: String?
    )

    private data class ConnectivityBundle(
        val audioState: HymnAudioState,
        val isOnline: Boolean,
        val downloadProgressByHymnId: Map<Int, Int>,
        val audioMessage: String?
    )
}
