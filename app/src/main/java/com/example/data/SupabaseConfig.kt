package com.example.data

import com.zafm.worship.BuildConfig
import java.net.URI

/**
 * Runtime Supabase configuration injected via the Secrets Gradle Plugin (.env / BuildConfig).
 * Never hardcode project credentials or include a service_role key in the Android client.
 */
object SupabaseConfig {
    private val rawUrl: String
        get() = BuildConfig.SUPABASE_URL.trim().trimEnd('/')

    private val rawAnonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val baseUrl: String
        get() = rawUrl

    val anonKey: String
        get() = rawAnonKey

    val isConfigured: Boolean
        get() {
            if (rawUrl.isEmpty() || rawAnonKey.isEmpty()) return false
            if (rawUrl.startsWith("YOUR_", ignoreCase = true)) return false
            if (rawAnonKey.startsWith("YOUR_", ignoreCase = true)) return false
            return runCatching {
                val uri = URI(rawUrl)
                uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
            }.getOrDefault(false)
        }

    val projectHost: String
        get() = if (!isConfigured) {
            "Not configured"
        } else {
            runCatching { URI(rawUrl).host ?: rawUrl }.getOrDefault(rawUrl)
        }
}
