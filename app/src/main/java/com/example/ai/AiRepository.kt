package com.example.ai

import com.example.data.local.CreatorProjectEntity
import com.example.data.model.ActionPlan
import com.example.data.model.AppLanguage
import com.example.data.model.CreatorFormat
import com.example.data.model.EmotionMode

interface AiRepository {
    val isCloudAiAvailable: Boolean
    val statusNotice: String

    suspend fun interpretCommand(
        rawCommand: String,
        preferredLanguage: AppLanguage,
        activeEmotion: EmotionMode,
        activeAppName: String,
        confirmSensitiveActions: Boolean,
        isOnline: Boolean
    ): ActionPlan

    suspend fun generateYouTubeBlueprint(
        niche: String,
        topic: String,
        format: CreatorFormat,
        language: AppLanguage,
        scheduleTime: String
    ): CreatorProjectEntity
}
