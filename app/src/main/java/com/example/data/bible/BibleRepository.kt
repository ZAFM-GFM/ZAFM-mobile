package com.example.data.bible

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Calendar

data class ParsedBibleDataset(
    val translation: BibleTranslationEntity,
    val books: List<BibleBookEntity>,
    val verses: List<BibleVerseEntity>
)

/**
 * Repository serving separate English (KJV public domain) and Shona (Bhaibheri)
 * Bible datasets from Room without mixing translations.
 */
class BibleRepository(
    private val bibleDao: BibleDao,
    private val datasetLoaders: List<suspend () -> ParsedBibleDataset>,
    private val dayOfYearProvider: () -> Int = { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) },
    private val nowMillis: () -> Long = { System.currentTimeMillis() }
) {
    fun observeTranslations(): Flow<List<BibleTranslationEntity>> =
        bibleDao.observeTranslations()

    fun observeBooks(translationCode: String, testament: BibleTestament? = null): Flow<List<BibleBookEntity>> =
        if (testament == null) {
            bibleDao.observeBooks(translationCode)
        } else {
            bibleDao.observeBooksByTestament(translationCode, testament.name)
        }

    fun observeChapterVerses(
        translationCode: String,
        bookNumber: Int,
        chapterNumber: Int
    ): Flow<List<BibleVerseEntity>> =
        bibleDao.observeChapterVerses(translationCode, bookNumber, chapterNumber)

    fun observeAvailableChapters(
        translationCode: String,
        bookNumber: Int
    ): Flow<List<Int>> =
        bibleDao.observeAvailableChapters(translationCode, bookNumber)

    fun observeAvailableBookChapters(translationCode: String): Flow<List<BookChapterPair>> =
        bibleDao.observeAvailableBookChapters(translationCode)

    fun searchVerses(translationCode: String, query: String): Flow<List<BibleVerseEntity>> =
        bibleDao.searchVerses(translationCode, query.trim())

    fun observeBookmarks(translationCode: String): Flow<List<BibleBookmarkEntity>> =
        bibleDao.observeBookmarks(translationCode)

    fun observeFavorites(translationCode: String): Flow<List<BibleFavoriteEntity>> =
        bibleDao.observeFavorites(translationCode)

    fun observeHistory(translationCode: String): Flow<List<BibleHistoryEntity>> =
        bibleDao.observeHistory(translationCode)

    suspend fun getBook(translationCode: String, bookNumber: Int): BibleBookEntity? =
        withContext(Dispatchers.IO) {
            bibleDao.getBook(translationCode, bookNumber)
        }

    suspend fun ensureSeeded(): Int = withContext(Dispatchers.IO) {
        if (bibleDao.translationCount() >= datasetLoaders.size) {
            return@withContext bibleDao.translationCount()
        }
        val translations = mutableListOf<BibleTranslationEntity>()
        val books = mutableListOf<BibleBookEntity>()
        val verses = mutableListOf<BibleVerseEntity>()
        datasetLoaders.forEach { loader ->
            val dataset = loader()
            translations.add(dataset.translation)
            books.addAll(dataset.books)
            verses.addAll(dataset.verses)
        }
        bibleDao.upsertTranslations(translations)
        bibleDao.upsertBooks(books)
        bibleDao.upsertVerses(verses)
        bibleDao.translationCount()
    }

    suspend fun loadDailyVerse(translationCode: String): BibleVerseWithMeta? =
        withContext(Dispatchers.IO) {
            val allVerses = bibleDao.getAllVersesForTranslation(translationCode)
            if (allVerses.isEmpty()) return@withContext null
            val selected = allVerses[dayOfYearProvider().mod(allVerses.size)]
            val bookName = bibleDao.getBook(translationCode, selected.bookNumber)?.name
                ?: BibleCanonCatalog.bookByNumber(selected.bookNumber)?.let { spec ->
                    if (translationCode == BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI) {
                        spec.shonaName
                    } else {
                        spec.englishName
                    }
                }
                ?: "Book ${selected.bookNumber}"
            BibleVerseWithMeta(
                id = selected.id,
                translationCode = selected.translationCode,
                bookNumber = selected.bookNumber,
                bookName = bookName,
                chapterNumber = selected.chapterNumber,
                verseNumber = selected.verseNumber,
                text = selected.text,
                isBookmarked = bibleDao.getBookmark(selected.id) != null,
                isFavorite = bibleDao.getFavorite(selected.id) != null
            )
        }

    suspend fun toggleBookmark(
        verse: BibleVerseEntity,
        bookName: String,
        note: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = bibleDao.getBookmark(verse.id)
        if (existing != null) {
            bibleDao.deleteBookmark(verse.id)
            false
        } else {
            bibleDao.upsertBookmark(
                BibleBookmarkEntity(
                    verseId = verse.id,
                    translationCode = verse.translationCode,
                    bookNumber = verse.bookNumber,
                    bookName = bookName,
                    chapterNumber = verse.chapterNumber,
                    verseNumber = verse.verseNumber,
                    verseText = verse.text,
                    note = note.trim(),
                    createdAt = nowMillis()
                )
            )
            true
        }
    }

    suspend fun removeBookmark(verseId: String) = withContext(Dispatchers.IO) {
        bibleDao.deleteBookmark(verseId)
    }

    suspend fun toggleFavorite(
        verse: BibleVerseEntity,
        bookName: String
    ): Boolean = withContext(Dispatchers.IO) {
        val existing = bibleDao.getFavorite(verse.id)
        if (existing != null) {
            bibleDao.deleteFavorite(verse.id)
            false
        } else {
            bibleDao.upsertFavorite(
                BibleFavoriteEntity(
                    verseId = verse.id,
                    translationCode = verse.translationCode,
                    bookNumber = verse.bookNumber,
                    bookName = bookName,
                    chapterNumber = verse.chapterNumber,
                    verseNumber = verse.verseNumber,
                    verseText = verse.text,
                    createdAt = nowMillis()
                )
            )
            true
        }
    }

    suspend fun removeFavorite(verseId: String) = withContext(Dispatchers.IO) {
        bibleDao.deleteFavorite(verseId)
    }

    suspend fun recordChapterRead(
        translationCode: String,
        bookNumber: Int,
        bookName: String,
        chapterNumber: Int
    ) = withContext(Dispatchers.IO) {
        bibleDao.removeDuplicateHistory(translationCode, bookNumber, chapterNumber)
        bibleDao.insertHistory(
            BibleHistoryEntity(
                translationCode = translationCode,
                bookNumber = bookNumber,
                bookName = bookName,
                chapterNumber = chapterNumber,
                openedAt = nowMillis()
            )
        )
    }

    suspend fun clearHistory(translationCode: String) = withContext(Dispatchers.IO) {
        bibleDao.clearHistory(translationCode)
    }

    companion object {
        fun assetDatasetLoaders(context: Context): List<suspend () -> ParsedBibleDataset> = listOf(
            { parseAssetDataset(context, "bible_en_kjv.json") },
            { parseAssetDataset(context, "bible_sn_bhaibheri.json") }
        )

        fun parseAssetDataset(context: Context, assetName: String): ParsedBibleDataset {
            val json = context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            return parseDatasetJson(json)
        }

        fun parseDatasetJson(rawJson: String): ParsedBibleDataset {
            val root = JSONObject(rawJson)
            val code = root.getString("translationCode")
            val languageCode = root.getString("languageCode")
            val isShona = languageCode == "sn"
            val versesArr = root.getJSONArray("verses")
            val verses = buildList(versesArr.length()) {
                for (i in 0 until versesArr.length()) {
                    val obj = versesArr.getJSONObject(i)
                    val book = obj.getInt("book")
                    val chapter = obj.getInt("chapter")
                    val verseNum = obj.getInt("verse")
                    add(
                        BibleVerseEntity(
                            id = BibleCanonCatalog.verseId(code, book, chapter, verseNum),
                            translationCode = code,
                            bookNumber = book,
                            chapterNumber = chapter,
                            verseNumber = verseNum,
                            text = obj.getString("text")
                        )
                    )
                }
            }
            val translation = BibleTranslationEntity(
                code = code,
                name = root.getString("name"),
                shortName = root.getString("shortName"),
                languageCode = languageCode,
                languageName = root.getString("languageName"),
                licenseStatus = root.getString("licenseStatus"),
                attribution = root.getString("attribution"),
                isPublicDomain = root.optBoolean("isPublicDomain", false),
                isOfflineComplete = root.optBoolean("isOfflineComplete", false),
                importedVerseCount = verses.size
            )
            val books = BibleCanonCatalog.books.map { spec ->
                BibleBookEntity(
                    translationCode = code,
                    bookNumber = spec.number,
                    name = if (isShona) spec.shonaName else spec.englishName,
                    shortName = if (isShona) spec.shonaShort else spec.englishShort,
                    testament = spec.testament.name,
                    chapterCount = spec.chapterCount
                )
            }
            return ParsedBibleDataset(
                translation = translation,
                books = books,
                verses = verses
            )
        }
    }
}
