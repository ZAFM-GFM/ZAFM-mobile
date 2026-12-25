package com.example

import android.content.Context
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.bible.BibleSelection
import com.example.bible.BibleUiState
import com.example.data.bible.BibleBookEntity
import com.example.data.bible.BibleCanonCatalog
import com.example.data.bible.BibleRepository
import com.example.data.bible.BibleTestament
import com.example.data.bible.BibleTranslationEntity
import com.example.data.bible.BibleVerseWithMeta
import com.example.data.local.ZafmDatabase
import com.example.ui.screens.BibleScreen
import com.example.ui.theme.ZafmHymnsTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BibleModuleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: ZafmDatabase
    private lateinit var repository: BibleRepository
    private var fakeClock = 10_000L

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ZafmDatabase.createInMemory(context)
        fakeClock = 10_000L
        repository = BibleRepository(
            bibleDao = database.bibleDao(),
            datasetLoaders = BibleRepository.assetDatasetLoaders(context),
            dayOfYearProvider = { 1 },
            nowMillis = { fakeClock++ }
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun canonCatalog_has66BooksWithSeparateOldAndNewTestaments() {
        assertEquals(66, BibleCanonCatalog.books.size)
        assertEquals(39, BibleCanonCatalog.books.count { it.testament == BibleTestament.OLD })
        assertEquals(27, BibleCanonCatalog.books.count { it.testament == BibleTestament.NEW })
        val matthew = BibleCanonCatalog.bookByNumber(40)!!
        assertEquals("Matthew", matthew.englishName)
        assertEquals("Mateo", matthew.shonaName)
        assertEquals(28, matthew.chapterCount)
    }

    @Test
    fun datasets_seedSeparatelyWithoutMixingTranslations() = runTest {
        val translationCount = repository.ensureSeeded()
        assertEquals(2, translationCount)

        val enBooks = repository.observeBooks(BibleCanonCatalog.TRANSLATION_EN_KJV, BibleTestament.NEW).first()
        val snBooks = repository.observeBooks(BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI, BibleTestament.NEW).first()
        assertEquals("Matthew", enBooks.first().name)
        assertEquals("Mateo", snBooks.first().name)

        // Matthew 6 in English vs Shona remain strictly separate
        val enMatt6 = repository.observeChapterVerses(BibleCanonCatalog.TRANSLATION_EN_KJV, 40, 6).first()
        val snMatt6 = repository.observeChapterVerses(BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI, 40, 6).first()
        assertEquals(5, enMatt6.size)
        assertEquals(5, snMatt6.size)
        assertTrue(enMatt6.all { it.translationCode == BibleCanonCatalog.TRANSLATION_EN_KJV })
        assertTrue(snMatt6.all { it.translationCode == BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI })
        assertTrue(enMatt6.first().text.contains("Our Father"))
        assertTrue(snMatt6.first().text.contains("Baba Wedu"))
    }

    @Test
    fun search_isStrictlyScopedToActiveTranslation() = runTest {
        repository.ensureSeeded()

        val enSearch = repository.searchVerses(BibleCanonCatalog.TRANSLATION_EN_KJV, "shepherd").first()
        assertEquals(1, enSearch.size)
        assertEquals(19, enSearch.first().bookNumber)
        assertEquals(23, enSearch.first().chapterNumber)

        val snSearchForEnglishWord = repository.searchVerses(BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI, "shepherd").first()
        assertTrue(snSearchForEnglishWord.isEmpty())

        val snSearchForShonaWord = repository.searchVerses(BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI, "Kudenga").first()
        assertTrue(snSearchForShonaWord.isNotEmpty())
        assertTrue(snSearchForShonaWord.all { it.translationCode == BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI })
    }

    @Test
    fun bookmarksFavoritesAndHistory_persistPerTranslation() = runTest {
        repository.ensureSeeded()
        val verse = repository.observeChapterVerses(BibleCanonCatalog.TRANSLATION_EN_KJV, 19, 23).first().first()

        val bmAdded = repository.toggleBookmark(verse, "Psalms", note = "Comfort in worship")
        assertTrue(bmAdded)
        assertEquals(1, repository.observeBookmarks(BibleCanonCatalog.TRANSLATION_EN_KJV).first().size)
        assertTrue(repository.observeBookmarks(BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI).first().isEmpty())

        val bmRemoved = repository.toggleBookmark(verse, "Psalms")
        assertFalse(bmRemoved)
        assertTrue(repository.observeBookmarks(BibleCanonCatalog.TRANSLATION_EN_KJV).first().isEmpty())

        assertTrue(repository.toggleFavorite(verse, "Psalms"))
        assertEquals(1, repository.observeFavorites(BibleCanonCatalog.TRANSLATION_EN_KJV).first().size)

        repository.recordChapterRead(BibleCanonCatalog.TRANSLATION_EN_KJV, 19, "Psalms", 23)
        repository.recordChapterRead(BibleCanonCatalog.TRANSLATION_EN_KJV, 43, "John", 3)
        repository.recordChapterRead(BibleCanonCatalog.TRANSLATION_EN_KJV, 19, "Psalms", 23)
        val history = repository.observeHistory(BibleCanonCatalog.TRANSLATION_EN_KJV).first()
        assertEquals(2, history.size)
        assertEquals(19, history.first().bookNumber)
        assertEquals(23, history.first().chapterNumber)

        val daily = repository.loadDailyVerse(BibleCanonCatalog.TRANSLATION_EN_KJV)
        assertNotNull(daily)
        assertEquals(BibleCanonCatalog.TRANSLATION_EN_KJV, daily!!.translationCode)
    }

    @Test
    fun bibleScreen_switchesTranslationAndShowsReaderBookmarkAction() {
        var selectedLang: String? = null
        var bookmarkedVerse: BibleVerseWithMeta? = null
        val sampleBook = BibleBookEntity(
            translationCode = BibleCanonCatalog.TRANSLATION_EN_KJV,
            bookNumber = 19,
            name = "Psalms",
            shortName = "Ps",
            testament = BibleTestament.OLD.name,
            chapterCount = 150
        )
        val sampleVerse = BibleVerseWithMeta(
            id = "en_kjv:19:23:1",
            translationCode = BibleCanonCatalog.TRANSLATION_EN_KJV,
            bookNumber = 19,
            bookName = "Psalms",
            chapterNumber = 23,
            verseNumber = 1,
            text = "The LORD is my shepherd; I shall not want."
        )

        composeTestRule.setContent {
            ZafmHymnsTheme {
                BibleScreen(
                    uiState = BibleUiState(
                        isLoading = false,
                        translations = listOf(
                            BibleTranslationEntity(
                                code = BibleCanonCatalog.TRANSLATION_EN_KJV,
                                name = "King James Version (KJV)",
                                shortName = "KJV",
                                languageCode = "en",
                                languageName = "English",
                                licenseStatus = "Public Domain",
                                attribution = "KJV",
                                isPublicDomain = true,
                                isOfflineComplete = false,
                                importedVerseCount = 65
                            )
                        ),
                        activeBook = sampleBook,
                        activeSelection = BibleSelection(19, 23),
                        chapterVerses = listOf(sampleVerse)
                    ),
                    listState = rememberLazyListState(),
                    floatingBarBottomSpace = true,
                    onBackToHome = {},
                    onRetry = {},
                    onSelectTranslation = { selectedLang = it },
                    onSelectTestament = {},
                    onSelectHubTab = {},
                    onSearchQueryChange = {},
                    onOpenChapter = { _, _ -> },
                    onCloseReader = {},
                    onPreviousChapter = {},
                    onNextChapter = {},
                    onToggleBookmark = { v, _ -> bookmarkedVerse = v },
                    onRemoveBookmark = {},
                    onToggleFavorite = {},
                    onRemoveFavorite = {},
                    onClearHistory = {},
                    onSetFontSize = {},
                    onSetLineSpacing = {},
                    onSetShowVerseNumbers = {},
                    onClearStatusMessage = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Psalms 23").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bible_reader_translation_toggle").performClick()
        assertEquals(BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI, selectedLang)

        composeTestRule.onNodeWithTag("bible_verse_item_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bible_verse_bookmark_button").performClick()
        assertEquals(sampleVerse.id, bookmarkedVerse?.id)
    }
}
