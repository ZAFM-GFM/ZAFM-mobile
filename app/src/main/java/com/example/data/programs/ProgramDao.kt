package com.example.data.programs

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramDao {

    @Query("SELECT * FROM church_programs ORDER BY start_epoch_ms ASC")
    fun observeAll(): Flow<List<ChurchProgramEntity>>

    @Query("SELECT * FROM church_programs ORDER BY start_epoch_ms ASC")
    suspend fun getAllOnce(): List<ChurchProgramEntity>

    @Query("SELECT * FROM church_programs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ChurchProgramEntity?

    @Upsert
    suspend fun upsertAll(items: List<ChurchProgramEntity>)

    @Query("DELETE FROM church_programs WHERE id NOT IN (:keepIds)")
    suspend fun deleteNotIn(keepIds: List<String>)

    @Query("DELETE FROM church_programs")
    suspend fun deleteAll()

    @Query(
        """
        UPDATE church_programs
        SET reminder_enabled = :enabled, reminder_lead_minutes = :leadMinutes
        WHERE id = :id
        """
    )
    suspend fun updateReminder(id: String, enabled: Boolean, leadMinutes: Int)

    /**
     * Replaces cached programs with the latest authorized Supabase snapshot while
     * preserving local reminder preferences chosen on this device.
     */
    @Transaction
    suspend fun replaceFromSync(incoming: List<ChurchProgramEntity>, syncedAtMs: Long) {
        if (incoming.isEmpty()) {
            deleteAll()
            return
        }
        val existingById = getAllOnce().associateBy { it.id }
        val merged = incoming.map { item ->
            val previous = existingById[item.id]
            item.copy(
                reminderEnabled = previous?.reminderEnabled ?: false,
                reminderLeadMinutes = previous?.reminderLeadMinutes ?: item.reminderLeadMinutes,
                syncedAtEpochMs = syncedAtMs
            )
        }
        deleteNotIn(merged.map { it.id })
        upsertAll(merged)
    }
}
