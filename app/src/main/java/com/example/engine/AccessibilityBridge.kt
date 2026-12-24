package com.example.engine

import android.content.Context
import android.provider.Settings
import com.example.data.model.AccessibilitySnapshot
import com.example.data.model.ReactorState
import com.example.service.UltronAccessibilityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.lang.ref.WeakReference

/**
 * In-process reactive bridge for AccessibilityService state and floating overlay HUD state.
 * Keeps all screen context strictly local on-device.
 */
object AccessibilityBridge {

    private var serviceRef: WeakReference<UltronAccessibilityService>? = null

    private val _snapshot = MutableStateFlow(AccessibilitySnapshot())
    val snapshot: StateFlow<AccessibilitySnapshot> = _snapshot.asStateFlow()

    private val _overlayState = MutableStateFlow(ReactorState.IDLE)
    val overlayState: StateFlow<ReactorState> = _overlayState.asStateFlow()

    private val _overlayCaption = MutableStateFlow("ULTRON Standby")
    val overlayCaption: StateFlow<String> = _overlayCaption.asStateFlow()

    private val _overlayVisible = MutableStateFlow(false)
    val overlayVisible: StateFlow<Boolean> = _overlayVisible.asStateFlow()

    private val _wakeWordRunning = MutableStateFlow(false)
    val wakeWordRunning: StateFlow<Boolean> = _wakeWordRunning.asStateFlow()

    private val _lastHeardTranscript = MutableStateFlow("")
    val lastHeardTranscript: StateFlow<String> = _lastHeardTranscript.asStateFlow()

    private val _micRmsLevel = MutableStateFlow(0f)
    val micRmsLevel: StateFlow<Float> = _micRmsLevel.asStateFlow()

    // Callback emitted when WakeWordForegroundService captures a command after "HEY ULTRON"
    var onWakeCommandCaptured: ((String) -> Unit)? = null
    var onEmergencyStopRequested: (() -> Unit)? = null

    fun attachService(service: UltronAccessibilityService) {
        serviceRef = WeakReference(service)
        _snapshot.update { it.copy(isServiceConnected = true, currentTask = "Connected & Monitoring Locally") }
    }

    fun detachService() {
        serviceRef = null
        _snapshot.update {
            it.copy(
                isServiceConnected = false,
                currentTask = "Disconnected",
                visibleNodes = emptyList()
            )
        }
    }

    fun updateSnapshot(updater: (AccessibilitySnapshot) -> AccessibilitySnapshot) {
        _snapshot.update(updater)
    }

    fun updateOverlayState(state: ReactorState, caption: String) {
        _overlayState.value = state
        _overlayCaption.value = caption
    }

    fun setOverlayVisible(visible: Boolean) {
        _overlayVisible.value = visible
    }

    fun setWakeWordRunning(running: Boolean) {
        _wakeWordRunning.value = running
    }

    fun setLastHeardTranscript(text: String) {
        _lastHeardTranscript.value = text
    }

    fun setMicRmsLevel(rms: Float) {
        _micRmsLevel.value = rms.coerceIn(0f, 1f)
    }

    fun isServiceEnabledInSettings(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        return enabledServices.contains(context.packageName, ignoreCase = true) &&
            enabledServices.contains("UltronAccessibilityService", ignoreCase = true)
    }

    fun performBack(): Boolean {
        val service = serviceRef?.get() ?: return false
        val ok = service.executeGlobalBack()
        _snapshot.update { it.copy(lastActionResult = if (ok) "Navigated back" else "Back action unavailable") }
        return ok
    }

    fun performHome(): Boolean {
        val service = serviceRef?.get() ?: return false
        val ok = service.executeGlobalHome()
        _snapshot.update { it.copy(lastActionResult = if (ok) "Returned to Home" else "Home action unavailable") }
        return ok
    }

    fun performScroll(forward: Boolean): Boolean {
        val service = serviceRef?.get() ?: return false
        val ok = service.executeScroll(forward)
        _snapshot.update {
            it.copy(lastActionResult = if (ok) "Scrolled ${if (forward) "down" else "up"}" else "No scrollable view found")
        }
        return ok
    }

    fun clickNodeByText(query: String): Boolean {
        val service = serviceRef?.get() ?: return false
        val ok = service.executeClickByText(query)
        _snapshot.update {
            it.copy(lastActionResult = if (ok) "Tapped \"$query\"" else "Could not find clickable \"$query\"")
        }
        return ok
    }

    fun enterTextInFocusedField(text: String): Boolean {
        val service = serviceRef?.get() ?: return false
        val ok = service.executeSetText(text)
        _snapshot.update {
            it.copy(lastActionResult = if (ok) "Entered text locally" else "No editable text field focused")
        }
        return ok
    }

    fun refreshActiveScreen(): Boolean {
        val service = serviceRef?.get() ?: return false
        service.captureCurrentWindowSnapshot()
        return true
    }
}
