package com.koreandictionary.app.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class KoreanTtsManager(context: Context) {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isKoreanAvailable = MutableStateFlow(false)
    val isKoreanAvailable: StateFlow<Boolean> = _isKoreanAvailable.asStateFlow()

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.KOREAN)
                val available = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                _isKoreanAvailable.value = available
                _isReady.value = true
            } else {
                _isReady.value = false
                _isKoreanAvailable.value = false
            }
        }
    }

    fun speak(text: String): Boolean {
        val engine = tts ?: return false
        if (!_isReady.value || text.isBlank()) return false
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "korean_word_${System.currentTimeMillis()}")
        return true
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
