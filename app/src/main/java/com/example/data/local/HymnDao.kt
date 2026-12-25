package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HymnDao {

    @Query("SELECT * FROM hymns ORDER BY page_number ASC, id ASC")
    fun observeAllByPage(): Flow<List<HymnEntity>>

    @Query("SELECT * FROM hymns ORDER BY LOWER(title) ASC, page_number ASC")
    fun observeAllByTitle(): Flow<List<HymnEntity>>

    @Query(
        """
        SELECT * FROM hymns
        WHERE (
            :category = 'All'
            OR (:category = 'Audio' AND (
                (audio_asset IS NOT NULL AND audio_asset != '')
                OR (audio_url IS NOT NULL AND audio_url != '')
                OR (local_audio_path IS NOT NULL AND local_audio_path != '')
            ))
            OR LOWER(category) = LOWER(:category)
        )
        AND (
            :query = ''
            OR searchable_text LIKE '%' || LOWER(:query) || '%'
            OR ('page ' || page_number) LIKE '%' || LOWER(:query) || '%'
        )
        ORDER BY page_number ASC, id ASC
        """
    )
    fun searchByPage(query: String, category: String): Flow<List<HymnEntity>>

    @Query(
        """
        SELECT * FROM hymns
        WHERE (
            :category = 'All'
            OR (:category = 'Audio' AND (
                (audio_asset IS NOT NULL AND audio_asset != '')
                OR (audio_url IS NOT NULL AND audio_url != '')
                OR (local_audio_path IS NOT NULL AND local_audio_path != '')
            ))
            OR LOWER(category) = LOWER(:category)
        )
        AND (
            :query = ''
            OR searchable_text LIKE '%' || LOWER(:query) || '%'
            OR ('page ' || page_number) LIKE '%' || LOWER(:query) || '%'
        )
        ORDER BY LOWER(title) ASC, page_number ASC
        """
    )
    fun searchByTitle(query: String, category: String): Flow<List<HymnEntity>>

    @Query("SELECT * FROM hymns WHERE is_favorite = 1 ORDER BY page_number ASC, id ASC")
    fun observeFavorites(): Flow<List<HymnEntity>>

    @Query(
        """
        SELECT * FROM hymns
        WHERE last_played_at IS NOT NULL
        ORDER BY last_played_at DESC
        LIMIT :limit
        """
    )
    fun observeRecentlyPlayed(limit: Int = 10): Flow<List<HymnEntity>>

    @Query("SELECT * FROM hymns WHERE id = :id LIMIT 1")
    fun observeHymnById(id: Int): Flow<HymnEntity?>

    @Query("SELECT * FROM hymns WHERE id = :id LIMIT 1")
    suspend fun getHymnById(id: Int): HymnEntity?

    @Query("SELECT COUNT(*) FROM hymns")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(hymns: List<HymnEntity>)

    @Upsert
    suspend fun upsertAll(hymns: List<HymnEntity>)

    @Query("UPDATE hymns SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE hymns SET last_played_at = :timestamp, last_position_ms = :positionMs WHERE id = :id")
    suspend fun recordPlayback(id: Int, timestamp: Long, positionMs: Int)

    @Query("UPDATE hymns SET last_played_at = :timestamp WHERE id = :id")
    suspend fun setLastPlayedAt(id: Int, timestamp: Long)

    @Query("UPDATE hymns SET last_position_ms = :positionMs WHERE id = :id")
    suspend fun updatePlaybackPosition(id: Int, positionMs: Int)

    @Query("UPDATE hymns SET last_played_at = NULL, last_position_ms = 0")
    suspend fun clearRecentHistory()

    @Query("UPDATE hymns SET download_status = :status, local_audio_path = :localPath WHERE id = :id")
    suspend fun updateAudioDownload(id: Int, status: String, localPath: String?)

    @Query("UPDATE hymns SET audio_asset = :audioAsset, audio_url = :audioUrl, download_status = CASE WHEN :audioAsset IS NOT NULL AND :audioAsset != '' THEN 'BUNDLED' ELSE download_status END WHERE id = :id")
    suspend fun refreshAudioSource(id: Int, audioAsset: String?, audioUrl: String?)
}
