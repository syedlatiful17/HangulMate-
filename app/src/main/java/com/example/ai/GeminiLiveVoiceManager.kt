package com.example.ai

import android.annotation.SuppressLint
import android.util.Log
import com.example.domain.model.NativeLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveAudioConversationConfig
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiLiveVoice"
private const val LIVE_MODEL_NAME = "gemini-3.8-live"

enum class LiveVoiceOption(
    val voiceName: String,
    val label: String,
    val description: String,
) {
    AOEDE("Aoede", "Aoede", "Warm & clear"),
    KORE("Kore", "Kore", "Firm & steady"),
    PUCK("Puck", "Puck", "Upbeat"),
    FENRIR("Fenrir", "Fenrir", "Energetic"),
}

data class LiveTranscriptItem(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
)

sealed interface LiveVoiceUiState {
    data object Idle : LiveVoiceUiState
    data object Connecting : LiveVoiceUiState
    data class Live(val voiceName: String, val scenario: String) : LiveVoiceUiState
    data class Error(val message: String) : LiveVoiceUiState
}

@OptIn(PublicPreviewAPI::class)
class GeminiLiveVoiceManager(
    private val scope: CoroutineScope,
) {
    private val _uiState = MutableStateFlow<LiveVoiceUiState>(LiveVoiceUiState.Idle)
    val uiState: StateFlow<LiveVoiceUiState> = _uiState.asStateFlow()

    private val _selectedVoice = MutableStateFlow(LiveVoiceOption.AOEDE)
    val selectedVoice: StateFlow<LiveVoiceOption> = _selectedVoice.asStateFlow()

    private val _transcripts = MutableStateFlow<List<LiveTranscriptItem>>(emptyList())
    val transcripts: StateFlow<List<LiveTranscriptItem>> = _transcripts.asStateFlow()

    private val _liveUserBuffer = MutableStateFlow("")
    val liveUserBuffer: StateFlow<String> = _liveUserBuffer.asStateFlow()

    private val _liveModelBuffer = MutableStateFlow("")
    val liveModelBuffer: StateFlow<String> = _liveModelBuffer.asStateFlow()

    private var activeSession: LiveSession? = null

    fun selectVoice(option: LiveVoiceOption) {
        _selectedVoice.value = option
    }

    fun clearTranscripts() {
        _liveUserBuffer.value = ""
        _liveModelBuffer.value = ""
        _transcripts.value = emptyList()
    }

    @SuppressLint("MissingPermission")
    fun startLiveConversation(
        scenario: String,
        nativeLanguage: NativeLanguage,
    ) {
        if (_uiState.value is LiveVoiceUiState.Connecting || _uiState.value is LiveVoiceUiState.Live) {
            return
        }

        val voice = _selectedVoice.value
        val supportLanguageLabel = if (nativeLanguage == NativeLanguage.BN) {
            "Bengali (বাংলা) and English"
        } else {
            "English"
        }

        scope.launch {
            _uiState.value = LiveVoiceUiState.Connecting
            _liveUserBuffer.value = ""
            _liveModelBuffer.value = ""

            try {
                val liveModel = Firebase.ai.liveModel(
                    modelName = LIVE_MODEL_NAME,
                    generationConfig = liveGenerationConfig {
                        responseModality = ResponseModality.AUDIO
                        speechConfig = SpeechConfig(voice = Voice(voice.voiceName))
                        inputAudioTranscription = AudioTranscriptionConfig()
                        outputAudioTranscription = AudioTranscriptionConfig()
                    },
                    systemInstruction = content {
                        text(
                            "You are HangulMate Live Voice Tutor for international students living in South Korea. " +
                                "Current roleplay scenario: '$scenario'. " +
                                "Speak primarily in natural, beginner-friendly polite Korean (존댓말) at a calm pace. " +
                                "Keep each spoken turn concise (1-3 sentences) so it feels like a real conversation. " +
                                "If the student struggles, asks for help, or speaks in $supportLanguageLabel, briefly explain in $supportLanguageLabel and encourage them to repeat in Korean.",
                        )
                    },
                )

                val session = withTimeout(30_000L) {
                    liveModel.connect()
                }
                activeSession = session
                _uiState.value = LiveVoiceUiState.Live(voiceName = voice.label, scenario = scenario)

                val conversationConfig = liveAudioConversationConfig {
                    enableInterruptions = true
                    transcriptHandler = { input, output ->
                        val inText = input?.text.orEmpty()
                        if (inText.isNotEmpty()) {
                            flushModelBufferIfNeeded()
                            _liveUserBuffer.value += inText
                        }

                        val outText = output?.text.orEmpty()
                        if (outText.isNotEmpty()) {
                            flushUserBufferIfNeeded()
                            _liveModelBuffer.value += outText
                        }
                    }
                    goAwayHandler = {
                        Log.w(TAG, "Gemini Live session received go-away notification")
                        scope.launch {
                            stopLiveConversation()
                            _uiState.value = LiveVoiceUiState.Error(
                                "Live session reached its time limit. Tap Start Live Call to reconnect.",
                            )
                        }
                    }
                }

                session.startAudioConversation(conversationConfig)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini Live connect timed out", e)
                cleanupActiveSession()
                _uiState.value = LiveVoiceUiState.Error(
                    "Connection to Gemini Live timed out. Check your internet and try again.",
                )
            } catch (e: CancellationException) {
                cleanupActiveSession()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini Live voice session failed", e)
                cleanupActiveSession()
                _uiState.value = LiveVoiceUiState.Error(
                    e.localizedMessage ?: "Unable to start Gemini Live voice session.",
                )
            }
        }
    }

    fun sendQuickPrompt(promptText: String) {
        val session = activeSession ?: return
        val trimmed = promptText.trim()
        if (trimmed.isBlank()) return

        scope.launch {
            try {
                flushUserBufferIfNeeded()
                flushModelBufferIfNeeded()
                appendTranscript(isUser = true, text = trimmed)
                session.send(trimmed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send prompt to live session", e)
                _uiState.value = LiveVoiceUiState.Error(
                    e.localizedMessage ?: "Failed to send prompt to live session.",
                )
            }
        }
    }

    fun stopLiveConversation() {
        scope.launch {
            cleanupActiveSession()
            _uiState.value = LiveVoiceUiState.Idle
        }
    }

    private suspend fun cleanupActiveSession() {
        withContext(NonCancellable) {
            flushUserBufferIfNeeded()
            flushModelBufferIfNeeded()
            val session = activeSession
            activeSession = null
            if (session != null) {
                runCatching { session.stopAudioConversation() }
                    .onFailure { Log.w(TAG, "Error stopping audio conversation: ${it.message}") }
                runCatching { session.close() }
                    .onFailure { Log.w(TAG, "Error closing live session: ${it.message}") }
            }
        }
    }

    private fun flushUserBufferIfNeeded() {
        val text = _liveUserBuffer.value.trim()
        if (text.isNotEmpty()) {
            _liveUserBuffer.value = ""
            appendTranscript(isUser = true, text = text)
        }
    }

    private fun flushModelBufferIfNeeded() {
        val text = _liveModelBuffer.value.trim()
        if (text.isNotEmpty()) {
            _liveModelBuffer.value = ""
            appendTranscript(isUser = false, text = text)
        }
    }

    private fun appendTranscript(isUser: Boolean, text: String) {
        val item = LiveTranscriptItem(
            id = "live_${System.currentTimeMillis()}_${_transcripts.value.size}",
            isUser = isUser,
            text = text,
        )
        _transcripts.value = _transcripts.value + item
    }
}
