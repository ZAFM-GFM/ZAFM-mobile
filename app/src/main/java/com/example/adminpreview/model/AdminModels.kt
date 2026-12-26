// TEMPORARY ADMIN PREVIEW COPY of :admin — delete app/src/main/java/com/example/adminpreview/ when switching preview back to ZAFM Worship.
package com.example.adminpreview.model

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

enum class AnnouncementPriority(val wireValue: String, val label: String) {
    NORMAL("normal", "Notice"),
    URGENT("urgent", "Urgent");

    companion object {
        fun fromWire(value: String?): AnnouncementPriority =
            entries.firstOrNull { it.wireValue.equals(value?.trim(), ignoreCase = true) } ?: NORMAL
    }
}

data class ChurchProgram(
    val id: String = "",
    val title: String,
    val description: String = "",
    val category: String = "Worship",
    val status: ProgramStatus = ProgramStatus.DRAFT,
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

    companion object {
        val CATEGORIES = listOf("Worship", "Youth", "Prayer", "Outreach", "Special")
    }
}

data class ChurchAnnouncement(
    val id: String = "",
    val title: String,
    val body: String = "",
    val priority: AnnouncementPriority = AnnouncementPriority.NORMAL,
    val isPublished: Boolean = false,
    val expiresAtMs: Long? = null,
    val updatedAtMs: Long = System.currentTimeMillis()
)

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
    val churchMotto: String = "Faith Moves Mountains"
)

data class SupabaseSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val expiresAtEpochSec: Long
) {
    fun isExpired(nowEpochSec: Long = System.currentTimeMillis() / 1000L): Boolean =
        nowEpochSec >= (expiresAtEpochSec - 45L)
}

data class AdminProfile(
    val id: String,
    val email: String,
    val fullName: String,
    val role: String
) {
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
}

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

    fun formatIsoUtc(epochMs: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(epochMs))

    fun formatDate(epochMs: Long): String =
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(epochMs))

    fun formatShortDateTime(epochMs: Long): String =
        SimpleDateFormat("d MMM · HH:mm", Locale.getDefault()).format(Date(epochMs))

    fun formatTime(epochMs: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMs))

    fun formatDateInput(epochMs: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(epochMs))

    fun formatTimeInput(epochMs: Long): String =
        SimpleDateFormat("HH:mm", Locale.US).format(Date(epochMs))

    fun parseLocalDateAndTime(dateStr: String, timeStr: String): Long? {
        val d = dateStr.trim()
        val t = timeStr.trim().ifEmpty { "09:00" }
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getDefault()
        }
        return runCatching { fmt.parse("$d $t")?.time }.getOrNull()
    }

    fun isSameLocalDay(aMs: Long, bMs: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = aMs }
        val cb = Calendar.getInstance().apply { timeInMillis = bMs }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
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
