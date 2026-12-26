package com.example.data

import android.content.Context
import com.example.model.AnnouncementPriority
import com.example.model.AppRemoteContent
import com.example.model.ChurchAnnouncement
import com.example.model.ChurchMinistry
import com.example.model.ChurchProgram
import com.example.model.DateFormatters
import com.example.model.ProgramStatus
import com.example.model.SyncStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class PublicMinistrySnapshot(
    val programs: List<ChurchProgram> = emptyList(),
    val announcements: List<ChurchAnnouncement> = emptyList(),
    val ministries: List<ChurchMinistry> = emptyList(),
    val appContent: AppRemoteContent? = null,
    val syncStatus: SyncStatus = SyncStatus.UNCONFIGURED,
    val lastSyncedAtMs: Long? = null,
    val errorMessage: String? = null
)

/**
 * Coordinates read-only public Supabase data with local app-private offline JSON caches.
 */
class MinistryRepository(
    private val context: Context,
    private val client: SupabaseClient = SupabaseClient()
) {

    private val cacheFile: File
        get() = File(context.filesDir, CACHE_FILE_NAME)

    suspend fun loadCachedPublicSnapshot(): PublicMinistrySnapshot = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) {
            return@withContext PublicMinistrySnapshot(
                syncStatus = if (SupabaseConfig.isConfigured) SyncStatus.OFFLINE else SyncStatus.UNCONFIGURED
            )
        }
        runCatching {
            val root = JSONObject(cacheFile.readText(Charsets.UTF_8))
            val syncedAt = root.optLong("lastSyncedAtMs", 0L).takeIf { it > 0L }
            PublicMinistrySnapshot(
                programs = decodePrograms(root.optJSONArray("programs")),
                announcements = decodeAnnouncements(root.optJSONArray("announcements")),
                ministries = decodeMinistries(root.optJSONArray("ministries")),
                appContent = root.optJSONObject("appContent")?.let(::decodeAppContent),
                syncStatus = if (SupabaseConfig.isConfigured) SyncStatus.CACHED else SyncStatus.UNCONFIGURED,
                lastSyncedAtMs = syncedAt
            )
        }.getOrElse {
            PublicMinistrySnapshot(
                syncStatus = if (SupabaseConfig.isConfigured) SyncStatus.OFFLINE else SyncStatus.UNCONFIGURED
            )
        }
    }

    suspend fun refreshPublicData(): PublicMinistrySnapshot = withContext(Dispatchers.IO) {
        val cached = loadCachedPublicSnapshot()
        if (!SupabaseConfig.isConfigured) {
            return@withContext cached.copy(
                syncStatus = SyncStatus.UNCONFIGURED,
                errorMessage = null
            )
        }
        runCatching {
            supervisorScope {
                val programsDef = async { client.fetchPrograms() }
                val announcementsDef = async {
                    runCatching { client.fetchAnnouncements() }.getOrElse { cached.announcements }
                }
                val ministriesDef = async {
                    runCatching { client.fetchMinistries() }.getOrElse { cached.ministries }
                }
                val contentDef = async {
                    runCatching { client.fetchAppContent() }.getOrElse { cached.appContent }
                }

                val now = System.currentTimeMillis()
                val fresh = PublicMinistrySnapshot(
                    programs = programsDef.await(),
                    announcements = announcementsDef.await(),
                    ministries = ministriesDef.await(),
                    appContent = contentDef.await(),
                    syncStatus = SyncStatus.LIVE,
                    lastSyncedAtMs = now,
                    errorMessage = null
                )
                savePublicCache(fresh)
                fresh
            }
        }.getOrElse { err ->
            val hasCache = cached.programs.isNotEmpty() || cached.announcements.isNotEmpty() ||
                cached.ministries.isNotEmpty() || cached.appContent != null
            cached.copy(
                syncStatus = if (hasCache) SyncStatus.CACHED else SyncStatus.OFFLINE,
                errorMessage = err.localizedMessage ?: "Unable to reach church updates right now."
            )
        }
    }

    suspend fun submitFeedback(
        category: String,
        senderName: String,
        contactInfo: String,
        subject: String,
        message: String,
        rating: Int?
    ): Result<Unit> = runCatching {
        client.submitFeedback(
            category = category,
            senderName = senderName,
            contactInfo = contactInfo,
            subject = subject,
            message = message,
            rating = rating
        )
    }

    suspend fun savePublicCache(snapshot: PublicMinistrySnapshot) = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject()
                .put("lastSyncedAtMs", snapshot.lastSyncedAtMs ?: System.currentTimeMillis())
                .put("programs", encodePrograms(snapshot.programs))
                .put("announcements", encodeAnnouncements(snapshot.announcements))
                .put("ministries", encodeMinistries(snapshot.ministries))
            snapshot.appContent?.let { root.put("appContent", encodeAppContent(it)) }
            cacheFile.writeText(root.toString(), Charsets.UTF_8)
        }
    }

    private fun encodePrograms(list: List<ChurchProgram>): JSONArray = JSONArray().apply {
        list.forEach { p ->
            put(
                JSONObject()
                    .put("id", p.id)
                    .put("title", p.title)
                    .put("description", p.description)
                    .put("category", p.category)
                    .put("status", p.status.wireValue)
                    .put("startAtMs", p.startAtMs)
                    .put("endAtMs", p.endAtMs ?: JSONObject.NULL)
                    .put("location", p.location)
                    .put("speakerOrHost", p.speakerOrHost)
                    .put("contactInfo", p.contactInfo)
                    .put("bannerUrl", p.bannerUrl)
                    .put("isFeatured", p.isFeatured)
                    .put("updatedAtMs", p.updatedAtMs)
            )
        }
    }

    private fun decodePrograms(arr: JSONArray?): List<ChurchProgram> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val start = o.optLong("startAtMs", 0L)
                if (start <= 0L) continue
                add(
                    ChurchProgram(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        description = o.optString("description"),
                        category = o.optString("category", "Worship"),
                        status = ProgramStatus.fromWire(o.optString("status")),
                        startAtMs = start,
                        endAtMs = if (o.isNull("endAtMs")) null else o.optLong("endAtMs"),
                        location = o.optString("location"),
                        speakerOrHost = o.optString("speakerOrHost"),
                        contactInfo = o.optString("contactInfo"),
                        bannerUrl = o.optString("bannerUrl"),
                        isFeatured = o.optBoolean("isFeatured", false),
                        updatedAtMs = o.optLong("updatedAtMs", start)
                    )
                )
            }
        }
    }

    private fun encodeAnnouncements(list: List<ChurchAnnouncement>): JSONArray = JSONArray().apply {
        list.forEach { a ->
            put(
                JSONObject()
                    .put("id", a.id)
                    .put("title", a.title)
                    .put("body", a.body)
                    .put("priority", a.priority.wireValue)
                    .put("isPublished", a.isPublished)
                    .put("expiresAtMs", a.expiresAtMs ?: JSONObject.NULL)
                    .put("updatedAtMs", a.updatedAtMs)
            )
        }
    }

    private fun decodeAnnouncements(arr: JSONArray?): List<ChurchAnnouncement> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    ChurchAnnouncement(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        body = o.optString("body"),
                        priority = AnnouncementPriority.fromWire(o.optString("priority")),
                        isPublished = o.optBoolean("isPublished", true),
                        expiresAtMs = if (o.isNull("expiresAtMs")) null else o.optLong("expiresAtMs"),
                        updatedAtMs = o.optLong("updatedAtMs", System.currentTimeMillis())
                    )
                )
            }
        }
    }

    private fun encodeMinistries(list: List<ChurchMinistry>): JSONArray = JSONArray().apply {
        list.forEach { m ->
            put(
                JSONObject()
                    .put("id", m.id)
                    .put("name", m.name)
                    .put("leaderName", m.leaderName)
                    .put("meetingSchedule", m.meetingSchedule)
                    .put("description", m.description)
                    .put("contactInfo", m.contactInfo)
                    .put("isActive", m.isActive)
                    .put("sortOrder", m.sortOrder)
            )
        }
    }

    private fun decodeMinistries(arr: JSONArray?): List<ChurchMinistry> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    ChurchMinistry(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        leaderName = o.optString("leaderName"),
                        meetingSchedule = o.optString("meetingSchedule"),
                        description = o.optString("description"),
                        contactInfo = o.optString("contactInfo"),
                        isActive = o.optBoolean("isActive", true),
                        sortOrder = o.optInt("sortOrder", 0)
                    )
                )
            }
        }
    }

    private fun encodeAppContent(content: AppRemoteContent): JSONObject = JSONObject()
        .put("id", content.id)
        .put("dailyVerseQuote", content.dailyVerseQuote)
        .put("dailyVerseRef", content.dailyVerseRef)
        .put("churchMotto", content.churchMotto)
        .put("updatedAtMs", content.updatedAtMs)

    private fun decodeAppContent(o: JSONObject): AppRemoteContent = AppRemoteContent(
        id = o.optString("id", "default"),
        dailyVerseQuote = o.optString("dailyVerseQuote"),
        dailyVerseRef = o.optString("dailyVerseRef"),
        churchMotto = o.optString("churchMotto", "Faith Moves Mountains"),
        updatedAtMs = o.optLong("updatedAtMs", 0L)
    )

    companion object {
        private const val CACHE_FILE_NAME = "zafm_ministry_cache.json"

        fun formatLastSync(epochMs: Long?): String {
            if (epochMs == null || epochMs <= 0L) return ""
            return "Updated ${DateFormatters.formatShortDateTime(epochMs)}"
        }
    }
}
