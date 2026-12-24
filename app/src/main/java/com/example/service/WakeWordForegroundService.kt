package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.ReactorState
import com.example.engine.AccessibilityBridge

/**
 * Foreground microphone service that continuously listens locally for "HEY ULTRON"
 * using Android's SpeechRecognizer with resilient restart and manual STOP action.
 */
class WakeWordForegroundService : Service() {

    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isStopping = false
    private var awaitingCommandAfterWake = false

    private val restartRunnable = Runnable {
        if (!isStopping) startListeningCycle()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopEverything()
            return START_NOT_STICKY
        }

        isStopping = false
        startForeground(NOTIFICATION_ID, buildNotification())
        AccessibilityBridge.setWakeWordRunning(true)
        AccessibilityBridge.updateOverlayState(ReactorState.IDLE, "Listening for HEY ULTRON")

        if (intent?.action == ACTION_LISTEN_NOW) {
            awaitingCommandAfterWake = true
            maybeShowOverlay()
            AccessibilityBridge.updateOverlayState(ReactorState.LISTENING, "Speak your command...")
        }

        mainHandler.post {
            initRecognizerIfNeeded()
            startListeningCycle()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        isStopping = true
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
        AccessibilityBridge.setWakeWordRunning(false)
        AccessibilityBridge.setMicRmsLevel(0f)
        super.onDestroy()
    }

    private fun stopEverything() {
        isStopping = true
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
        AccessibilityBridge.setWakeWordRunning(false)
        AccessibilityBridge.setMicRmsLevel(0f)
        AccessibilityBridge.onEmergencyStopRequested?.invoke()
        stopService(Intent(this, HologramOverlayService::class.java))
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun initRecognizerIfNeeded() {
        if (speechRecognizer != null) return
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            AccessibilityBridge.updateOverlayState(ReactorState.ERROR, "Speech engine unavailable")
            return
        }
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (awaitingCommandAfterWake) {
                        AccessibilityBridge.updateOverlayState(ReactorState.LISTENING, "Listening...")
                    }
                }

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    AccessibilityBridge.setMicRmsLevel(normalized)
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    AccessibilityBridge.setMicRmsLevel(0f)
                }

                override fun onError(error: Int) {
                    AccessibilityBridge.setMicRmsLevel(0f)
                    val delay = if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) 1200L else 500L
                    scheduleRestart(delay)
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val transcript = matches.firstOrNull().orEmpty().trim()
                    handleTranscript(transcript)
                    scheduleRestart(450L)
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        AccessibilityBridge.setLastHeardTranscript(partial)
                        if (containsWakePhrase(partial) && !awaitingCommandAfterWake) {
                            awaitingCommandAfterWake = true
                            maybeShowOverlay()
                            AccessibilityBridge.updateOverlayState(ReactorState.LISTENING, "Yes? Listening...")
                        }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
    }

    private fun startListeningCycle() {
        if (isStopping) return
        initRecognizerIfNeeded()
        val recognizer = speechRecognizer ?: return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 2)
        }
        runCatching {
            recognizer.cancel()
            recognizer.startListening(intent)
        }.onFailure {
            scheduleRestart(1000L)
        }
    }

    private fun scheduleRestart(delayMs: Long) {
        if (isStopping) return
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.postDelayed(restartRunnable, delayMs)
    }

    private fun handleTranscript(transcript: String) {
        if (transcript.isBlank()) return
        AccessibilityBridge.setLastHeardTranscript(transcript)

        if (containsWakePhrase(transcript)) {
            maybeShowOverlay()
            val stripped = stripWakePhrase(transcript)
            if (stripped.length >= 2) {
                awaitingCommandAfterWake = false
                AccessibilityBridge.updateOverlayState(ReactorState.THINKING, stripped)
                AccessibilityBridge.onWakeCommandCaptured?.invoke(stripped)
            } else {
                awaitingCommandAfterWake = true
                AccessibilityBridge.updateOverlayState(ReactorState.LISTENING, "Listening for command...")
            }
            return
        }

        if (awaitingCommandAfterWake) {
            awaitingCommandAfterWake = false
            AccessibilityBridge.updateOverlayState(ReactorState.THINKING, transcript)
            AccessibilityBridge.onWakeCommandCaptured?.invoke(transcript)
        }
    }

    private fun containsWakePhrase(text: String): Boolean {
        val lower = text.lowercase()
        return "hey ultron" in lower ||
            "ok ultron" in lower ||
            "hi ultron" in lower ||
            "hello ultron" in lower ||
            "हे अल्ट्रॉन" in lower ||
            "अल्ट्रॉन" in lower ||
            lower.startsWith("ultron")
    }

    private fun stripWakePhrase(text: String): String {
        return text
            .replace(Regex("(?i)(hey|ok|hi|hello)?\\s*ultron[,\\s]*"), "")
            .replace(Regex("(हे\\s*)?अल्ट्रॉन[,\\s]*"), "")
            .trim()
    }

    private fun maybeShowOverlay() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, HologramOverlayService::class.java))
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_wake_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_wake_desc)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, WakeWordForegroundService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val listenIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, WakeWordForegroundService::class.java).apply { action = ACTION_LISTEN_NOW },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.notif_wake_title))
            .setContentText(getString(R.string.notif_wake_body))
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, getString(R.string.notif_action_listen), listenIntent)
            .addAction(0, getString(R.string.notif_action_stop), stopIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "ultron_wake_channel"
        const val NOTIFICATION_ID = 7001
        const val ACTION_START = "com.example.action.START_WAKE"
        const val ACTION_STOP = "com.example.action.STOP_WAKE"
        const val ACTION_LISTEN_NOW = "com.example.action.LISTEN_NOW"

        fun start(context: Context) {
            val intent = Intent(context, WakeWordForegroundService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, WakeWordForegroundService::class.java).apply { action = ACTION_STOP }
            )
        }
    }
}
