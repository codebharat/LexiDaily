package com.lexidaily.app.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.lexidaily.app.domain.model.SpeechAccent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class SpeechMode(val tag: String) {
    WORD("word"),
    SLOW("slow"),
    SPELL("spell"),
    EXAMPLE("example")
}

object PronunciationFormatter {
    /**
     * Formats a word so Android TTS pronounces each letter clearly with brief pauses.
     * Example: "Lucid" -> "L. U. C. I. D."
     */
    fun formatSpelling(word: String): String =
        word.trim()
            .filter(Char::isLetter)
            .uppercase(Locale.ROOT)
            .toCharArray()
            .joinToString(separator = ". ") { it.toString() }

    fun normalizeSentence(sentence: String): String =
        sentence.trim().trim('“', '”', '"')
}

/**
 * Lightweight, 100% free & offline wrapper around Android's built-in TextToSpeech engine.
 * Safely queues requests received during engine initialization and falls back to US/English
 * if the selected accent's voice pack is not downloaded on the device.
 */
class PronunciationSpeaker(
    context: Context,
    private val onUnavailable: (String) -> Unit = {}
) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isInitializing = false
    private var isReleased = false

    private data class PendingRequest(
        val text: String,
        val accent: SpeechAccent,
        val speechRate: Float,
        val utteranceId: String
    )

    private var pendingRequest: PendingRequest? = null

    private val _activeUtteranceId = MutableStateFlow<String?>(null)
    val activeUtteranceId: StateFlow<String?> = _activeUtteranceId.asStateFlow()

    fun warmUp() {
        ensureEngine()
    }

    fun speakWord(word: String, accent: SpeechAccent, slow: Boolean = false) {
        val clean = word.trim()
        if (clean.isEmpty()) return
        val mode = if (slow) SpeechMode.SLOW else SpeechMode.WORD
        enqueueOrSpeak(
            PendingRequest(
                text = clean,
                accent = accent,
                speechRate = if (slow) 0.68f else 0.96f,
                utteranceId = "${mode.tag}:${clean.lowercase(Locale.ROOT)}"
            )
        )
    }

    fun spellWord(word: String, accent: SpeechAccent) {
        val formatted = PronunciationFormatter.formatSpelling(word)
        if (formatted.isEmpty()) return
        enqueueOrSpeak(
            PendingRequest(
                text = formatted,
                accent = accent,
                speechRate = 0.78f,
                utteranceId = "${SpeechMode.SPELL.tag}:${word.trim().lowercase(Locale.ROOT)}"
            )
        )
    }

    fun speakExample(sentence: String, accent: SpeechAccent) {
        val clean = PronunciationFormatter.normalizeSentence(sentence)
        if (clean.isEmpty()) return
        enqueueOrSpeak(
            PendingRequest(
                text = clean,
                accent = accent,
                speechRate = 0.94f,
                utteranceId = "${SpeechMode.EXAMPLE.tag}:${clean.hashCode()}"
            )
        )
    }

    fun stop() {
        pendingRequest = null
        runCatching { tts?.stop() }
        _activeUtteranceId.value = null
    }

    fun release() {
        isReleased = true
        pendingRequest = null
        _activeUtteranceId.value = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isInitialized = false
        isInitializing = false
    }

    private fun enqueueOrSpeak(request: PendingRequest) {
        if (isReleased) return
        if (isInitialized && tts != null) {
            speakNow(request)
        } else {
            pendingRequest = request
            ensureEngine()
        }
    }

    private fun ensureEngine() {
        if (isReleased || isInitialized || isInitializing) return
        isInitializing = true
        tts = TextToSpeech(appContext) { status ->
            isInitializing = false
            if (isReleased) {
                runCatching { tts?.shutdown() }
                tts = null
                return@TextToSpeech
            }
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _activeUtteranceId.value = utteranceId
                    }

                    override fun onDone(utteranceId: String?) {
                        if (_activeUtteranceId.value == utteranceId) {
                            _activeUtteranceId.value = null
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (_activeUtteranceId.value == utteranceId) {
                            _activeUtteranceId.value = null
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (_activeUtteranceId.value == utteranceId) {
                            _activeUtteranceId.value = null
                        }
                    }
                })
                pendingRequest?.let { req ->
                    pendingRequest = null
                    speakNow(req)
                }
            } else {
                isInitialized = false
                pendingRequest = null
                _activeUtteranceId.value = null
                onUnavailable("Speech engine is unavailable on this device.")
            }
        }
    }

    private fun speakNow(request: PendingRequest) {
        val engine = tts ?: return
        val preferredLocale = Locale.forLanguageTag(request.accent.languageTag)
        val langResult = engine.setLanguage(preferredLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallbackResult = engine.setLanguage(Locale.US)
            if (fallbackResult == TextToSpeech.LANG_MISSING_DATA || fallbackResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.ENGLISH)
            }
        }
        engine.setPitch(1.0f)
        engine.setSpeechRate(request.speechRate)
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, request.utteranceId)
        }
        _activeUtteranceId.value = request.utteranceId
        val result = engine.speak(request.text, TextToSpeech.QUEUE_FLUSH, params, request.utteranceId)
        if (result == TextToSpeech.ERROR) {
            _activeUtteranceId.value = null
            onUnavailable("Could not play pronunciation. Check device Text-to-speech settings.")
        }
    }
}
