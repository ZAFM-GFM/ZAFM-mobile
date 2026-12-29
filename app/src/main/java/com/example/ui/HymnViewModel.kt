package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HymnAudioPlayer
import com.example.audio.HymnAudioState
import com.example.data.HymnRepository
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.model.Hymn
import com.example.model.SortMode
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    HYMNS,
    BIBLE,
    PROGRAMS,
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
    val showFavorites: Boolean = false,
    val activeReaderHymnId: Int? = null,
    val showJumpDialog: Boolean = false,
    val jumpError: String? = null,
    val audioState: HymnAudioState = HymnAudioState()
) {
    val activeReaderList: List<Hymn>
        get() = when {
            activeReaderHymnId == null -> emptyList()
            showFavorites && favoriteHymns.any { it.id == activeReaderHymnId } -> favoriteHymns
            else -> allHymns
        }
}

class HymnViewModel(application: Application) : AndroidViewModel(application) {

    private val hymnRepository = HymnRepository(application.applicationContext)
    private val prefsRepository = UserPreferencesRepository(application.applicationContext)
    private val audioPlayer = HymnAudioPlayer(application.applicationContext, viewModelScope)

    private val _hymns = MutableStateFlow<List<Hymn>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _loadError = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _favoritesSearchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _isBottomSearchVisible = MutableStateFlow(false)
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    private val _showFavorites = MutableStateFlow(false)
    private val _activeReaderHymnId = MutableStateFlow<Int?>(null)
    private val _showJumpDialog = MutableStateFlow(false)
    private val _jumpError = MutableStateFlow<String?>(null)

    private val _localState = combine(
        _isLoading,
        _hymns,
        _searchQuery,
        _selectedCategory,
        _selectedTab
    ) { loading, hymns, query, category, tab ->
        LocalFilterState(loading, hymns, query, category, tab)
    }

    private val _extraFilterState = combine(
        _loadError,
        _favoritesSearchQuery
    ) { loadErr, favQuery ->
        ExtraFilterState(loadErr, favQuery)
    }

    private val _modalState = combine(
        _activeReaderHymnId,
        _showJumpDialog,
        _jumpError,
        _isBottomSearchVisible,
        _showFavorites
    ) { activeId, showJump, jumpErr, searchVis, showFavs ->
        ModalState(activeId, showJump, jumpErr, searchVis, showFavs)
    }

    val uiState: StateFlow<HymnUiState> = combine(
        _localState,
        _extraFilterState,
        prefsRepository.preferences,
        _modalState,
        audioPlayer.state
    ) { local, extra, prefs, modal, audioState ->
        val sortedAll = when (prefs.sortMode) {
            SortMode.NUMERICAL -> local.hymns.sortedWith(compareBy({ it.pageNumber }, { it.id }))
            SortMode.ALPHABETICAL -> local.hymns.sortedBy { it.title.lowercase() }
        }

        val queryTrimmed = local.searchQuery.trim().lowercase()
        val filtered = sortedAll.filter { hymn ->
            val matchesCategory = when {
                local.selectedCategory == "All" -> true
                local.selectedCategory.equals("Audio", ignoreCase = true) -> hymn.hasAudio
                else -> hymn.category.equals(local.selectedCategory, ignoreCase = true)
            }
            val matchesQuery = queryTrimmed.isEmpty() ||
                hymn.searchableText.contains(queryTrimmed) ||
                "page ${hymn.pageNumber}".contains(queryTrimmed)
            matchesCategory && matchesQuery
        }

        val favorites = sortedAll.filter { it.id in prefs.favoriteIds }
        val favQueryTrimmed = extra.favoritesSearchQuery.trim().lowercase()
        val filteredFavorites = if (favQueryTrimmed.isEmpty()) {
            favorites
        } else {
            favorites.filter { hymn ->
                hymn.searchableText.contains(favQueryTrimmed) ||
                    "page ${hymn.pageNumber}".contains(favQueryTrimmed)
            }
        }
        val hymnById = local.hymns.associateBy { it.id }
        val recents = prefs.recentIds.mapNotNull { hymnById[it] }

        HymnUiState(
            isLoading = local.isLoading,
            loadError = extra.loadError,
            allHymns = sortedAll,
            displayedHymns = filtered,
            favoriteHymns = favorites,
            filteredFavoriteHymns = filteredFavorites,
            recentHymns = recents,
            searchQuery = local.searchQuery,
            favoritesSearchQuery = extra.favoritesSearchQuery,
            selectedCategory = local.selectedCategory,
            isBottomSearchVisible = modal.isBottomSearchVisible || local.searchQuery.isNotEmpty(),
            preferences = prefs,
            selectedTab = local.selectedTab,
            showFavorites = modal.showFavorites,
            activeReaderHymnId = modal.activeReaderHymnId,
            showJumpDialog = modal.showJumpDialog,
            jumpError = modal.jumpError,
            audioState = audioState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HymnUiState()
    )

    init {
        loadHymnsInternal()
    }

    private fun loadHymnsInternal() {
        viewModelScope.launch {
            _isLoading.value = true
            _loadError.value = null
            runCatching { hymnRepository.loadHymns() }
                .onSuccess { loaded ->
                    _hymns.value = loaded
                    audioPlayer.setAudioLibrary(loaded)
                }
                .onFailure { err ->
                    _loadError.value = err.localizedMessage ?: "Failed to load hymns"
                }
            _isLoading.value = false
        }
    }

    fun retryLoadHymns() {
        loadHymnsInternal()
    }

    fun selectTab(tab: AppTab) {
        _showFavorites.value = false
        _selectedTab.value = tab
    }

    fun openFavorites() {
        _showFavorites.value = true
    }

    fun closeFavorites() {
        _showFavorites.value = false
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
        val pool = _hymns.value
        if (pool.isNotEmpty()) {
            openHymn(pool.random().id)
        }
    }

    fun openAudioHymns() {
        _showFavorites.value = false
        _searchQuery.value = ""
        _selectedCategory.value = "Audio"
        _isBottomSearchVisible.value = false
        _selectedTab.value = AppTab.HYMNS
    }

    fun openAllHymns() {
        _showFavorites.value = false
        _searchQuery.value = ""
        _selectedCategory.value = "All"
        _isBottomSearchVisible.value = false
        _selectedTab.value = AppTab.HYMNS
    }

    fun openHymn(hymnId: Int) {
        _activeReaderHymnId.value = hymnId
        viewModelScope.launch {
            prefsRepository.recordRecent(hymnId)
        }
    }

    fun closeReader() {
        _activeReaderHymnId.value = null
    }

    fun onReaderPageChanged(hymnId: Int) {
        if (_activeReaderHymnId.value != hymnId) {
            _activeReaderHymnId.value = hymnId
            viewModelScope.launch {
                prefsRepository.recordRecent(hymnId)
            }
        }
    }

    fun openActiveAudioHymn() {
        val activeId = audioPlayer.state.value.activeHymnId ?: return
        openHymn(activeId)
    }

    fun toggleAudioPlayback(hymn: Hymn) {
        audioPlayer.togglePlayPause(hymn)
    }

    fun toggleActiveAudioPlayback() {
        val activeId = audioPlayer.state.value.activeHymnId ?: return
        val hymn = _hymns.value.firstOrNull { it.id == activeId } ?: return
        audioPlayer.togglePlayPause(hymn)
    }

    fun seekAudioTo(positionMs: Int) {
        audioPlayer.seekTo(positionMs)
    }

    fun skipAudioBy(deltaMs: Int) {
        audioPlayer.skipBy(deltaMs)
    }

    fun skipAudioNext() {
        audioPlayer.skipToNext()
    }

    fun skipAudioPrevious() {
        audioPlayer.skipToPrevious()
    }

    fun pauseAudio() {
        audioPlayer.pause()
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    override fun onCleared() {
        audioPlayer.release()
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
        val match = _hymns.value.firstOrNull { it.pageNumber == page }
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
            prefsRepository.toggleFavorite(hymnId)
        }
    }

    fun toggleBibleBookmark(bookmarkKey: String) {
        viewModelScope.launch {
            prefsRepository.toggleBibleBookmark(bookmarkKey)
        }
    }

    fun saveBibleLastRead(bookNumber: Int, chapter: Int, translationCode: String) {
        viewModelScope.launch {
            prefsRepository.saveBibleLastRead(bookNumber, chapter, translationCode)
        }
    }

    fun setBibleLineSpacing(multiplier: Float) {
        viewModelScope.launch {
            prefsRepository.setBibleLineSpacing(multiplier)
        }
    }

    fun setBibleReaderTone(tone: String) {
        viewModelScope.launch {
            prefsRepository.setBibleReaderTone(tone)
        }
    }

    fun setBibleAutoScrollSpeed(speed: Float) {
        viewModelScope.launch {
            prefsRepository.setBibleAutoScrollSpeed(speed)
        }
    }

    fun setBibleAutoAdvanceChapter(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setBibleAutoAdvanceChapter(enabled)
        }
    }

    fun setBibleParagraphMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setBibleParagraphMode(enabled)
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
            prefsRepository.clearRecents()
        }
    }

    fun restoreRecents(ids: List<Int>) {
        viewModelScope.launch {
            prefsRepository.restoreRecents(ids)
        }
    }

    fun markQuickActionsTipSeen() {
        viewModelScope.launch {
            prefsRepository.markQuickActionsTipSeen()
        }
    }

    fun toggleSavedProgram(programId: String) {
        viewModelScope.launch {
            prefsRepository.toggleSavedProgram(programId)
        }
    }

    fun saveHymnNote(hymnId: Int, note: String) {
        viewModelScope.launch {
            prefsRepository.saveHymnNote(hymnId, note)
        }
    }

    private data class LocalFilterState(
        val isLoading: Boolean,
        val hymns: List<Hymn>,
        val searchQuery: String,
        val selectedCategory: String,
        val selectedTab: AppTab
    )

    private data class ExtraFilterState(
        val loadError: String?,
        val favoritesSearchQuery: String
    )

    private data class ModalState(
        val activeReaderHymnId: Int?,
        val showJumpDialog: Boolean,
        val jumpError: String?,
        val isBottomSearchVisible: Boolean,
        val showFavorites: Boolean
    )
}
