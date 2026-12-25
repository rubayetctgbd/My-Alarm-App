package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.AppLanguage
import com.example.data.VoiceGender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class InstalledVoiceInfo(
    val name: String,
    val displayLabel: String,
    val localeTag: String,
    val isOffline: Boolean,
    val isBdBengali: Boolean,
    val guessedGender: String, // "MALE", "FEMALE", or "UNKNOWN"
)

data class VoiceEngineStatus(
    val isReady: Boolean = false,
    val initFailed: Boolean = false,
    val enginePackage: String = "",
    val hasBengaliSupport: Boolean = false,
    val hasDistinctMultipleVoices: Boolean = false,
    val hasOfflineBengaliVoice: Boolean = false,
    val bengaliVoices: List<InstalledVoiceInfo> = emptyList(),
)

/**
 * On-device Android TextToSpeech wrapper with honest Bengali voice inspection.
 * Never claims separate male/female voices exist unless the device engine actually provides them.
 */
class BengaliVoiceEngine(
    context: Context,
    private val onReadyChanged: ((VoiceEngineStatus) -> Unit)? = null,
) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var pendingSpeech: (() -> Unit)? = null
    private var isShutDown = false

    private val _status = MutableStateFlow(VoiceEngineStatus())
    val status: StateFlow<VoiceEngineStatus> = _status.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (_: Exception) {
            _status.value = VoiceEngineStatus(isReady = false, initFailed = true)
            onReadyChanged?.invoke(_status.value)
        }
    }

    override fun onInit(initStatus: Int) {
        if (isShutDown) return
        val engine = tts ?: return
        if (initStatus != TextToSpeech.SUCCESS) {
            val failed = VoiceEngineStatus(isReady = false, initFailed = true)
            _status.value = failed
            onReadyChanged?.invoke(failed)
            return
        }

        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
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

        val refreshed = inspectVoices(engine)
        _status.value = refreshed
        onReadyChanged?.invoke(refreshed)
        pendingSpeech?.invoke()
        pendingSpeech = null
    }

    fun refreshVoices() {
        val engine = tts ?: return
        if (!_status.value.isReady) return
        val refreshed = inspectVoices(engine)
        _status.value = refreshed
        onReadyChanged?.invoke(refreshed)
    }

    private fun inspectVoices(engine: TextToSpeech): VoiceEngineStatus {
        val bnBdResult = engine.isLanguageAvailable(Locale.forLanguageTag("bn-BD"))
        val bnInResult = engine.isLanguageAvailable(Locale.forLanguageTag("bn-IN"))
        val hasLang = bnBdResult >= TextToSpeech.LANG_AVAILABLE || bnInResult >= TextToSpeech.LANG_AVAILABLE

        val voices = try {
            engine.voices.orEmpty()
                .filter { v -> v.locale.language.equals("bn", ignoreCase = true) }
                .sortedWith(
                    compareByDescending<Voice> { it.locale.country.equals("BD", ignoreCase = true) }
                        .thenByDescending { !it.isNetworkConnectionRequired }
                        .thenBy { it.name },
                )
                .mapIndexed { idx, v ->
                    val lower = v.name.lowercase(Locale.US)
                    val guessed = when {
                        lower.contains("male") && !lower.contains("female") -> "MALE"
                        lower.contains("female") -> "FEMALE"
                        lower.contains("-ban-") || lower.contains("-ene-") || lower.contains("-end-") -> "UNKNOWN"
                        else -> "UNKNOWN"
                    }
                    val countryLabel = if (v.locale.country.equals("BD", ignoreCase = true)) "bn-BD" else "bn-IN"
                    val offlineLabel = if (v.isNetworkConnectionRequired) "Online" else "Offline"
                    InstalledVoiceInfo(
                        name = v.name,
                        displayLabel = "ভয়েস ${idx + 1} ($countryLabel • $offlineLabel)",
                        localeTag = v.locale.toLanguageTag(),
                        isOffline = !v.isNetworkConnectionRequired,
                        isBdBengali = v.locale.country.equals("BD", ignoreCase = true),
                        guessedGender = guessed,
                    )
                }
        } catch (_: Exception) {
            emptyList()
        }

        return VoiceEngineStatus(
            isReady = true,
            initFailed = false,
            enginePackage = engine.defaultEngine ?: "",
            hasBengaliSupport = hasLang || voices.isNotEmpty(),
            hasDistinctMultipleVoices = voices.size >= 2,
            hasOfflineBengaliVoice = voices.any { it.isOffline },
            bengaliVoices = voices,
        )
    }

    fun speak(
        text: String,
        gender: VoiceGender,
        speed: Float = 0.92f,
        volume: Float = 1.0f,
        preferredVoiceName: String = "",
        lang: AppLanguage = AppLanguage.BN,
        useAlarmStream: Boolean = false,
        onComplete: (() -> Unit)? = null,
    ) {
        val action = {
            performSpeak(text, gender, speed, volume, preferredVoiceName, lang, useAlarmStream, onComplete)
        }
        if (_status.value.isReady) {
            action()
        } else {
            pendingSpeech = action
        }
    }

    private fun performSpeak(
        text: String,
        gender: VoiceGender,
        speed: Float,
        volume: Float,
        preferredVoiceName: String,
        lang: AppLanguage,
        useAlarmStream: Boolean,
        onComplete: (() -> Unit)?,
    ) {
        val engine = tts ?: return
        val attrUsage = if (useAlarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA
        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(attrUsage)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )

        val bnVoices = try {
            engine.voices.orEmpty().filter { it.locale.language.equals("bn", ignoreCase = true) }
        } catch (_: Exception) {
            emptyList()
        }

        val targetLocale = if (lang == AppLanguage.BN) {
            val bdAvail = engine.isLanguageAvailable(Locale.forLanguageTag("bn-BD")) >= TextToSpeech.LANG_AVAILABLE
            if (bdAvail) Locale.forLanguageTag("bn-BD") else Locale.forLanguageTag("bn-IN")
        } else {
            Locale.US
        }

        var selectedVoice: Voice? = null
        if (preferredVoiceName.isNotBlank()) {
            selectedVoice = bnVoices.firstOrNull { it.name == preferredVoiceName }
                ?: try { engine.voices.orEmpty().firstOrNull { it.name == preferredVoiceName } } catch (_: Exception) { null }
        }
        if (selectedVoice == null && lang == AppLanguage.BN && bnVoices.isNotEmpty()) {
            val ordered = bnVoices.sortedWith(
                compareByDescending<Voice> { it.locale.country.equals("BD", ignoreCase = true) }
                    .thenByDescending { !it.isNetworkConnectionRequired }
                    .thenBy { it.name },
            )
            // When 2+ distinct Bengali voices exist on device, assign separate voices for Male vs Female.
            selectedVoice = if (ordered.size >= 2) {
                if (gender == VoiceGender.FEMALE) ordered[0] else ordered[1]
            } else {
                ordered[0]
            }
        }

        if (selectedVoice != null) {
            engine.voice = selectedVoice
        } else {
            val langResult = engine.setLanguage(targetLocale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.getDefault()
            }
        }

        // Gentle pitch adjustment only to distinguish voice profiles if user requests Male vs Female.
        // We remain transparent in the UI about whether the engine has distinct voices installed.
        val pitch = when {
            selectedVoice != null && bnVoices.size >= 2 && preferredVoiceName.isBlank() -> 1.0f
            gender == VoiceGender.MALE -> 0.86f
            else -> 1.04f
        }
        engine.setPitch(pitch)
        engine.setSpeechRate(speed.coerceIn(0.6f, 1.5f))

        val utteranceId = UUID.randomUUID().toString()
        if (onComplete != null) {
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(id: String?) {
                    _isSpeaking.value = false
                    if (id == utteranceId) onComplete()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) {
                    _isSpeaking.value = false
                    if (id == utteranceId) onComplete()
                }
            })
        }

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0.2f, 1.0f))
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
    }

    fun shutdown() {
        isShutDown = true
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
