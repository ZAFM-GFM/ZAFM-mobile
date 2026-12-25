package com.example.media

import com.example.model.AudioDownloadStatus
import com.example.model.Hymn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

data class RemoteStreamPayload(
    val inputStream: InputStream,
    val contentLength: Long,
    val onClose: () -> Unit = {}
)

sealed interface AudioDownloadResult {
    data class Success(val localPath: String, val bytesWritten: Long) : AudioDownloadResult
    data object AlreadyBundled : AudioDownloadResult
    data object Offline : AudioDownloadResult
    data class Error(val message: String) : AudioDownloadResult
}

/**
 * Downloads approved remote HTTPS hymn recordings to app-private internal storage
 * so they can be played offline with Media3 ExoPlayer.
 */
class HymnAudioDownloadManager(
    private val audioDirectory: File,
    private val streamOpener: (String) -> RemoteStreamPayload = ::defaultHttpsStreamOpener
) {
    private val _progressByHymnId = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val progressByHymnId: StateFlow<Map<Int, Int>> = _progressByHymnId.asStateFlow()

    fun offlineFileFor(hymnId: Int): File = File(audioDirectory, "hymn_${hymnId}.mp3")

    fun hasValidLocalFile(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        val file = File(path)
        return file.exists() && file.isFile && file.length() > 0L
    }

    suspend fun downloadHymnAudio(
        hymn: Hymn,
        isOnline: Boolean,
        onStatusChanged: suspend (AudioDownloadStatus, String?) -> Unit
    ): AudioDownloadResult = withContext(Dispatchers.IO) {
        if (hymn.isBundledAudio) {
            onStatusChanged(AudioDownloadStatus.BUNDLED, null)
            return@withContext AudioDownloadResult.AlreadyBundled
        }
        val remoteUrl = hymn.audioUrl?.trim()
        if (remoteUrl.isNullOrEmpty()) {
            return@withContext AudioDownloadResult.Error("No downloadable audio URL available.")
        }
        if (!remoteUrl.startsWith("https://", ignoreCase = true)) {
            onStatusChanged(AudioDownloadStatus.ERROR, null)
            return@withContext AudioDownloadResult.Error("Only secure HTTPS audio links can be downloaded.")
        }
        if (!isOnline) {
            return@withContext AudioDownloadResult.Offline
        }

        if (!audioDirectory.exists()) {
            audioDirectory.mkdirs()
        }

        val targetFile = offlineFileFor(hymn.id)
        val tempFile = File(audioDirectory, "hymn_${hymn.id}.mp3.part")

        onStatusChanged(AudioDownloadStatus.DOWNLOADING, null)
        _progressByHymnId.update { it + (hymn.id to -1) }

        var payload: RemoteStreamPayload? = null
        try {
            payload = streamOpener(remoteUrl)
            val totalBytes = payload.contentLength
            var written = 0L
            var lastReportedPct = -1

            payload.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        written += read
                        if (totalBytes > 0L) {
                            val pct = ((written * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastReportedPct) {
                                lastReportedPct = pct
                                _progressByHymnId.update { it + (hymn.id to pct) }
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (written <= 0L) {
                tempFile.delete()
                onStatusChanged(AudioDownloadStatus.ERROR, null)
                return@withContext AudioDownloadResult.Error("Downloaded audio file was empty.")
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            onStatusChanged(AudioDownloadStatus.DOWNLOADED, targetFile.absolutePath)
            AudioDownloadResult.Success(targetFile.absolutePath, written)
        } catch (cancel: CancellationException) {
            tempFile.delete()
            val fallbackStatus = if (hasValidLocalFile(hymn.localAudioPath)) {
                AudioDownloadStatus.DOWNLOADED
            } else {
                AudioDownloadStatus.REMOTE_ONLY
            }
            onStatusChanged(fallbackStatus, hymn.localAudioPath.takeIf { hasValidLocalFile(it) })
            throw cancel
        } catch (err: Exception) {
            tempFile.delete()
            onStatusChanged(AudioDownloadStatus.ERROR, null)
            AudioDownloadResult.Error(err.localizedMessage ?: "Download failed. Please try again.")
        } finally {
            runCatching { payload?.onClose?.invoke() }
            _progressByHymnId.update { it - hymn.id }
        }
    }

    suspend fun deleteOfflineAudio(
        hymn: Hymn,
        onStatusChanged: suspend (AudioDownloadStatus, String?) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        if (hymn.isBundledAudio) return@withContext false
        val target = hymn.localAudioPath?.takeIf { it.isNotBlank() }?.let(::File)
            ?: offlineFileFor(hymn.id)
        val deleted = if (target.exists()) target.delete() else true
        val nextStatus = if (!hymn.audioUrl.isNullOrBlank()) {
            AudioDownloadStatus.REMOTE_ONLY
        } else {
            AudioDownloadStatus.NONE
        }
        onStatusChanged(nextStatus, null)
        deleted
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 30_000

        private fun defaultHttpsStreamOpener(urlString: String): RemoteStreamPayload {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                requestMethod = "GET"
            }
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) {
                connection.disconnect()
                throw IllegalStateException("Server returned HTTP $code")
            }
            return RemoteStreamPayload(
                inputStream = connection.inputStream,
                contentLength = connection.contentLengthLong,
                onClose = { connection.disconnect() }
            )
        }
    }
}
