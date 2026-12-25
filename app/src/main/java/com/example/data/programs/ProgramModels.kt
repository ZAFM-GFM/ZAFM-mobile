package com.example.data.programs

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class ProgramStatus(val label: String) {
    UPCOMING("Upcoming"),
    ONGOING("Ongoing"),
    PAST("Past")
}

data class ChurchProgram(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val ministry: String,
    val venue: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val isOfficial: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderLeadMinutes: Int = 30,
    val updatedAtEpochMs: Long = 0L,
    val syncedAtEpochMs: Long = 0L
) {
    fun statusAt(nowEpochMs: Long): ProgramStatus =
        ProgramDateHelper.classifyStatus(startEpochMs, endEpochMs, nowEpochMs)

    val dayKey: String
        get() = ProgramDateHelper.dayKeyFor(startEpochMs)
}

object ProgramCategories {
    val all: List<String> = listOf(
        "All",
        "Worship",
        "Youth",
        "Prayer",
        "Outreach",
        "Conference",
        "Choir",
        "Leadership"
    )

    val reminderLeadOptions: List<Pair<Int, String>> = listOf(
        15 to "15 min before",
        30 to "30 min before",
        60 to "1 hour before",
        1440 to "1 day before"
    )
}

data class CalendarDayChip(
    val dayKey: String,
    val dayOfWeekShort: String,
    val dayNumber: String,
    val monthShort: String,
    val programCount: Int,
    val isToday: Boolean
)

/**
 * Pure API-24-compatible date & status helpers for church program filtering,
 * calendar presentation, and reminder trigger computation.
 */
object ProgramDateHelper {
    private const val ONE_HOUR_MS = 60L * 60L * 1000L

    fun classifyStatus(
        startEpochMs: Long,
        endEpochMs: Long,
        nowEpochMs: Long
    ): ProgramStatus {
        val safeEnd = if (endEpochMs > startEpochMs) endEpochMs else startEpochMs + ONE_HOUR_MS
        return when {
            nowEpochMs < startEpochMs -> ProgramStatus.UPCOMING
            nowEpochMs <= safeEnd -> ProgramStatus.ONGOING
            else -> ProgramStatus.PAST
        }
    }

    fun filterByStatus(
        programs: List<ChurchProgram>,
        status: ProgramStatus,
        nowEpochMs: Long
    ): List<ChurchProgram> {
        val matching = programs.filter { it.statusAt(nowEpochMs) == status }
        return when (status) {
            ProgramStatus.UPCOMING -> matching.sortedBy { it.startEpochMs }
            ProgramStatus.ONGOING -> matching.sortedBy { it.endEpochMs }
            ProgramStatus.PAST -> matching.sortedByDescending { it.startEpochMs }
        }
    }

    fun filterPrograms(
        programs: List<ChurchProgram>,
        status: ProgramStatus,
        category: String,
        selectedDayKey: String?,
        nowEpochMs: Long
    ): List<ChurchProgram> = filterByStatus(programs, status, nowEpochMs).filter { program ->
        val matchesCategory = category == "All" ||
            program.category.equals(category, ignoreCase = true) ||
            program.ministry.equals(category, ignoreCase = true)
        val matchesDay = selectedDayKey == null || program.dayKey == selectedDayKey
        matchesCategory && matchesDay
    }

    fun dayKeyFor(
        epochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }
        return fmt.format(Date(epochMs))
    }

    fun buildCalendarStrip(
        programs: List<ChurchProgram>,
        nowEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<CalendarDayChip> {
        val countsByDay = programs.groupingBy { dayKeyFor(it.startEpochMs, timeZone) }.eachCount()
        val todayKey = dayKeyFor(nowEpochMs, timeZone)
        val dowFmt = SimpleDateFormat("EEE", Locale.US).apply { this.timeZone = timeZone }
        val dayNumFmt = SimpleDateFormat("dd", Locale.US).apply { this.timeZone = timeZone }
        val monthFmt = SimpleDateFormat("MMM", Locale.US).apply { this.timeZone = timeZone }

        val keys = linkedSetOf(todayKey)
        programs.sortedBy { it.startEpochMs }.forEach {
            keys.add(dayKeyFor(it.startEpochMs, timeZone))
        }

        val cal = Calendar.getInstance(timeZone)
        return keys.take(14).mapNotNull { key ->
            val parts = key.split("-")
            if (parts.size != 3) return@mapNotNull null
            val year = parts[0].toIntOrNull() ?: return@mapNotNull null
            val month = (parts[1].toIntOrNull() ?: return@mapNotNull null) - 1
            val day = parts[2].toIntOrNull() ?: return@mapNotNull null
            cal.clear()
            cal.set(year, month, day, 12, 0, 0)
            val date = cal.time
            CalendarDayChip(
                dayKey = key,
                dayOfWeekShort = dowFmt.format(date).uppercase(Locale.US),
                dayNumber = dayNumFmt.format(date),
                monthShort = monthFmt.format(date).uppercase(Locale.US),
                programCount = countsByDay[key] ?: 0,
                isToday = key == todayKey
            )
        }
    }

    fun formatDateBadge(
        epochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<String, String> {
        val monthFmt = SimpleDateFormat("MMM", Locale.US).apply { this.timeZone = timeZone }
        val dayFmt = SimpleDateFormat("dd", Locale.US).apply { this.timeZone = timeZone }
        val date = Date(epochMs)
        return monthFmt.format(date).uppercase(Locale.US) to dayFmt.format(date)
    }

    fun formatDateRange(
        startEpochMs: Long,
        endEpochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val dateFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).apply { this.timeZone = timeZone }
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US).apply { this.timeZone = timeZone }
        val startDate = dateFmt.format(Date(startEpochMs))
        val startTime = timeFmt.format(Date(startEpochMs))
        val endTime = timeFmt.format(Date(endEpochMs))
        return if (endEpochMs > startEpochMs) {
            if (dayKeyFor(startEpochMs, timeZone) == dayKeyFor(endEpochMs, timeZone)) {
                "$startDate · $startTime – $endTime"
            } else {
                "$startDate $startTime – ${dateFmt.format(Date(endEpochMs))} $endTime"
            }
        } else {
            "$startDate · $startTime"
        }
    }

    fun formatTimeOnly(
        epochMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US).apply { this.timeZone = timeZone }
        return timeFmt.format(Date(epochMs))
    }

    fun computeReminderTriggerMs(
        startEpochMs: Long,
        leadMinutes: Int
    ): Long = startEpochMs - (leadMinutes.coerceAtLeast(1) * 60_000L)

    fun parseIso8601ToEpochMs(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw.trim()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }.parse(cleaned)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}
