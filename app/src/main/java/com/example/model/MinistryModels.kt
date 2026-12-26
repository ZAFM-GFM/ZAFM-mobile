package com.example.model

import java.net.URI
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class ProgramStatus(val wireValue: String, val label: String) {
    DRAFT("draft", "Draft"),
    PUBLISHED("published", "Published");

    companion object {
        fun fromWire(value: String?): ProgramStatus =
            entries.firstOrNull { it.wireValue.equals(value?.trim(), ignoreCase = true) } ?: DRAFT
    }
}

enum class ProgramBucket(val label: String) {
    UPCOMING("Upcoming"),
    ONGOING("Ongoing"),
    PAST("Past"),
    SAVED("Saved")
}

enum class AnnouncementPriority(val wireValue: String, val label: String) {
    NORMAL("normal", "Notice"),
    URGENT("urgent", "Urgent");

    companion object {
        fun fromWire(value: String?): AnnouncementPriority =
            entries.firstOrNull { it.wireValue.equals(value?.trim(), ignoreCase = true) } ?: NORMAL
    }
}

enum class SyncStatus {
    LIVE,
    CACHED,
    OFFLINE,
    UNCONFIGURED
}

data class ChurchProgram(
    val id: String = "",
    val title: String,
    val description: String = "",
    val category: String = "Worship",
    val status: ProgramStatus = ProgramStatus.PUBLISHED,
    val startAtMs: Long,
    val endAtMs: Long? = null,
    val location: String = "",
    val speakerOrHost: String = "",
    val contactInfo: String = "",
    val bannerUrl: String = "",
    val isFeatured: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val isPublished: Boolean get() = status == ProgramStatus.PUBLISHED

    fun bucketAt(nowMs: Long = System.currentTimeMillis()): ProgramBucket {
        val effectiveEnd = endAtMs ?: (startAtMs + DEFAULT_DURATION_MS)
        return when {
            nowMs < startAtMs -> ProgramBucket.UPCOMING
            nowMs in startAtMs..effectiveEnd -> ProgramBucket.ONGOING
            else -> ProgramBucket.PAST
        }
    }

    fun isOnSameDay(targetYear: Int, targetDayOfYear: Int): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = startAtMs }
        return cal.get(Calendar.YEAR) == targetYear && cal.get(Calendar.DAY_OF_YEAR) == targetDayOfYear
    }

    fun formattedDate(): String = DateFormatters.formatDate(startAtMs)

    fun formattedTimeRange(): String {
        val start = DateFormatters.formatTime(startAtMs)
        return if (endAtMs != null && endAtMs > startAtMs) {
            if (DateFormatters.isSameLocalDay(startAtMs, endAtMs)) {
                "$start – ${DateFormatters.formatTime(endAtMs)}"
            } else {
                "$start – ${DateFormatters.formatShortDateTime(endAtMs)}"
            }
        } else {
            start
        }
    }

    fun toShareText(): String = buildString {
        appendLine(title)
        appendLine("ZAFM Global Faith Ministries · $category")
        appendLine("When: ${formattedDate()} at ${formattedTimeRange()}")
        if (location.isNotBlank()) appendLine("Where: $location")
        if (speakerOrHost.isNotBlank()) appendLine("Host/Speaker: $speakerOrHost")
        if (description.isNotBlank()) {
            appendLine()
            appendLine(description.trim())
        }
        if (contactInfo.isNotBlank()) {
            appendLine()
            appendLine("Contact: $contactInfo")
        }
    }

    companion object {
        const val DEFAULT_DURATION_MS = 2L * 60L * 60L * 1000L
        val CATEGORIES = listOf("Worship", "Youth", "Prayer", "Outreach", "Special")
    }
}

data class ChurchAnnouncement(
    val id: String = "",
    val title: String,
    val body: String = "",
    val priority: AnnouncementPriority = AnnouncementPriority.NORMAL,
    val isPublished: Boolean = true,
    val expiresAtMs: Long? = null,
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    fun isActiveAt(nowMs: Long = System.currentTimeMillis()): Boolean =
        isPublished && (expiresAtMs == null || expiresAtMs > nowMs)
}

data class ChurchMinistry(
    val id: String = "",
    val name: String,
    val leaderName: String = "",
    val meetingSchedule: String = "",
    val description: String = "",
    val contactInfo: String = "",
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)

data class AppRemoteContent(
    val id: String = "default",
    val dailyVerseQuote: String = "",
    val dailyVerseRef: String = "",
    val churchMotto: String = "Faith Moves Mountains",
    val updatedAtMs: Long = 0L
)

object DateFormatters {
    private val utcPatterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'"
    )

    fun parseIsoUtc(raw: String?): Long? {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty() || text == "null") return null
        val normalized = normalizeIso(text)
        for (pattern in utcPatterns) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                    isLenient = true
                }
                val parsed = fmt.parse(normalized)
                if (parsed != null) return parsed.time
            }
        }
        return runCatching {
            val fallback = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val clean = normalized.substringBefore('.').substringBefore('+').trimEnd('Z') + "Z"
            fallback.parse(clean)?.time
        }.getOrNull()
    }

    private fun normalizeIso(input: String): String {
        val z = if (input.endsWith("+00:00")) input.removeSuffix("+00:00") + "Z" else input
        val dot = z.indexOf('.')
        if (dot >= 0) {
            val tzIdx = z.indexOfAny(charArrayOf('Z', '+', '-'), startIndex = dot + 1)
            if (tzIdx > dot) {
                val frac = z.substring(dot + 1, tzIdx).take(3).padEnd(3, '0')
                return z.substring(0, dot + 1) + frac + z.substring(tzIdx)
            }
        }
        return z
    }

    fun formatDate(epochMs: Long): String =
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(epochMs))

    fun formatShortDate(epochMs: Long): String =
        SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(epochMs))

    fun formatShortDateTime(epochMs: Long): String =
        SimpleDateFormat("d MMM · HH:mm", Locale.getDefault()).format(Date(epochMs))

    fun formatTime(epochMs: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMs))

    fun isSameLocalDay(aMs: Long, bMs: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = aMs }
        val cb = Calendar.getInstance().apply { timeInMillis = bMs }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    fun formatMonthDayBadge(epochMs: Long): Pair<String, String> {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
        val month = SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time).uppercase(Locale.getDefault())
        val day = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        return month to day
    }
}

fun sanitizeHttpUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    return runCatching {
        val uri = URI(trimmed)
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        if ((scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()) trimmed else null
    }.getOrNull()
}
