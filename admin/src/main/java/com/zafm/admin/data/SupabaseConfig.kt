package com.zafm.admin.data

import com.zafm.admin.BuildConfig
import java.net.URI

/**
 * Runtime Supabase config injected from root .env / .env.example via Secrets Gradle Plugin.
 * Never add the Supabase service_role key to the Android app.
 */
object SupabaseConfig {
    private val rawUrl: String
        get() = BuildConfig.SUPABASE_URL.trim().trimEnd('/')

    private val rawAnonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val baseUrl: String get() = rawUrl
    val anonKey: String get() = rawAnonKey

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
        get() = if (!isConfigured) "Not configured" else runCatching { URI(rawUrl).host ?: rawUrl }.getOrDefault(rawUrl)
}
