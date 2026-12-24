package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.CreatorFormat
import com.example.data.model.EmotionMode
import com.example.data.model.UserProfileState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.ultronDataStore: DataStore<Preferences> by preferencesDataStore(name = "ultron_preferences")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val REMEMBER_SESSION = booleanPreferencesKey("remember_session")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val PASS_HASH = stringPreferencesKey("pass_hash")
        val PASS_SALT = stringPreferencesKey("pass_salt")
        val LANGUAGE = stringPreferencesKey("language")
        val EMOTION = stringPreferencesKey("emotion")
        val VOICE_NAME = stringPreferencesKey("voice_name")
        val VOICE_RATE = floatPreferencesKey("voice_rate")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val VOICE_VOLUME = floatPreferencesKey("voice_volume")
        val AUTO_HIDE_OVERLAY_SEC = intPreferencesKey("auto_hide_overlay_sec")
        val ALLOW_EXTERNAL_SCREEN_TEXT = booleanPreferencesKey("allow_external_screen_text")
        val CONFIRM_SENSITIVE_ACTIONS = booleanPreferencesKey("confirm_sensitive_actions")
        val AUTONOMOUS_YOUTUBE = booleanPreferencesKey("autonomous_youtube")
        val YT_NICHE = stringPreferencesKey("yt_niche")
        val YT_FORMAT = stringPreferencesKey("yt_format")
        val YT_DAILY_TARGET = intPreferencesKey("yt_daily_target")
        val YT_SCHEDULE_TIME = stringPreferencesKey("yt_schedule_time")
        val YT_BUDGET_USD = doublePreferencesKey("yt_budget_usd")
        val WAKE_WORD_ENABLED = booleanPreferencesKey("wake_word_enabled")
    }

    val profileFlow: Flow<UserProfileState> = context.ultronDataStore.data.map { prefs ->
        UserProfileState(
            isSignedIn = prefs[Keys.IS_SIGNED_IN] ?: false,
            rememberSession = prefs[Keys.REMEMBER_SESSION] ?: true,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Commander",
            email = prefs[Keys.EMAIL] ?: "",
            language = AppLanguage.entries.firstOrNull { it.name == prefs[Keys.LANGUAGE] } ?: AppLanguage.AUTO,
            activeEmotion = EmotionMode.fromName(prefs[Keys.EMOTION]),
            voiceName = prefs[Keys.VOICE_NAME] ?: "",
            voiceRate = prefs[Keys.VOICE_RATE] ?: 1.0f,
            voicePitch = prefs[Keys.VOICE_PITCH] ?: 1.0f,
            voiceVolume = prefs[Keys.VOICE_VOLUME] ?: 1.0f,
            autoHideOverlaySec = prefs[Keys.AUTO_HIDE_OVERLAY_SEC] ?: 6,
            allowExternalScreenText = prefs[Keys.ALLOW_EXTERNAL_SCREEN_TEXT] ?: false,
            confirmSensitiveActions = prefs[Keys.CONFIRM_SENSITIVE_ACTIONS] ?: true,
            autonomousYouTubeEnabled = prefs[Keys.AUTONOMOUS_YOUTUBE] ?: false,
            youtubeNiche = prefs[Keys.YT_NICHE] ?: "Tech & AI Explained",
            youtubeFormat = CreatorFormat.entries.firstOrNull { it.name == prefs[Keys.YT_FORMAT] } ?: CreatorFormat.SHORTS,
            youtubeDailyTarget = prefs[Keys.YT_DAILY_TARGET] ?: 1,
            youtubeScheduleTime = prefs[Keys.YT_SCHEDULE_TIME] ?: "18:00",
            youtubeBudgetUsd = prefs[Keys.YT_BUDGET_USD] ?: 10.0,
            wakeWordEnabled = prefs[Keys.WAKE_WORD_ENABLED] ?: false
        )
    }

    suspend fun hasRegisteredLocalAccount(): Boolean {
        val prefs = context.ultronDataStore.data.first()
        return !prefs[Keys.EMAIL].isNullOrBlank() && !prefs[Keys.PASS_HASH].isNullOrBlank()
    }

    suspend fun registerLocalAccount(
        displayName: String,
        email: String,
        passcode: String,
        remember: Boolean
    ): Result<Unit> {
        if (displayName.isBlank()) return Result.failure(IllegalArgumentException("Enter a preferred name."))
        if (email.isBlank() || !email.contains("@")) return Result.failure(IllegalArgumentException("Enter a valid email address."))
        if (passcode.length < 4) return Result.failure(IllegalArgumentException("Passcode must be at least 4 characters."))

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltStr = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashStr = hashPasscode(passcode, salt)

        context.ultronDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName.trim()
            prefs[Keys.EMAIL] = email.trim().lowercase()
            prefs[Keys.PASS_SALT] = saltStr
            prefs[Keys.PASS_HASH] = hashStr
            prefs[Keys.REMEMBER_SESSION] = remember
            prefs[Keys.IS_SIGNED_IN] = true
        }
        return Result.success(Unit)
    }

    suspend fun loginLocalAccount(
        email: String,
        passcode: String,
        remember: Boolean
    ): Result<Unit> {
        val prefs = context.ultronDataStore.data.first()
        val storedEmail = prefs[Keys.EMAIL] ?: ""
        val storedSalt = prefs[Keys.PASS_SALT] ?: ""
        val storedHash = prefs[Keys.PASS_HASH] ?: ""
        if (storedEmail.isBlank() || storedHash.isBlank()) {
            return Result.failure(IllegalStateException("No local profile exists yet. Switch to Sign Up."))
        }
        if (!storedEmail.equals(email.trim(), ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("Email does not match the registered local profile."))
        }
        val saltBytes = Base64.decode(storedSalt, Base64.NO_WRAP)
        val candidate = hashPasscode(passcode, saltBytes)
        if (!MessageDigest.isEqual(candidate.toByteArray(), storedHash.toByteArray())) {
            return Result.failure(IllegalArgumentException("Incorrect passcode."))
        }
        context.ultronDataStore.edit {
            it[Keys.REMEMBER_SESSION] = remember
            it[Keys.IS_SIGNED_IN] = true
        }
        return Result.success(Unit)
    }

    suspend fun continueQuickSession(displayName: String) {
        context.ultronDataStore.edit { prefs ->
            if (displayName.isNotBlank()) prefs[Keys.DISPLAY_NAME] = displayName.trim()
            prefs[Keys.REMEMBER_SESSION] = true
            prefs[Keys.IS_SIGNED_IN] = true
        }
    }

    suspend fun signOut() {
        context.ultronDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = false
        }
    }

    suspend fun updateProfile(transform: (UserProfileState) -> UserProfileState) {
        context.ultronDataStore.edit { prefs ->
            val current = UserProfileState(
                isSignedIn = prefs[Keys.IS_SIGNED_IN] ?: false,
                rememberSession = prefs[Keys.REMEMBER_SESSION] ?: true,
                displayName = prefs[Keys.DISPLAY_NAME] ?: "Commander",
                email = prefs[Keys.EMAIL] ?: "",
                language = AppLanguage.entries.firstOrNull { it.name == prefs[Keys.LANGUAGE] } ?: AppLanguage.AUTO,
                activeEmotion = EmotionMode.fromName(prefs[Keys.EMOTION]),
                voiceName = prefs[Keys.VOICE_NAME] ?: "",
                voiceRate = prefs[Keys.VOICE_RATE] ?: 1.0f,
                voicePitch = prefs[Keys.VOICE_PITCH] ?: 1.0f,
                voiceVolume = prefs[Keys.VOICE_VOLUME] ?: 1.0f,
                autoHideOverlaySec = prefs[Keys.AUTO_HIDE_OVERLAY_SEC] ?: 6,
                allowExternalScreenText = prefs[Keys.ALLOW_EXTERNAL_SCREEN_TEXT] ?: false,
                confirmSensitiveActions = prefs[Keys.CONFIRM_SENSITIVE_ACTIONS] ?: true,
                autonomousYouTubeEnabled = prefs[Keys.AUTONOMOUS_YOUTUBE] ?: false,
                youtubeNiche = prefs[Keys.YT_NICHE] ?: "Tech & AI Explained",
                youtubeFormat = CreatorFormat.entries.firstOrNull { it.name == prefs[Keys.YT_FORMAT] } ?: CreatorFormat.SHORTS,
                youtubeDailyTarget = prefs[Keys.YT_DAILY_TARGET] ?: 1,
                youtubeScheduleTime = prefs[Keys.YT_SCHEDULE_TIME] ?: "18:00",
                youtubeBudgetUsd = prefs[Keys.YT_BUDGET_USD] ?: 10.0,
                wakeWordEnabled = prefs[Keys.WAKE_WORD_ENABLED] ?: false
            )
            val next = transform(current)
            prefs[Keys.DISPLAY_NAME] = next.displayName
            prefs[Keys.LANGUAGE] = next.language.name
            prefs[Keys.EMOTION] = next.activeEmotion.name
            prefs[Keys.VOICE_NAME] = next.voiceName
            prefs[Keys.VOICE_RATE] = next.voiceRate
            prefs[Keys.VOICE_PITCH] = next.voicePitch
            prefs[Keys.VOICE_VOLUME] = next.voiceVolume
            prefs[Keys.AUTO_HIDE_OVERLAY_SEC] = next.autoHideOverlaySec
            prefs[Keys.ALLOW_EXTERNAL_SCREEN_TEXT] = next.allowExternalScreenText
            prefs[Keys.CONFIRM_SENSITIVE_ACTIONS] = next.confirmSensitiveActions
            prefs[Keys.AUTONOMOUS_YOUTUBE] = next.autonomousYouTubeEnabled
            prefs[Keys.YT_NICHE] = next.youtubeNiche
            prefs[Keys.YT_FORMAT] = next.youtubeFormat.name
            prefs[Keys.YT_DAILY_TARGET] = next.youtubeDailyTarget
            prefs[Keys.YT_SCHEDULE_TIME] = next.youtubeScheduleTime
            prefs[Keys.YT_BUDGET_USD] = next.youtubeBudgetUsd
            prefs[Keys.WAKE_WORD_ENABLED] = next.wakeWordEnabled
        }
    }

    private fun hashPasscode(passcode: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        val hashed = digest.digest(passcode.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }
}
