package com.example.data.bible

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class BookChapterPair(
    val bookNumber: Int,
    val chapterNumber: Int
)

@Dao
interface BibleDao {

    @Query("SELECT * FROM bible_translations ORDER BY language_code ASC")
    fun observeTranslations(): Flow<List<BibleTranslationEntity>>

    @Query("SELECT * FROM bible_translations WHERE code = :code LIMIT 1")
    suspend fun getTranslation(code: String): BibleTranslationEntity?

    @Query("SELECT COUNT(*) FROM bible_translations")
    suspend fun translationCount(): Int

    @Upsert
    suspend fun upsertTranslations(items: List<BibleTranslationEntity>)

    @Upsert
    suspend fun upsertBooks(items: List<BibleBookEntity>)

    @Upsert
    suspend fun upsertVerses(items: List<BibleVerseEntity>)

    @Query("SELECT * FROM bible_books WHERE translation_code = :translationCode ORDER BY book_number ASC")
    fun observeBooks(translationCode: String): Flow<List<BibleBookEntity>>

    @Query(
        """
        SELECT * FROM bible_books
        WHERE translation_code = :translationCode AND testament = :testament
        ORDER BY book_number ASC
        """
    )
    fun observeBooksByTestament(
        translationCode: String,
        testament: String
    ): Flow<List<BibleBookEntity>>

    @Query(
        """
        SELECT * FROM bible_books
        WHERE translation_code = :translationCode AND book_number = :bookNumber
        LIMIT 1
        """
    )
    suspend fun getBook(translationCode: String, bookNumber: Int): BibleBookEntity?

    @Query(
        """
        SELECT * FROM bible_verses
        WHERE translation_code = :translationCode
          AND book_number = :bookNumber
          AND chapter_number = :chapterNumber
        ORDER BY verse_number ASC
        """
    )
    fun observeChapterVerses(
        translationCode: String,
        bookNumber: Int,
        chapterNumber: Int
    ): Flow<List<BibleVerseEntity>>

    @Query(
        """
        SELECT DISTINCT chapter_number FROM bible_verses
        WHERE translation_code = :translationCode AND book_number = :bookNumber
        ORDER BY chapter_number ASC
        """
    )
    fun observeAvailableChapters(
        translationCode: String,
        bookNumber: Int
    ): Flow<List<Int>>

    @Query(
        """
        SELECT DISTINCT book_number AS bookNumber, chapter_number AS chapterNumber
        FROM bible_verses
        WHERE translation_code = :translationCode
        ORDER BY book_number ASC, chapter_number ASC
        """
    )
    fun observeAvailableBookChapters(translationCode: String): Flow<List<BookChapterPair>>

    @Query(
        """
        SELECT * FROM bible_verses
        WHERE translation_code = :translationCode
          AND (
            LOWER(text) LIKE '%' || LOWER(:query) || '%'
            OR (book_number || ':' || chapter_number) = :query
          )
        ORDER BY book_number ASC, chapter_number ASC, verse_number ASC
        LIMIT 100
        """
    )
    fun searchVerses(translationCode: String, query: String): Flow<List<BibleVerseEntity>>

    @Query(
        """
        SELECT * FROM bible_verses
        WHERE translation_code = :translationCode
        ORDER BY book_number ASC, chapter_number ASC, verse_number ASC
        """
    )
    suspend fun getAllVersesForTranslation(translationCode: String): List<BibleVerseEntity>

    // Bookmarks
    @Query(
        """
        SELECT * FROM bible_bookmarks
        WHERE translation_code = :translationCode
        ORDER BY created_at DESC
        """
    )
    fun observeBookmarks(translationCode: String): Flow<List<BibleBookmarkEntity>>

    @Query("SELECT * FROM bible_bookmarks WHERE verse_id = :verseId LIMIT 1")
    suspend fun getBookmark(verseId: String): BibleBookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(item: BibleBookmarkEntity)

    @Query("DELETE FROM bible_bookmarks WHERE verse_id = :verseId")
    suspend fun deleteBookmark(verseId: String)

    // Favorites
    @Query(
        """
        SELECT * FROM bible_favorites
        WHERE translation_code = :translationCode
        ORDER BY created_at DESC
        """
    )
    fun observeFavorites(translationCode: String): Flow<List<BibleFavoriteEntity>>

    @Query("SELECT * FROM bible_favorites WHERE verse_id = :verseId LIMIT 1")
    suspend fun getFavorite(verseId: String): BibleFavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: BibleFavoriteEntity)

    @Query("DELETE FROM bible_favorites WHERE verse_id = :verseId")
    suspend fun deleteFavorite(verseId: String)

    // Reading History
    @Query(
        """
        SELECT * FROM bible_reading_history
        WHERE translation_code = :translationCode
        ORDER BY opened_at DESC
        LIMIT :limit
        """
    )
    fun observeHistory(translationCode: String, limit: Int = 20): Flow<List<BibleHistoryEntity>>

    @Query(
        """
        DELETE FROM bible_reading_history
        WHERE translation_code = :translationCode
          AND book_number = :bookNumber
          AND chapter_number = :chapterNumber
        """
    )
    suspend fun removeDuplicateHistory(
        translationCode: String,
        bookNumber: Int,
        chapterNumber: Int
    )

    @Insert
    suspend fun insertHistory(item: BibleHistoryEntity)

    @Query("DELETE FROM bible_reading_history WHERE translation_code = :translationCode")
    suspend fun clearHistory(translationCode: String)
}
