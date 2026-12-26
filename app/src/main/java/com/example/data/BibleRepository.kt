package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.util.LinkedHashMap

data class BibleBook(
    val number: Int,
    val code: String,
    val isOldTestament: Boolean,
    val englishName: String,
    val shonaName: String,
    val chaptersEn: Int,
    val chaptersSn: Int
) {
    fun nameFor(translation: BibleTranslation): String =
        if (translation.code == BibleTranslation.SHONA.code) shonaName else englishName

    fun chapterCountFor(translation: BibleTranslation): Int = when {
        translation.code == BibleTranslation.ENGLISH.code -> chaptersEn
        translation.code == BibleTranslation.SHONA.code -> chaptersSn
        else -> translation.chapterCounts[number] ?: chaptersEn
    }
}

data class BibleVerse(
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val text: String
)

data class BibleSearchResult(
    val book: BibleBook,
    val chapter: Int,
    val verse: Int,
    val text: String
)

data class BibleBookmarkEntry(
    val key: String,
    val translation: BibleTranslation,
    val book: BibleBook,
    val chapter: Int,
    val verse: Int,
    val text: String
)

/**
 * Lightweight offline-first Bible repository supporting:
 * - Bundled English King James Version (66 books, 1,189 chapters, 31,102 verses)
 * - Bundled Shona Biblica® Open Shona Contemporary Bible™ (66 books, 1,189 chapters, 31,103 verses)
 * - Any user-downloaded translation stored locally via [BibleTranslationCatalog]
 *   (including Ndebele, Zulu, Xhosa, Swahili, Chichewa, BSB, WEB, French, Portuguese, Spanish, etc.)
 *
 * Keeps memory footprint tiny via a small LRU book cache and strict per-translation separation.
 */
class BibleRepository(
    private val context: Context,
    private val catalog: BibleTranslationCatalog = BibleTranslationCatalog(context)
) {

    @Volatile
    private var cachedBooks: List<BibleBook>? = null

    private val bookLock = Any()
    private val chapterCache = object : LinkedHashMap<String, Map<Int, List<BibleVerse>>>(6, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Map<Int, List<BibleVerse>>>?): Boolean {
            return size > MAX_CACHED_BOOKS
        }
    }

    fun evictTranslationCache(translationCode: String) {
        val prefix = "${translationCode}_"
        synchronized(bookLock) {
            val iter = chapterCache.keys.iterator()
            while (iter.hasNext()) {
                if (iter.next().startsWith(prefix)) {
                    iter.remove()
                }
            }
        }
    }

    suspend fun loadBooks(): List<BibleBook> = withContext(Dispatchers.IO) {
        cachedBooks?.let { return@withContext it }
        val result = ArrayList<BibleBook>(66)
        context.assets.open("bible/books.tsv").use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).useLines { lines ->
                lines.forEach { raw ->
                    val line = raw.trim()
                    if (line.isEmpty()) return@forEach
                    val parts = line.split('\t')
                    if (parts.size >= 7) {
                        val number = parts[0].toIntOrNull() ?: return@forEach
                        val chEn = parts[5].toIntOrNull() ?: 1
                        val chSn = parts[6].toIntOrNull() ?: chEn
                        result.add(
                            BibleBook(
                                number = number,
                                code = parts[1],
                                isOldTestament = parts[2] == "OT",
                                englishName = parts[3],
                                shonaName = parts[4],
                                chaptersEn = chEn,
                                chaptersSn = chSn
                            )
                        )
                    }
                }
            }
        }
        cachedBooks = result
        result
    }

    suspend fun loadChapter(
        translation: BibleTranslation,
        bookNumber: Int,
        chapter: Int
    ): List<BibleVerse> = withContext(Dispatchers.IO) {
        val byChapter = loadBookChapters(translation, bookNumber)
        byChapter[chapter].orEmpty()
    }

    private fun openBookInputStream(translation: BibleTranslation, bookNumber: Int): InputStream? {
        return if (translation.isBundled) {
            val padded = bookNumber.toString().padStart(2, '0')
            runCatching { context.assets.open("bible/${translation.code}/$padded.tsv") }.getOrNull()
        } else {
            val file = catalog.getDownloadedBookFile(translation.code, bookNumber) ?: return null
            runCatching { FileInputStream(file) }.getOrNull()
        }
    }

    private fun loadBookChapters(
        translation: BibleTranslation,
        bookNumber: Int
    ): Map<Int, List<BibleVerse>> {
        val cacheKey = "${translation.code}_$bookNumber"
        synchronized(bookLock) {
            chapterCache[cacheKey]?.let { return it }
        }

        val map = LinkedHashMap<Int, MutableList<BibleVerse>>()
        val stream = openBookInputStream(translation, bookNumber) ?: return map

        stream.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).useLines { lines ->
                lines.forEach { raw ->
                    if (raw.isEmpty()) return@forEach
                    val firstTab = raw.indexOf('\t')
                    if (firstTab <= 0) return@forEach
                    val secondTab = raw.indexOf('\t', firstTab + 1)
                    if (secondTab <= firstTab) return@forEach
                    val ch = raw.substring(0, firstTab).toIntOrNull() ?: return@forEach
                    val vs = raw.substring(firstTab + 1, secondTab).toIntOrNull() ?: return@forEach
                    val text = raw.substring(secondTab + 1)
                    map.getOrPut(ch) { ArrayList() }.add(
                        BibleVerse(
                            bookNumber = bookNumber,
                            chapter = ch,
                            verse = vs,
                            text = text
                        )
                    )
                }
            }
        }

        synchronized(bookLock) {
            chapterCache[cacheKey] = map
        }
        return map
    }

    suspend fun loadVerse(
        translation: BibleTranslation,
        bookNumber: Int,
        chapter: Int,
        verse: Int
    ): BibleVerse? = withContext(Dispatchers.IO) {
        loadChapter(translation, bookNumber, chapter).firstOrNull { it.verse == verse }
    }

    suspend fun resolveBookmarks(
        translation: BibleTranslation,
        bookmarkKeys: Set<String>,
        availableTranslations: List<BibleTranslation> = BibleTranslation.BUNDLED
    ): List<BibleBookmarkEntry> = withContext(Dispatchers.IO) {
        if (bookmarkKeys.isEmpty()) return@withContext emptyList()
        val booksByNum = loadBooks().associateBy { it.number }
        val entries = ArrayList<BibleBookmarkEntry>()

        for (rawKey in bookmarkKeys.sorted()) {
            val parsed = parseBookmarkKey(rawKey, availableTranslations) ?: continue
            if (parsed.translation.code != translation.code) continue
            val book = booksByNum[parsed.bookNumber] ?: continue
            val verseObj = loadBookChapters(translation, parsed.bookNumber)[parsed.chapter]
                ?.firstOrNull { it.verse == parsed.verse }
                ?: continue
            entries.add(
                BibleBookmarkEntry(
                    key = rawKey,
                    translation = translation,
                    book = book,
                    chapter = parsed.chapter,
                    verse = parsed.verse,
                    text = verseObj.text
                )
            )
        }
        entries
    }

    suspend fun search(
        translation: BibleTranslation,
        query: String,
        maxResults: Int = 60
    ): List<BibleSearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val books = loadBooks()
        val lower = trimmed.lowercase()

        // 1. Check direct reference jump (e.g., "John 3:16", "Psalms 23", "Mateo 6")
        val refMatch = REFERENCE_REGEX.matchEntire(trimmed)
        if (refMatch != null) {
            val bookToken = refMatch.groupValues[1].trim().lowercase()
            val chapterNum = refMatch.groupValues[2].toIntOrNull()
            val verseNum = refMatch.groupValues[3].toIntOrNull()
            val matchedBook = books.firstOrNull { b ->
                b.nameFor(translation).lowercase().startsWith(bookToken) ||
                    b.englishName.lowercase().startsWith(bookToken) ||
                    b.shonaName.lowercase().startsWith(bookToken) ||
                    b.code.lowercase() == bookToken
            }
            if (matchedBook != null && chapterNum != null && chapterNum in 1..matchedBook.chapterCountFor(translation)) {
                val chapterVerses = loadBookChapters(translation, matchedBook.number)[chapterNum].orEmpty()
                val targets = if (verseNum != null) {
                    chapterVerses.filter { it.verse == verseNum }
                } else {
                    chapterVerses.take(15)
                }
                if (targets.isNotEmpty()) {
                    return@withContext targets.map { v ->
                        BibleSearchResult(matchedBook, v.chapter, v.verse, v.text)
                    }
                }
            }
        }

        // 2. Full-text streaming search across all available books in the active translation only
        val results = ArrayList<BibleSearchResult>(maxResults.coerceAtMost(60))
        val booksByNum = books.associateBy { it.number }

        for (book in books) {
            currentCoroutineContext().ensureActive()
            val stream = openBookInputStream(translation, book.number) ?: continue
            stream.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).useLines { lines ->
                    for (raw in lines) {
                        if (!raw.lowercase().contains(lower)) continue
                        val firstTab = raw.indexOf('\t')
                        if (firstTab <= 0) continue
                        val secondTab = raw.indexOf('\t', firstTab + 1)
                        if (secondTab <= firstTab) continue
                        val text = raw.substring(secondTab + 1)
                        if (!text.lowercase().contains(lower)) continue
                        val ch = raw.substring(0, firstTab).toIntOrNull() ?: continue
                        val vs = raw.substring(firstTab + 1, secondTab).toIntOrNull() ?: continue
                        results.add(
                            BibleSearchResult(
                                book = booksByNum[book.number] ?: book,
                                chapter = ch,
                                verse = vs,
                                text = text
                            )
                        )
                        if (results.size >= maxResults) {
                            return@withContext results
                        }
                    }
                }
            }
        }
        results
    }

    private data class ParsedBookmark(
        val translation: BibleTranslation,
        val bookNumber: Int,
        val chapter: Int,
        val verse: Int
    )

    private fun parseBookmarkKey(
        key: String,
        availableTranslations: List<BibleTranslation>
    ): ParsedBookmark? {
        val parts = key.split(':')
        if (parts.size == 4) {
            val tr = availableTranslations.firstOrNull { it.code == parts[0] }
                ?: BibleTranslation.BUNDLED.firstOrNull { it.code == parts[0] }
                ?: return null
            val bookNum = parts[1].toIntOrNull() ?: return null
            val ch = parts[2].toIntOrNull() ?: return null
            val vs = parts[3].toIntOrNull() ?: return null
            return ParsedBookmark(tr, bookNum, ch, vs)
        }
        // Backward compatibility with previous excerpt keys
        if (parts.size == 2) {
            val vs = parts[1].toIntOrNull() ?: return null
            return when (parts[0]) {
                "en_psalm_23" -> ParsedBookmark(BibleTranslation.ENGLISH, 19, 23, vs)
                "en_luke_1" -> ParsedBookmark(BibleTranslation.ENGLISH, 42, 1, vs)
                "en_proverbs_3" -> ParsedBookmark(BibleTranslation.ENGLISH, 20, 3, vs)
                "en_matthew_6" -> ParsedBookmark(BibleTranslation.ENGLISH, 40, 6, vs)
                "en_john_3" -> ParsedBookmark(BibleTranslation.ENGLISH, 43, 3, vs)
                "en_col_3" -> ParsedBookmark(BibleTranslation.ENGLISH, 51, 3, vs)
                "en_rom_8" -> ParsedBookmark(BibleTranslation.ENGLISH, 45, 8, vs)
                "en_gen_1" -> ParsedBookmark(BibleTranslation.ENGLISH, 1, 1, vs)
                "sn_matthew_6" -> ParsedBookmark(BibleTranslation.SHONA, 40, 6, vs)
                else -> null
            }
        }
        return null
    }

    companion object {
        private const val MAX_CACHED_BOOKS = 5
        private val REFERENCE_REGEX = Regex("""^(\d?\s*[A-Za-z]+(?:\s+[A-Za-z]+)*)\s+(\d+)(?::(\d+))?$""")

        fun bookmarkKey(
            translation: BibleTranslation,
            bookNumber: Int,
            chapter: Int,
            verse: Int
        ): String = "${translation.code}:$bookNumber:$chapter:$verse"
    }
}
