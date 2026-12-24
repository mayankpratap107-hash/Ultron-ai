package com.example.ai

import com.example.data.model.ActionPlan
import com.example.data.model.CommandActionType
import com.example.data.model.EmotionMode
import com.example.data.model.MemoryCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fast, offline-first Hindi / English / Hinglish command parser.
 * Executes deterministic local commands without requiring network connectivity.
 */
object LocalCommandParser {

    fun parse(
        input: String,
        confirmSensitiveActions: Boolean
    ): ActionPlan? {
        val raw = input.trim()
        val lower = raw.lowercase()
        val isHindi = raw.any { it in '\u0900'..'\u097F' } ||
            listOf("kholo", "bhejo", "karo", "dikhao", "chalu", "band", "lagao", "mera", "mere", "yaad").any { it in lower }
        val langLabel = when {
            raw.any { it in '\u0900'..'\u097F' } -> "Hindi"
            isHindi -> "Hinglish"
            else -> "English"
        }

        // 1. Emotion switching
        if (listOf("mode", "mood", "emotion", "tone", "बोलो", "लहजा").any { it in lower }) {
            val mood = EmotionMode.matchKeyword(raw)
            if (mood != null) {
                return ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.SET_EMOTION,
                    argument = mood.name,
                    steps = listOf("Switch ULTRON voice emotion to ${mood.displayName}", "Adjust TTS pitch & rate"),
                    spokenReply = if (isHindi) {
                        "Emotion mode ${mood.displayName} active kar diya hai."
                    } else {
                        "Switching voice delivery to ${mood.displayName} mode."
                    },
                    suggestedEmotion = mood
                )
            }
        }

        // 2. Flashlight controls
        if ("flashlight" in lower || "torch" in lower || "टॉर्च" in lower || "फ्लैशलाइट" in lower) {
            val turnOff = "off" in lower || "band" in lower || "बंद" in lower
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.TOGGLE_FLASHLIGHT,
                argument = if (turnOff) "OFF" else "ON",
                steps = listOf("Toggle device camera torch ${if (turnOff) "OFF" else "ON"}"),
                spokenReply = if (turnOff) "Flashlight turned off." else "Flashlight activated."
            )
        }

        // 3. Battery status
        if ("battery" in lower || "charge" in lower || "बैटरी" in lower) {
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.CHECK_BATTERY,
                steps = listOf("Read real-time BatteryManager percentage and charging status"),
                spokenReply = "Checking battery telemetry."
            )
        }

        // 4. Network status
        if ("internet" in lower || "wifi" in lower || "network" in lower || "offline" in lower || "नेटवर्क" in lower) {
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.CHECK_NETWORK,
                steps = listOf("Inspect active ConnectivityManager transport"),
                spokenReply = "Scanning network connectivity."
            )
        }

        // 5. Time & Date
        if ("time" in lower || "samay" in lower || "समय" in lower || "date" in lower || "तारीख" in lower) {
            val now = SimpleDateFormat("hh:mm a, EEE dd MMM", Locale.getDefault()).format(Date())
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.GET_TIME,
                argument = now,
                steps = listOf("Read local system clock"),
                spokenReply = "It is currently $now."
            )
        }

        // 6. Save memory ("remember that..." / "yaad rakho...")
        if (lower.startsWith("remember") || "yaad rakho" in lower || "याद रखो" in lower) {
            val note = raw
                .replace(Regex("(?i)^(hey\\s+ultron[,\\s]*)?(remember\\s+(that\\s+)?|yaad\\s+rakho\\s*(ki\\s*)?|याद\\s+रखो\\s*(कि\\s*)?)"), "")
                .trim()
            if (note.isNotBlank()) {
                val category = when {
                    "youtube" in lower || "channel" in lower -> MemoryCategory.YOUTUBE.name
                    "app" in lower -> MemoryCategory.APPS.name
                    "name" in lower || "naam" in lower -> MemoryCategory.PROFILE.name
                    else -> MemoryCategory.NOTES.name
                }
                return ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.SAVE_MEMORY,
                    argument = note,
                    secondaryArgument = category,
                    steps = listOf("Store note in encrypted-safe local Memory Vault"),
                    spokenReply = if (isHindi) "Maine yaad rakh liya: $note" else "Stored in memory: $note"
                )
            }
        }

        // 7. YouTube search
        if (("youtube" in lower || "यूट्यूब" in lower) &&
            ("search" in lower || "सर्च" in lower || "find" in lower || "video" in lower || "वीडियो" in lower)
        ) {
            val query = raw
                .replace(Regex("(?i)(hey\\s+ultron|youtube|on youtube|search|find|videos?|ki|की|सर्च|करो|खोजो|यूट्यूब|पर|में)"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifBlank { "trending tech" }
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.YOUTUBE_SEARCH,
                targetApp = "YouTube",
                targetPackage = "com.google.android.youtube",
                argument = query,
                steps = listOf("Open YouTube search results for \"$query\"", "Highlight matching video nodes via Accessibility"),
                spokenReply = if (isHindi) "YouTube par $query search kar raha hoon." else "Searching YouTube for $query."
            )
        }

        // 8. WhatsApp message draft (confirm-first!)
        if ("whatsapp" in lower && ("message" in lower || "msg" in lower || "मैसेज" in lower || "send" in lower || "भेजो" in lower || "likho" in lower || "लिखो" in lower)) {
            val extractedMsg = raw
                .replace(Regex("(?i)(hey\\s+ultron|whatsapp|open|kholo|and|aur|ko|को|message|msg|send|bhejo|मैसेज|भेजो|लिखो|खोलो|likho|par)"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifBlank { "Hello from ULTRON" }
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.WHATSAPP_MESSAGE,
                targetApp = "WhatsApp",
                targetPackage = "com.whatsapp",
                argument = extractedMsg,
                steps = listOf(
                    "Confirm recipient and message draft with user",
                    "Launch WhatsApp composer pre-filled with draft",
                    "User taps Send manually for safety"
                ),
                requiresConfirmation = confirmSensitiveActions,
                confirmationPrompt = "Open WhatsApp with message draft: \"$extractedMsg\"?",
                spokenReply = "Message draft prepared. Please confirm before opening WhatsApp."
            )
        }

        // 9. Call / Dial contact (confirm-first!)
        if (lower.startsWith("call ") || "call lagao" in lower || "कॉल लगाओ" in lower || "कॉल करो" in lower || "phone lagao" in lower) {
            val target = raw
                .replace(Regex("(?i)(hey\\s+ultron|call|lagao|karo|कॉल|लगाओ|करो|phone|dial|to|ko|को)"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.CALL_CONTACT,
                targetApp = "Phone Dialer",
                argument = target,
                steps = listOf("Request confirmation before opening dialer", "Launch Android Phone Dialer"),
                requiresConfirmation = confirmSensitiveActions,
                confirmationPrompt = "Open phone dialer${if (target.isNotBlank()) " for $target" else ""}?",
                spokenReply = "Ready to open the dialer. Please confirm."
            )
        }

        // 10. Open apps
        if (listOf("open", "launch", "kholo", "खोलो", "जाओ").any { it in lower }) {
            return when {
                "studio" in lower || "स्टूडियो" in lower -> ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.OPEN_APP,
                    targetApp = "YouTube Studio",
                    targetPackage = "com.google.android.apps.youtube.creator",
                    secondaryArgument = "https://studio.youtube.com",
                    steps = listOf("Launch YouTube Studio app or studio.youtube.com"),
                    spokenReply = if (isHindi) "YouTube Studio khol raha hoon." else "Opening YouTube Studio."
                )
                "youtube" in lower || "यूट्यूब" in lower -> ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.OPEN_APP,
                    targetApp = "YouTube",
                    targetPackage = "com.google.android.youtube",
                    secondaryArgument = "https://www.youtube.com",
                    steps = listOf("Launch YouTube"),
                    spokenReply = if (isHindi) "YouTube khol raha hoon." else "Opening YouTube."
                )
                "whatsapp" in lower || "व्हाट्सएप" in lower -> ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.OPEN_APP,
                    targetApp = "WhatsApp",
                    targetPackage = "com.whatsapp",
                    secondaryArgument = "https://web.whatsapp.com",
                    steps = listOf("Launch WhatsApp"),
                    spokenReply = if (isHindi) "WhatsApp khol raha hoon." else "Opening WhatsApp."
                )
                "chrome" in lower || "क्रोम" in lower || "browser" in lower -> ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.OPEN_APP,
                    targetApp = "Chrome",
                    targetPackage = "com.android.chrome",
                    secondaryArgument = "https://www.google.com",
                    steps = listOf("Launch Google Chrome"),
                    spokenReply = if (isHindi) "Chrome khol raha hoon." else "Opening Chrome."
                )
                "setting" in lower || "सेटिंग" in lower -> ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.OPEN_SETTINGS,
                    targetApp = "Android Settings",
                    steps = listOf("Open Android system settings"),
                    spokenReply = "Opening system settings."
                )
                else -> null
            }
        }

        // 11. Accessibility navigation & screen actions
        when {
            "go back" in lower || "peeche jao" in lower || "पीछे जाओ" in lower || lower == "back" -> return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.ACCESSIBILITY_BACK,
                steps = listOf("Execute GLOBAL_ACTION_BACK via AccessibilityService"),
                spokenReply = "Going back."
            )
            "go home" in lower || "home screen" in lower || "होम स्क्रीन" in lower -> return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.ACCESSIBILITY_HOME,
                steps = listOf("Execute GLOBAL_ACTION_HOME via AccessibilityService"),
                spokenReply = "Returning to home screen."
            )
            "scroll down" in lower || "neeche scroll" in lower || "नीचे स्क्रॉल" in lower -> return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.ACCESSIBILITY_SCROLL,
                argument = "DOWN",
                steps = listOf("Scroll active view forward via AccessibilityService"),
                spokenReply = "Scrolling down."
            )
            "scroll up" in lower || "upar scroll" in lower || "ऊपर स्क्रॉल" in lower -> return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.ACCESSIBILITY_SCROLL,
                argument = "UP",
                steps = listOf("Scroll active view backward via AccessibilityService"),
                spokenReply = "Scrolling up."
            )
            lower.startsWith("tap ") || lower.startsWith("click ") -> {
                val target = raw.replace(Regex("(?i)^(tap|click)\\s+(on\\s+)?"), "").trim()
                return ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.ACCESSIBILITY_CLICK,
                    argument = target,
                    steps = listOf("Search active screen nodes for \"$target\"", "Perform ACTION_CLICK"),
                    spokenReply = "Attempting to tap $target."
                )
            }
            lower.startsWith("type ") -> {
                val text = raw.replace(Regex("(?i)^type\\s+"), "").trim()
                val sensitiveComment = "comment" in lower || "कमेंट" in lower
                return ActionPlan(
                    rawCommand = raw,
                    detectedLanguage = langLabel,
                    actionType = CommandActionType.ACCESSIBILITY_TYPE,
                    argument = text,
                    requiresConfirmation = sensitiveComment && confirmSensitiveActions,
                    confirmationPrompt = if (sensitiveComment) "Enter text into focused field: \"$text\"?" else null,
                    steps = listOf("Locate focused editable input field", "Inject text via ACTION_SET_TEXT"),
                    spokenReply = "Typing text into the active input field."
                )
            }
        }

        // 12. YouTube comment draft detection (confirm-first)
        if ("comment" in lower || "कमेंट" in lower) {
            val draft = raw
                .replace(Regex("(?i)(is video par|on this video|comment|likho|लिखो|कमेंट|इस वीडियो पर|करो|post)"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifBlank { "Nice video!" }
            return ActionPlan(
                rawCommand = raw,
                detectedLanguage = langLabel,
                actionType = CommandActionType.ACCESSIBILITY_TYPE,
                targetApp = "YouTube",
                argument = draft,
                requiresConfirmation = confirmSensitiveActions,
                confirmationPrompt = "Confirm comment draft to enter on active screen: \"$draft\"?",
                steps = listOf("Wait for user confirmation", "Enter comment draft in focused field"),
                spokenReply = "Comment draft ready. Please confirm before typing."
            )
        }

        return null
    }
}
