package com.example.data.programs

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

sealed interface ProgramSyncResult {
    data class Success(val programs: List<ChurchProgram>) : ProgramSyncResult
    data object NotConfigured : ProgramSyncResult
    data object Offline : ProgramSyncResult
    data class Error(val message: String) : ProgramSyncResult
}

interface ProgramsRemoteDataSource {
    val isConfigured: Boolean
    suspend fun fetchPublishedPrograms(): ProgramSyncResult
}

/**
 * Authorized ZAFM Church Programs synchronization via Supabase PostgREST.
 * Reads credentials strictly from BuildConfig (populated via AI Studio Secrets / .env).
 * Never fabricates official church schedules or hardcodes credentials.
 */
class SupabaseProgramsDataSource(
    private val supabaseUrl: String = BuildConfig.SUPABASE_URL,
    private val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY,
    private val httpFetcher: (url: String, anonKey: String) -> String = ::defaultGetJson
) : ProgramsRemoteDataSource {

    override val isConfigured: Boolean
        get() = supabaseUrl.trim().startsWith("https://", ignoreCase = true) &&
            supabaseAnonKey.trim().isNotEmpty()

    override suspend fun fetchPublishedPrograms(): ProgramSyncResult = withContext(Dispatchers.IO) {
        val baseUrl = supabaseUrl.trim().trimEnd('/')
        val key = supabaseAnonKey.trim()
        if (!baseUrl.startsWith("https://", ignoreCase = true) || key.isEmpty()) {
            return@withContext ProgramSyncResult.NotConfigured
        }

        val endpoint = "$baseUrl/rest/v1/church_programs?select=*&is_published=eq.true&order=start_time.asc"
        runCatching {
            val rawJson = httpFetcher(endpoint, key)
            parseProgramsJson(rawJson)
        }.fold(
            onSuccess = { ProgramSyncResult.Success(it) },
            onFailure = { err ->
                ProgramSyncResult.Error(
                    err.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Unable to sync church programs from Supabase."
                )
            }
        )
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 12_000
        private const val READ_TIMEOUT_MS = 15_000

        fun parseProgramsJson(rawJson: String): List<ChurchProgram> {
            val array = JSONArray(rawJson)
            return buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id").trim()
                    val title = obj.optString("title").trim()
                    val startMs = ProgramDateHelper.parseIso8601ToEpochMs(obj.optString("start_time"))
                    if (id.isEmpty() || title.isEmpty() || startMs == null) continue
                    val endMs = ProgramDateHelper.parseIso8601ToEpochMs(obj.optString("end_time"))
                        ?.takeIf { it > startMs }
                        ?: (startMs + 2L * 60L * 60L * 1000L)
                    val updatedMs = ProgramDateHelper.parseIso8601ToEpochMs(obj.optString("updated_at")) ?: 0L
                    add(
                        ChurchProgram(
                            id = id,
                            title = title,
                            description = obj.optString("description").trim(),
                            category = obj.optString("category").trim().ifEmpty { "Worship" },
                            ministry = obj.optString("ministry").trim().ifEmpty { "ZAFM" },
                            venue = obj.optString("venue").trim().ifEmpty { "Venue TBA" },
                            startEpochMs = startMs,
                            endEpochMs = endMs,
                            isOfficial = obj.optBoolean("is_official", true),
                            updatedAtEpochMs = updatedMs
                        )
                    )
                }
            }
        }

        private fun defaultGetJson(urlString: String, anonKey: String): String {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("apikey", anonKey)
                setRequestProperty("Authorization", "Bearer $anonKey")
                setRequestProperty("Accept", "application/json")
            }
            return try {
                conn.connect()
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("Supabase returned HTTP $code")
                }
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }
        }
    }
}

class ProgramsRepository(
    private val programDao: ProgramDao,
    private val remoteDataSource: ProgramsRemoteDataSource,
    private val nowMillis: () -> Long = { System.currentTimeMillis() }
) {
    val isRemoteConfigured: Boolean
        get() = remoteDataSource.isConfigured

    fun observePrograms(): kotlinx.coroutines.flow.Flow<List<ChurchProgram>> =
        programDao.observeAll().let { flow ->
            kotlinx.coroutines.flow.flow {
                flow.collect { list -> emit(list.map { it.toDomain() }) }
            }
        }

    suspend fun syncWithBackend(isOnline: Boolean): ProgramSyncResult {
        if (!remoteDataSource.isConfigured) {
            return ProgramSyncResult.NotConfigured
        }
        if (!isOnline) {
            return ProgramSyncResult.Offline
        }
        return when (val result = remoteDataSource.fetchPublishedPrograms()) {
            is ProgramSyncResult.Success -> {
                programDao.replaceFromSync(
                    incoming = result.programs.map { it.toEntity() },
                    syncedAtMs = nowMillis()
                )
                result
            }
            else -> result
        }
    }

    suspend fun setReminder(programId: String, enabled: Boolean, leadMinutes: Int) {
        programDao.updateReminder(programId, enabled, leadMinutes)
    }

    suspend fun getProgramById(programId: String): ChurchProgram? =
        programDao.getById(programId)?.toDomain()
}
