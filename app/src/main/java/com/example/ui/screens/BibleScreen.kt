package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.zafm.worship.R
import com.example.data.BibleBook
import com.example.data.BibleBookmarkEntry
import com.example.data.BibleRepository
import com.example.data.BibleSearchResult
import com.example.data.BibleTranslation
import com.example.data.BibleTranslationCatalog
import com.example.data.BibleVerse
import com.example.data.UserPreferences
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
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

private enum class BibleSection(val label: String) {
    BOOKS("Books"),
    SAVED("Saved"),
    GUIDE("Guide")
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

    LaunchedEffect(selectedTranslation, books) {
        if (books.isEmpty()) return@LaunchedEffect
        vodText = runCatching {
            repository.loadVerse(selectedTranslation, vodTarget.bookNumber, vodTarget.chapter, vodTarget.verse)
        }.getOrNull()
    }

    LaunchedEffect(selectedTranslation, bookmarkedKeys, section, books, availableTranslations) {
        if (books.isEmpty() || section != BibleSection.SAVED) return@LaunchedEffect
        savedEntries = runCatching {
            repository.resolveBookmarks(selectedTranslation, bookmarkedKeys, availableTranslations)
        }.getOrDefault(emptyList())
    }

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

    LaunchedEffect(selectedTranslation, readingBook?.number, readingChapter) {
        val book = readingBook ?: return@LaunchedEffect
        onSaveLastRead(book.number, readingChapter, selectedTranslation.code)
    }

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
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) byTestament
        else byTestament.filter {
            it.englishName.lowercase(Locale.ROOT).contains(q) ||
                it.shonaName.lowercase(Locale.ROOT).contains(q) ||
                it.code.lowercase(Locale.ROOT).contains(q)
        }
    }

    val oldBooks = remember(filteredBooks) { filteredBooks.filter { it.isOldTestament } }
    val newBooks = remember(filteredBooks) { filteredBooks.filter { !it.isOldTestament } }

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
                        // Pinned editorial masthead + minimal underline tabs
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
                                    modifier = Modifier.testTag("bible_back_home_button")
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
                                        text = "HOLY SCRIPTURE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.6.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = stringResource(R.string.bible_title),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 26.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Compact active translation chip -> opens downloads & translation manager
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .padding(vertical = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                                        .border(
                                            width = 0.75.dp,
                                            color = gold.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            haptics.lightTap()
                                            showDownloadsSheet = true
                                        }
                                        .padding(horizontal = 11.dp)
                                        .testTag("bible_open_downloads_header_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDownload,
                                        contentDescription = stringResource(R.string.bible_downloads_title),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = selectedTranslation.languageCode.ifBlank { selectedTranslation.code }.take(3).uppercase(Locale.ROOT),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            // Minimal typographic underline navigation tabs (Books | Saved | Guide)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 720.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .padding(horizontal = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BibleSection.entries.forEach { tab ->
                                    val selected = section == tab
                                    val labelColor by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        label = "bible_tab_color"
                                    )
                                    val indicatorColor by animateColorAsState(
                                        targetValue = if (selected) gold else Color.Transparent,
                                        label = "bible_tab_indicator"
                                    )
                                    val testTag = when (tab) {
                                        BibleSection.BOOKS -> "bible_action_read"
                                        BibleSection.SAVED -> "bible_action_saved"
                                        BibleSection.GUIDE -> "bible_action_guide"
                                    }
                                    val labelText = if (tab == BibleSection.SAVED && bookmarkedKeys.isNotEmpty()) {
                                        "${tab.label} (${bookmarkedKeys.size})"
                                    } else {
                                        tab.label
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable {
                                                haptics.lightTap()
                                                section = tab
                                            }
                                            .testTag(testTag),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = labelText,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = if (selected) PlayfairDisplayFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = labelColor,
                                            maxLines = 1
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.62f)
                                                .height(2.5.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(indicatorColor)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            )
                        }

                        // Scrolling Scripture Discovery & Canon Index
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                                .align(Alignment.CenterHorizontally),
                            contentPadding = PaddingValues(
                                top = 14.dp,
                                bottom = if (floatingBarBottomSpace) 124.dp else 36.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Subtle installed translation switcher strip
                            item(key = "bible_translation_strip") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 18.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    items(availableTranslations, key = { it.code }) { tr ->
                                        val isActive = tr.code == selectedTranslation.code
                                        val chipInteraction = remember { MutableInteractionSource() }
                                        Box(
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .padding(vertical = 6.dp)
                                                .neuPressScale(chipInteraction, pressedScale = 0.95f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isActive) NeuTheme.colors.brandEnd
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                )
                                                .border(
                                                    width = if (isActive) 0.85.dp else 0.7.dp,
                                                    color = if (isActive) gold.copy(alpha = 0.6f)
                                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                                    shape = RoundedCornerShape(10.dp)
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
                                                .padding(horizontal = 14.dp)
                                                .testTag("bible_lang_${tr.code}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = tr.shortLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    item(key = "bible_more_translations_chip") {
                                        Row(
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .padding(vertical = 6.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(gold.copy(alpha = if (NeuTheme.colors.isDark) 0.14f else 0.16f))
                                                .border(0.75.dp, gold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                                .clickable {
                                                    haptics.lightTap()
                                                    showDownloadsSheet = true
                                                }
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CloudDownload,
                                                contentDescription = null,
                                                tint = if (NeuTheme.colors.isDark) gold else Color(0xFF7D5804),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Get More · Ndebele",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (NeuTheme.colors.isDark) gold else Color(0xFF6B4702),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            // Full-Bible Search Input
                            item(key = "bible_search") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp)
                                        .height(48.dp)
                                        .neumorphicInset(cornerRadius = 14.dp)
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(19.dp)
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

                            // Active search results across all 66 books
                            if (searchQuery.trim().length >= 2) {
                                item(key = "search_header") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (isSearching) {
                                                stringResource(R.string.bible_searching).uppercase(Locale.ROOT)
                                            } else {
                                                "${stringResource(R.string.bible_search_results).uppercase(Locale.ROOT)} · ${searchResults.size}"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.2.sp,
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
                                        EmptyBibleCard(
                                            text = stringResource(R.string.bible_empty_search),
                                            illustrationRes = R.drawable.img_open_bible
                                        )
                                    }
                                } else {
                                    items(
                                        items = searchResults,
                                        key = { "sr_${it.book.number}_${it.chapter}_${it.verse}" }
                                    ) { hit ->
                                        VerseLedgerRow(
                                            title = "${hit.book.nameFor(selectedTranslation)} ${hit.chapter}:${hit.verse}",
                                            verseText = hit.text,
                                            eyebrow = hit.book.code,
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
                                    // Editorial Daily Scripture Photography Hero
                                    item(key = "bible_vod_spotlight") {
                                        val refLabel = vodBook?.let {
                                            "${it.nameFor(selectedTranslation)} ${vodTarget.chapter}:${vodTarget.verse}"
                                        } ?: stringResource(R.string.bible_loading)
                                        val previewPainter = if (LocalInspectionMode.current) {
                                            painterResource(id = R.drawable.img_open_bible)
                                        } else null
                                        val cardShape = RoundedCornerShape(22.dp)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 18.dp)
                                                .heightIn(min = 168.dp)
                                                .clip(cardShape)
                                                .border(0.85.dp, gold.copy(alpha = 0.45f), cardShape)
                                                .clickable {
                                                    vodBook?.let {
                                                        haptics.lightTap()
                                                        openChapter(it, vodTarget.chapter, vodTarget.verse)
                                                    }
                                                }
                                                .testTag("bible_vod_spotlight_card")
                                        ) {
                                            AsyncImage(
                                                model = R.drawable.img_open_bible,
                                                contentDescription = stringResource(R.string.bible_vod_badge),
                                                placeholder = previewPainter,
                                                error = previewPainter,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.matchParentSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color(0xB8062411),
                                                                Color(0xE6051B0D)
                                                            )
                                                        )
                                                    )
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.bible_vod_badge).uppercase(Locale.ROOT),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            letterSpacing = 1.4.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.sp
                                                        ),
                                                        color = gold
                                                    )
                                                    Text(
                                                        text = selectedTranslation.languageCode.ifBlank { selectedTranslation.code }.take(3).uppercase(Locale.ROOT),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            letterSpacing = 0.8.sp,
                                                            fontSize = 10.sp
                                                        ),
                                                        color = Color.White.copy(alpha = 0.78f)
                                                    )
                                                }
                                                Text(
                                                    text = vodText?.let { "“${it.text}”" } ?: stringResource(R.string.bible_loading),
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontFamily = LoraFontFamily,
                                                        fontStyle = FontStyle.Italic,
                                                        lineHeight = 23.sp,
                                                        fontSize = 16.sp
                                                    ),
                                                    color = Color.White,
                                                    maxLines = 4,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "— $refLabel",
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontFamily = PlayfairDisplayFontFamily,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = gold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = "Read",
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = Color.White.copy(alpha = 0.92f)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                            contentDescription = null,
                                                            tint = gold,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Asymmetric Sanctuary Bento: Continue Reading + Offline Translations Library
                                    if (books.isNotEmpty()) {
                                        item(key = "bible_bento_actions") {
                                            val lastBook = books.firstOrNull { it.number == preferences.bibleLastBook } ?: books.first()
                                            val lastCh = preferences.bibleLastChapter.coerceIn(1, lastBook.chapterCountFor(selectedTranslation))
                                            val dlPreview = if (LocalInspectionMode.current) {
                                                painterResource(id = R.drawable.img_3d_bible_downloads)
                                            } else null
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 18.dp)
                                                    .height(IntrinsicSize.Min),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                // Continue Reading emerald card
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1.08f)
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(20.dp))
                                                        .background(
                                                            Brush.verticalGradient(
                                                                listOf(NeuTheme.colors.brandStart, NeuTheme.colors.canopyDark)
                                                            )
                                                        )
                                                        .border(
                                                            0.8.dp,
                                                            gold.copy(alpha = 0.42f),
                                                            RoundedCornerShape(20.dp)
                                                        )
                                                        .clickable {
                                                            haptics.lightTap()
                                                            openChapter(lastBook, lastCh, null)
                                                        }
                                                        .padding(16.dp)
                                                        .testTag("bible_continue_reading_card"),
                                                    verticalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                        contentDescription = null,
                                                        tint = gold,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(14.dp))
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = "CONTINUE",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 9.5.sp,
                                                                letterSpacing = 1.1.sp,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = gold
                                                        )
                                                        Text(
                                                            text = "${lastBook.nameFor(selectedTranslation)} $lastCh",
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontFamily = PlayfairDisplayFontFamily,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = Color.White,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }

                                                // Downloadable Translations 3D library card
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .neumorphicRaised(cornerRadius = 20.dp, offset = 3.dp, blurRadius = 8.dp)
                                                        .clip(RoundedCornerShape(20.dp))
                                                        .border(
                                                            0.8.dp,
                                                            gold.copy(alpha = 0.36f),
                                                            RoundedCornerShape(20.dp)
                                                        )
                                                        .clickable {
                                                            haptics.lightTap()
                                                            showDownloadsSheet = true
                                                        }
                                                        .padding(12.dp)
                                                        .testTag("bible_downloads_spotlight_card"),
                                                    verticalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.Top
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(48.dp)
                                                                .clip(RoundedCornerShape(13.dp))
                                                                .border(0.8.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(13.dp))
                                                        ) {
                                                            AsyncImage(
                                                                model = R.drawable.img_3d_bible_downloads,
                                                                contentDescription = stringResource(R.string.bible_downloads_title),
                                                                placeholder = dlPreview,
                                                                error = dlPreview,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                        }
                                                        if (downloadedTranslations.isNotEmpty()) {
                                                            Surface(
                                                                shape = RoundedCornerShape(6.dp),
                                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                            ) {
                                                                Text(
                                                                    text = "+${downloadedTranslations.size}",
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontSize = 9.5.sp,
                                                                        fontWeight = FontWeight.Bold
                                                                    ),
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = "DOWNLOADS",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 9.5.sp,
                                                                letterSpacing = 1.1.sp,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = MaterialTheme.colorScheme.secondary
                                                        )
                                                        Text(
                                                            text = "Ndebele & More",
                                                            style = MaterialTheme.typography.titleSmall.copy(
                                                                fontFamily = PlayfairDisplayFontFamily,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Compact Testament Filter Row
                                    item(key = "testament_tabs") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 18.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            TestamentFilter.entries.forEach { tf ->
                                                val active = testamentFilter == tf
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            if (active) NeuTheme.colors.brandEnd
                                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                                                        )
                                                        .border(
                                                            width = if (active) 0.8.dp else 0.6.dp,
                                                            color = if (active) gold.copy(alpha = 0.55f)
                                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                            shape = RoundedCornerShape(12.dp)
                                                        )
                                                        .clickable {
                                                            haptics.lightTap()
                                                            testamentFilter = tf
                                                        }
                                                        .testTag("bible_testament_${tf.name.lowercase(Locale.ROOT)}"),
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
                                            EmptyBibleCard(
                                                text = booksError ?: "Failed to load books",
                                                illustrationRes = R.drawable.img_open_bible
                                            )
                                        }
                                    } else {
                                        // Old Testament printed table of contents
                                        if (oldBooks.isNotEmpty()) {
                                            item(key = "ot_header") {
                                                val chTotal = remember(oldBooks, selectedTranslation) {
                                                    NumberFormat.getIntegerInstance().format(
                                                        oldBooks.sumOf { it.chapterCountFor(selectedTranslation) }
                                                    )
                                                }
                                                CanonSectionHeader(
                                                    title = "OLD TESTAMENT",
                                                    meta = "${oldBooks.size} BOOKS · $chTotal CH."
                                                )
                                            }
                                            items(oldBooks, key = { "ot_${it.number}" }) { book ->
                                                BibleBookFolioRow(
                                                    book = book,
                                                    translation = selectedTranslation,
                                                    onClick = {
                                                        haptics.lightTap()
                                                        pickerBook = book
                                                    }
                                                )
                                            }
                                        }

                                        // New Testament printed table of contents
                                        if (newBooks.isNotEmpty()) {
                                            item(key = "nt_header") {
                                                val chTotal = remember(newBooks, selectedTranslation) {
                                                    NumberFormat.getIntegerInstance().format(
                                                        newBooks.sumOf { it.chapterCountFor(selectedTranslation) }
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                CanonSectionHeader(
                                                    title = "NEW TESTAMENT",
                                                    meta = "${newBooks.size} BOOKS · $chTotal CH."
                                                )
                                            }
                                            items(newBooks, key = { "nt_${it.number}" }) { book ->
                                                BibleBookFolioRow(
                                                    book = book,
                                                    translation = selectedTranslation,
                                                    onClick = {
                                                        haptics.lightTap()
                                                        pickerBook = book
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                BibleSection.SAVED -> {
                                    item(key = "saved_header") {
                                        CanonSectionHeader(
                                            title = "SAVED VERSES",
                                            meta = "${savedEntries.size} ${if (savedEntries.size == 1) "BOOKMARK" else "BOOKMARKS"}"
                                        )
                                    }
                                    if (savedEntries.isEmpty()) {
                                        item(key = "saved_empty") {
                                            EmptyBibleCard(
                                                text = stringResource(R.string.bible_empty_saved),
                                                illustrationRes = R.drawable.img_3d_saved_bookmarks
                                            )
                                        }
                                    } else {
                                        items(savedEntries, key = { it.key }) { entry ->
                                            VerseLedgerRow(
                                                title = "${entry.book.nameFor(selectedTranslation)} ${entry.chapter}:${entry.verse}",
                                                verseText = entry.text,
                                                eyebrow = entry.book.code,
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
                                    item(key = "guide_editorial_banner") {
                                        val guidePreview = if (LocalInspectionMode.current) {
                                            painterResource(id = R.drawable.img_3d_reading_guide)
                                        } else null
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 18.dp)
                                                .neumorphicRaised(cornerRadius = 20.dp, offset = 3.dp, blurRadius = 9.dp)
                                                .border(0.8.dp, gold.copy(alpha = 0.36f), RoundedCornerShape(20.dp))
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(RoundedCornerShape(15.dp))
                                                    .border(0.9.dp, gold.copy(alpha = 0.5f), RoundedCornerShape(15.dp))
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
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = "SCRIPTURE COMPASS",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 1.2.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.secondary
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
                                                    text = "Curated passages for peace, faith, prayer, and encouragement.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    item(key = "guide_index_header") {
                                        CanonSectionHeader(
                                            title = "THEMES",
                                            meta = "${READING_GUIDE_ENTRIES.size} PASSAGES"
                                        )
                                    }
                                    items(READING_GUIDE_ENTRIES, key = { "${it.bookNumber}_${it.chapter}_${it.verse}" }) { g ->
                                        val targetBook = books.firstOrNull { it.number == g.bookNumber }
                                        val title = targetBook?.let {
                                            "${it.nameFor(selectedTranslation)} ${g.chapter}:${g.verse}"
                                        } ?: g.theme
                                        VerseLedgerRow(
                                            title = title,
                                            verseText = g.subtitle,
                                            eyebrow = g.theme.uppercase(Locale.ROOT),
                                            onClick = {
                                                targetBook?.let {
                                                    haptics.lightTap()
                                                    openChapter(it, g.chapter, g.verse)
                                                }
                                            },
                                            testTag = "bible_guide_${g.theme.lowercase(Locale.ROOT)}"
                                        )
                                    }
                                }
                            }

                            // Refined attribution colophon footer
                            item(key = "bible_attribution_card") {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp)
                                        .height(IntrinsicSize.Min)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
                                        .border(
                                            width = 0.7.dp,
                                            color = gold.copy(alpha = 0.30f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.5.dp)
                                            .fillMaxHeight()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(gold, NeuTheme.colors.brandStart)
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = selectedTranslation.fullName,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = PlayfairDisplayFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = selectedTranslation.attribution,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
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
private fun CanonSectionHeader(title: String, meta: String) {
    val gold = NeuTheme.colors.goldHighlight
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(top = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp
                ),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.8.sp,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(gold.copy(alpha = 0.55f), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    )
                )
        )
    }
}

@Composable
private fun BibleBookFolioRow(
    book: BibleBook,
    translation: BibleTranslation,
    onClick: () -> Unit
) {
    val chCount = book.chapterCountFor(translation)
    val gold = NeuTheme.colors.goldHighlight
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp)
            .testTag("bible_book_${book.code.lowercase(Locale.ROOT)}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "%02d".format(book.number),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (book.isOldTestament) MaterialTheme.colorScheme.primary
                else if (NeuTheme.colors.isDark) gold else Color(0xFF8C5B04),
                modifier = Modifier.width(34.dp)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (book.isOldTestament) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                else gold.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.nameFor(translation),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${book.code} · $chCount ${if (chCount == 1) "chapter" else "chapters"}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.4.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = chCount.toString(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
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
    val gold = NeuTheme.colors.goldHighlight
    val chapterCount = book.chapterCountFor(translation)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeuTheme.colors.surface)
    ) {
        // Pinned fixed header for chapter picker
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
                        onBack()
                    },
                    modifier = Modifier.testTag("bible_picker_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.navigate_back),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${translation.shortLabel.uppercase(Locale.ROOT)} · ${if (book.isOldTestament) "OLD TESTAMENT" else "NEW TESTAMENT"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = book.nameFor(translation),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .heightIn(min = 48.dp)
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                            )
                        )
                        .border(0.75.dp, gold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.lightTap()
                            onSelectChapter(1)
                        }
                        .padding(horizontal = 14.dp)
                        .testTag("bible_picker_read_ch1"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.bible_start_reading),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
            HorizontalDivider(
                thickness = 0.75.dp,
                color = gold.copy(alpha = 0.35f)
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(
                top = 16.dp,
                bottom = if (floatingBarBottomSpace) 124.dp else 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Sculpted Book Cover Header Card
            item(key = "book_cover_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(NeuTheme.colors.brandStart, NeuTheme.colors.canopyDark)
                            )
                        )
                        .border(0.85.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(gold.copy(alpha = 0.16f), Color.Transparent),
                                    center = Offset(size.width * 0.9f, size.height * 0.2f),
                                    radius = size.width * 0.6f
                                ),
                                radius = size.width * 0.6f,
                                center = Offset(size.width * 0.9f, size.height * 0.2f)
                            )
                        }
                        .padding(20.dp)
                ) {
                    Text(
                        text = "%02d".format(book.number),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 84.sp
                        ),
                        color = gold.copy(alpha = 0.10f),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "BOOK ${book.number} OF 66 · ${book.code}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = gold
                        )
                        Text(
                            text = book.nameFor(translation),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "$chapterCount ${if (chapterCount == 1) "chapter" else "chapters"} available offline",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic
                            ),
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            item(key = "picker_grid") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bible_select_chapter).uppercase(Locale.ROOT),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.4.sp,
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rows.forEach { rowChapters ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowChapters.forEach { ch ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f))
                                                .border(
                                                    width = 0.75.dp,
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    haptics.lightTap()
                                                    onSelectChapter(ch)
                                                }
                                                .testTag("bible_chapter_$ch"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ch.toString(),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = PlayfairDisplayFontFamily,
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
private fun VerseLedgerRow(
    title: String,
    verseText: String,
    eyebrow: String,
    onClick: () -> Unit,
    testTag: String
) {
    val gold = NeuTheme.colors.goldHighlight
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(listOf(gold, NeuTheme.colors.brandStart))
                    )
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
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
                    Text(
                        text = "· $eyebrow",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = verseText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 19.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    }
}

@Composable
private fun EmptyBibleCard(
    text: String,
    illustrationRes: Int = R.drawable.img_open_bible
) {
    val gold = NeuTheme.colors.goldHighlight
    val preview = if (LocalInspectionMode.current) painterResource(id = illustrationRes) else null
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .border(0.75.dp, gold.copy(alpha = 0.32f), RoundedCornerShape(22.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(22.dp))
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
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = LoraFontFamily,
                fontStyle = FontStyle.Italic
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
