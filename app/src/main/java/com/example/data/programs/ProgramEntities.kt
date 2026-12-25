package com.example.data.programs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "church_programs")
data class ChurchProgramEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val ministry: String,
    val venue: String,
    @ColumnInfo(name = "start_epoch_ms")
    val startEpochMs: Long,
    @ColumnInfo(name = "end_epoch_ms")
    val endEpochMs: Long,
    @ColumnInfo(name = "is_official")
    val isOfficial: Boolean = true,
    @ColumnInfo(name = "reminder_enabled")
    val reminderEnabled: Boolean = false,
    @ColumnInfo(name = "reminder_lead_minutes")
    val reminderLeadMinutes: Int = 30,
    @ColumnInfo(name = "updated_at_epoch_ms")
    val updatedAtEpochMs: Long = 0L,
    @ColumnInfo(name = "synced_at_epoch_ms")
    val syncedAtEpochMs: Long = 0L
)

fun ChurchProgramEntity.toDomain(): ChurchProgram = ChurchProgram(
    id = id,
    title = title,
    description = description,
    category = category,
    ministry = ministry,
    venue = venue,
    startEpochMs = startEpochMs,
    endEpochMs = endEpochMs,
    isOfficial = isOfficial,
    reminderEnabled = reminderEnabled,
    reminderLeadMinutes = reminderLeadMinutes,
    updatedAtEpochMs = updatedAtEpochMs,
    syncedAtEpochMs = syncedAtEpochMs
)

fun ChurchProgram.toEntity(): ChurchProgramEntity = ChurchProgramEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    ministry = ministry,
    venue = venue,
    startEpochMs = startEpochMs,
    endEpochMs = endEpochMs,
    isOfficial = isOfficial,
    reminderEnabled = reminderEnabled,
    reminderLeadMinutes = reminderLeadMinutes,
    updatedAtEpochMs = updatedAtEpochMs,
    syncedAtEpochMs = syncedAtEpochMs
)
