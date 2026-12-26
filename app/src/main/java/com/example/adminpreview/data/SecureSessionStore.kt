// TEMPORARY ADMIN PREVIEW COPY of :admin — delete app/src/main/java/com/example/adminpreview/ when switching preview back to ZAFM Worship.
package com.example.adminpreview.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.adminpreview.model.SupabaseSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureSessionStore(private val context: Context) {

    private val sessionFile: File
        get() = File(context.noBackupFilesDir, SESSION_FILE_NAME)

    suspend fun save(session: SupabaseSession) = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("access_token", session.accessToken)
                .put("refresh_token", session.refreshToken)
                .put("user_id", session.userId)
                .put("email", session.email)
                .put("expires_at", session.expiresAtEpochSec)
                .toString()
                .toByteArray(Charsets.UTF_8)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val envelope = JSONObject()
                .put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
                .put("ct", Base64.encodeToString(cipher.doFinal(payload), Base64.NO_WRAP))
            sessionFile.writeText(envelope.toString(), Charsets.UTF_8)
        }
    }

    suspend fun load(): SupabaseSession? = withContext(Dispatchers.IO) {
        if (!sessionFile.exists()) return@withContext null
        runCatching {
            val envelope = JSONObject(sessionFile.readText(Charsets.UTF_8))
            val iv = Base64.decode(envelope.getString("iv"), Base64.NO_WRAP)
            val ct = Base64.decode(envelope.getString("ct"), Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            val json = JSONObject(String(cipher.doFinal(ct), Charsets.UTF_8))
            val access = json.optString("access_token")
            val uid = json.optString("user_id")
            if (access.isBlank() || uid.isBlank()) return@runCatching null
            SupabaseSession(
                accessToken = access,
                refreshToken = json.optString("refresh_token"),
                userId = uid,
                email = json.optString("email"),
                expiresAtEpochSec = json.optLong("expires_at", 0L)
            )
        }.onFailure {
            runCatching { sessionFile.delete() }
        }.getOrNull()
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        runCatching { if (sessionFile.exists()) sessionFile.delete() }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "zafm_admin_preview_key_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val SESSION_FILE_NAME = "zafm_admin_preview_session.enc"
    }
}
