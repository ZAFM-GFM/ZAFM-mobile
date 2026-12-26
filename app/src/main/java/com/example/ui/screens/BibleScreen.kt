package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.R
import com.example.data.BibleBook
import com.example.data.BibleBookmarkEntry
import com.example.data.BibleRepository
import com.example.data.BibleSearchResult
import com.example.data.BibleTranslation
import com.example.data.BibleTranslationCatalog
import com.example.data.BibleVerse
import com.example.data.UserPreferences
import com.example.ui.components.EditorialBadgePill
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.EditorialSegmentedTabs
import com.example.ui.components.EditorialSubScreenHeader
import com.example.ui.components.WorshipSticker
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class BibleSection {
    BOOKS,
    SAVED,
    GUIDE
}

private enum class TestamentFilter(val labelRes: Int) {
    ALL(R.string.bible_all_books),
    OLD(R.string.bible_ot),
    NEW(R.string.bible_nt)
}

private data class ReadingGuideEntry(
    val theme: String,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val subtitle: String
)

private val READING_GUIDE_ENTRIES = listOf(
    ReadingGuideEntry("Peace", 19, 23, 1, "The LORD is my shepherd"),
    ReadingGuideEntry("Faith", 42, 1, 37, "Nothing shall be impossible"),
    ReadingGuideEntry("Prayer", 40, 6, 9, "The Lord's Prayer"),
    ReadingGuideEntry("Trust", 20, 3, 5, "Lean not unto thine own understanding"),
    ReadingGuideEntry("Love", 43, 3, 16, "For God so loved the world"),
    ReadingGuideEntry("Praise", 51, 3, 16, "Psalms, hymns & spiritual songs"),
    ReadingGuideEntry("Comfort", 45, 8, 28, "All things work together for good"),
    ReadingGuideEntry("Strength", 23, 40, 31, "Renew their strength"),
    ReadingGuideEntry("Beginnings", 1, 1, 1, "In the beginning God created"),
    ReadingGuideEntry("Hope", 66, 21, 4, "No more tears or pain")
)

private data class DailyVerseTarget(val bookNumber: Int, val chapter: Int, val verse: Int)

private val DAILY_VERSE_ROTATION = listOf(
    DailyVerseTarget(42, 1, 37),
    DailyVerseTarget(19, 23, 1),
    DailyVerseTarget(20, 3, 5),
    DailyVerseTarget(43, 3, 16),
    DailyVerseTarget(50, 4, 13),
    DailyVerseTarget(45, 8, 28),
    DailyVerseTarget(23, 40, 31),
    DailyVerseTarget(40, 6, 9)
)

@Composable
fun BibleScreen(
    listState: LazyListState,
    preferences: UserPreferences,
    floatingBarBottomSpace: Boolean,
    isFullScreen: Boolean,
    onFullScreenChange: (Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSaveLastRead: (Int, Int, String) -> Unit,
    onSetLineSpacing: (Float) -> Unit,
    onSetReaderTone: (String) -> Unit,
    onSetParagraphMode: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetAutoScrollSpeed: (Float) -> Unit,
    onSetAutoAdvanceChapter: (Boolean) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val gold = NeuTheme.colors.goldHighlight
    val catalog = remember(context) { BibleTranslationCatalog(context.applicationContext) }
    val repository = remember(context, catalog) { BibleRepository(context.applicationContext, catalog) }
    val snackbarHostState = remember { SnackbarHostState() }
    val bookmarkedKeys = preferences.bibleBookmarkKeys

    var downloadedTranslations by remember { mutableStateOf<List<BibleTranslation>>(emptyList()) }
    val availableTranslations = remember(downloadedTranslations) {
        BibleTranslation.BUNDLED + downloadedTranslations
    }
    var selectedTranslation by remember {
        mutableStateOf(
            BibleTranslation.BUNDLED.firstOrNull { it.code == preferences.bibleLastTranslation }
                ?: BibleTranslation.ENGLISH
        )
    }

    var remoteCatalog by remember { mutableStateOf<List<BibleTranslation>>(emptyList()) }
    var isCatalogLoading by remember { mutableStateOf(false) }
    var catalogError by remember { mutableStateOf<String?>(null) }
    val activeDownloads = remember { mutableStateMapOf<String, TranslationDownloadProgress>() }
    val downloadJobs = remember { mutableMapOf<String, Job>() }
    var showDownloadsSheet by remember { mutableStateOf(false) }

    val refreshCatalog: () -> Unit = {
        if (!isCatalogLoading) {
            scope.launch {
                isCatalogLoading = true
                catalogError = null
                val result = catalog.fetchRemoteCatalog()
                if (result.isSuccess) {
                    remoteCatalog = result.translations
                    catalogError = null
                } else {
                    catalogError = result.errorMessage ?: "Unable to reach Bible catalog."
                }
                isCatalogLoading = false
            }
        }
    }

    val startDownload: (BibleTranslation) -> Unit = { item ->
        if (!activeDownloads.containsKey(item.code)) {
            activeDownloads[item.code] = TranslationDownloadProgress(0.05f, "Connecting…")
            val job = scope.launch {
                try {
                    val outcome = catalog.downloadTranslation(item) { progress, status ->
                        scope.launch {
                            if (activeDownloads.containsKey(item.code)) {
                                activeDownloads[item.code] = TranslationDownloadProgress(progress, status)
                            }
                        }
                    }
                    outcome.onSuccess { saved ->
                        downloadedTranslations = (downloadedTranslations.filterNot { it.code == saved.code } + saved)
                            .sortedBy { it.languageName.lowercase() }
                        snackbarHostState.showSnackbar("${saved.shortLabel} saved offline")
                    }.onFailure { err ->
                        if (err !is CancellationException) {
                            snackbarHostState.showSnackbar(err.localizedMessage ?: "Download failed")
                        }
                    }
                } finally {
                    activeDownloads.remove(item.code)
                    downloadJobs.remove(item.code)
                }
            }
            downloadJobs[item.code] = job
        }
    }

    val cancelDownload: (String) -> Unit = { code ->
        downloadJobs.remove(code)?.cancel()
        activeDownloads.remove(code)
    }

    val deleteTranslation: (BibleTranslation) -> Unit = { item ->
        scope.launch {
            catalog.deleteDownloadedTranslation(item.code)
            repository.evictTranslationCache(item.code)
            downloadedTranslations = downloadedTranslations.filterNot { it.code == item.code }
            if (selectedTranslation.code == item.code) {
                selectedTranslation = BibleTranslation.ENGLISH
            }
            snackbarHostState.showSnackbar("${item.shortLabel} removed from device")
        }
    }

    var books by remember { mutableStateOf<List<BibleBook>>(emptyList()) }
    var booksLoading by remember { mutableStateOf(true) }
    var booksError by remember { mutableStateOf<String?>(null) }

    var section by remember { mutableStateOf(BibleSection.BOOKS) }
    var testamentFilter by remember { mutableStateOf(TestamentFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<BibleSearchResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    var savedEntries by remember { mutableStateOf<List<BibleBookmarkEntry>>(emptyList()) }
    var vodText by remember { mutableStateOf<BibleVerse?>(null) }

    // Navigation inside Bible: Books -> Chapter Picker -> Chapter Reader
    var pickerBook by remember { mutableStateOf<BibleBook?>(null) }
    var readingBook by remember { mutableStateOf<BibleBook?>(null) }
    var readingChapter by remember { mutableIntStateOf(1) }
    var highlightVerse by remember { mutableStateOf<Int?>(null) }
    var chapterVerses by remember { mutableStateOf<List<BibleVerse>>(emptyList()) }
    var chapterLoading by remember { mutableStateOf(false) }
    var chapterError by remember { mutableStateOf<String?>(null) }
    val readerListState = rememberLazyListState()

    val vodTarget = remember {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DAILY_VERSE_ROTATION[day % DAILY_VERSE_ROTATION.size]
    }
    val vodBook = remember(books, vodTarget) { books.firstOrNull { it.number == vodTarget.bookNumber } }

    // Load 66-book catalog and previously downloaded offline translations once
    LaunchedEffect(Unit) {
        val saved = catalog.loadDownloadedTranslations()
        downloadedTranslations = saved
        val merged = BibleTranslation.BUNDLED + saved
        merged.firstOrNull { it.code == preferences.bibleLastTranslation }?.let {
            selectedTranslation = it
        }
        booksLoading = true
        booksError = null
        runCatching { repository.loadBooks() }
            .onSuccess { books = it }
            .onFailure { booksError = it.localizedMessage ?: "Failed to load Bible index" }
        booksLoading = false
    }

    LaunchedEffect(showDownloadsSheet) {
        if (showDownloadsSheet && remoteCatalog.isEmpty() && !isCatalogLoading) {
            refreshCatalog()
        }
    }

    // Load Verse of the Day for active translation
    LaunchedEffect(selectedTranslation, books) {
        if (books.isEmpty()) return@LaunchedEffect
        vodText = runCatching {
            repository.loadVerse(selectedTranslation, vodTarget.bookNumber, vodTarget.chapter, vodTarget.verse)
        }.getOrNull()
    }

    // Resolve saved bookmarks when viewing Saved or changing translation/bookmarks
    LaunchedEffect(selectedTranslation, bookmarkedKeys, section, books, availableTranslations) {
        if (books.isEmpty() || section != BibleSection.SAVED) return@LaunchedEffect
        savedEntries = runCatching {
            repository.resolveBookmarks(selectedTranslation, bookmarkedKeys, availableTranslations)
        }.getOrDefault(emptyList())
    }

    // Debounced full-Bible search across all 66 books
    LaunchedEffect(selectedTranslation, searchQuery, books) {
        val q = searchQuery.trim()
        if (q.length < 2 || books.isEmpty()) {
            searchResults = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(220)
        searchResults = runCatching {
            repository.search(selectedTranslation, q, maxResults = 60)
        }.getOrDefault(emptyList())
        isSearching = false
    }

    // Persist last-read position whenever user opens or turns a chapter
    LaunchedEffect(selectedTranslation, readingBook?.number, readingChapter) {
        val book = readingBook ?: return@LaunchedEffect
        onSaveLastRead(book.number, readingChapter, selectedTranslation.code)
    }

    // Load active chapter verses
    var retryTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(selectedTranslation, readingBook?.number, readingChapter, retryTick) {
        val book = readingBook ?: return@LaunchedEffect
        chapterLoading = true
        chapterError = null
        runCatching { repository.loadChapter(selectedTranslation, book.number, readingChapter) }
            .onSuccess { loaded ->
                chapterVerses = loaded
                val targetIdx = highlightVerse?.let { hv ->
                    loaded.indexOfFirst { it.verse == hv }.takeIf { it >= 0 }?.plus(
                        if (preferences.bibleParagraphMode) 0 else 1
                    )
                } ?: 0
                readerListState.scrollToItem(targetIdx)
            }
            .onFailure { err ->
                chapterError = err.localizedMessage ?: "Unable to load chapter"
            }
        chapterLoading = false
    }

    val openChapter: (BibleBook, Int, Int?) -> Unit = { book, chapter, targetVerse ->
        pickerBook = null
        readingBook = book
        readingChapter = chapter.coerceIn(1, book.chapterCountFor(selectedTranslation))
        highlightVerse = targetVerse
    }

    val navigateChapterDelta: (Int) -> Unit = { delta ->
        val current = readingBook
        if (current != null) {
            val maxCh = current.chapterCountFor(selectedTranslation)
            val nextCh = readingChapter + delta
            highlightVerse = null
            when {
                nextCh in 1..maxCh -> readingChapter = nextCh
                nextCh > maxCh && current.number < 66 -> {
                    val nextBook = books.firstOrNull { it.number == current.number + 1 }
                    if (nextBook != null) {
                        readingBook = nextBook
                        readingChapter = 1
                    }
                }
                nextCh < 1 && current.number > 1 -> {
                    val prevBook = books.firstOrNull { it.number == current.number - 1 }
                    if (prevBook != null) {
                        readingBook = prevBook
                        readingChapter = prevBook.chapterCountFor(selectedTranslation)
                    }
                }
            }
        }
    }

    BackHandler(enabled = readingBook != null && !isFullScreen) {
        onFullScreenChange(false)
        readingBook = null
    }
    BackHandler(enabled = readingBook == null && pickerBook != null) { pickerBook = null }
    BackHandler(enabled = readingBook == null && pickerBook == null && section != BibleSection.BOOKS) {
        section = BibleSection.BOOKS
    }
    BackHandler(enabled = readingBook == null && pickerBook == null && section == BibleSection.BOOKS, onBack = onBackToHome)

    val viewMode = when {
        readingBook != null -> "READER"
        pickerBook != null -> "PICKER"
        else -> "HOME"
    }

    val filteredBooks = remember(books, testamentFilter, searchQuery) {
        val byTestament = when (testamentFilter) {
            TestamentFilter.ALL -> books
            TestamentFilter.OLD -> books.filter { it.isOldTestament }
            TestamentFilter.NEW -> books.filter { !it.isOldTestament }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byTestament
        else byTestament.filter {
            it.englishName.lowercase().contains(q) ||
                it.shonaName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeuTheme.colors.surface)
    ) {
        AnimatedContent(
            targetState = viewMode,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "bible_view_mode"
        ) { mode ->
            when (mode) {
                "READER" -> {
                    val book = readingBook ?: return@AnimatedContent
                    val maxCh = book.chapterCountFor(selectedTranslation)
                    val canPrev = readingChapter > 1 || book.number > 1
                    val canNext = readingChapter < maxCh || book.number < 66
                    val nextLabel = when {
                        readingChapter < maxCh -> "${book.code} ${readingChapter + 1}"
                        book.number < 66 -> books.firstOrNull { it.number == book.number + 1 }?.let { "${it.code} 1" }
                        else -> null
                    }
                    BibleChapterReaderView(
                        translation = selectedTranslation,
                        availableTranslations = availableTranslations,
                        allBooks = books,
                        book = book,
                        chapter = readingChapter,
                        verses = chapterVerses,
                        isLoading = chapterLoading,
                        loadError = chapterError,
                        highlightVerse = highlightVerse,
                        listState = readerListState,
                        fontSizeSp = preferences.fontSizeSp,
                        lineSpacingMultiplier = preferences.bibleLineSpacing,
                        readerToneKey = preferences.bibleReaderTone,
                        paragraphMode = preferences.bibleParagraphMode,
                        keepScreenOn = preferences.keepScreenOn,
                        autoScrollSpeed = preferences.bibleAutoScrollSpeed,
                        autoAdvanceChapter = preferences.bibleAutoAdvanceChapter,
                        bookmarkedKeys = bookmarkedKeys,
                        floatingBarBottomSpace = floatingBarBottomSpace,
                        canGoPrev = canPrev,
                        canGoNext = canNext,
                        nextChapterLabel = nextLabel,
                        isFullScreen = isFullScreen,
                        onFullScreenChange = onFullScreenChange,
                        onBack = {
                            onFullScreenChange(false)
                            readingBook = null
                        },
                        onSwitchTranslation = { nextTr ->
                            selectedTranslation = nextTr
                            readingChapter = readingChapter.coerceIn(1, book.chapterCountFor(nextTr))
                        },
                        onOpenDownloads = { showDownloadsSheet = true },
                        onJumpToPassage = { targetBook, targetCh, targetVerse ->
                            openChapter(targetBook, targetCh, targetVerse)
                        },
                        onPrevChapter = { navigateChapterDelta(-1) },
                        onNextChapter = { navigateChapterDelta(1) },
                        onRetry = { retryTick++ },
                        onSetFontSize = onSetFontSize,
                        onSetLineSpacing = onSetLineSpacing,
                        onSetReaderTone = onSetReaderTone,
                        onSetParagraphMode = onSetParagraphMode,
                        onSetKeepScreenOn = onSetKeepScreenOn,
                        onSetAutoScrollSpeed = onSetAutoScrollSpeed,
                        onSetAutoAdvanceChapter = onSetAutoAdvanceChapter,
                        onToggleBookmark = onToggleBookmark
                    )
                }

                "PICKER" -> {
                    val book = pickerBook ?: return@AnimatedContent
                    BibleChapterPickerView(
                        translation = selectedTranslation,
                        book = book,
                        floatingBarBottomSpace = floatingBarBottomSpace,
                        onBack = { pickerBook = null },
                        onSelectChapter = { ch -> openChapter(book, ch, null) }
                    )
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Fixed sanctuary editorial header — stays pinned while scrolling
                        EditorialSubScreenHeader(
                            eyebrow = stringResource(R.string.app_name),
                            title = stringResource(R.string.bible_title),
                            subtitle = when (selectedTranslation.code) {
                                BibleTranslation.ENGLISH.code -> stringResource(R.string.bible_subtitle_en)
                                BibleTranslation.SHONA.code -> stringResource(R.string.bible_subtitle_sn)
                                else -> "${selectedTranslation.languageName} · ${selectedTranslation.numberOfBooks} books · Offline"
                            },
                            onBack = onBackToHome,
                            backTestTag = "bible_back_home_button",
                            trailing = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    EditorialBadgePill(
                                        text = "${selectedTranslation.numberOfBooks} Books",
                                        goldTone = true
                                    )
                                    EditorialIconButton(
                                        icon = Icons.Filled.CloudDownload,
                                        contentDescription = stringResource(R.string.bible_downloads_title),
                                        onClick = {
                                            haptics.lightTap()
                                            showDownloadsSheet = true
                                        },
                                        modifier = Modifier.testTag("bible_open_downloads_header_button")
                                    )
                                }
                            },
                            belowBar = {
                                if (availableTranslations.size <= 2) {
                                    EditorialSegmentedTabs(
                                        items = availableTranslations,
                                        selectedItem = selectedTranslation,
                                        labelFor = { it.shortLabel },
                                        testTagFor = { "bible_lang_${it.code}" },
                                        onSelect = { tr ->
                                            haptics.lightTap()
                                            selectedTranslation = tr
                                            pickerBook = null
                                            readingBook = null
                                        },
                                        modifier = Modifier.padding(horizontal = 18.dp)
                                    )
                                } else {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 18.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(availableTranslations, key = { it.code }) { tr ->
                                            val isActive = tr.code == selectedTranslation.code
                                            val chipInteraction = remember { MutableInteractionSource() }
                                            Box(
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .neuPressScale(chipInteraction)
                                                    .then(
                                                        if (isActive) {
                                                            Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(
                                                                    Brush.horizontalGradient(
                                                                        listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                                                                    )
                                                                )
                                                                .border(
                                                                    0.8.dp,
                                                                    gold.copy(alpha = 0.55f),
                                                                    RoundedCornerShape(14.dp)
                                                                )
                                                        } else {
                                                            Modifier
                                                                .neumorphicRaised(cornerRadius = 14.dp, offset = 3.dp, blurRadius = 7.dp)
                                                                .clip(RoundedCornerShape(14.dp))
                                                        }
                                                    )
                                                    .clickable(
                                                        interactionSource = chipInteraction,
                                                        indication = null
                                                    ) {
                                                        haptics.lightTap()
                                                        selectedTranslation = tr
                                                        pickerBook = null
                                                        readingBook = null
                                                    }
                                                    .padding(horizontal = 15.dp)
                                                    .testTag("bible_lang_${tr.code}"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = tr.shortLabel,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold
                                                    ),
                                                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        )

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                                .align(Alignment.CenterHorizontally),
                            contentPadding = PaddingValues(
                                top = 12.dp,
                                bottom = if (floatingBarBottomSpace) 124.dp else 36.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {

                        // Glowing Verse of the Day lantern sticker card loaded live from the full Bible
                        item(key = "bible_vod_spotlight") {
                            val refLabel = vodBook?.let {
                                "${it.nameFor(selectedTranslation)} ${vodTarget.chapter}:${vodTarget.verse}"
                            } ?: "Loading…"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp)
                                    .neumorphicRaised(cornerRadius = 22.dp, offset = 5.dp, blurRadius = 12.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(
                                        width = 0.9.dp,
                                        color = gold.copy(alpha = 0.42f),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .clickable {
                                        vodBook?.let {
                                            haptics.lightTap()
                                            openChapter(it, vodTarget.chapter, vodTarget.verse)
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("bible_vod_spotlight_card"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                WorshipSticker(
                                    drawableRes = R.drawable.img_sticker_bible_lamp,
                                    contentDescription = stringResource(R.string.bible_vod_badge),
                                    size = 62.dp,
                                    imageScale = 1.20f,
                                    animateFloatMotion = true
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.bible_vod_badge).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.0.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        ),
                                        color = if (NeuTheme.colors.isDark) gold else Color(0xFF8C5B04)
                                    )
                                    Text(
                                        text = vodText?.let { "\"${it.text}\"" } ?: stringResource(R.string.bible_loading),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = LoraFontFamily,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 20.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$refLabel · ${stringResource(R.string.bible_vod_tap_read)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Continue Reading card (restores exact last-read book & chapter)
                        if (books.isNotEmpty()) {
                            item(key = "bible_continue_reading") {
                                val lastBook = books.firstOrNull { it.number == preferences.bibleLastBook } ?: books.first()
                                val lastCh = preferences.bibleLastChapter.coerceIn(1, lastBook.chapterCountFor(selectedTranslation))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFF0E6A2C), NeuTheme.colors.brandEnd)
                                            )
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            color = gold.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clickable {
                                            haptics.lightTap()
                                            openChapter(lastBook, lastCh, null)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("bible_continue_reading_card"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(gold.copy(alpha = 0.20f))
                                            .border(0.75.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = gold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.bible_continue_reading).uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.9.sp
                                            ),
                                            color = gold
                                        )
                                        Text(
                                            text = "${lastBook.nameFor(selectedTranslation)} $lastCh · ${selectedTranslation.shortLabel}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = PlayfairDisplayFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = gold
                                    )
                                }
                            }
                        }

                        // 3D Download More Bibles spotlight card (Ndebele, Zulu, Swahili & global catalog)
                        item(key = "bible_download_spotlight") {
                            val downloadInteraction = remember { MutableInteractionSource() }
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(id = R.drawable.img_3d_bible_downloads)
                            } else null
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp)
                                    .neuPressScale(downloadInteraction)
                                    .neumorphicRaised(cornerRadius = 22.dp, offset = 4.5.dp, blurRadius = 11.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(
                                        width = 0.85.dp,
                                        color = gold.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .clickable(
                                        interactionSource = downloadInteraction,
                                        indication = null
                                    ) {
                                        haptics.lightTap()
                                        showDownloadsSheet = true
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("bible_downloads_spotlight_card"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, gold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                                ) {
                                    AsyncImage(
                                        model = R.drawable.img_3d_bible_downloads,
                                        contentDescription = stringResource(R.string.bible_downloads_title),
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "ONLINE LIBRARY",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.9.sp
                                            ),
                                            color = if (NeuTheme.colors.isDark) gold else Color(0xFF8C5B04)
                                        )
                                        if (downloadedTranslations.isNotEmpty()) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "+${downloadedTranslations.size} saved",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = stringResource(R.string.bible_manage_downloads),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.bible_downloads_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDownload,
                                        contentDescription = stringResource(R.string.bible_downloads_cta),
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        // Compact 4-tile jewel quick-action strip
                        item(key = "bible_quick_strip") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                BibleMiniActionTile(
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    label = "Books",
                                    gradient = listOf(Color(0xFF147635), Color(0xFF073B1A)),
                                    isActive = section == BibleSection.BOOKS,
                                    onClick = {
                                        haptics.lightTap()
                                        section = BibleSection.BOOKS
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bible_action_read")
                                )
                                BibleMiniActionTile(
                                    icon = Icons.Filled.LightMode,
                                    label = "Daily",
                                    gradient = listOf(Color(0xFF1E5C45), Color(0xFF0D3326)),
                                    isActive = false,
                                    onClick = {
                                        vodBook?.let {
                                            haptics.lightTap()
                                            openChapter(it, vodTarget.chapter, vodTarget.verse)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bible_action_vod")
                                )
                                BibleMiniActionTile(
                                    icon = Icons.Filled.Bookmark,
                                    label = "Saved",
                                    gradient = listOf(Color(0xFF3E6138), Color(0xFF1D331B)),
                                    isActive = section == BibleSection.SAVED,
                                    onClick = {
                                        haptics.lightTap()
                                        section = BibleSection.SAVED
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bible_action_saved")
                                )
                                BibleMiniActionTile(
                                    icon = Icons.Filled.CalendarMonth,
                                    label = "Guide",
                                    gradient = listOf(Color(0xFFB3811C), Color(0xFF6B4A08)),
                                    isActive = section == BibleSection.GUIDE,
                                    onClick = {
                                        haptics.lightTap()
                                        section = BibleSection.GUIDE
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bible_action_guide")
                                )
                            }
                        }

                        // Full-Bible Search Bar
                        item(key = "bible_search") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp)
                                    .height(50.dp)
                                    .neumorphicInset(cornerRadius = 16.dp)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.bible_search_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("bible_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = stringResource(R.string.clear),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Full-text Search Results across all 66 books
                        if (searchQuery.trim().length >= 2) {
                            item(key = "search_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isSearching) {
                                            stringResource(R.string.bible_searching).uppercase()
                                        } else {
                                            "${stringResource(R.string.bible_search_results).uppercase()} (${searchResults.size})"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            letterSpacing = 1.0.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    if (isSearching) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(14.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            if (!isSearching && searchResults.isEmpty()) {
                                item(key = "search_empty") {
                                    EmptyBibleCard(text = stringResource(R.string.bible_empty_search))
                                }
                            } else {
                                items(
                                    items = searchResults,
                                    key = { "sr_${it.book.number}_${it.chapter}_${it.verse}" }
                                ) { hit ->
                                    VerseResultRowCard(
                                        title = "${hit.book.nameFor(selectedTranslation)} ${hit.chapter}:${hit.verse}",
                                        verseText = hit.text,
                                        badge = hit.book.code,
                                        onClick = {
                                            haptics.lightTap()
                                            openChapter(hit.book, hit.chapter, hit.verse)
                                        },
                                        testTag = "bible_search_hit_${hit.book.number}_${hit.chapter}_${hit.verse}"
                                    )
                                }
                            }
                        } else when (section) {
                            BibleSection.BOOKS -> {
                                // Testament Segmented Filter: All 66 | Old Testament | New Testament
                                item(key = "testament_tabs") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp)
                                            .neumorphicInset(cornerRadius = 16.dp)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        TestamentFilter.entries.forEach { tf ->
                                            val active = testamentFilter == tf
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .then(
                                                        if (active) {
                                                            Modifier
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .background(
                                                                    Brush.horizontalGradient(
                                                                        listOf(Color(0xFF158A3A), NeuTheme.colors.brandEnd)
                                                                    )
                                                                )
                                                        } else {
                                                            Modifier.clip(RoundedCornerShape(12.dp))
                                                        }
                                                    )
                                                    .clickable {
                                                        haptics.lightTap()
                                                        testamentFilter = tf
                                                    }
                                                    .testTag("bible_testament_${tf.name.lowercase()}"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = stringResource(tf.labelRes),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                if (booksLoading) {
                                    item(key = "books_loading") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 40.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                } else if (booksError != null) {
                                    item(key = "books_error") {
                                        EmptyBibleCard(text = booksError ?: "Failed to load books")
                                    }
                                } else {
                                    item(key = "books_count_header") {
                                        val totalChapters = remember(filteredBooks, selectedTranslation) {
                                            filteredBooks.sumOf { it.chapterCountFor(selectedTranslation) }
                                        }
                                        val formattedChapters = remember(totalChapters) {
                                            java.text.NumberFormat.getIntegerInstance().format(totalChapters)
                                        }
                                        val scopeLabel = when (testamentFilter) {
                                            TestamentFilter.ALL -> "ALL ${filteredBooks.size} BOOKS"
                                            TestamentFilter.OLD -> "OLD TESTAMENT · ${filteredBooks.size} BOOKS"
                                            TestamentFilter.NEW -> "NEW TESTAMENT · ${filteredBooks.size} BOOKS"
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 22.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "$scopeLabel · $formattedChapters CHAPTERS",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 1.0.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.secondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    items(filteredBooks, key = { it.number }) { book ->
                                        val chCount = book.chapterCountFor(selectedTranslation)
                                        val badgeBorder = if (book.isOldTestament) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        } else {
                                            gold.copy(alpha = 0.42f)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 18.dp)
                                                .neumorphicRaised(cornerRadius = 18.dp, offset = 3.5.dp, blurRadius = 9.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable {
                                                    haptics.lightTap()
                                                    pickerBook = book
                                                }
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                                .testTag("bible_book_${book.code.lowercase()}"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(RoundedCornerShape(13.dp))
                                                    .background(
                                                        if (book.isOldTestament) NeuTheme.colors.numberBadgeBg
                                                        else gold.copy(alpha = if (NeuTheme.colors.isDark) 0.18f else 0.22f)
                                                    )
                                                    .border(
                                                        width = 0.75.dp,
                                                        color = badgeBorder,
                                                        shape = RoundedCornerShape(13.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = book.code,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = if (book.isOldTestament) {
                                                        if (NeuTheme.colors.isDark) gold else NeuTheme.colors.brandEnd
                                                    } else {
                                                        if (NeuTheme.colors.isDark) gold else Color(0xFF7D5804)
                                                    }
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(13.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = book.nameFor(selectedTranslation),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = PlayfairDisplayFontFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "$chCount ${if (chCount == 1) "chapter" else "chapters"} · ${if (book.isOldTestament) "Old Testament" else "New Testament"}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                            ) {
                                                Text(
                                                    text = chCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            BibleSection.SAVED -> {
                                item(key = "saved_header") {
                                    Text(
                                        text = "SAVED VERSES (${savedEntries.size})",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            letterSpacing = 1.0.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(horizontal = 22.dp)
                                    )
                                }
                                if (savedEntries.isEmpty()) {
                                    item(key = "saved_empty") {
                                        EmptyBibleCard(
                                            text = stringResource(R.string.bible_empty_saved),
                                            illustrationRes = R.drawable.img_3d_saved_bookmarks,
                                            use3dFrame = true
                                        )
                                    }
                                } else {
                                    items(savedEntries, key = { it.key }) { entry ->
                                        VerseResultRowCard(
                                            title = "${entry.book.nameFor(selectedTranslation)} ${entry.chapter}:${entry.verse}",
                                            verseText = entry.text,
                                            badge = entry.book.code,
                                            onClick = {
                                                haptics.lightTap()
                                                openChapter(entry.book, entry.chapter, entry.verse)
                                            },
                                            testTag = "bible_saved_${entry.key}"
                                        )
                                    }
                                }
                            }

                            BibleSection.GUIDE -> {
                                item(key = "guide_3d_banner") {
                                    val guidePreview = if (LocalInspectionMode.current) {
                                        painterResource(id = R.drawable.img_3d_reading_guide)
                                    } else null
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp)
                                            .neumorphicRaised(cornerRadius = 20.dp, offset = 4.dp, blurRadius = 10.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .border(0.8.dp, gold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .border(1.dp, gold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                        ) {
                                            AsyncImage(
                                                model = R.drawable.img_3d_reading_guide,
                                                contentDescription = "Reading guide illustration",
                                                placeholder = guidePreview,
                                                error = guidePreview,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = "SCRIPTURE COMPASS",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.9.sp
                                                ),
                                                color = if (NeuTheme.colors.isDark) gold else Color(0xFF8C5B04)
                                            )
                                            Text(
                                                text = "Reading Guide by Theme",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = PlayfairDisplayFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Hand-picked passages for peace, faith, prayer, and encouragement.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                items(READING_GUIDE_ENTRIES, key = { "${it.bookNumber}_${it.chapter}_${it.verse}" }) { g ->
                                    val targetBook = books.firstOrNull { it.number == g.bookNumber }
                                    val title = targetBook?.let {
                                        "${it.nameFor(selectedTranslation)} ${g.chapter}:${g.verse}"
                                    } ?: g.theme
                                    VerseResultRowCard(
                                        title = title,
                                        verseText = g.subtitle,
                                        badge = g.theme.uppercase(),
                                        onClick = {
                                            targetBook?.let {
                                                haptics.lightTap()
                                                openChapter(it, g.chapter, g.verse)
                                            }
                                        },
                                        testTag = "bible_guide_${g.theme.lowercase()}"
                                    )
                                }
                            }
                        }

                        // Honest translation & license attribution footer
                        item(key = "bible_attribution_card") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(gold.copy(alpha = if (NeuTheme.colors.isDark) 0.12f else 0.14f))
                                    .border(
                                        width = 0.8.dp,
                                        color = gold.copy(alpha = 0.42f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = if (NeuTheme.colors.isDark) gold else Color(0xFF7D5804),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${selectedTranslation.fullName}\n${selectedTranslation.attribution}",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (floatingBarBottomSpace) 110.dp else 20.dp, start = 16.dp, end = 16.dp)
        )
    }

    if (showDownloadsSheet) {
        BibleDownloadsSheet(
            activeTranslation = selectedTranslation,
            downloadedTranslations = downloadedTranslations,
            remoteCatalog = remoteCatalog,
            isCatalogLoading = isCatalogLoading,
            catalogError = catalogError,
            activeDownloads = activeDownloads,
            onRefreshCatalog = refreshCatalog,
            onDownload = startDownload,
            onCancelDownload = cancelDownload,
            onDelete = deleteTranslation,
            onSelectTranslation = { tr ->
                selectedTranslation = tr
                pickerBook = null
                readingBook = null
                showDownloadsSheet = false
            },
            onDismiss = { showDownloadsSheet = false }
        )
    }
}

@Composable
private fun BibleChapterPickerView(
    translation: BibleTranslation,
    book: BibleBook,
    floatingBarBottomSpace: Boolean,
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val chapterCount = book.chapterCountFor(translation)

    Column(modifier = Modifier.fillMaxSize()) {
        EditorialSubScreenHeader(
            eyebrow = translation.shortLabel,
            title = book.nameFor(translation),
            subtitle = "$chapterCount ${if (chapterCount == 1) "chapter" else "chapters"}",
            onBack = onBack,
            backTestTag = "bible_picker_back",
            trailing = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.lightTap()
                            onSelectChapter(1)
                        }
                        .testTag("bible_picker_read_ch1")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.bible_start_reading),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(
                top = 14.dp,
                bottom = if (floatingBarBottomSpace) 124.dp else 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        item(key = "picker_grid") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.bible_select_chapter).uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 460.dp) 6 else 5
                    val rows = remember(chapterCount, columns) {
                        (1..chapterCount).chunked(columns)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rows.forEach { rowChapters ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowChapters.forEach { ch ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .neumorphicRaised(cornerRadius = 14.dp, offset = 3.dp, blurRadius = 7.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                haptics.lightTap()
                                                onSelectChapter(ch)
                                            }
                                            .testTag("bible_chapter_$ch"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ch.toString(),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                repeat(columns - rowChapters.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun BibleMiniActionTile(
    icon: ImageVector,
    label: String,
    gradient: List<Color>,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 68.dp)
            .then(
                if (!isActive) {
                    Modifier.neumorphicRaised(cornerRadius = 16.dp, offset = 3.dp, blurRadius = 8.dp)
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (isActive) {
                    Modifier
                        .background(Brush.linearGradient(gradient))
                        .border(
                            width = 0.9.dp,
                            color = NeuTheme.colors.goldHighlight.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(16.dp)
                        )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (isActive) Color.White.copy(alpha = 0.22f)
                    else Color.Transparent
                )
                .then(
                    if (!isActive) Modifier.background(Brush.linearGradient(gradient)) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun VerseResultRowCard(
    title: String,
    verseText: String,
    badge: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .neumorphicRaised(cornerRadius = 18.dp, offset = 3.5.dp, blurRadius = 9.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = verseText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = LoraFontFamily,
                    lineHeight = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyBibleCard(
    text: String,
    illustrationRes: Int = R.drawable.img_sticker_bible_lamp,
    use3dFrame: Boolean = false
) {
    val gold = NeuTheme.colors.goldHighlight
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .neumorphicRaised(cornerRadius = 22.dp)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (use3dFrame) {
                val preview = if (LocalInspectionMode.current) painterResource(id = illustrationRes) else null
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.2.dp, gold.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                ) {
                    AsyncImage(
                        model = illustrationRes,
                        contentDescription = text,
                        placeholder = preview,
                        error = preview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                WorshipSticker(
                    drawableRes = illustrationRes,
                    contentDescription = text,
                    size = 116.dp,
                    imageScale = 1.20f,
                    animateFloatMotion = true
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
