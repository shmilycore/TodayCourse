package com.todaycourse.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureStoreException(message: String) : Exception(message)

/**
 * Encrypts the optional saved student ID + password with an Android Keystore AES-256-GCM key.
 * Plaintext credentials are never written to disk or logs. Android 11+ (API 30+) always provides
 * the keystore; if it is unavailable we refuse to persist rather than falling back to plaintext.
 */
class SecureStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun hasCredentials(): Boolean = prefs.contains(KEY_CREDENTIALS)

    fun saveCredentials(studentId: String, password: String) {
        val payload = JSONObject()
            .put("studentId", studentId)
            .put("password", password)
            .toString()
        val encrypted = try {
            encrypt(payload, KEY_ALIAS_CREDENTIALS)
        } catch (t: Throwable) {
            throw SecureStoreException("无法用系统密钥加密登录信息，本次不会在设备上保存密码")
        }
        if (!prefs.edit().putString(KEY_CREDENTIALS, encrypted).commit()) {
            throw SecureStoreException("登录信息写入失败")
        }
    }

    fun readCredentials(): Pair<String, String>? {
        val blob = prefs.getString(KEY_CREDENTIALS, null) ?: return null
        return try {
            val json = JSONObject(decrypt(blob, KEY_ALIAS_CREDENTIALS))
            val studentId = json.optString("studentId").trim()
            val password = json.optString("password")
            if (studentId.isEmpty() || password.isEmpty()) {
                clearCredentials()
                null
            } else {
                studentId to password
            }
        } catch (t: Throwable) {
            clearCredentials()
            null
        }
    }

    fun clearCredentials() {
        prefs.edit().remove(KEY_CREDENTIALS).commit()
        deleteKey(KEY_ALIAS_CREDENTIALS)
    }

    /** Encrypted Chaoxing web session cookie. It never leaves the app's private storage. */
    fun saveChaoxingCookies(cookie: String): Boolean {
        if (cookie.isBlank()) return false
        val encrypted = try {
            encrypt(cookie, KEY_ALIAS_CHAOXING)
        } catch (t: Throwable) {
            return false
        }
        return prefs.edit().putString(KEY_CHAOXING_COOKIES, encrypted).commit()
    }

    fun readChaoxingCookies(): String? {
        val blob = prefs.getString(KEY_CHAOXING_COOKIES, null) ?: return null
        return try {
            decrypt(blob, KEY_ALIAS_CHAOXING).takeIf { it.isNotBlank() }
        } catch (t: Throwable) {
            clearChaoxingCookies()
            null
        }
    }

    fun clearChaoxingCookies() {
        prefs.edit().remove(KEY_CHAOXING_COOKIES).commit()
        deleteKey(KEY_ALIAS_CHAOXING)
    }

    /**
     * Encrypted JWC CAS session captured from the school login WebView.
     * 允许只保存统一身份认证票据（[requireJwcSession] = false）：教务会话过期时，
     * 这张票据是下次免密登录的唯一凭据。
     */
    fun saveJwcSession(session: JwcSession, requireJwcSession: Boolean = true): Boolean {
        val usable = if (requireJwcSession) {
            session.hasJwcSession()
        } else {
            session.hasJwcSession() || session.hasAuthCookie()
        }
        if (!usable) return false
        val encrypted = try {
            encrypt(session.encode(), KEY_ALIAS_JWC)
        } catch (t: Throwable) {
            return false
        }
        return prefs.edit().putString(KEY_JWC_SESSION, encrypted).commit()
    }

    fun readJwcSession(): JwcSession? {
        val blob = prefs.getString(KEY_JWC_SESSION, null) ?: return null
        return try {
            JwcSession.decode(decrypt(blob, KEY_ALIAS_JWC))
        } catch (t: Throwable) {
            clearJwcSession()
            null
        }
    }

    fun clearJwcSession() {
        prefs.edit().remove(KEY_JWC_SESSION).commit()
        deleteKey(KEY_ALIAS_JWC)
    }

    /** Used by "delete all local data": drop the blob, the preference file and the keystore keys. */
    fun wipeAll() {
        prefs.edit().clear().commit()
        deleteKey(KEY_ALIAS_CREDENTIALS)
        deleteKey(KEY_ALIAS_CHAOXING)
        deleteKey(KEY_ALIAS_JWC)
    }

    private fun deleteKey(alias: String) {
        runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(alias)) keyStore.deleteEntry(alias)
        }
    }

    private fun getOrCreateKey(alias: String): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plain: String, alias: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey(alias))
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(iv + ciphertext, Base64.NO_WRAP)
    }

    private fun decrypt(blob: String, alias: String): String {
        val bytes = Base64.decode(blob, Base64.NO_WRAP)
        if (bytes.size <= IV_BYTES) throw IllegalArgumentException("invalid blob")
        val iv = bytes.copyOfRange(0, IV_BYTES)
        val ciphertext = bytes.copyOfRange(IV_BYTES, bytes.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(alias), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS_CREDENTIALS = "todaycourse.credentials.v1"
        private const val KEY_ALIAS_CHAOXING = "todaycourse.chaoxing.v1"
        private const val KEY_ALIAS_JWC = "todaycourse.jwc.v1"
        private const val PREFS = "todaycourse_secure"
        private const val KEY_CREDENTIALS = "credentials_blob"
        private const val KEY_CHAOXING_COOKIES = "chaoxing_cookie_blob"
        private const val KEY_JWC_SESSION = "jwc_session_blob"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_BYTES = 12
    }
}