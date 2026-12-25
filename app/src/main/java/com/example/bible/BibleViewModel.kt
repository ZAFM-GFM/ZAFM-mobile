package com.example.bible

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserPreferencesRepository
import com.example.data.bible.BibleBookEntity
import com.example.data.bible.BibleBookmarkEntity
import com.example.data.bible.BibleCanonCatalog
import com.example.data.bible.BibleFavoriteEntity
import com.example.data.bible.BibleHistoryEntity
import com.example.data.bible.BibleRepository
import com.example.data.bible.BibleTestament
import com.example.data.bible.BibleTranslationEntity
import com.example.data.bible.BibleVerseEntity
import com.example.data.bible.BibleVerseWithMeta
import com.example.data.local.ZafmDatabase
import com.example.media.NetworkMonitor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BibleHubTab {
    BOOKS,
    SEARCH,
    SAVED
}

data class BibleSelection(
    val bookNumber: Int,
    val chapterNumber: Int
)

data class BibleUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val isOnline: Boolean = true,
    val translations: List<BibleTranslationEntity> = emptyList(),
    val activeTranslationCode: String = BibleCanonCatalog.TRANSLATION_EN_KJV,
    val selectedTestament: BibleTestament = BibleTestament.OLD,
    val activeHubTab: BibleHubTab = BibleHubTab.BOOKS,
    val books: List<BibleBookEntity> = emptyList(),
    val availableBookChapters: Set<Pair<Int, Int>> = emptySet(),
    val dailyVerse: BibleVerseWithMeta? = null,
    val activeSelection: BibleSelection? = null,
    val activeBook: BibleBookEntity? = null,
    val chapterVerses: List<BibleVerseWithMeta> = emptyList(),
    val availableChaptersForActiveBook: List<Int> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<BibleVerseWithMeta> = emptyList(),
    val bookmarks: List<BibleBookmarkEntity> = emptyList(),
    val favorites: List<BibleFavoriteEntity> = emptyList(),
    val history: List<BibleHistoryEntity> = emptyList(),
    val fontSizeSp: Float = 19f,
    val lineSpacing: Float = 1.6f,
    val showVerseNumbers: Boolean = true,
    val statusMessage: String? = null
) {
    val activeTranslation: BibleTranslationEntity?
        get() = translations.firstOrNull { it.code == activeTranslationCode }

    val isReaderOpen: Boolean
        get() = activeSelection != null && activeBook != null
}

@OptIn(ExperimentalCoroutinesApi::class)
class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = ZafmDatabase.getInstance(appContext)
    private val bibleRepository = BibleRepository(
        bibleDao = database.bibleDao(),
        datasetLoaders = BibleRepository.assetDatasetLoaders(appContext)
    )
    private val prefsRepository = UserPreferencesRepository(appContext)
    private val networkMonitor = NetworkMonitor(appContext)

    private val _isLoading = MutableStateFlow(true)
    private val _loadError = MutableStateFlow<String?>(null)
    private val _selectedTestament = MutableStateFlow(BibleTestament.OLD)
    private val _activeHubTab = MutableStateFlow(BibleHubTab.BOOKS)
    private val _activeSelection = MutableStateFlow<BibleSelection?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _dailyVerse = MutableStateFlow<BibleVerseWithMeta?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val translationCodeFlow = prefsRepository.preferences
        .map { it.bibleTranslationCode }
        .distinctUntilChanged()

    private val _booksBundle = combine(translationCodeFlow, _selectedTestament) { code, testament ->
        code to testament
    }.flatMapLatest { (code, testament) ->
        combine(
            bibleRepository.observeBooks(code, testament),
            bibleRepository.observeBooks(code, null),
            bibleRepository.observeAvailableBookChapters(code)
        ) { filteredBooks, allBooks, availablePairs ->
            BooksBundle(
                translationCode = code,
                testament = testament,
                filteredBooks = filteredBooks,
                allBooks = allBooks,
                availablePairs = availablePairs.map { it.bookNumber to it.chapterNumber }.toSet()
            )
        }
    }

    private val _savedBundle = translationCodeFlow.flatMapLatest { code ->
        combine(
            bibleRepository.observeBookmarks(code),
            bibleRepository.observeFavorites(code),
            bibleRepository.observeHistory(code)
        ) { bookmarks, favorites, history ->
            SavedBundle(bookmarks, favorites, history)
        }
    }

    private val _chapterVersesFlow = combine(
        translationCodeFlow,
        _activeSelection
    ) { code, sel ->
        code to sel
    }.flatMapLatest { (code, sel) ->
        if (sel == null) {
            flowOf(emptyList())
        } else {
            bibleRepository.observeChapterVerses(code, sel.bookNumber, sel.chapterNumber)
        }
    }

    private val _searchResultsFlow = combine(
        translationCodeFlow,
        _searchQuery
    ) { code, q ->
        code to q.trim()
    }.flatMapLatest { (code, q) ->
        if (q.isEmpty()) flowOf(emptyList())
        else bibleRepository.searchVerses(code, q)
    }

    private val _uiControlBundle = combine(
        _isLoading,
        _loadError,
        _activeHubTab,
        _activeSelection,
        _statusMessage
    ) { loading, error, tab, selection, msg ->
        UiControlBundle(loading, error, tab, selection, msg)
    }

    private val _textPrefsFlow = prefsRepository.preferences.map { prefs ->
        BibleTextPrefs(
            translationCode = prefs.bibleTranslationCode,
            fontSizeSp = prefs.bibleFontSizeSp,
            lineSpacing = prefs.bibleLineSpacing,
            showVerseNumbers = prefs.bibleShowVerseNumbers
        )
    }.distinctUntilChanged()

    private val _baseContent = combine(
        bibleRepository.observeTranslations(),
        _booksBundle,
        _savedBundle,
        _dailyVerse,
        networkMonitor.isOnline
    ) { translations, booksBundle, savedBundle, dailyVerse, isOnline ->
        BaseContentBundle(translations, booksBundle, savedBundle, dailyVerse, isOnline)
    }

    val uiState: StateFlow<BibleUiState> = combine(
        _baseContent,
        _uiControlBundle,
        _chapterVersesFlow,
        _searchResultsFlow,
        _textPrefsFlow
    ) { base, controls, chapterVersesRaw, searchResultsRaw, textPrefs ->
        val bookNameByNum = base.booksBundle.allBooks.associate { it.bookNumber to it.name }
        val bookmarkIds = base.savedBundle.bookmarks.map { it.verseId }.toSet()
        val favoriteIds = base.savedBundle.favorites.map { it.verseId }.toSet()

        val activeBook = controls.activeSelection?.let { sel ->
            base.booksBundle.allBooks.firstOrNull { it.bookNumber == sel.bookNumber }
        }
        val availableChaptersInActiveBook = controls.activeSelection?.let { sel ->
            base.booksBundle.availablePairs
                .filter { it.first == sel.bookNumber }
                .map { it.second }
                .sorted()
        } ?: emptyList()

        val mappedChapterVerses = chapterVersesRaw.map { v ->
            v.toMeta(bookNameByNum[v.bookNumber] ?: "Book ${v.bookNumber}", bookmarkIds, favoriteIds)
        }
        val mappedSearchResults = searchResultsRaw.map { v ->
            v.toMeta(bookNameByNum[v.bookNumber] ?: "Book ${v.bookNumber}", bookmarkIds, favoriteIds)
        }

        BibleUiState(
            isLoading = controls.isLoading,
            loadError = controls.loadError,
            isOnline = base.isOnline,
            translations = base.translations,
            activeTranslationCode = textPrefs.translationCode,
            selectedTestament = base.booksBundle.testament,
            activeHubTab = controls.activeHubTab,
            books = base.booksBundle.filteredBooks,
            availableBookChapters = base.booksBundle.availablePairs,
            dailyVerse = base.dailyVerse?.copy(
                isBookmarked = base.dailyVerse.id in bookmarkIds,
                isFavorite = base.dailyVerse.id in favoriteIds
            ),
            activeSelection = controls.activeSelection,
            activeBook = activeBook,
            chapterVerses = mappedChapterVerses,
            availableChaptersForActiveBook = availableChaptersInActiveBook,
            searchQuery = _searchQuery.value,
            searchResults = mappedSearchResults,
            bookmarks = base.savedBundle.bookmarks,
            favorites = base.savedBundle.favorites,
            history = base.savedBundle.history,
            fontSizeSp = textPrefs.fontSizeSp,
            lineSpacing = textPrefs.lineSpacing,
            showVerseNumbers = textPrefs.showVerseNumbers,
            statusMessage = controls.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BibleUiState()
    )

    init {
        seedAndLoad()
    }

    private fun seedAndLoad() {
        viewModelScope.launch {
            _isLoading.value = true
            _loadError.value = null
            runCatching {
                bibleRepository.ensureSeeded()
                val activeCode = translationCodeFlow.stateIn(viewModelScope).value
                _dailyVerse.value = bibleRepository.loadDailyVerse(activeCode)
            }.onFailure { err ->
                _loadError.value = err.localizedMessage ?: "Unable to load Bible datasets."
            }
            _isLoading.value = false
        }
    }

    fun retry() {
        seedAndLoad()
    }

    fun selectTranslation(code: String) {
        viewModelScope.launch {
            prefsRepository.setBibleTranslationCode(code)
            _dailyVerse.value = bibleRepository.loadDailyVerse(code)
            _statusMessage.value = if (code == BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI) {
                "Switched to Bhaibheri (Shona)"
            } else {
                "Switched to English (KJV)"
            }
        }
    }

    fun selectTestament(testament: BibleTestament) {
        _selectedTestament.value = testament
    }

    fun selectHubTab(tab: BibleHubTab) {
        _activeHubTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openChapter(bookNumber: Int, chapterNumber: Int) {
        val clamped = chapterNumber.coerceAtLeast(1)
        _activeSelection.value = BibleSelection(bookNumber, clamped)
        viewModelScope.launch {
            val code = uiState.value.activeTranslationCode
            val bookName = bibleRepository.getBook(code, bookNumber)?.name
                ?: BibleCanonCatalog.bookByNumber(bookNumber)?.let {
                    if (code == BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI) it.shonaName else it.englishName
                }
                ?: "Book $bookNumber"
            bibleRepository.recordChapterRead(code, bookNumber, bookName, clamped)
        }
    }

    fun closeReader() {
        _activeSelection.value = null
    }

    fun openPreviousChapter() {
        val sel = uiState.value.activeSelection ?: return
        if (sel.chapterNumber > 1) {
            openChapter(sel.bookNumber, sel.chapterNumber - 1)
        }
    }

    fun openNextChapter() {
        val sel = uiState.value.activeSelection ?: return
        val maxChap = uiState.value.activeBook?.chapterCount ?: sel.chapterNumber
        if (sel.chapterNumber < maxChap) {
            openChapter(sel.bookNumber, sel.chapterNumber + 1)
        }
    }

    fun openFirstAvailableChapter() {
        val firstPair = uiState.value.availableBookChapters.firstOrNull() ?: return
        openChapter(firstPair.first, firstPair.second)
    }

    fun toggleBookmark(verse: BibleVerseWithMeta, note: String = "") {
        viewModelScope.launch {
            val entity = BibleVerseEntity(
                id = verse.id,
                translationCode = verse.translationCode,
                bookNumber = verse.bookNumber,
                chapterNumber = verse.chapterNumber,
                verseNumber = verse.verseNumber,
                text = verse.text
            )
            val saved = bibleRepository.toggleBookmark(entity, verse.bookName, note)
            _statusMessage.value = if (saved) {
                "Bookmarked ${verse.reference}"
            } else {
                "Removed bookmark for ${verse.reference}"
            }
        }
    }

    fun removeBookmark(verseId: String) {
        viewModelScope.launch {
            bibleRepository.removeBookmark(verseId)
        }
    }

    fun toggleFavorite(verse: BibleVerseWithMeta) {
        viewModelScope.launch {
            val entity = BibleVerseEntity(
                id = verse.id,
                translationCode = verse.translationCode,
                bookNumber = verse.bookNumber,
                chapterNumber = verse.chapterNumber,
                verseNumber = verse.verseNumber,
                text = verse.text
            )
            val saved = bibleRepository.toggleFavorite(entity, verse.bookName)
            _statusMessage.value = if (saved) {
                "Saved ${verse.reference} to favourites"
            } else {
                "Removed ${verse.reference} from favourites"
            }
        }
    }

    fun removeFavorite(verseId: String) {
        viewModelScope.launch {
            bibleRepository.removeFavorite(verseId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            bibleRepository.clearHistory(uiState.value.activeTranslationCode)
            _statusMessage.value = "Reading history cleared"
        }
    }

    fun setFontSize(sp: Float) {
        viewModelScope.launch { prefsRepository.setBibleFontSize(sp) }
    }

    fun setLineSpacing(multiplier: Float) {
        viewModelScope.launch { prefsRepository.setBibleLineSpacing(multiplier) }
    }

    fun setShowVerseNumbers(show: Boolean) {
        viewModelScope.launch { prefsRepository.setBibleShowVerseNumbers(show) }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        networkMonitor.unregister()
        super.onCleared()
    }

    private fun BibleVerseEntity.toMeta(
        bookName: String,
        bookmarkIds: Set<String>,
        favoriteIds: Set<String>
    ) = BibleVerseWithMeta(
        id = id,
        translationCode = translationCode,
        bookNumber = bookNumber,
        bookName = bookName,
        chapterNumber = chapterNumber,
        verseNumber = verseNumber,
        text = text,
        isBookmarked = id in bookmarkIds,
        isFavorite = id in favoriteIds
    )

    private data class BooksBundle(
        val translationCode: String,
        val testament: BibleTestament,
        val filteredBooks: List<BibleBookEntity>,
        val allBooks: List<BibleBookEntity>,
        val availablePairs: Set<Pair<Int, Int>>
    )

    private data class SavedBundle(
        val bookmarks: List<BibleBookmarkEntity>,
        val favorites: List<BibleFavoriteEntity>,
        val history: List<BibleHistoryEntity>
    )

    private data class UiControlBundle(
        val isLoading: Boolean,
        val loadError: String?,
        val activeHubTab: BibleHubTab,
        val activeSelection: BibleSelection?,
        val statusMessage: String?
    )

    private data class BibleTextPrefs(
        val translationCode: String,
        val fontSizeSp: Float,
        val lineSpacing: Float,
        val showVerseNumbers: Boolean
    )

    private data class BaseContentBundle(
        val translations: List<BibleTranslationEntity>,
        val booksBundle: BooksBundle,
        val savedBundle: SavedBundle,
        val dailyVerse: BibleVerseWithMeta?,
        val isOnline: Boolean
    )
}
