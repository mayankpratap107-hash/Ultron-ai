package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.UltronApp
import com.example.data.local.CommandLogEntity
import com.example.data.local.CreatorProjectEntity
import com.example.data.local.MemoryEntity
import com.example.data.model.ActionPlan
import com.example.data.model.ApiProviderCategory
import com.example.data.model.ApiVaultEntry
import com.example.data.model.AppLanguage
import com.example.data.model.BatteryStatus
import com.example.data.model.CommandActionType
import com.example.data.model.CommandUiState
import com.example.data.model.CreatorFormat
import com.example.data.model.EmotionMode
import com.example.data.model.MemoryCategory
import com.example.data.model.NetworkStatus
import com.example.data.model.ReactorState
import com.example.data.model.UserProfileState
import com.example.data.model.VoiceOption
import com.example.engine.AccessibilityBridge
import com.example.service.HologramOverlayService
import com.example.service.WakeWordForegroundService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val app = application as UltronApp
    private val repository = app.repository
    private val preferences = app.preferences
    private val keyVault = app.keyVault
    private val deviceControl = app.deviceControl
    private val ttsEngine = app.ttsEngine
    private val aiRepository = app.aiRepository

    val aiNotice: String = aiRepository.statusNotice
    val isCloudAiAvailable: Boolean = aiRepository.isCloudAiAvailable

    val profile: StateFlow<UserProfileState> = preferences.profileFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserProfileState()
    )

    val networkStatus: StateFlow<NetworkStatus> = app.networkMonitor.statusFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        app.networkMonitor.currentStatus()
    )

    val memories: StateFlow<List<MemoryEntity>> = repository.memories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val recentCommands: StateFlow<List<CommandLogEntity>> = repository.recentCommands.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val creatorProjects: StateFlow<List<CreatorProjectEntity>> = repository.creatorProjects.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val accessibilitySnapshot = AccessibilityBridge.snapshot
    val wakeWordRunning = AccessibilityBridge.wakeWordRunning
    val overlayVisible = AccessibilityBridge.overlayVisible
    val lastHeardTranscript = AccessibilityBridge.lastHeardTranscript
    val micRmsLevel = AccessibilityBridge.micRmsLevel
    val ttsVoices: StateFlow<List<VoiceOption>> = ttsEngine.voices
    val ttsSpeaking: StateFlow<Boolean> = ttsEngine.isSpeaking
    val ttsReady: StateFlow<Boolean> = ttsEngine.isReady

    private val _reactorState = MutableStateFlow(ReactorState.IDLE)
    val reactorState: StateFlow<ReactorState> = _reactorState.asStateFlow()

    private val _commandState = MutableStateFlow<CommandUiState>(CommandUiState.Idle)
    val commandState: StateFlow<CommandUiState> = _commandState.asStateFlow()

    private val _batteryStatus = MutableStateFlow(deviceControl.getBatteryStatus())
    val batteryStatus: StateFlow<BatteryStatus> = _batteryStatus.asStateFlow()

    private val _flashlightOn = MutableStateFlow(deviceControl.isFlashlightOn)
    val flashlightOn: StateFlow<Boolean> = _flashlightOn.asStateFlow()

    private val _apiEntries = MutableStateFlow(keyVault.getEntries())
    val apiEntries: StateFlow<List<ApiVaultEntry>> = _apiEntries.asStateFlow()

    private val _hasLocalAccount = MutableStateFlow(false)
    val hasLocalAccount: StateFlow<Boolean> = _hasLocalAccount.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isGeneratingBlueprint = MutableStateFlow(false)
    val isGeneratingBlueprint: StateFlow<Boolean> = _isGeneratingBlueprint.asStateFlow()

    private val _exportedMemoryJson = MutableStateFlow<String?>(null)
    val exportedMemoryJson: StateFlow<String?> = _exportedMemoryJson.asStateFlow()

    private var activeCommandJob: Job? = null

    init {
        viewModelScope.launch {
            _hasLocalAccount.value = preferences.hasRegisteredLocalAccount()
        }
        viewModelScope.launch {
            ttsEngine.isSpeaking.collect { speaking ->
                if (speaking) {
                    _reactorState.value = ReactorState.SPEAKING
                    AccessibilityBridge.updateOverlayState(ReactorState.SPEAKING, "Speaking...")
                } else if (_reactorState.value == ReactorState.SPEAKING) {
                    _reactorState.value = ReactorState.IDLE
                    AccessibilityBridge.updateOverlayState(ReactorState.IDLE, "ULTRON Standby")
                }
            }
        }
        AccessibilityBridge.onWakeCommandCaptured = { heard ->
            submitCommand(heard)
        }
        AccessibilityBridge.onEmergencyStopRequested = {
            emergencyStop()
        }
    }

    fun refreshTelemetry() {
        _batteryStatus.value = deviceControl.getBatteryStatus()
        _flashlightOn.value = deviceControl.isFlashlightOn
        _apiEntries.value = keyVault.getEntries()
        AccessibilityBridge.refreshActiveScreen()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearExportedJson() {
        _exportedMemoryJson.value = null
    }

    // ---- Auth & Profile ----
    fun registerLocalProfile(name: String, email: String, passcode: String, remember: Boolean) {
        viewModelScope.launch {
            val result = preferences.registerLocalAccount(name, email, passcode, remember)
            result.onSuccess {
                _hasLocalAccount.value = true
                _authError.value = null
                repository.saveMemory("Preferred Name", name.trim(), MemoryCategory.PROFILE, pinned = true)
                _toastMessage.value = "Profile created locally on device."
            }.onFailure {
                _authError.value = it.localizedMessage ?: "Registration failed."
            }
        }
    }

    fun loginLocalProfile(email: String, passcode: String, remember: Boolean) {
        viewModelScope.launch {
            val result = preferences.loginLocalAccount(email, passcode, remember)
            result.onSuccess {
                _authError.value = null
            }.onFailure {
                _authError.value = it.localizedMessage ?: "Login failed."
            }
        }
    }

    fun enterQuickLocalSession(name: String) {
        viewModelScope.launch {
            preferences.continueQuickSession(name.ifBlank { "Commander" })
            _authError.value = null
        }
    }

    fun signOut() {
        emergencyStop()
        viewModelScope.launch {
            preferences.signOut()
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            preferences.updateProfile { it.copy(displayName = name.trim().ifBlank { "Commander" }) }
            _toastMessage.value = "Preferred name saved."
        }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferences.updateProfile { it.copy(language = language) }
        }
    }

    fun updateAutoHideOverlaySec(seconds: Int) {
        viewModelScope.launch {
            preferences.updateProfile { it.copy(autoHideOverlaySec = seconds.coerceIn(2, 30)) }
        }
    }

    fun updateExternalScreenTextAllowed(allowed: Boolean) {
        viewModelScope.launch {
            preferences.updateProfile { it.copy(allowExternalScreenText = allowed) }
            _toastMessage.value = if (allowed) {
                "External screen sharing preference enabled."
            } else {
                "Screen processing locked to local on-device only."
            }
        }
    }

    fun updateConfirmSensitiveActions(enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateProfile { it.copy(confirmSensitiveActions = enabled) }
        }
    }

    // ---- Voice & Emotion ----
    fun selectEmotion(emotion: EmotionMode, speakPreview: Boolean = true) {
        viewModelScope.launch {
            preferences.updateProfile { it.copy(activeEmotion = emotion) }
            if (speakPreview) {
                val p = profile.value
                val sample = if (p.language == AppLanguage.HINDI) {
                    "${emotion.displayName} मोड सक्रिय। ${emotion.hindiHint}"
                } else {
                    "${emotion.displayName} mode active. ${emotion.styleHint}"
                }
                ttsEngine.speak(
                    text = sample,
                    emotion = emotion,
                    baseRate = p.voiceRate,
                    basePitch = p.voicePitch,
                    volume = p.voiceVolume,
                    voiceName = p.voiceName,
                    preferHindi = p.language == AppLanguage.HINDI
                )
            }
        }
    }

    fun updateVoiceSettings(rate: Float, pitch: Float, volume: Float, voiceName: String) {
        viewModelScope.launch {
            preferences.updateProfile {
                it.copy(
                    voiceRate = rate.coerceIn(0.5f, 1.8f),
                    voicePitch = pitch.coerceIn(0.5f, 1.8f),
                    voiceVolume = volume.coerceIn(0.1f, 1.0f),
                    voiceName = voiceName
                )
            }
        }
    }

    fun previewVoice(customText: String? = null) {
        val p = profile.value
        val sample = customText?.takeIf { it.isNotBlank() } ?: if (p.language == AppLanguage.HINDI) {
            "नमस्ते ${p.displayName}, मैं अल्ट्रॉन हूँ। आपकी आवाज़ सेटिंग तैयार है।"
        } else {
            "Greetings ${p.displayName}. ULTRON voice synthesis calibrated in ${p.activeEmotion.displayName} mode."
        }
        ttsEngine.speak(
            text = sample,
            emotion = p.activeEmotion,
            baseRate = p.voiceRate,
            basePitch = p.voicePitch,
            volume = p.voiceVolume,
            voiceName = p.voiceName,
            preferHindi = p.language == AppLanguage.HINDI
        )
    }

    fun stopSpeaking() {
        ttsEngine.stop()
    }

    // ---- Command Engine ----
    fun submitCommand(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return

        activeCommandJob?.cancel()
        activeCommandJob = viewModelScope.launch {
            _commandState.value = CommandUiState.Processing
            _reactorState.value = ReactorState.THINKING
            AccessibilityBridge.updateOverlayState(ReactorState.THINKING, trimmed)
            AccessibilityBridge.updateSnapshot { it.copy(currentTask = "Planning: $trimmed") }

            val p = profile.value
            val plan = aiRepository.interpretCommand(
                rawCommand = trimmed,
                preferredLanguage = p.language,
                activeEmotion = p.activeEmotion,
                activeAppName = accessibilitySnapshot.value.activeAppName,
                confirmSensitiveActions = p.confirmSensitiveActions,
                isOnline = networkStatus.value.isOnline
            )

            if (plan.requiresConfirmation) {
                _commandState.value = CommandUiState.AwaitingConfirmation(plan)
                _reactorState.value = ReactorState.IDLE
                speakPlan(plan)
                repository.logCommand(
                    rawCommand = plan.rawCommand,
                    detectedLanguage = plan.detectedLanguage,
                    actionType = plan.actionType.name,
                    executionMode = plan.source,
                    targetApp = plan.targetApp.orEmpty(),
                    status = "AWAITING_CONFIRM",
                    resultSummary = plan.confirmationPrompt ?: "Confirmation required"
                )
            } else {
                executePlan(plan)
            }
        }
    }

    fun confirmPendingPlan() {
        val current = _commandState.value
        if (current is CommandUiState.AwaitingConfirmation) {
            viewModelScope.launch {
                executePlan(current.plan.copy(requiresConfirmation = false))
            }
        }
    }

    fun cancelPendingPlan() {
        val current = _commandState.value
        if (current is CommandUiState.AwaitingConfirmation) {
            viewModelScope.launch {
                repository.logCommand(
                    rawCommand = current.plan.rawCommand,
                    detectedLanguage = current.plan.detectedLanguage,
                    actionType = current.plan.actionType.name,
                    executionMode = current.plan.source,
                    targetApp = current.plan.targetApp.orEmpty(),
                    status = "CANCELLED",
                    resultSummary = "Cancelled by user"
                )
            }
        }
        _commandState.value = CommandUiState.Idle
        _reactorState.value = ReactorState.IDLE
        _toastMessage.value = "Action cancelled."
    }

    private suspend fun executePlan(plan: ActionPlan) {
        val resultMsg = when (plan.actionType) {
            CommandActionType.SET_EMOTION -> {
                val mood = EmotionMode.fromName(plan.argument)
                preferences.updateProfile { it.copy(activeEmotion = mood) }
                "Emotion mode set to ${mood.displayName}."
            }
            CommandActionType.TOGGLE_FLASHLIGHT -> {
                val targetOn = plan.argument == "ON"
                val res = deviceControl.toggleFlashlight(targetOn)
                _flashlightOn.value = deviceControl.isFlashlightOn
                res.fold(
                    onSuccess = { on -> if (on) "Flashlight ON." else "Flashlight OFF." },
                    onFailure = { "Flashlight error: ${it.localizedMessage}" }
                )
            }
            CommandActionType.CHECK_BATTERY -> {
                val b = deviceControl.getBatteryStatus()
                _batteryStatus.value = b
                "Battery ${b.levelPercent}%${if (b.isCharging) " (Charging)" else ""}."
            }
            CommandActionType.CHECK_NETWORK -> {
                val n = app.networkMonitor.currentStatus()
                "Network: ${n.transportLabel} (${if (n.isOnline) "Online" else "Offline Mode"})."
            }
            CommandActionType.GET_TIME -> plan.argument ?: "Clock checked."
            CommandActionType.SAVE_MEMORY -> {
                val note = plan.argument.orEmpty()
                val category = MemoryCategory.fromName(plan.secondaryArgument)
                if (note.isNotBlank()) {
                    repository.saveMemory(
                        title = note.take(36),
                        content = note,
                        category = category,
                        source = "VOICE"
                    )
                    "Saved to ${category.label} memory."
                } else "Nothing to save."
            }
            CommandActionType.YOUTUBE_SEARCH -> {
                deviceControl.searchYouTube(plan.argument.orEmpty()).getOrElse {
                    it.localizedMessage ?: "Unable to open YouTube."
                }
            }
            CommandActionType.OPEN_APP -> {
                val pkg = plan.targetPackage.orEmpty()
                deviceControl.launchApp(pkg, plan.secondaryArgument).getOrElse {
                    it.localizedMessage ?: "Could not launch app."
                }
            }
            CommandActionType.OPEN_SETTINGS -> {
                deviceControl.openSystemSettings()
                "Opened Android Settings."
            }
            CommandActionType.CALL_CONTACT -> {
                deviceControl.openDialer(plan.argument.orEmpty()).getOrElse {
                    it.localizedMessage ?: "Could not open dialer."
                }
            }
            CommandActionType.WHATSAPP_MESSAGE -> {
                deviceControl.openWhatsAppComposer(plan.argument.orEmpty()).getOrElse {
                    it.localizedMessage ?: "Could not open WhatsApp."
                }
            }
            CommandActionType.ACCESSIBILITY_BACK -> {
                if (AccessibilityBridge.performBack()) "Executed Back gesture."
                else "Enable ULTRON Accessibility Service first."
            }
            CommandActionType.ACCESSIBILITY_HOME -> {
                if (AccessibilityBridge.performHome()) "Returned to Home screen."
                else "Enable ULTRON Accessibility Service first."
            }
            CommandActionType.ACCESSIBILITY_SCROLL -> {
                val forward = plan.argument != "UP"
                if (AccessibilityBridge.performScroll(forward)) "Scrolled ${if (forward) "down" else "up"}."
                else "Enable Accessibility or open a scrollable screen."
            }
            CommandActionType.ACCESSIBILITY_CLICK -> {
                if (AccessibilityBridge.clickNodeByText(plan.argument.orEmpty())) "Tapped \"${plan.argument}\"."
                else "Node \"${plan.argument}\" not found on active screen."
            }
            CommandActionType.ACCESSIBILITY_TYPE -> {
                if (AccessibilityBridge.enterTextInFocusedField(plan.argument.orEmpty())) "Entered text into focused field."
                else "No editable field focused (or Accessibility disabled)."
            }
            CommandActionType.RECALL_MEMORY,
            CommandActionType.SPEAK_ONLY -> plan.spokenReply
        }

        val finalReply = if (plan.isPlaceholderAi) plan.spokenReply else resultMsg
        val updatedPlan = plan.copy(spokenReply = finalReply)
        _commandState.value = CommandUiState.Completed(updatedPlan, resultMsg)
        _reactorState.value = ReactorState.SUCCESS
        AccessibilityBridge.updateOverlayState(ReactorState.SUCCESS, resultMsg.take(28))
        AccessibilityBridge.updateSnapshot {
            it.copy(currentTask = "Idle", lastActionResult = resultMsg)
        }

        repository.logCommand(
            rawCommand = plan.rawCommand,
            detectedLanguage = plan.detectedLanguage,
            actionType = plan.actionType.name,
            executionMode = plan.source,
            targetApp = plan.targetApp.orEmpty(),
            status = if (plan.isPlaceholderAi) "SAMPLE_AI" else "EXECUTED",
            resultSummary = resultMsg
        )

        speakPlan(updatedPlan)

        // Reset reactor state smoothly & schedule overlay hide if visible
        delay(2200L)
        if (_reactorState.value == ReactorState.SUCCESS) {
            _reactorState.value = ReactorState.IDLE
        }
        val hideDelayMs = (profile.value.autoHideOverlaySec * 1000L).coerceAtLeast(2500L)
        if (overlayVisible.value) {
            delay(hideDelayMs)
            app.stopService(Intent(app, HologramOverlayService::class.java))
        }
    }

    private fun speakPlan(plan: ActionPlan) {
        val p = profile.value
        ttsEngine.speak(
            text = plan.spokenReply,
            emotion = plan.suggestedEmotion ?: p.activeEmotion,
            baseRate = p.voiceRate,
            basePitch = p.voicePitch,
            volume = p.voiceVolume,
            voiceName = p.voiceName,
            preferHindi = plan.detectedLanguage == "Hindi" || p.language == AppLanguage.HINDI
        )
    }

    // ---- Wake Word & Overlay ----
    fun startWakeWordService() {
        WakeWordForegroundService.start(app)
        viewModelScope.launch {
            preferences.updateProfile { it.copy(wakeWordEnabled = true) }
        }
        _toastMessage.value = "Wake engine active — say HEY ULTRON."
    }

    fun stopWakeWordService() {
        WakeWordForegroundService.stop(app)
        viewModelScope.launch {
            preferences.updateProfile { it.copy(wakeWordEnabled = false) }
        }
        _toastMessage.value = "Wake engine stopped."
    }

    fun toggleFloatingOverlay() {
        if (!deviceControl.canDrawOverlays()) {
            deviceControl.openOverlayPermissionSettings()
            _toastMessage.value = "Grant 'Display over other apps' permission for ULTRON."
            return
        }
        val intent = Intent(app, HologramOverlayService::class.java)
        if (overlayVisible.value) {
            app.stopService(intent)
        } else {
            app.startService(intent)
        }
    }

    fun emergencyStop() {
        activeCommandJob?.cancel()
        ttsEngine.stop()
        app.stopService(Intent(app, HologramOverlayService::class.java))
        if (wakeWordRunning.value) {
            app.stopService(Intent(app, WakeWordForegroundService::class.java))
        }
        _reactorState.value = ReactorState.IDLE
        _commandState.value = CommandUiState.Idle
        AccessibilityBridge.updateOverlayState(ReactorState.IDLE, "STOPPED")
        AccessibilityBridge.updateSnapshot { it.copy(currentTask = "Stopped (Emergency STOP)") }
        _toastMessage.value = "Emergency STOP executed."
    }

    // ---- Hardware & Navigation Helpers ----
    fun toggleFlashlight() {
        deviceControl.toggleFlashlight().onSuccess { on ->
            _flashlightOn.value = on
            _toastMessage.value = if (on) "Flashlight ON" else "Flashlight OFF"
        }.onFailure {
            _toastMessage.value = it.localizedMessage ?: "Flashlight unavailable."
        }
    }

    fun openAccessibilitySettings() = deviceControl.openAccessibilitySettings()
    fun openOverlaySettings() = deviceControl.openOverlayPermissionSettings()
    fun openAppDetails() = deviceControl.openAppDetailsSettings()
    fun openYouTube() = deviceControl.launchApp("com.google.android.youtube", "https://www.youtube.com")
    fun openYouTubeStudio() = deviceControl.openYouTubeStudio()
    fun openWhatsApp() = deviceControl.launchApp("com.whatsapp", "https://web.whatsapp.com")
    fun openChrome() = deviceControl.launchApp("com.android.chrome", "https://www.google.com")
    fun openSystemSettings() = deviceControl.openSystemSettings()
    fun triggerBack() = AccessibilityBridge.performBack()
    fun triggerHome() = AccessibilityBridge.performHome()
    fun triggerScroll(forward: Boolean) = AccessibilityBridge.performScroll(forward)
    fun clickNode(label: String) {
        val ok = AccessibilityBridge.clickNodeByText(label)
        _toastMessage.value = if (ok) "Tapped \"$label\"" else "Could not click \"$label\""
    }

    fun canDrawOverlays(): Boolean = deviceControl.canDrawOverlays()
    fun isAccessibilityEnabledInSettings(): Boolean = AccessibilityBridge.isServiceEnabledInSettings(app)

    // ---- Memory Vault ----
    fun addMemory(title: String, content: String, category: MemoryCategory, pinned: Boolean) {
        if (title.isBlank() || content.isBlank()) {
            _toastMessage.value = "Enter both a title and memory content."
            return
        }
        viewModelScope.launch {
            repository.saveMemory(title, content, category, pinned)
            _toastMessage.value = "Memory saved locally."
        }
    }

    fun updateMemory(entity: MemoryEntity, title: String, content: String, category: MemoryCategory, pinned: Boolean) {
        viewModelScope.launch {
            repository.updateMemory(
                entity.copy(
                    title = title.trim(),
                    content = content.trim(),
                    category = category.name,
                    pinned = pinned
                )
            )
            _toastMessage.value = "Memory updated."
        }
    }

    fun toggleMemoryPin(entity: MemoryEntity) {
        viewModelScope.launch {
            repository.updateMemory(entity.copy(pinned = !entity.pinned))
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteMemory(id)
            _toastMessage.value = "Memory deleted."
        }
    }

    fun exportMemories() {
        viewModelScope.launch {
            _exportedMemoryJson.value = repository.exportMemoriesJson()
        }
    }

    fun restoreMemories(rawJson: String) {
        viewModelScope.launch {
            repository.restoreMemoriesJson(rawJson)
                .onSuccess { count -> _toastMessage.value = "Restored $count memories." }
                .onFailure { _toastMessage.value = "Invalid JSON backup format." }
        }
    }

    fun clearCommandLogs() {
        viewModelScope.launch {
            repository.clearCommandLogs()
            _toastMessage.value = "Command history cleared."
        }
    }

    // ---- YouTube Creator Studio ----
    fun updateYouTubeConfig(
        autonomousEnabled: Boolean,
        niche: String,
        format: CreatorFormat,
        dailyTarget: Int,
        scheduleTime: String,
        budgetUsd: Double
    ) {
        viewModelScope.launch {
            preferences.updateProfile {
                it.copy(
                    autonomousYouTubeEnabled = autonomousEnabled,
                    youtubeNiche = niche.ifBlank { "Tech & AI Explained" },
                    youtubeFormat = format,
                    youtubeDailyTarget = dailyTarget.coerceIn(1, 10),
                    youtubeScheduleTime = scheduleTime.ifBlank { "18:00" },
                    youtubeBudgetUsd = budgetUsd.coerceIn(0.0, 500.0)
                )
            }
            _toastMessage.value = "Creator studio config updated."
        }
    }

    fun generateCreatorBlueprint(topic: String) {
        viewModelScope.launch {
            _isGeneratingBlueprint.value = true
            val p = profile.value
            val entity = aiRepository.generateYouTubeBlueprint(
                niche = p.youtubeNiche,
                topic = topic,
                format = p.youtubeFormat,
                language = p.language,
                scheduleTime = p.youtubeScheduleTime
            )
            repository.saveCreatorProject(entity)
            _isGeneratingBlueprint.value = false
            _toastMessage.value = "Sample creator blueprint saved."
        }
    }

    fun deleteCreatorProject(id: Long) {
        viewModelScope.launch {
            repository.deleteCreatorProject(id)
        }
    }

    // ---- API Vault ----
    fun saveApiKey(entryId: String, secret: String, modelId: String) {
        keyVault.saveKey(entryId, secret, modelId)
            .onSuccess {
                _apiEntries.value = keyVault.getEntries()
                _toastMessage.value = "Key encrypted in Android Keystore."
            }
            .onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to save key."
            }
    }

    fun removeApiKey(entryId: String) {
        keyVault.removeKey(entryId)
        _apiEntries.value = keyVault.getEntries()
        _toastMessage.value = "Key deleted from vault."
    }

    fun testApiVaultEntry(entryId: String) {
        val len = keyVault.readKeyLengthCheck(entryId)
        if (len > 0) {
            keyVault.updateStatus(entryId, "Verified Locally ($len chars)")
            _toastMessage.value = "Key decrypted successfully via Keystore."
        } else {
            keyVault.updateStatus(entryId, "No Key Stored")
            _toastMessage.value = "Add a key first to verify Keystore storage."
        }
        _apiEntries.value = keyVault.getEntries()
    }

    fun addCustomApiProvider(name: String, category: ApiProviderCategory, modelId: String) {
        if (name.isBlank()) return
        keyVault.addCustomEntry(name, category, modelId)
        _apiEntries.value = keyVault.getEntries()
        _toastMessage.value = "Provider added to vault."
    }
}
