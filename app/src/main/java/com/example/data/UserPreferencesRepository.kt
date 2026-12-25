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
    val bibleTranslationCode: String = "en_kjv",
    val bibleFontSizeSp: Float = 19f,
    val bibleLineSpacing: Float = 1.6f,
    val bibleShowVerseNumbers: Boolean = true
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
        val BIBLE_TRANSLATION = stringPreferencesKey("bible_translation_code")
        val BIBLE_FONT_SIZE = floatPreferencesKey("bible_font_size_sp")
        val BIBLE_LINE_SPACING = floatPreferencesKey("bible_line_spacing")
        val BIBLE_SHOW_VERSE_NUMBERS = booleanPreferencesKey("bible_show_verse_numbers")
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
            bibleTranslationCode = prefs[Keys.BIBLE_TRANSLATION]?.takeIf { it.isNotBlank() } ?: "en_kjv",
            bibleFontSizeSp = (prefs[Keys.BIBLE_FONT_SIZE] ?: 19f).coerceIn(15f, 30f),
            bibleLineSpacing = (prefs[Keys.BIBLE_LINE_SPACING] ?: 1.6f).coerceIn(1.3f, 2.0f),
            bibleShowVerseNumbers = prefs[Keys.BIBLE_SHOW_VERSE_NUMBERS] ?: true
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

    suspend fun setBibleTranslationCode(code: String) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_TRANSLATION] = code
        }
    }

    suspend fun setBibleFontSize(sp: Float) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_FONT_SIZE] = sp.coerceIn(15f, 30f)
        }
    }

    suspend fun setBibleLineSpacing(multiplier: Float) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_LINE_SPACING] = multiplier.coerceIn(1.3f, 2.0f)
        }
    }

    suspend fun setBibleShowVerseNumbers(enabled: Boolean) {
        context.hymnDataStore.edit { prefs ->
            prefs[Keys.BIBLE_SHOW_VERSE_NUMBERS] = enabled
        }
    }

    companion object {
        private const val MAX_RECENTS = 10
    }
}
