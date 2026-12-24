package com.example.engine

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.model.EmotionMode
import com.example.data.model.VoiceOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Real Android Text-to-Speech engine supporting installed Hindi/English voices,
 * speed/pitch/volume tuning, and 15 dynamic emotion delivery profiles.
 */
class UltronTtsEngine(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var availableRawVoices: List<Voice> = emptyList()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _voices = MutableStateFlow<List<VoiceOption>>(emptyList())
    val voices: StateFlow<List<VoiceOption>> = _voices.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _isReady.value = false
            return
        }
        val engine = tts ?: return
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }
        })

        val all = engine.voices.orEmpty().sortedWith(
            compareBy<Voice>({ !it.locale.language.equals("hi", true) && !it.locale.language.equals("en", true) })
                .thenBy { it.locale.displayName }
                .thenBy { it.name }
        )
        availableRawVoices = all
        _voices.value = all.take(40).map { v ->
            val langTag = v.locale.toLanguageTag()
            val styleTag = when {
                v.name.contains("local", true) -> "Offline Natural"
                v.isNetworkConnectionRequired -> "HD Cloud"
                else -> "On-Device"
            }
            VoiceOption(
                name = v.name,
                localeTag = langTag,
                languageLabel = "${v.locale.displayLanguage} (${v.locale.country.ifBlank { "INTL" }})",
                isNetworkRequired = v.isNetworkConnectionRequired,
                styleTag = styleTag
            )
        }
        _isReady.value = true
    }

    fun speak(
        text: String,
        emotion: EmotionMode = EmotionMode.NORMAL,
        baseRate: Float = 1.0f,
        basePitch: Float = 1.0f,
        volume: Float = 1.0f,
        voiceName: String = "",
        preferHindi: Boolean = false
    ) {
        val engine = tts ?: return
        if (!_isReady.value || text.isBlank()) return

        val selected = availableRawVoices.firstOrNull { it.name == voiceName }
        if (selected != null) {
            engine.voice = selected
        } else {
            val locale = if (preferHindi || text.any { it in '\u0900'..'\u097F' }) {
                Locale.forLanguageTag("hi-IN")
            } else {
                Locale.forLanguageTag("en-IN")
            }
            engine.language = locale
        }

        val finalRate = (baseRate * emotion.rateMultiplier).coerceIn(0.45f, 2.0f)
        val finalPitch = (basePitch * emotion.pitchMultiplier).coerceIn(0.45f, 1.85f)
        engine.setSpeechRate(finalRate)
        engine.setPitch(finalPitch)

        val params = Bundle().apply {
            val effectiveVol = if (emotion == EmotionMode.WHISPER) (volume * 0.48f) else volume
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, effectiveVol.coerceIn(0.1f, 1.0f))
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, UUID.randomUUID().toString())
    }

    fun stop() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        _isReady.value = false
    }
}
