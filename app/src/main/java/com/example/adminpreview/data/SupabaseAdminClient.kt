package com.example.adminpreview.data

import com.example.adminpreview.model.AdminProfile
import com.example.adminpreview.model.AnnouncementPriority
import com.example.adminpreview.model.AppRemoteContent
import com.example.adminpreview.model.ChurchAnnouncement
import com.example.adminpreview.model.ChurchMinistry
import com.example.adminpreview.model.ChurchProgram
import com.example.adminpreview.model.DateFormatters
import com.example.adminpreview.model.FeedbackItem
import com.example.adminpreview.model.FeedbackStatus
import com.example.adminpreview.model.ProgramStatus
import com.example.adminpreview.model.SupabaseSession
import com.example.data.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

class AdminSupabaseException(val statusCode: Int, override val message: String) : Exception(message)

sealed class SignUpOutcome {
    data class Authenticated(val session: SupabaseSession) : SignUpOutcome()
    data class ConfirmationRequired(val email: String) : SignUpOutcome()
}

class SupabaseAdminClient {

    private fun requireConfigured() {
        if (!SupabaseConfig.isConfigured) {
            throw AdminSupabaseException(
                0,
                "Supabase is not configured yet. Add SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets."
            )
        }
    }

    private fun encode(v: String): String = URLEncoder.encode(v, "UTF-8")

    suspend fun signIn(email: String, password: String): SupabaseSession = withContext(Dispatchers.IO) {
        requireConfigured()
        val payload = JSONObject().put("email", email.trim()).put("password", password)
        parseSession(
            JSONObject(
                request("POST", "/auth/v1/token?grant_type=password", payload.toString(), null)
            )
        )
    }

    suspend fun signUp(email: String, password: String, fullName: String): SignUpOutcome = withContext(Dispatchers.IO) {
        requireConfigured()
        val payload = JSONObject()
            .put("email", email.trim())
            .put("password", password)
            .put("data", JSONObject().put("full_name", fullName.trim()))
        val json = JSONObject(request("POST", "/auth/v1/signup", payload.toString(), null))
        if (json.has("access_token") && !json.isNull("access_token")) {
            SignUpOutcome.Authenticated(parseSession(json))
        } else {
            SignUpOutcome.ConfirmationRequired(email.trim())
        }
    }

    suspend fun refreshSession(refreshToken: String): SupabaseSession = withContext(Dispatchers.IO) {
        requireConfigured()
        val payload = JSONObject().put("refresh_token", refreshToken)
        parseSession(
            JSONObject(
                request("POST", "/auth/v1/token?grant_type=refresh_token", payload.toString(), null)
            )
        )
    }

    suspend fun signOut(accessToken: String) = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured || accessToken.isBlank()) return@withContext
        runCatching { request("POST", "/auth/v1/logout", "{}", accessToken) }
    }

    suspend fun fetchProfile(userId: String, accessToken: String): AdminProfile? = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = request(
            "GET",
            "/rest/v1/profiles?select=id,email,full_name,role&id=eq.${encode(userId)}&limit=1",
            null,
            accessToken
        )
        val arr = JSONArray(body)
        if (arr.length() == 0) return@withContext null
        val o = arr.getJSONObject(0)
        AdminProfile(
            id = o.optString("id"),
            email = o.optString("email"),
            fullName = o.optString("full_name"),
            role = o.optString("role", "member")
        )
    }

    suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        requireConfigured()
        request("GET", "/rest/v1/programs?select=id&limit=1", null, null)
        true
    }

    // Programs
    suspend fun fetchAllPrograms(accessToken: String): List<ChurchProgram> = withContext(Dispatchers.IO) {
        requireConfigured()
        val arr = JSONArray(request("GET", "/rest/v1/programs?select=*&order=start_at.desc", null, accessToken))
        buildList(arr.length()) {
            for (i in 0 until arr.length()) parseProgram(arr.getJSONObject(i))?.let(::add)
        }
    }

    suspend fun saveProgram(p: ChurchProgram, accessToken: String): ChurchProgram = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = if (p.id.isBlank()) {
            request("POST", "/rest/v1/programs", programToJson(p).toString(), accessToken, "return=representation")
        } else {
            request("PATCH", "/rest/v1/programs?id=eq.${encode(p.id)}", programToJson(p).toString(), accessToken, "return=representation")
        }
        val arr = JSONArray(body)
        if (arr.length() == 0) throw AdminSupabaseException(403, "Verify your admin role in Supabase.")
        parseProgram(arr.getJSONObject(0)) ?: throw AdminSupabaseException(500, "Unexpected program response.")
    }

    suspend fun deleteProgram(id: String, accessToken: String) = withContext(Dispatchers.IO) {
        requireConfigured()
        request("DELETE", "/rest/v1/programs?id=eq.${encode(id)}", null, accessToken)
    }

    // Announcements
    suspend fun fetchAllAnnouncements(accessToken: String): List<ChurchAnnouncement> = withContext(Dispatchers.IO) {
        requireConfigured()
        val arr = JSONArray(request("GET", "/rest/v1/announcements?select=*&order=created_at.desc", null, accessToken))
        buildList(arr.length()) {
            for (i in 0 until arr.length()) add(parseAnnouncement(arr.getJSONObject(i)))
        }
    }

    suspend fun saveAnnouncement(a: ChurchAnnouncement, accessToken: String): ChurchAnnouncement = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = if (a.id.isBlank()) {
            request("POST", "/rest/v1/announcements", announcementToJson(a).toString(), accessToken, "return=representation")
        } else {
            request("PATCH", "/rest/v1/announcements?id=eq.${encode(a.id)}", announcementToJson(a).toString(), accessToken, "return=representation")
        }
        val arr = JSONArray(body)
        if (arr.length() == 0) throw AdminSupabaseException(403, "Verify your admin role in Supabase.")
        parseAnnouncement(arr.getJSONObject(0))
    }

    suspend fun deleteAnnouncement(id: String, accessToken: String) = withContext(Dispatchers.IO) {
        requireConfigured()
        request("DELETE", "/rest/v1/announcements?id=eq.${encode(id)}", null, accessToken)
    }

    // Ministries
    suspend fun fetchAllMinistries(accessToken: String): List<ChurchMinistry> = withContext(Dispatchers.IO) {
        requireConfigured()
        val arr = JSONArray(request("GET", "/rest/v1/ministries?select=*&order=sort_order.asc,name.asc", null, accessToken))
        buildList(arr.length()) {
            for (i in 0 until arr.length()) add(parseMinistry(arr.getJSONObject(i)))
        }
    }

    suspend fun saveMinistry(m: ChurchMinistry, accessToken: String): ChurchMinistry = withContext(Dispatchers.IO) {
        requireConfigured()
        val body = if (m.id.isBlank()) {
            request("POST", "/rest/v1/ministries", ministryToJson(m).toString(), accessToken, "return=representation")
        } else {
            request("PATCH", "/rest/v1/ministries?id=eq.${encode(m.id)}", ministryToJson(m).toString(), accessToken, "return=representation")
        }
        val arr = JSONArray(body)
        if (arr.length() == 0) throw AdminSupabaseException(403, "Verify your admin role in Supabase.")
        parseMinistry(arr.getJSONObject(0))
    }

    suspend fun deleteMinistry(id: String, accessToken: String) = withContext(Dispatchers.IO) {
        requireConfigured()
        request("DELETE", "/rest/v1/ministries?id=eq.${encode(id)}", null, accessToken)
    }

    // App Content (Home Daily Word & Motto)
    suspend fun fetchAppContent(): AppRemoteContent? = withContext(Dispatchers.IO) {
        requireConfigured()
        val arr = JSONArray(request("GET", "/rest/v1/app_content?select=*&id=eq.default&limit=1", null, null))
        if (arr.length() == 0) return@withContext null
        parseAppContent(arr.getJSONObject(0))
    }

    suspend fun upsertAppContent(content: AppRemoteContent, userId: String, accessToken: String): AppRemoteContent =
        withContext(Dispatchers.IO) {
            requireConfigured()
            val payload = JSONObject()
                .put("id", "default")
                .put("daily_verse_quote", content.dailyVerseQuote.trim())
                .put("daily_verse_ref", content.dailyVerseRef.trim())
                .put("church_motto", content.churchMotto.trim().ifEmpty { "Faith Moves Mountains" })
                .put("updated_by", userId)
            val arr = JSONArray(
                request(
                    "POST",
                    "/rest/v1/app_content?on_conflict=id",
                    payload.toString(),
                    accessToken,
                    "resolution=merge-duplicates,return=representation"
                )
            )
            if (arr.length() == 0) content else parseAppContent(arr.getJSONObject(0))
        }

    // Member Feedback Inbox
    suspend fun fetchAllFeedback(accessToken: String): List<FeedbackItem> = withContext(Dispatchers.IO) {
        requireConfigured()
        val arr = JSONArray(
            request(
                "GET",
                "/rest/v1/feedback?select=*&order=created_at.desc&limit=200",
                null,
                accessToken
            )
        )
        buildList(arr.length()) {
            for (i in 0 until arr.length()) add(parseFeedback(arr.getJSONObject(i)))
        }
    }

    suspend fun updateFeedback(
        id: String,
        status: FeedbackStatus,
        adminNote: String,
        accessToken: String
    ): FeedbackItem = withContext(Dispatchers.IO) {
        requireConfigured()
        val payload = JSONObject()
            .put("status", status.wireValue)
            .put("admin_note", adminNote.trim().take(1000))
        val arr = JSONArray(
            request(
                "PATCH",
                "/rest/v1/feedback?id=eq.${encode(id)}",
                payload.toString(),
                accessToken,
                "return=representation"
            )
        )
        if (arr.length() == 0) throw AdminSupabaseException(403, "Verify your admin role in Supabase.")
        parseFeedback(arr.getJSONObject(0))
    }

    suspend fun deleteFeedback(id: String, accessToken: String) = withContext(Dispatchers.IO) {
        requireConfigured()
        request("DELETE", "/rest/v1/feedback?id=eq.${encode(id)}", null, accessToken)
    }

    // Supabase Storage: Program Banner Upload (banners bucket, <= 5 MB, images only)
    suspend fun uploadBannerImage(
        bytes: ByteArray,
        mimeType: String,
        extension: String,
        accessToken: String
    ): String = withContext(Dispatchers.IO) {
        requireConfigured()
        val allowedMimes = setOf("image/jpeg", "image/png", "image/webp")
        val normalizedMime = mimeType.lowercase().takeIf { it in allowedMimes }
            ?: throw AdminSupabaseException(400, "Only JPG, PNG, or WebP images are supported.")
        if (bytes.isEmpty()) {
            throw AdminSupabaseException(400, "Selected image is empty.")
        }
        if (bytes.size > MAX_BANNER_BYTES) {
            throw AdminSupabaseException(413, "Banner image must be 5 MB or smaller.")
        }
        val safeExt = when (normalizedMime) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> extension.lowercase().takeIf { it == "jpg" || it == "jpeg" } ?: "jpg"
        }
        val objectPath = "programs/${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.$safeExt"
        val conn = (URL("${SupabaseConfig.baseUrl}/storage/v1/object/$BANNERS_BUCKET/$objectPath")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 30_000
            useCaches = false
            doOutput = true
            setRequestProperty("apikey", SupabaseConfig.anonKey)
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Content-Type", normalizedMime)
            setRequestProperty("x-upsert", "false")
            setRequestProperty("cache-control", "3600")
            setFixedLengthStreamingMode(bytes.size)
        }
        try {
            conn.outputStream.use { it.write(bytes) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
            if (code !in 200..299) {
                if (text.contains("bucket", ignoreCase = true) && text.contains("not found", ignoreCase = true)) {
                    throw AdminSupabaseException(
                        code,
                        "Storage bucket 'banners' not found. Run supabase/fix_permissions.sql in Supabase SQL Editor."
                    )
                }
                throw AdminSupabaseException(code, extractError(code, text))
            }
            "${SupabaseConfig.baseUrl}/storage/v1/object/public/$BANNERS_BUCKET/$objectPath"
        } finally {
            conn.disconnect()
        }
    }

    private fun request(
        method: String,
        path: String,
        jsonBody: String?,
        accessToken: String?,
        prefer: String? = null
    ): String {
        val conn = (URL("${SupabaseConfig.baseUrl}$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 12_000
            readTimeout = 15_000
            useCaches = false
            setRequestProperty("apikey", SupabaseConfig.anonKey)
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer ${accessToken?.takeIf { it.isNotBlank() } ?: SupabaseConfig.anonKey}")
            if (!prefer.isNullOrBlank()) setRequestProperty("Prefer", prefer)
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        return try {
            if (jsonBody != null) {
                conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
            if (code !in 200..299) throw AdminSupabaseException(code, extractError(code, text))
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun extractError(code: Int, body: String): String {
        val parsed = runCatching {
            val o = JSONObject(body)
            val pgCode = o.optString("code")
            val text = o.optString("error_description")
                .ifBlank { o.optString("msg") }
                .ifBlank { o.optString("message") }
            pgCode to text
        }.getOrNull()
        val pgCode = parsed?.first.orEmpty()
        val msg = parsed?.second.orEmpty()
        return when {
            pgCode == "42501" || msg.contains("permission denied", ignoreCase = true) ->
                "Database permission denied ($msg). Run supabase/fix_permissions.sql in your Supabase SQL Editor."
            pgCode == "42P17" || msg.contains("infinite recursion", ignoreCase = true) ->
                "Database policy error ($msg). Run supabase/fix_permissions.sql in your Supabase SQL Editor."
            msg.isNotBlank() -> msg
            code == 401 -> "Session expired or invalid credentials. Please sign in again."
            code == 403 -> "Access denied. Only approved ZAFM administrators can make changes."
            code == 404 -> "Table not found. Run supabase/schema.sql in your Supabase SQL Editor."
            else -> "Request failed (HTTP $code)."
        }
    }

    private fun parseSession(json: JSONObject): SupabaseSession {
        val access = json.optString("access_token")
        val userObj = json.optJSONObject("user")
        val uid = userObj?.optString("id").orEmpty()
        val nowSec = System.currentTimeMillis() / 1000L
        val exp = when {
            json.has("expires_at") && !json.isNull("expires_at") -> json.optLong("expires_at", nowSec + 3600L)
            json.has("expires_in") && !json.isNull("expires_in") -> nowSec + json.optLong("expires_in", 3600L)
            else -> nowSec + 3600L
        }
        if (access.isBlank() || uid.isBlank()) throw AdminSupabaseException(401, "Invalid authentication response.")
        return SupabaseSession(
            accessToken = access,
            refreshToken = json.optString("refresh_token"),
            userId = uid,
            email = userObj?.optString("email").orEmpty(),
            expiresAtEpochSec = exp
        )
    }

    private fun parseProgram(o: JSONObject): ChurchProgram? {
        val start = DateFormatters.parseIsoUtc(o.optString("start_at")) ?: return null
        return ChurchProgram(
            id = o.optString("id"),
            title = o.optString("title"),
            description = o.optString("description"),
            category = o.optString("category", "Worship").ifBlank { "Worship" },
            status = ProgramStatus.fromWire(o.optString("status")),
            startAtMs = start,
            endAtMs = DateFormatters.parseIsoUtc(o.optString("end_at")),
            location = o.optString("location"),
            speakerOrHost = o.optString("speaker_or_host"),
            contactInfo = o.optString("contact_info"),
            bannerUrl = o.optString("banner_url"),
            isFeatured = o.optBoolean("is_featured", false),
            updatedAtMs = DateFormatters.parseIsoUtc(o.optString("updated_at")) ?: start
        )
    }

    private fun programToJson(p: ChurchProgram): JSONObject = JSONObject().apply {
        put("title", p.title.trim())
        put("description", p.description.trim())
        put("category", p.category.trim().ifBlank { "Worship" })
        put("status", p.status.wireValue)
        put("start_at", DateFormatters.formatIsoUtc(p.startAtMs))
        put("end_at", if (p.endAtMs != null && p.endAtMs > p.startAtMs) DateFormatters.formatIsoUtc(p.endAtMs) else JSONObject.NULL)
        put("location", p.location.trim())
        put("speaker_or_host", p.speakerOrHost.trim())
        put("contact_info", p.contactInfo.trim())
        put("banner_url", p.bannerUrl.trim())
        put("is_featured", p.isFeatured)
    }

    private fun parseAnnouncement(o: JSONObject): ChurchAnnouncement = ChurchAnnouncement(
        id = o.optString("id"),
        title = o.optString("title"),
        body = o.optString("body"),
        priority = AnnouncementPriority.fromWire(o.optString("priority")),
        isPublished = o.optBoolean("is_published", false),
        expiresAtMs = DateFormatters.parseIsoUtc(o.optString("expires_at")),
        updatedAtMs = DateFormatters.parseIsoUtc(o.optString("updated_at")) ?: System.currentTimeMillis()
    )

    private fun announcementToJson(a: ChurchAnnouncement): JSONObject = JSONObject().apply {
        put("title", a.title.trim())
        put("body", a.body.trim())
        put("priority", a.priority.wireValue)
        put("is_published", a.isPublished)
        put("expires_at", if (a.expiresAtMs != null) DateFormatters.formatIsoUtc(a.expiresAtMs) else JSONObject.NULL)
    }

    private fun parseMinistry(o: JSONObject): ChurchMinistry = ChurchMinistry(
        id = o.optString("id"),
        name = o.optString("name"),
        leaderName = o.optString("leader_name"),
        meetingSchedule = o.optString("meeting_schedule"),
        description = o.optString("description"),
        contactInfo = o.optString("contact_info"),
        isActive = o.optBoolean("is_active", true),
        sortOrder = o.optInt("sort_order", 0)
    )

    private fun ministryToJson(m: ChurchMinistry): JSONObject = JSONObject().apply {
        put("name", m.name.trim())
        put("leader_name", m.leaderName.trim())
        put("meeting_schedule", m.meetingSchedule.trim())
        put("description", m.description.trim())
        put("contact_info", m.contactInfo.trim())
        put("is_active", m.isActive)
        put("sort_order", m.sortOrder)
    }

    private fun parseAppContent(o: JSONObject): AppRemoteContent = AppRemoteContent(
        id = o.optString("id", "default"),
        dailyVerseQuote = o.optString("daily_verse_quote"),
        dailyVerseRef = o.optString("daily_verse_ref"),
        churchMotto = o.optString("church_motto", "Faith Moves Mountains")
    )

    private fun parseFeedback(o: JSONObject): FeedbackItem {
        val created = DateFormatters.parseIsoUtc(o.optString("created_at")) ?: System.currentTimeMillis()
        val updated = DateFormatters.parseIsoUtc(o.optString("updated_at")) ?: created
        val rating = if (o.has("rating") && !o.isNull("rating")) o.optInt("rating").takeIf { it in 1..5 } else null
        return FeedbackItem(
            id = o.optString("id"),
            category = o.optString("category", "General").ifBlank { "General" },
            senderName = o.optString("sender_name"),
            contactInfo = o.optString("contact_info"),
            subject = o.optString("subject"),
            message = o.optString("message"),
            rating = rating,
            status = FeedbackStatus.fromWire(o.optString("status")),
            adminNote = o.optString("admin_note"),
            createdAtMs = created,
            updatedAtMs = updated
        )
    }

    companion object {
        const val BANNERS_BUCKET = "banners"
        const val MAX_BANNER_BYTES = 5 * 1024 * 1024
    }
}
