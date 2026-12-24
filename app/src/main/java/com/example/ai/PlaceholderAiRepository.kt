package com.example.ai

import com.example.data.local.CreatorProjectEntity
import com.example.data.model.ActionPlan
import com.example.data.model.AppLanguage
import com.example.data.model.CommandActionType
import com.example.data.model.CreatorFormat
import com.example.data.model.EmotionMode
import kotlinx.coroutines.delay

/**
 * Fallback AI implementation used while Firebase AI Logic is disabled.
 * Deterministic local Hindi/English/Hinglish commands execute for real on-device;
 * open-ended cloud AI reasoning and YouTube blueprint generation return clearly
 * labeled sample responses so the app remains transparent and free of embedded keys.
 */
class PlaceholderAiRepository : AiRepository {

    override val isCloudAiAvailable: Boolean = false

    override val statusNotice: String =
        "Cloud Gemini AI requires enabling Firebase setup. Showing local command execution and clearly labeled sample AI responses."

    override suspend fun interpretCommand(
        rawCommand: String,
        preferredLanguage: AppLanguage,
        activeEmotion: EmotionMode,
        activeAppName: String,
        confirmSensitiveActions: Boolean,
        isOnline: Boolean
    ): ActionPlan {
        // Real deterministic local execution always takes priority!
        LocalCommandParser.parse(rawCommand, confirmSensitiveActions)?.let { return it }

        delay(250L)
        val hasHindi = rawCommand.any { it in '\u0900'..'\u097F' }
        val reply = if (hasHindi) {
            "[Sample AI Response] \"$rawCommand\" को समझने के लिए Firebase AI Logic सक्षम करें। अभी मैं ऐप खोलने, टॉर्च, बैटरी, इमोशन मोड, मेमोरी और Accessibility नेविगेशन लोकल रूप से चला सकता हूँ।"
        } else {
            "[Sample AI Response] Enable Firebase setup to unlock live Gemini reasoning for \"$rawCommand\". Local commands like opening apps, YouTube search, flashlight, battery, emotions, memory notes, and Accessibility actions work right now."
        }

        return ActionPlan(
            rawCommand = rawCommand,
            detectedLanguage = if (hasHindi) "Hindi" else preferredLanguage.label,
            actionType = CommandActionType.SPEAK_ONLY,
            targetApp = activeAppName,
            steps = listOf(
                "No deterministic offline rule matched",
                "Cloud Gemini AI disabled (Firebase setup declined)",
                "Returned clearly labeled sample response"
            ),
            spokenReply = reply,
            source = "SAMPLE_AI_PLACEHOLDER",
            isPlaceholderAi = true
        )
    }

    override suspend fun generateYouTubeBlueprint(
        niche: String,
        topic: String,
        format: CreatorFormat,
        language: AppLanguage,
        scheduleTime: String
    ): CreatorProjectEntity {
        delay(350L)
        val safeTopic = topic.trim().ifBlank { "5 AI Tools Transforming Daily Life" }
        val isShort = format == CreatorFormat.SHORTS
        return CreatorProjectEntity(
            topic = safeTopic,
            format = format.name,
            language = language.label,
            hook = "[SAMPLE] Stop scrolling — $safeTopic is changing $niche faster than anyone expected.",
            script = if (isShort) {
                "[SAMPLE BLUEPRINT — Enable Firebase to generate live Gemini scripts]\n\n" +
                    "0–3s HOOK: Most people still miss how big $safeTopic really is.\n" +
                    "3–20s VALUE: Break down the core idea with one sharp real-world example.\n" +
                    "20–45s PROOF: Show the before/after impact in simple ${language.label} phrasing.\n" +
                    "45–55s CTA: Follow for daily $niche insights and comment your next topic!"
            } else {
                "[SAMPLE BLUEPRINT — Enable Firebase to generate live Gemini scripts]\n\n" +
                    "INTRO (0:00–0:45): Bold thesis on $safeTopic and why it matters now.\n" +
                    "CHAPTER 1 (0:45–3:00): Fundamentals & current landscape in $niche.\n" +
                    "CHAPTER 2 (3:00–6:30): Step-by-step walkthrough with practical takeaways.\n" +
                    "CHAPTER 3 (6:30–8:30): Common mistakes to avoid & future forecast.\n" +
                    "OUTRO (8:30–9:30): Summary checklist + subscribe CTA."
            },
            scenes = "Scene 1: High-contrast obsidian intro card • Scene 2: Kinetic typography stat • Scene 3: Split comparison graphic • Scene 4: End-screen CTA overlay",
            thumbnailPrompt = "[SAMPLE] Ultra-crisp 16:9 thumbnail showing glowing crimson holographic UI for \"$safeTopic\", bold contrast, minimal 3-word focal text, dark studio lighting",
            title = "[SAMPLE] $safeTopic | $niche Explained",
            description = "Sample creator description for $safeTopic. Connect Firebase AI Logic for dynamic Gemini scripts and YouTube Data API v3 OAuth for scheduled channel publishing.",
            tags = "${niche.lowercase().replace(" ", "")}, ai, ${format.name.lowercase()}, creator, automation",
            scheduledTime = scheduleTime,
            status = "SAMPLE_BLUEPRINT",
            isPlaceholder = true
        )
    }
}
