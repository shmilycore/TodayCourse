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
            encrypt(payload)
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
            val json = JSONObject(decrypt(blob))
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
        runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    /** Used by "delete all local data": drop the blob, the preference file and the keystore key. */
    fun wipeAll() {
        prefs.edit().clear().commit()
        clearCredentials()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(iv + ciphertext, Base64.NO_WRAP)
    }

    private fun decrypt(blob: String): String {
        val bytes = Base64.decode(blob, Base64.NO_WRAP)
        if (bytes.size <= IV_BYTES) throw IllegalArgumentException("invalid blob")
        val iv = bytes.copyOfRange(0, IV_BYTES)
        val ciphertext = bytes.copyOfRange(IV_BYTES, bytes.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "todaycourse.credentials.v1"
        private const val PREFS = "todaycourse_secure"
        private const val KEY_CREDENTIALS = "credentials_blob"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_BYTES = 12
    }
}