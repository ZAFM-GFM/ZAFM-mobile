package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SortMode
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hymnDataStore: DataStore<Preferences> by preferencesDataStore(name = "zafm_hymns_prefs")

data class UserPreferences(
    val favoriteIds: Set<Int> = emptySet(),
    val recentIds: List<Int> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontSizeSp: Float = 19f,
    val keepScreenOn: Boolean = true,
    val highlightChorus: Boolean = true,
    val centerLyrics: Boolean = false,
    val sortMode: SortMode = SortMode.NUMERICAL,
    val hasSeenQuickActionsTip: Boolean = false,
    val bibleBookmarkKeys: Set<String> = emptySet(),
    val bibleLastBook: Int = 1,
    val bibleLastChapter: Int = 1,
    val bibleLastTranslation: String = "en",
    val bibleLineSpacing: Float = 1.58f,
    val bibleReaderTone: String = "DEFAULT",
    val bibleAutoScrollSpeed: Float = 1.0f,
    val bibleAutoAdvanceChapter: Boolean = true,
    val bibleParagraphMode: Boolean = false,
    val savedProgramIds: Set<String> = emptySet(),
    val hymnNotes: Map<Int, String> = emptyMap()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITES = stringPreferencesKey("favorite_ids")
        val RECENTS = stringPreferencesKey("recent_ids")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SIZE = floatPreferencesKey("font_size_sp")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val HIGHLIGHT_CHORUS = booleanPreferencesKey("highlight_chorus")
        val CENTER_LYRICS = booleanPreferencesKey("center_lyrics")
        val SORT_MODE = stringPreferencesKey("sort_mode")
        val QUICK_ACTIONS_TIP_SEEN = booleanPreferencesKey("quick_actions_tip_seen")
        val BIBLE_BOOKMARKS = stringPreferencesKey("bible_bookmark_keys")
        val BIBLE_LAST_BOOK = androidx.datastore.preferences.core.intPreferencesKey("bible_last_book")
        val BIBLE_LAST_CHAPTER = androidx.datastore.preferences.core.intPreferencesKey("bible_last_chapter")
        val BIBLE_LAST_TRANSLATION = stringPreferencesKey("bible_last_translation")
        val BIBLE_LINE_SPACING = floatPreferencesKey("bible_line_spacing")
        val BIBLE_READER_TONE = stringPreferencesKey("bible_reader_tone")
        val BIBLE_AUTO_SCROLL_SPEED = floatPreferencesKey("bible_auto_scroll_speed")
        val BIBLE_AUTO_ADVANCE = booleanPreferencesKey("bible_auto_advance_chapter")
        val BIBLE_PARAGRAPH_MODE = booleanPreferencesKey("bible_paragraph_mode")
        val SAVED_PROGRAM_IDS = stringPreferencesKey("saved_program_ids")
        val HYMN_NOTES_JSON = stringPreferencesKey("hymn_notes_json")
    }

    val preferences: Flow<UserPreferences> = context.hymnDataStore.data.map { prefs ->
        val favs = prefs[Keys.FAVORITES]
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.toSet()
            ?: emptySet()

        val recents = prefs[Keys.RECENTS]
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?: emptyList()

        val theme = prefs[Keys.THEME_MODE]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrNull()
        } ?: ThemeMode.SYSTEM

        val sort = prefs[Keys.SORT_MODE]?.let {
            runCatching { SortMode.valueOf(it) }.getOrNull()
        } ?: SortMode.NUMERICAL

        val bibleBookmarks = prefs[Keys.BIBLE_BOOKMARKS]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()

        val savedPrograms = prefs[Keys.SAVED_PROGRAM_IDS]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()

        val hymnNotes = prefs[Keys.HYMN_NOTES_JSON]?.let { raw ->
            runCatching {
                val obj = org.json.JSONObject(raw)
                buildMap<Int, String> {
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val id = k.toIntOrNull() ?: continue
                        val note = obj.optString(k)
                        if (note.isNotBlank()) put(id, note)
                    }
                }
            }.getOrDefault(emptyMap())
        } ?: emptyMap()

        UserPreferences(
            favoriteIds = favs,
            recentIds = recents,
            themeMode = theme,
            fontSizeSp = (prefs[Keys.FONT_SIZE] ?: 19f).coerceIn(15f, 28f),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            highlightChorus = prefs[Keys.HIGHLIGHT_CHORUS] ?: true,
            centerLyrics = prefs[Keys.CENTER_LYRICS] ?: false,
            sortMode = sort,
            hasSeenQuickActionsTip = prefs[Keys.QUICK_ACTIONS_TIP_SEEN] ?: false,
            bibleBookmarkKeys = bibleBookmarks,
            bibleLastBook = (prefs[Keys.BIBLE_LAST_BOOK] ?: 1).coerceIn(1, 66),
            bibleLastChapter = (prefs[Keys.BIBLE_LAST_CHAPTER] ?: 1).coerceAtLeast(1),
            bibleLastTranslation = prefs[Keys.BIBLE_LAST_TRANSLATION] ?: "en",
            bibleLineSpacing = (prefs[Keys.BIBLE_LINE_SPACING] ?: 1.58f).coerceIn(1.3f, 2.0f),
            bibleReaderTone = prefs[Keys.BIBLE_READER_TONE] ?: "DEFAULT",
            bibleAutoScrollSpeed = (prefs[Keys.BIBLE_AUTO_SCROLL_SPEED] ?: 1.0f).coerceIn(0.4f, 3.0f),
            bibleAutoAdvanceChapter = prefs[Keys.BIBLE_AUTO_ADVANCE] ?: true,
            bibleParagraphMode = prefs[Keys.BIBLE_PARAGRAPH_MODE] ?: false,
            savedProgramIds = savedPrograms,
            hymnNotes = hymnNotes
        )
    }

    suspend fun toggleFavorite(hymnId: Int) {
        context.hymnDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]
                ?.split(",")
                ?.mapNotNull { it.trim().toIntOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(hymnId)) {
                current.remove(hymnId)
            }
            prefs[Keys.FAVORITES] = current.sorted().joinToString(",")
        }
    }

    suspend fun recordRecent(hymnId: Int) {
        context.hymnDataStore.edit { prefs ->
            val current = prefs[Keys.RECENTS]
                ?.split(",")
                ?.mapNotNull { it.trim().toIntOrNull() }
                ?.toMutableList()
                ?: mutableListOf()
            current.remove(hymnId)
            current.add(0, hymnId)
            val trimmed = current.take(MAX_RECENTS)
            prefs[Keys.RECENTS] = trimmed.joinToString(",")
        }
    }

    suspend fun clearRecents() {
        context.hymnDataStore.edit { prefs ->
            prefs.remove(Keys.RECENTS)
        }
    }

    suspend fun restoreRecents(ids: List<Int>) {
        if (ids.isEmpty()) return
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.RECENTS] = ids.take(MAX_RECENTS).joinToString(",")
        }
    }

    suspend fun markQuickActionsTipSeen() {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.QUICK_ACTIONS_TIP_SEEN] = true
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setFontSize(sp: Float) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE] = sp.coerceIn(15f, 28f)
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun setHighlightChorus(enabled: Boolean) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.HIGHLIGHT_CHORUS] = enabled
        }
    }

    suspend fun setCenterLyrics(enabled: Boolean) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.CENTER_LYRICS] = enabled
        }
    }

    suspend fun setSortMode(mode: SortMode) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.SORT_MODE] = mode.name
        }
    }

    suspend fun toggleBibleBookmark(bookmarkKey: String) {
        val clean = bookmarkKey.trim()
        if (clean.isEmpty()) return
        context.hymnDataStore.edit { prefs ->
            val current = prefs[Keys.BIBLE_BOOKMARKS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(clean)) {
                current.remove(clean)
            }
            prefs[Keys.BIBLE_BOOKMARKS] = current.sorted().joinToString(",")
        }
    }

    suspend fun saveBibleLastRead(bookNumber: Int, chapter: Int, translationCode: String) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_LAST_BOOK] = bookNumber.coerceIn(1, 66)
            prefs[Keys.BIBLE_LAST_CHAPTER] = chapter.coerceAtLeast(1)
            prefs[Keys.BIBLE_LAST_TRANSLATION] = translationCode
        }
    }

    suspend fun setBibleLineSpacing(multiplier: Float) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_LINE_SPACING] = multiplier.coerceIn(1.3f, 2.0f)
        }
    }

    suspend fun setBibleReaderTone(tone: String) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_READER_TONE] = tone
        }
    }

    suspend fun setBibleAutoScrollSpeed(speed: Float) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_AUTO_SCROLL_SPEED] = speed.coerceIn(0.4f, 3.0f)
        }
    }

    suspend fun setBibleAutoAdvanceChapter(enabled: Boolean) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_AUTO_ADVANCE] = enabled
        }
    }

    suspend fun setBibleParagraphMode(enabled: Boolean) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_PARAGRAPH_MODE] = enabled
        }
    }

    suspend fun toggleSavedProgram(programId: String) {
        val clean = programId.trim()
        if (clean.isEmpty()) return
        context.hymnDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_PROGRAM_IDS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(clean)) {
                current.remove(clean)
            }
            prefs[Keys.SAVED_PROGRAM_IDS] = current.sorted().joinToString(",")
        }
    }

    suspend fun saveHymnNote(hymnId: Int, note: String) {
        context.hymnDataStore.edit { prefs ->
            val obj = prefs[Keys.HYMN_NOTES_JSON]?.let { raw ->
                runCatching { org.json.JSONObject(raw) }.getOrNull()
            } ?: org.json.JSONObject()
            val trimmed = note.trim()
            if (trimmed.isEmpty()) {
                obj.remove(hymnId.toString())
            } else {
                obj.put(hymnId.toString(), trimmed.take(2000))
            }
            prefs[Keys.HYMN_NOTES_JSON] = obj.toString()
        }
    }

    companion object {
        private const val MAX_RECENTS = 10
    }
}
