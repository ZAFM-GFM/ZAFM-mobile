package com.example.data

import com.example.model.AnnouncementPriority
import com.example.model.AppRemoteContent
import com.example.model.ChurchAnnouncement
import com.example.model.ChurchMinistry
import com.example.model.ChurchProgram
import com.example.model.DateFormatters
import com.example.model.ProgramStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class SupabaseException(
    val statusCode: Int,
    override val message: String
) : Exception(message)

/**
 * Strictly read-only public Supabase client for the ZAFM Worship worshipper app.
 * Administrative authentication and content management live in the standalone :admin app module.
 */
class SupabaseClient {

    private fun requireConfigured() {
        if (!SupabaseConfig.isConfigured) {
            throw SupabaseException(
                statusCode = 0,
                message = "Live church updates are not connected yet."
            )
        }
    }

    suspend fun fetchPrograms(): List<ChurchProgram> = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = get("/rest/v1/programs?select=*&status=eq.published&order=start_at.asc")
        val arr = JSONArray(body)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                parseProgram(arr.getJSONObject(i))?.let { add(it) }
            }
        }
    }

    suspend fun fetchAnnouncements(): List<ChurchAnnouncement> = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = get("/rest/v1/announcements?select=*&is_published=eq.true&order=created_at.desc")
        val arr = JSONArray(body)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                add(parseAnnouncement(arr.getJSONObject(i)))
            }
        }
    }

    suspend fun fetchMinistries(): List<ChurchMinistry> = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = get("/rest/v1/ministries?select=*&is_active=eq.true&order=sort_order.asc,name.asc")
        val arr = JSONArray(body)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                add(parseMinistry(arr.getJSONObject(i)))
            }
        }
    }

    suspend fun fetchAppContent(): AppRemoteContent? = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = get("/rest/v1/app_content?select=*&id=eq.default&limit=1")
        val arr = JSONArray(body)
        if (arr.length() == 0) return@withContext null
        parseAppContent(arr.getJSONObject(0))
    }

    /**
     * Public write-only submission for member feedback & prayer requests.
     * Matches column-level INSERT grants on public.feedback (never reads or sets status/admin_note).
     */
    suspend fun submitFeedback(
        category: String,
        senderName: String,
        contactInfo: String,
        subject: String,
        message: String,
        rating: Int?
    ) = withContext(Dispatchers.IO) {
        requireConfigured()
        val cleanMessage = message.trim()
        if (cleanMessage.length < 3) {
            throw SupabaseException(400, "Please enter a message of at least 3 characters.")
        }
        val payload = JSONObject()
            .put("category", category.trim().ifBlank { "General" })
            .put("sender_name", senderName.trim().take(100))
            .put("contact_info", contactInfo.trim().take(140))
            .put("subject", subject.trim().take(140))
            .put("message", cleanMessage.take(2000))
        if (rating != null && rating in 1..5) {
            payload.put("rating", rating)
        }
        postJson("/rest/v1/feedback", payload.toString())
    }

    private fun postJson(path: String, jsonBody: String): String {
        val conn = (URL("${SupabaseConfig.baseUrl}$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            doOutput = true
            setRequestProperty("apikey", SupabaseConfig.anonKey)
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Authorization", "Bearer ${SupabaseConfig.anonKey}")
            setRequestProperty("Prefer", "return=minimal")
        }
        return try {
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader -> reader.readText() }
            }.orEmpty()
            if (code !in 200..299) {
                throw SupabaseException(code, extractErrorMessage(code, text))
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun get(path: String): String {
        val conn = (URL("${SupabaseConfig.baseUrl}$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            setRequestProperty("apikey", SupabaseConfig.anonKey)
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer ${SupabaseConfig.anonKey}")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader -> reader.readText() }
            }.orEmpty()
            if (code !in 200..299) {
                throw SupabaseException(code, extractErrorMessage(code, text))
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun extractErrorMessage(statusCode: Int, rawBody: String): String {
        val parsed = runCatching {
            val obj = JSONObject(rawBody)
            obj.optString("message").ifBlank { obj.optString("hint") }
        }.getOrNull().orEmpty()
        return when {
            parsed.isNotBlank() -> parsed
            statusCode == 404 -> "Church schedule is not initialized yet."
            else -> "Unable to load updates (HTTP $statusCode)."
        }
    }

    private fun parseProgram(obj: JSONObject): ChurchProgram? {
        val startMs = DateFormatters.parseIsoUtc(obj.optString("start_at")) ?: return null
        val endMs = DateFormatters.parseIsoUtc(obj.optString("end_at"))
        val updatedMs = DateFormatters.parseIsoUtc(obj.optString("updated_at")) ?: startMs
        return ChurchProgram(
            id = obj.optString("id"),
            title = obj.optString("title"),
            description = obj.optString("description"),
            category = obj.optString("category", "Worship").ifBlank { "Worship" },
            status = ProgramStatus.fromWire(obj.optString("status")),
            startAtMs = startMs,
            endAtMs = endMs,
            location = obj.optString("location"),
            speakerOrHost = obj.optString("speaker_or_host"),
            contactInfo = obj.optString("contact_info"),
            bannerUrl = obj.optString("banner_url"),
            isFeatured = obj.optBoolean("is_featured", false),
            updatedAtMs = updatedMs
        )
    }

    private fun parseAnnouncement(obj: JSONObject): ChurchAnnouncement = ChurchAnnouncement(
        id = obj.optString("id"),
        title = obj.optString("title"),
        body = obj.optString("body"),
        priority = AnnouncementPriority.fromWire(obj.optString("priority")),
        isPublished = obj.optBoolean("is_published", true),
        expiresAtMs = DateFormatters.parseIsoUtc(obj.optString("expires_at")),
        updatedAtMs = DateFormatters.parseIsoUtc(obj.optString("updated_at")) ?: System.currentTimeMillis()
    )

    private fun parseMinistry(obj: JSONObject): ChurchMinistry = ChurchMinistry(
        id = obj.optString("id"),
        name = obj.optString("name"),
        leaderName = obj.optString("leader_name"),
        meetingSchedule = obj.optString("meeting_schedule"),
        description = obj.optString("description"),
        contactInfo = obj.optString("contact_info"),
        isActive = obj.optBoolean("is_active", true),
        sortOrder = obj.optInt("sort_order", 0)
    )

    private fun parseAppContent(obj: JSONObject): AppRemoteContent = AppRemoteContent(
        id = obj.optString("id", "default"),
        dailyVerseQuote = obj.optString("daily_verse_quote"),
        dailyVerseRef = obj.optString("daily_verse_ref"),
        churchMotto = obj.optString("church_motto", "Faith Moves Mountains"),
        updatedAtMs = DateFormatters.parseIsoUtc(obj.optString("updated_at")) ?: 0L
    )

    companion object {
        private const val CONNECT_TIMEOUT_MS = 12_000
        private const val READ_TIMEOUT_MS = 15_000
    }
}
