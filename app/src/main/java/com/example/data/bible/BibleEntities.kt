package com.example.data.bible

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "bible_translations")
data class BibleTranslationEntity(
    @PrimaryKey
    val code: String,
    val name: String,
    @ColumnInfo(name = "short_name")
    val shortName: String,
    @ColumnInfo(name = "language_code")
    val languageCode: String,
    @ColumnInfo(name = "language_name")
    val languageName: String,
    @ColumnInfo(name = "license_status")
    val licenseStatus: String,
    val attribution: String,
    @ColumnInfo(name = "is_public_domain")
    val isPublicDomain: Boolean,
    @ColumnInfo(name = "is_offline_complete")
    val isOfflineComplete: Boolean,
    @ColumnInfo(name = "imported_verse_count")
    val importedVerseCount: Int
)

@Entity(
    tableName = "bible_books",
    primaryKeys = ["translation_code", "book_number"]
)
data class BibleBookEntity(
    @ColumnInfo(name = "translation_code")
    val translationCode: String,
    @ColumnInfo(name = "book_number")
    val bookNumber: Int,
    val name: String,
    @ColumnInfo(name = "short_name")
    val shortName: String,
    val testament: String,
    @ColumnInfo(name = "chapter_count")
    val chapterCount: Int
)

@Entity(
    tableName = "bible_verses",
    indices = [
        Index(value = ["translation_code", "book_number", "chapter_number"]),
        Index(value = ["translation_code"])
    ]
)
data class BibleVerseEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "translation_code")
    val translationCode: String,
    @ColumnInfo(name = "book_number")
    val bookNumber: Int,
    @ColumnInfo(name = "chapter_number")
    val chapterNumber: Int,
    @ColumnInfo(name = "verse_number")
    val verseNumber: Int,
    val text: String
)

@Entity(tableName = "bible_bookmarks")
data class BibleBookmarkEntity(
    @PrimaryKey
    @ColumnInfo(name = "verse_id")
    val verseId: String,
    @ColumnInfo(name = "translation_code")
    val translationCode: String,
    @ColumnInfo(name = "book_number")
    val bookNumber: Int,
    @ColumnInfo(name = "book_name")
    val bookName: String,
    @ColumnInfo(name = "chapter_number")
    val chapterNumber: Int,
    @ColumnInfo(name = "verse_number")
    val verseNumber: Int,
    @ColumnInfo(name = "verse_text")
    val verseText: String,
    val note: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)

@Entity(tableName = "bible_favorites")
data class BibleFavoriteEntity(
    @PrimaryKey
    @ColumnInfo(name = "verse_id")
    val verseId: String,
    @ColumnInfo(name = "translation_code")
    val translationCode: String,
    @ColumnInfo(name = "book_number")
    val bookNumber: Int,
    @ColumnInfo(name = "book_name")
    val bookName: String,
    @ColumnInfo(name = "chapter_number")
    val chapterNumber: Int,
    @ColumnInfo(name = "verse_number")
    val verseNumber: Int,
    @ColumnInfo(name = "verse_text")
    val verseText: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)

@Entity(tableName = "bible_reading_history")
data class BibleHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "translation_code")
    val translationCode: String,
    @ColumnInfo(name = "book_number")
    val bookNumber: Int,
    @ColumnInfo(name = "book_name")
    val bookName: String,
    @ColumnInfo(name = "chapter_number")
    val chapterNumber: Int,
    @ColumnInfo(name = "opened_at")
    val openedAt: Long
)

data class BibleVerseWithMeta(
    val id: String,
    val translationCode: String,
    val bookNumber: Int,
    val bookName: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val text: String,
    val isBookmarked: Boolean = false,
    val isFavorite: Boolean = false
) {
    val reference: String
        get() = "$bookName $chapterNumber:$verseNumber"
}
