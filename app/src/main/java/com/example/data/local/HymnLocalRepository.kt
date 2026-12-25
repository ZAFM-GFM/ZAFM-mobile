package com.example.data.local

import com.example.model.AudioDownloadStatus
import com.example.model.Hymn
import com.example.model.SortMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed repository serving hymn metadata, full-text search across title,
 * page number, and lyrics, favourites, recently played history, and offline
 * audio download state.
 */
class HymnLocalRepository(
    private val hymnDao: HymnDao,
    private val seedLoader: suspend () -> List<Hymn>,
    private val legacyFavoritesProvider: suspend () -> Set<Int> = { emptySet() },
    private val legacyRecentsProvider: suspend () -> List<Int> = { emptyList() },
    private val nowMillis: () -> Long = { System.currentTimeMillis() }
) {
    fun observeAllHymns(sortMode: SortMode = SortMode.NUMERICAL): Flow<List<Hymn>> {
        val source = when (sortMode) {
            SortMode.NUMERICAL -> hymnDao.observeAllByPage()
            SortMode.ALPHABETICAL -> hymnDao.observeAllByTitle()
        }
        return source.map { list -> list.map { it.toDomain() } }
    }

    fun searchHymns(
        query: String,
        category: String = "All",
        sortMode: SortMode = SortMode.NUMERICAL
    ): Flow<List<Hymn>> {
        val trimmed = query.trim()
        val normalizedCategory = category.trim().ifEmpty { "All" }
        val source = when (sortMode) {
            SortMode.NUMERICAL -> hymnDao.searchByPage(trimmed, normalizedCategory)
            SortMode.ALPHABETICAL -> hymnDao.searchByTitle(trimmed, normalizedCategory)
        }
        return source.map { list -> list.map { it.toDomain() } }
    }

    fun observeFavorites(): Flow<List<Hymn>> =
        hymnDao.observeFavorites().map { list -> list.map { it.toDomain() } }

    fun observeRecentlyPlayed(limit: Int = MAX_RECENTS): Flow<List<Hymn>> =
        hymnDao.observeRecentlyPlayed(limit).map { list -> list.map { it.toDomain() } }

    fun observeHymnById(id: Int): Flow<Hymn?> =
        hymnDao.observeHymnById(id).map { it?.toDomain() }

    suspend fun getHymnById(id: Int): Hymn? = withContext(Dispatchers.IO) {
        hymnDao.getHymnById(id)?.toDomain()
    }

    suspend fun ensureSeeded(): Int = withContext(Dispatchers.IO) {
        val bundled = seedLoader()
        if (bundled.isEmpty()) return@withContext hymnDao.count()

        val existingCount = hymnDao.count()
        if (existingCount == 0) {
            val legacyFavs = runCatching { legacyFavoritesProvider() }.getOrDefault(emptySet())
            val legacyRecents = runCatching { legacyRecentsProvider() }.getOrDefault(emptyList())
            val baseTime = nowMillis()
            val entities = bundled.map { hymn ->
                val recentIndex = legacyRecents.indexOf(hymn.id)
                val playedAt = if (recentIndex >= 0) baseTime - recentIndex else null
                hymn.toEntity(
                    isFavoriteOverride = hymn.id in legacyFavs,
                    lastPlayedAtOverride = playedAt,
                    lastPositionMsOverride = 0
                )
            }
            hymnDao.upsertAll(entities)
        } else {
            // Insert any newly added bundled hymns without wiping user favourites or history
            hymnDao.insertAllIgnore(bundled.map { it.toEntity() })
            bundled.filter { it.hasAudio }.forEach { hymn ->
                hymnDao.refreshAudioSource(
                    id = hymn.id,
                    audioAsset = hymn.audioAsset,
                    audioUrl = hymn.audioUrl
                )
            }
        }
        hymnDao.count()
    }

    suspend fun toggleFavorite(hymnId: Int): Boolean = withContext(Dispatchers.IO) {
        val current = hymnDao.getHymnById(hymnId) ?: return@withContext false
        val next = !current.isFavorite
        hymnDao.setFavorite(hymnId, next)
        next
    }

    suspend fun setFavorite(hymnId: Int, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        hymnDao.setFavorite(hymnId, isFavorite)
    }

    suspend fun recordRecent(hymnId: Int, positionMs: Int? = null) = withContext(Dispatchers.IO) {
        val ts = nowMillis()
        if (positionMs != null) {
            hymnDao.recordPlayback(hymnId, ts, positionMs.coerceAtLeast(0))
        } else {
            hymnDao.setLastPlayedAt(hymnId, ts)
        }
    }

    suspend fun updatePlaybackPosition(hymnId: Int, positionMs: Int) = withContext(Dispatchers.IO) {
        hymnDao.updatePlaybackPosition(hymnId, positionMs.coerceAtLeast(0))
    }

    suspend fun clearRecents() = withContext(Dispatchers.IO) {
        hymnDao.clearRecentHistory()
    }

    suspend fun restoreRecents(ids: List<Int>) = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) return@withContext
        val baseTime = nowMillis()
        ids.take(MAX_RECENTS).forEachIndexed { index, id ->
            hymnDao.setLastPlayedAt(id, baseTime - index)
        }
    }

    suspend fun updateAudioDownload(
        hymnId: Int,
        status: AudioDownloadStatus,
        localPath: String?
    ) = withContext(Dispatchers.IO) {
        hymnDao.updateAudioDownload(hymnId, status.name, localPath)
    }

    companion object {
        const val MAX_RECENTS = 10
    }
}
