package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.bible.BibleBookEntity
import com.example.data.bible.BibleBookmarkEntity
import com.example.data.bible.BibleDao
import com.example.data.bible.BibleFavoriteEntity
import com.example.data.bible.BibleHistoryEntity
import com.example.data.bible.BibleTranslationEntity
import com.example.data.bible.BibleVerseEntity
import com.example.data.programs.ChurchProgramEntity
import com.example.data.programs.ProgramDao

@Database(
    entities = [
        HymnEntity::class,
        BibleTranslationEntity::class,
        BibleBookEntity::class,
        BibleVerseEntity::class,
        BibleBookmarkEntity::class,
        BibleFavoriteEntity::class,
        BibleHistoryEntity::class,
        ChurchProgramEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ZafmDatabase : RoomDatabase() {
    abstract fun hymnDao(): HymnDao
    abstract fun bibleDao(): BibleDao
    abstract fun programDao(): ProgramDao

    companion object {
        private const val DB_NAME = "zafm_hymnal.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bible_translations` (
                        `code` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `short_name` TEXT NOT NULL,
                        `language_code` TEXT NOT NULL,
                        `language_name` TEXT NOT NULL,
                        `license_status` TEXT NOT NULL,
                        `attribution` TEXT NOT NULL,
                        `is_public_domain` INTEGER NOT NULL,
                        `is_offline_complete` INTEGER NOT NULL,
                        `imported_verse_count` INTEGER NOT NULL,
                        PRIMARY KEY(`code`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bible_books` (
                        `translation_code` TEXT NOT NULL,
                        `book_number` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `short_name` TEXT NOT NULL,
                        `testament` TEXT NOT NULL,
                        `chapter_count` INTEGER NOT NULL,
                        PRIMARY KEY(`translation_code`, `book_number`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bible_verses` (
                        `id` TEXT NOT NULL,
                        `translation_code` TEXT NOT NULL,
                        `book_number` INTEGER NOT NULL,
                        `chapter_number` INTEGER NOT NULL,
                        `verse_number` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_bible_verses_translation_code_book_number_chapter_number`
                    ON `bible_verses` (`translation_code`, `book_number`, `chapter_number`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_bible_verses_translation_code`
                    ON `bible_verses` (`translation_code`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bible_bookmarks` (
                        `verse_id` TEXT NOT NULL,
                        `translation_code` TEXT NOT NULL,
                        `book_number` INTEGER NOT NULL,
                        `book_name` TEXT NOT NULL,
                        `chapter_number` INTEGER NOT NULL,
                        `verse_number` INTEGER NOT NULL,
                        `verse_text` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        PRIMARY KEY(`verse_id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bible_favorites` (
                        `verse_id` TEXT NOT NULL,
                        `translation_code` TEXT NOT NULL,
                        `book_number` INTEGER NOT NULL,
                        `book_name` TEXT NOT NULL,
                        `chapter_number` INTEGER NOT NULL,
                        `verse_number` INTEGER NOT NULL,
                        `verse_text` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        PRIMARY KEY(`verse_id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bible_reading_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `translation_code` TEXT NOT NULL,
                        `book_number` INTEGER NOT NULL,
                        `book_name` TEXT NOT NULL,
                        `chapter_number` INTEGER NOT NULL,
                        `opened_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `church_programs` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `ministry` TEXT NOT NULL,
                        `venue` TEXT NOT NULL,
                        `start_epoch_ms` INTEGER NOT NULL,
                        `end_epoch_ms` INTEGER NOT NULL,
                        `is_official` INTEGER NOT NULL,
                        `reminder_enabled` INTEGER NOT NULL,
                        `reminder_lead_minutes` INTEGER NOT NULL,
                        `updated_at_epoch_ms` INTEGER NOT NULL,
                        `synced_at_epoch_ms` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: ZafmDatabase? = null

        fun getInstance(context: Context): ZafmDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZafmDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }

        fun createInMemory(context: Context): ZafmDatabase =
            Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                ZafmDatabase::class.java
            ).allowMainThreadQueries().build()
    }
}
