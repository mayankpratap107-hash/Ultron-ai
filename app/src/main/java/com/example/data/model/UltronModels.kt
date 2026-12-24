package com.example.data.model

enum class ReactorState(val label: String) {
    IDLE("STANDBY"),
    LISTENING("LISTENING"),
    THINKING("ANALYZING"),
    SPEAKING("RESPONDING"),
    SUCCESS("COMPLETE"),
    ERROR("ALERT")
}

enum class AppLanguage(val label: String, val localeTag: String) {
    AUTO("Auto (HI / EN)", "en-IN"),
    HINDI("Hindi (हिन्दी)", "hi-IN"),
    ENGLISH("English", "en-US"),
    HINGLISH("Hinglish", "en-IN")
}

enum class EmotionMode(
    val displayName: String,
    val pitchMultiplier: Float,
    val rateMultiplier: Float,
    val glowHex: Long,
    val styleHint: String,
    val hindiHint: String
) {
    NORMAL("Normal", 1.0f, 1.0f, 0xFFFF1F3D, "Balanced, composed.", "संतुलित और स्पष्ट।"),
    ANGRY("Angry", 0.85f, 1.15f, 0xFFFF2400, "Sharp, intense, stern.", "तीखे और सख्त लहजे में।"),
    FUNNY("Funny", 1.18f, 1.08f, 0xFFFF9500, "Playful, witty, light.", "मज़ेदार और हल्के लहजे में।"),
    HAPPY("Happy", 1.12f, 1.05f, 0xFF1EE384, "Warm, cheerful, upbeat.", "खुश और ऊर्जावान लहजे में।"),
    SAD("Sad", 0.82f, 0.82f, 0xFF4A7BFF, "Subdued, slow, reflective.", "धीमे और भावुक लहजे में।"),
    SERIOUS("Serious", 0.80f, 0.90f, 0xFFB80F2E, "Grave, authoritative, focused.", "गंभीर और सटीक।"),
    EXCITED("Excited", 1.24f, 1.20f, 0xFFFF5A36, "High-energy, enthusiastic.", "उत्साहित और तेज़।"),
    ROBOTIC("Robotic", 0.65f, 0.95f, 0xFF00E5FF, "Synthetic, metallic, precise.", "रोबोटिक और यांत्रिक।"),
    SARCASTIC("Sarcastic", 0.96f, 0.88f, 0xFFB84DFF, "Dry, ironic, amused.", "व्यंग्यात्मक और चुटीला।"),
    PROFESSIONAL("Professional", 0.95f, 0.98f, 0xFF34A8FF, "Executive, concise, formal.", "पेशेवर और संक्षिप्त।"),
    WHISPER("Whisper", 0.90f, 0.78f, 0xFF6B7280, "Soft, quiet, discreet.", "धीमी और शांत आवाज़ में।"),
    DRAMATIC("Dramatic", 0.76f, 0.84f, 0xFFFF0055, "Theatrical, cinematic gravitas.", "नाटकीय और सिनेमैटिक।"),
    CONFIDENT("Confident", 0.88f, 1.02f, 0xFFFF1F3D, "Bold, assured, commanding.", "आत्मविश्वास से भरपूर।"),
    CALM("Calm", 0.92f, 0.86f, 0xFF00D4B4, "Steady, serene, soothing.", "शांत और स्थिर।"),
    FRIENDLY("Friendly", 1.06f, 1.00f, 0xFFFFB020, "Approachable, caring, helpful.", "मिलनसार और सहायक।");

    companion object {
        fun fromName(raw: String?): EmotionMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL

        fun matchKeyword(text: String): EmotionMode? {
            val lower = text.lowercase()
            return when {
                "angry" in lower || "gussa" in lower || "गुस्सा" in lower -> ANGRY
                "funny" in lower || "mazak" in lower || "मज़ाक" in lower || "comedy" in lower -> FUNNY
                "happy" in lower || "khush" in lower || "खुश" in lower -> HAPPY
                "sad" in lower || "dukhi" in lower || "उदास" in lower -> SAD
                "serious" in lower || "gambhir" in lower || "गंभीर" in lower -> SERIOUS
                "excited" in lower || "josh" in lower || "उत्साहित" in lower -> EXCITED
                "robot" in lower || "रोबोट" in lower -> ROBOTIC
                "sarcastic" in lower || "vyang" in lower || "ताने" in lower -> SARCASTIC
                "professional" in lower || "formal" in lower -> PROFESSIONAL
                "whisper" in lower || "dheere" in lower || "धीरे" in lower || "fusfus" in lower -> WHISPER
                "dramatic" in lower || "cinematic" in lower || "नाटकीय" in lower -> DRAMATIC
                "confident" in lower || "boss" in lower -> CONFIDENT
                "calm" in lower || "shant" in lower || "शांत" in lower -> CALM
                "friendly" in lower || "dost" in lower || "दोस्त" in lower -> FRIENDLY
                "normal" in lower || "default" in lower || "सामान्य" in lower -> NORMAL
                else -> null
            }
        }
    }
}

enum class MemoryCategory(val label: String) {
    PROFILE("Profile"),
    PREFERENCES("Preferences"),
    APPS("Favourite Apps"),
    VOICE("Voice"),
    COMMANDS("Commands"),
    YOUTUBE("YouTube"),
    PROJECTS("Projects"),
    LANGUAGE("Language"),
    NOTES("Notes");

    companion object {
        fun fromName(raw: String?): MemoryCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NOTES
    }
}

enum class CommandActionType {
    OPEN_APP,
    YOUTUBE_SEARCH,
    WHATSAPP_MESSAGE,
    CALL_CONTACT,
    TOGGLE_FLASHLIGHT,
    CHECK_BATTERY,
    CHECK_NETWORK,
    GET_TIME,
    SET_EMOTION,
    SAVE_MEMORY,
    RECALL_MEMORY,
    ACCESSIBILITY_CLICK,
    ACCESSIBILITY_SCROLL,
    ACCESSIBILITY_TYPE,
    ACCESSIBILITY_BACK,
    ACCESSIBILITY_HOME,
    OPEN_SETTINGS,
    SPEAK_ONLY
}

data class ActionPlan(
    val rawCommand: String,
    val detectedLanguage: String,
    val actionType: CommandActionType,
    val targetApp: String? = null,
    val targetPackage: String? = null,
    val argument: String? = null,
    val secondaryArgument: String? = null,
    val steps: List<String> = emptyList(),
    val requiresConfirmation: Boolean = false,
    val confirmationPrompt: String? = null,
    val spokenReply: String,
    val suggestedEmotion: EmotionMode? = null,
    val source: String = "OFFLINE_ENGINE",
    val isPlaceholderAi: Boolean = false
)

data class UiNodeSummary(
    val id: String,
    val text: String,
    val contentDescription: String,
    val className: String,
    val clickable: Boolean,
    val editable: Boolean
) {
    val label: String
        get() = text.ifBlank { contentDescription }.ifBlank { className.substringAfterLast('.') }
}

data class AccessibilitySnapshot(
    val isServiceConnected: Boolean = false,
    val activePackage: String = "",
    val activeAppName: String = "None detected",
    val lastEventType: String = "Waiting for event",
    val lastEventTimestamp: Long = 0L,
    val screenTextCount: Int = 0,
    val clickableCount: Int = 0,
    val editableCount: Int = 0,
    val visibleNodes: List<UiNodeSummary> = emptyList(),
    val currentTask: String = "Idle",
    val lastActionResult: String = "No actions executed yet"
)

data class VoiceOption(
    val name: String,
    val localeTag: String,
    val languageLabel: String,
    val isNetworkRequired: Boolean,
    val styleTag: String
)

enum class CreatorFormat(val label: String) {
    SHORTS("Shorts (9:16)"),
    LONG("Long Video (16:9)")
}

enum class ApiProviderCategory(val label: String) {
    AI_LLM("AI / LLM"),
    SPEECH_TO_TEXT("Speech Recognition"),
    TEXT_TO_SPEECH("Text-to-Speech"),
    IMAGE_GEN("Image Generation"),
    VIDEO_GEN("Video Generation"),
    YOUTUBE_API("YouTube Data API")
}

data class ApiVaultEntry(
    val id: String,
    val providerName: String,
    val category: ApiProviderCategory,
    val modelId: String,
    val hasKeyStored: Boolean,
    val maskedPreview: String,
    val status: String,
    val usageCount: Int
)

data class UserProfileState(
    val isSignedIn: Boolean = false,
    val rememberSession: Boolean = true,
    val displayName: String = "Commander",
    val email: String = "",
    val language: AppLanguage = AppLanguage.AUTO,
    val activeEmotion: EmotionMode = EmotionMode.NORMAL,
    val voiceName: String = "",
    val voiceRate: Float = 1.0f,
    val voicePitch: Float = 1.0f,
    val voiceVolume: Float = 1.0f,
    val autoHideOverlaySec: Int = 6,
    val allowExternalScreenText: Boolean = false,
    val confirmSensitiveActions: Boolean = true,
    val autonomousYouTubeEnabled: Boolean = false,
    val youtubeNiche: String = "Tech & AI Explained",
    val youtubeFormat: CreatorFormat = CreatorFormat.SHORTS,
    val youtubeDailyTarget: Int = 1,
    val youtubeScheduleTime: String = "18:00",
    val youtubeBudgetUsd: Double = 10.0,
    val wakeWordEnabled: Boolean = false
)

data class NetworkStatus(
    val isOnline: Boolean = false,
    val transportLabel: String = "Offline"
)

data class BatteryStatus(
    val levelPercent: Int = 0,
    val isCharging: Boolean = false
)

sealed interface CommandUiState {
    data object Idle : CommandUiState
    data object Processing : CommandUiState
    data class AwaitingConfirmation(val plan: ActionPlan) : CommandUiState
    data class Completed(val plan: ActionPlan, val resultMessage: String) : CommandUiState
    data class Error(val message: String) : CommandUiState
}
