package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.zafm.worship.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class AppReleaseInfo(
    val version: String,
    val tagName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val apkName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val isSignedRelease: Boolean,
    val sha256AssetUrl: String?,
    val htmlUrl: String
)

data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val preRelease: String = ""
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        if (preRelease == other.preRelease) return 0
        if (preRelease.isEmpty()) return 1
        if (other.preRelease.isEmpty()) return -1
        return preRelease.compareTo(other.preRelease, ignoreCase = true)
    }
}

sealed class UpdateCheckOutcome {
    data object NotConfigured : UpdateCheckOutcome()
    data class UpToDate(val currentVersion: String) : UpdateCheckOutcome()
    data class Available(val release: AppReleaseInfo) : UpdateCheckOutcome()
    data class Error(val message: String) : UpdateCheckOutcome()
}

data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long
) {
    val fraction: Float?
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null

    val percent: Int?
        get() = fraction?.let { (it * 100f).toInt().coerceIn(0, 100) }
}

sealed class ApkDownloadResult {
    data class Ready(val apkFile: File, val checksumVerified: Boolean) : ApkDownloadResult()
    data class Error(val message: String) : ApkDownloadResult()
}

object AppUpdater {
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_REDIRECTS = 5
    private const val MAX_CHECKSUM_BYTES = 256 * 1024
    private const val BUFFER_SIZE = 16 * 1024
    private const val APP_TAG_PREFIX = "worship-v"
    private const val APK_NAME_TOKEN = "worship"
    private const val UPDATES_DIR = "updates"

    private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")
    private val SEMVER_REGEX = Regex("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:-([0-9A-Za-z.-]+))?(?:\\+.*)?$")
    private val SHA256_HEX_REGEX = Regex("^[a-fA-F0-9]{64}$")

    private val ALLOWED_DOWNLOAD_HOSTS = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    val configuredRepo: String
        get() = BuildConfig.UPDATE_GITHUB_REPO.trim()

    val isConfigured: Boolean
        get() = isValidRepoSlug(configuredRepo)

    fun isValidRepoSlug(slug: String): Boolean {
        val trimmed = slug.trim()
        if (trimmed.isEmpty()) return false
        if (trimmed.contains("YOUR_GITHUB_OWNER", ignoreCase = true)) return false
        return REPO_SLUG_REGEX.matches(trimmed)
    }

    fun isAllowedDownloadUrl(rawUrl: String): Boolean {
        return try {
            val uri = URI(rawUrl)
            uri.scheme.equals("https", ignoreCase = true) &&
                ALLOWED_DOWNLOAD_HOSTS.contains(uri.host?.lowercase(Locale.US))
        } catch (_: Exception) {
            false
        }
    }

    fun parseSemVer(raw: String): SemVer? {
        val cleaned = raw.trim()
            .removePrefix("worship-v")
            .removePrefix("admin-v")
            .removePrefix("v")
            .removePrefix("V")
        val match = SEMVER_REGEX.matchEntire(cleaned) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
        val preRelease = match.groupValues[4]
        return SemVer(major, minor, patch, preRelease)
    }

    fun extractExpectedSha256(checksumFileContent: String, targetFileName: String): String? {
        checksumFileContent.lineSequence().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEach
            val parts = trimmed.split(Regex("\\s+"), limit = 2)
            if (parts.size != 2) return@forEach
            val hash = parts[0].trim()
            val file = parts[1].trim().removePrefix("*").substringAfterLast('/')
            if (file.equals(targetFileName, ignoreCase = true) && SHA256_HEX_REGEX.matches(hash)) {
                return hash.lowercase(Locale.US)
            }
        }
        return null
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            String.format(Locale.US, "%.0f KB", (bytes / 1024.0).coerceAtLeast(1.0))
        }
    }

    fun findBestReleaseUpdate(
        releasesJson: String,
        currentVersionName: String,
        appTagPrefix: String = APP_TAG_PREFIX,
        apkNameToken: String = APK_NAME_TOKEN
    ): AppReleaseInfo? {
        val currentSemVer = parseSemVer(currentVersionName) ?: SemVer(1, 0, 0)
        val array = JSONArray(releasesJson)
        var bestSemVer: SemVer? = null
        var bestInfo: AppReleaseInfo? = null
        var bestIsDedicatedTag = false

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optBoolean("draft", false)) continue
            if (obj.optBoolean("prerelease", false)) continue

            val tagName = obj.optString("tag_name").trim()
            val isDedicated = tagName.startsWith(appTagPrefix, ignoreCase = true)
            val isUnified = tagName.startsWith("v", ignoreCase = true) &&
                tagName.length > 1 && tagName[1].isDigit()
            if (!isDedicated && !isUnified) continue

            val versionText = if (isDedicated) {
                tagName.substring(appTagPrefix.length)
            } else {
                tagName.substring(1)
            }
            val parsed = parseSemVer(versionText) ?: continue
            if (parsed <= currentSemVer) continue

            val assets = obj.optJSONArray("assets") ?: continue
            var pickedUrl = ""
            var pickedName = ""
            var pickedSize = 0L
            var pickedSigned = false
            var shaUrl: String? = null

            for (j in 0 until assets.length()) {
                val asset = assets.optJSONObject(j) ?: continue
                val name = asset.optString("name").trim()
                val downloadUrl = asset.optString("browser_download_url").trim()
                if (!isAllowedDownloadUrl(downloadUrl)) continue

                if (name.equals("SHA256SUMS.txt", ignoreCase = true)) {
                    shaUrl = downloadUrl
                    continue
                }

                val lower = name.lowercase(Locale.US)
                if (!lower.endsWith(".apk")) continue
                if (!lower.contains(apkNameToken.lowercase(Locale.US))) continue

                val isReleaseApk = lower.contains("-release.apk")
                val shouldReplace = pickedUrl.isEmpty() || (isReleaseApk && !pickedSigned)
                if (shouldReplace) {
                    pickedUrl = downloadUrl
                    pickedName = name
                    pickedSize = asset.optLong("size", 0L)
                    pickedSigned = isReleaseApk
                }
            }

            if (pickedUrl.isEmpty()) continue

            val better = bestSemVer == null ||
                parsed > bestSemVer ||
                (parsed == bestSemVer && isDedicated && !bestIsDedicatedTag) ||
                (parsed == bestSemVer && isDedicated == bestIsDedicatedTag && pickedSigned && !(bestInfo?.isSignedRelease ?: false))

            if (better) {
                bestSemVer = parsed
                bestIsDedicatedTag = isDedicated
                bestInfo = AppReleaseInfo(
                    version = versionText,
                    tagName = tagName,
                    releaseTitle = obj.optString("name").ifBlank { "ZAFM Worship v$versionText" },
                    releaseNotes = obj.optString("body").trim(),
                    apkName = pickedName,
                    apkDownloadUrl = pickedUrl,
                    apkSizeBytes = pickedSize,
                    isSignedRelease = pickedSigned,
                    sha256AssetUrl = shaUrl,
                    htmlUrl = obj.optString("html_url").trim()
                )
            }
        }

        return bestInfo
    }

    suspend fun checkForUpdates(
        repoSlug: String = configuredRepo,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckOutcome = withContext(Dispatchers.IO) {
        if (!isValidRepoSlug(repoSlug)) {
            return@withContext UpdateCheckOutcome.NotConfigured
        }

        val apiUrl = "https://api.github.com/repos/$repoSlug/releases?per_page=25"
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "ZAFM-Worship/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            when (code) {
                in 200..299 -> {
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val update = findBestReleaseUpdate(
                        releasesJson = body,
                        currentVersionName = currentVersionName,
                        appTagPrefix = APP_TAG_PREFIX,
                        apkNameToken = APK_NAME_TOKEN
                    )
                    if (update != null) {
                        UpdateCheckOutcome.Available(update)
                    } else {
                        UpdateCheckOutcome.UpToDate(currentVersionName)
                    }
                }
                404 -> UpdateCheckOutcome.Error("No published GitHub releases found yet for $repoSlug.")
                403, 429 -> UpdateCheckOutcome.Error("Update server is busy right now. Please try again shortly.")
                else -> UpdateCheckOutcome.Error("Could not check for updates (HTTP $code).")
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            UpdateCheckOutcome.Error("Unable to reach GitHub. Check your internet connection and try again.")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadAndVerifyApk(
        context: Context,
        release: AppReleaseInfo,
        onProgress: (DownloadProgress) -> Unit,
        onVerifying: () -> Unit
    ): ApkDownloadResult = withContext(Dispatchers.IO) {
        if (!isAllowedDownloadUrl(release.apkDownloadUrl)) {
            return@withContext ApkDownloadResult.Error("Blocked untrusted update download address.")
        }

        val updatesDir = File(context.cacheDir, UPDATES_DIR)
        if (!updatesDir.exists() && !updatesDir.mkdirs()) {
            return@withContext ApkDownloadResult.Error("Unable to prepare storage for the update.")
        }

        // Remove stale APK downloads to keep device cache tidy
        updatesDir.listFiles()?.forEach { old ->
            if (old.isFile && old.name.endsWith(".apk", ignoreCase = true)) {
                old.delete()
            }
        }

        val safeFileName = release.apkName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "ZAFM-Worship-v${release.version}.apk" }
        val targetFile = File(updatesDir, safeFileName)
        val tempFile = File(updatesDir, "$safeFileName.part")
        if (tempFile.exists()) tempFile.delete()

        var conn: HttpURLConnection? = null
        try {
            conn = openValidatedConnection(release.apkDownloadUrl)
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext ApkDownloadResult.Error("Download failed (HTTP $code).")
            }

            val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            val digest = MessageDigest.getInstance("SHA-256")
            var downloaded = 0L
            var lastReportedPercent = -1
            var lastReportedAtMs = 0L

            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        downloaded += read

                        val now = System.currentTimeMillis()
                        val pct = if (totalBytes > 0L) ((downloaded * 100L) / totalBytes).toInt() else -1
                        if (pct != lastReportedPercent || now - lastReportedAtMs >= 180L) {
                            lastReportedPercent = pct
                            lastReportedAtMs = now
                            onProgress(DownloadProgress(downloaded, totalBytes))
                        }
                    }
                    output.flush()
                }
            }
            onProgress(DownloadProgress(downloaded, totalBytes.coerceAtLeast(downloaded)))

            if (downloaded <= 0L) {
                tempFile.delete()
                return@withContext ApkDownloadResult.Error("Downloaded update file was empty.")
            }

            // Optional SHA-256 verification against SHA256SUMS.txt from the release
            var checksumVerified = false
            val shaUrl = release.sha256AssetUrl
            if (!shaUrl.isNullOrBlank() && isAllowedDownloadUrl(shaUrl)) {
                onVerifying()
                val checksumText = fetchSmallText(shaUrl)
                val expectedHash = checksumText?.let { extractExpectedSha256(it, release.apkName) }
                if (expectedHash != null) {
                    val actualHash = digest.digest().joinToString("") { b -> "%02x".format(b) }
                    if (!actualHash.equals(expectedHash, ignoreCase = true)) {
                        tempFile.delete()
                        return@withContext ApkDownloadResult.Error(
                            "Downloaded update failed integrity verification. Please try downloading again."
                        )
                    }
                    checksumVerified = true
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            ApkDownloadResult.Ready(targetFile, checksumVerified)
        } catch (ce: CancellationException) {
            tempFile.delete()
            throw ce
        } catch (_: Exception) {
            tempFile.delete()
            ApkDownloadResult.Error("Update download interrupted. Check your connection and try again.")
        } finally {
            conn?.disconnect()
        }
    }

    private fun openValidatedConnection(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            if (!isAllowedDownloadUrl(currentUrl)) {
                throw SecurityException("Redirected to untrusted host")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "ZAFM-Worship/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in 301..303 || code == 307 || code == 308) {
                val location = conn.getHeaderField("Location").orEmpty()
                conn.disconnect()
                if (location.isBlank()) throw IllegalStateException("Missing redirect location")
                currentUrl = URI(currentUrl).resolve(location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading update")
    }

    private fun fetchSmallText(url: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = openValidatedConnection(url)
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.use { stream ->
                val out = StringBuilder()
                val buf = ByteArray(2048)
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read == -1) break
                    total += read
                    if (total > MAX_CHECKSUM_BYTES) return null
                    out.append(String(buf, 0, read, Charsets.UTF_8))
                }
                out.toString()
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return try {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        return try {
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openReleasePage(context: Context, htmlUrl: String) {
        if (!isAllowedDownloadUrl(htmlUrl)) return
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(htmlUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore if no browser is installed
        }
    }
}
