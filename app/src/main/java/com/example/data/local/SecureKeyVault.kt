package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.data.model.ApiProviderCategory
import com.example.data.model.ApiVaultEntry
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware-backed Android Keystore AES-GCM vault for optional user-supplied API keys.
 * Raw secrets are never stored in plaintext preferences, databases, or logs.
 */
class SecureKeyVault(context: Context) {

    private val prefs = context.getSharedPreferences("ultron_secure_vault", Context.MODE_PRIVATE)
    private val keyAlias = "ultron_api_vault_master_key"

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivEncoded = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataEncoded = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        return "$ivEncoded:$dataEncoded"
    }

    private fun decrypt(payload: String): String? = runCatching {
        val parts = payload.split(":")
        if (parts.size != 2) return null
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
        String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
    }.getOrNull()

    fun getEntries(): List<ApiVaultEntry> {
        val raw = prefs.getString("entries_meta", null) ?: return defaultEntries()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val id = obj.getString("id")
                val enc = prefs.getString("secret_$id", null)
                val hasKey = !enc.isNullOrBlank()
                ApiVaultEntry(
                    id = id,
                    providerName = obj.getString("providerName"),
                    category = ApiProviderCategory.entries.firstOrNull {
                        it.name == obj.optString("category")
                    } ?: ApiProviderCategory.AI_LLM,
                    modelId = obj.optString("modelId", "Default"),
                    hasKeyStored = hasKey,
                    maskedPreview = if (hasKey) obj.optString("masked", "••••••") else "Not configured",
                    status = obj.optString("status", if (hasKey) "Stored (Encrypted)" else "Not Set"),
                    usageCount = obj.optInt("usageCount", 0)
                )
            }
        }.getOrElse { defaultEntries() }
    }

    fun saveKey(entryId: String, rawSecret: String, modelId: String): Result<Unit> = runCatching {
        val trimmed = rawSecret.trim()
        require(trimmed.length >= 6) { "API key appears too short." }
        val encrypted = encrypt(trimmed)
        val masked = if (trimmed.length > 8) {
            "${trimmed.take(4)}••••${trimmed.takeLast(4)}"
        } else {
            "••••••••"
        }
        prefs.edit().putString("secret_$entryId", encrypted).apply()

        val updated = getEntries().map { entry ->
            if (entry.id == entryId) {
                entry.copy(
                    modelId = modelId.ifBlank { entry.modelId },
                    hasKeyStored = true,
                    maskedPreview = masked,
                    status = "Encrypted (AES-GCM)"
                )
            } else entry
        }
        persistMetadata(updated)
    }

    fun removeKey(entryId: String) {
        prefs.edit().remove("secret_$entryId").apply()
        val updated = getEntries().map { entry ->
            if (entry.id == entryId) {
                entry.copy(
                    hasKeyStored = false,
                    maskedPreview = "Not configured",
                    status = "Removed"
                )
            } else entry
        }
        persistMetadata(updated)
    }

    fun updateStatus(entryId: String, status: String) {
        val updated = getEntries().map { if (entryId == it.id) it.copy(status = status) else it }
        persistMetadata(updated)
    }

    fun addCustomEntry(providerName: String, category: ApiProviderCategory, modelId: String): ApiVaultEntry {
        val newEntry = ApiVaultEntry(
            id = "custom_${System.currentTimeMillis()}",
            providerName = providerName.trim(),
            category = category,
            modelId = modelId.trim().ifBlank { "default" },
            hasKeyStored = false,
            maskedPreview = "Not configured",
            status = "Not Set",
            usageCount = 0
        )
        persistMetadata(getEntries() + newEntry)
        return newEntry
    }

    fun readKeyLengthCheck(entryId: String): Int {
        val enc = prefs.getString("secret_$entryId", null) ?: return 0
        return decrypt(enc)?.length ?: 0
    }

    private fun persistMetadata(entries: List<ApiVaultEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(JSONObject().apply {
                put("id", entry.id)
                put("providerName", entry.providerName)
                put("category", entry.category.name)
                put("modelId", entry.modelId)
                put("masked", entry.maskedPreview)
                put("status", entry.status)
                put("usageCount", entry.usageCount)
            })
        }
        prefs.edit().putString("entries_meta", arr.toString()).apply()
    }

    private fun defaultEntries(): List<ApiVaultEntry> = listOf(
        ApiVaultEntry("llm_primary", "Primary AI Provider", ApiProviderCategory.AI_LLM, "Configure Firebase AI or custom endpoint", false, "Not configured", "Requires Setup", 0),
        ApiVaultEntry("stt_provider", "Speech Recognition API", ApiProviderCategory.SPEECH_TO_TEXT, "Android Built-in (Default)", false, "Not configured", "Using On-Device", 0),
        ApiVaultEntry("tts_provider", "Custom Voice / TTS API", ApiProviderCategory.TEXT_TO_SPEECH, "Android TTS (Default)", false, "Not configured", "Using On-Device", 0),
        ApiVaultEntry("image_provider", "Image Generation API", ApiProviderCategory.IMAGE_GEN, "Custom Endpoint", false, "Not configured", "Not Set", 0),
        ApiVaultEntry("video_provider", "Video Generation API", ApiProviderCategory.VIDEO_GEN, "Custom Endpoint", false, "Not configured", "Not Set", 0),
        ApiVaultEntry("youtube_oauth", "YouTube Data API v3", ApiProviderCategory.YOUTUBE_API, "OAuth 2.0 Client", false, "Not configured", "Not Connected", 0)
    )
}
