package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class AudioHelper(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isDeviceSilent = MutableStateFlow(isCurrentlySilentOrMuted())
    val isDeviceSilent: StateFlow<Boolean> = _isDeviceSilent.asStateFlow()

    private val _lastVisualSubtitle = MutableStateFlow<String?>(null)
    val lastVisualSubtitle: StateFlow<String?> = _lastVisualSubtitle.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = tts?.setLanguage(Locale.KOREAN)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!ttsReady) {
                        tts?.setLanguage(Locale.US)
                        ttsReady = true
                    }
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    private fun isCurrentlySilentOrMuted(): Boolean {
        val am = audioManager ?: return false
        return try {
            val ringerSilent = am.ringerMode != AudioManager.RINGER_MODE_NORMAL
            val mediaMuted = am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
            ringerSilent || mediaMuted
        } catch (_: Exception) {
            false
        }
    }

    fun checkSilentOrMuted(): Boolean {
        val silent = isCurrentlySilentOrMuted()
        _isDeviceSilent.value = silent
        return silent
    }

    fun speakKorean(
        koreanText: String,
        subtitleFallback: String,
        forceVisualFallback: Boolean = false,
    ) {
        val silent = checkSilentOrMuted() || forceVisualFallback
        _lastVisualSubtitle.value = if (silent) {
            "🔇 Silent Mode Subtitle: $koreanText • $subtitleFallback"
        } else {
            "🔊 $koreanText • $subtitleFallback"
        }

        if (!silent && ttsReady) {
            tts?.setLanguage(Locale.KOREAN)
            tts?.setSpeechRate(0.92f)
            tts?.speak(koreanText, TextToSpeech.QUEUE_FLUSH, null, "hm_${System.currentTimeMillis()}")
        }
    }

    fun clearVisualSubtitle() {
        _lastVisualSubtitle.value = null
    }

    fun startKoreanListening(
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onError("Speech recognition service unavailable on this device. Please type your Korean phrase.")
            return
        }
        stopListening()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(
            object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _isListening.value = false
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech matched. Try speaking Korean clearly."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Tap mic to try again."
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_NETWORK -> "Network required for cloud speech recognition."
                        else -> "Voice recognition unavailable (code $error)."
                    }
                    onError(msg)
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    if (best.isNotBlank()) onResult(best) else onError("Could not recognize speech.")
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            },
        )
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ko-KR")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        _isListening.value = true
        recognizer.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    fun shutdown() {
        stopListening()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
