package com.example.ai

import android.util.Log
import com.example.domain.model.AiChatMessage
import com.example.domain.model.AiDecodedResult
import com.example.domain.model.SpeechEvalResult
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiTutorRepo"
private const val MODEL_NAME = "gemini-3.8-flash"

class GeminiTutorRepository {

    private val tutorSchema = Schema.obj(
        properties = mapOf(
            "koreanReply" to Schema.string(description = "Natural Korean reply appropriate for a friendly tutor or local."),
            "romanization" to Schema.string(description = "Clear Romanized Korean pronunciation."),
            "englishSubtitle" to Schema.string(description = "Accurate English translation."),
            "bengaliSubtitle" to Schema.string(description = "Natural Bengali (বাংলা) translation."),
            "grammarTip" to Schema.string(description = "Short grammar or cultural honorific tip."),
            "quickReplies" to Schema.array(
                items = Schema.string(),
                description = "Three short Korean follow-up responses the student can tap.",
            ),
        ),
    )

    private val decoderSchema = Schema.obj(
        properties = mapOf(
            "formalKorean" to Schema.string(description = "Polite 존댓말 version."),
            "casualKorean" to Schema.string(description = "Casual 반말 version for close friends."),
            "romanizationFormal" to Schema.string(),
            "romanizationCasual" to Schema.string(),
            "englishMeaning" to Schema.string(),
            "bengaliMeaning" to Schema.string(),
            "etiquetteNote" to Schema.string(description = "When to use formal vs casual and cultural cautions."),
        ),
    )

    private val evalSchema = Schema.obj(
        properties = mapOf(
            "accuracyScore" to Schema.integer(description = "Score from 0 to 100 comparing spoken text to expected phrase."),
            "feedbackEnglish" to Schema.string(),
            "feedbackBengali" to Schema.string(),
            "passed" to Schema.boolean(),
        ),
    )

    private val translateSchema = Schema.obj(
        properties = mapOf(
            "hangul" to Schema.string(),
            "romanization" to Schema.string(),
            "english" to Schema.string(),
            "bengali" to Schema.string(),
        ),
    )

    private val tutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = tutorSchema
            },
            systemInstruction = content {
                text(
                    "You are HangulMate AI Tutor, helping international students (especially English & Bengali speakers) survive daily life in South Korea. " +
                        "Always respond in natural polite Korean (존댓말) at a beginner-friendly pace, plus exact Romanization, English subtitle, Bengali (বাংলা) subtitle, a short tip, and 3 Korean quick-reply suggestions.",
                )
            },
        )
    }

    private val decoderModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = decoderSchema
            },
        )
    }

    private val evalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = evalSchema
            },
        )
    }

    private val translateModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translateSchema
            },
        )
    }

    suspend fun sendTutorMessage(
        userMessage: String,
        scenarioContext: String,
        history: List<AiChatMessage>,
    ): Result<AiChatMessage> {
        return try {
            val contextPrompt = buildString {
                appendLine("Scenario: $scenarioContext")
                if (history.isNotEmpty()) {
                    appendLine("Recent conversation:")
                    history.takeLast(6).forEach { msg ->
                        val speaker = if (msg.isUser) "Student" else "Tutor"
                        appendLine("$speaker: ${msg.koreanText}")
                    }
                }
                appendLine("Student now says: $userMessage")
            }

            val response = withTimeout(45_000L) {
                tutorModel.generateContent(contextPrompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty AI response.")
            val json = JSONObject(rawJson)
            val repliesArray = json.optJSONArray("quickReplies")
            val quickReplies = if (repliesArray != null) {
                (0 until repliesArray.length()).mapNotNull { repliesArray.optString(it).takeIf { s -> s.isNotBlank() } }
            } else {
                listOf("네, 알겠어요", "다시 말해 주세요", "감사합니다")
            }

            Result.success(
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    koreanText = json.getString("koreanReply"),
                    romanization = json.optString("romanization"),
                    englishSubtitle = json.optString("englishSubtitle"),
                    bengaliSubtitle = json.optString("bengaliSubtitle"),
                    grammarTip = json.optString("grammarTip"),
                    quickReplies = quickReplies,
                ),
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Tutor AI timed out", e)
            Result.failure(Exception("AI response timed out. Check your connection and retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tutor AI failed", e)
            Result.failure(e)
        }
    }

    suspend fun decodeSocialPhrase(inputPhrase: String): Result<AiDecodedResult> {
        return try {
            val prompt = "Convert the following phrase (may be Korean, English, or Bengali) into both Formal Korean (존댓말) and Casual Korean (반말) with Romanization, English meaning, Bengali (বাংলা) meaning, and cultural etiquette guidance: \"$inputPhrase\""
            val response = withTimeout(45_000L) {
                decoderModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty AI response.")
            val json = JSONObject(rawJson)
            Result.success(
                AiDecodedResult(
                    formalKorean = json.getString("formalKorean"),
                    casualKorean = json.getString("casualKorean"),
                    romanizationFormal = json.optString("romanizationFormal"),
                    romanizationCasual = json.optString("romanizationCasual"),
                    englishMeaning = json.optString("englishMeaning"),
                    bengaliMeaning = json.optString("bengaliMeaning"),
                    etiquetteNote = json.optString("etiquetteNote"),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Social decoder AI failed", e)
            Result.failure(e)
        }
    }

    suspend fun evaluateMissionSpeech(
        spokenKorean: String,
        expectedKorean: String,
        scenarioTitle: String,
    ): Result<SpeechEvalResult> {
        return try {
            val prompt = "In scenario '$scenarioTitle', expected polite Korean phrase is '$expectedKorean'. Student said '$spokenKorean'. Score accuracy 0-100, set passed=true if intent & politeness are acceptable (>=65), and give concise encouragement in English and Bengali."
            val response = withTimeout(35_000L) {
                evalModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty AI response.")
            val json = JSONObject(rawJson)
            Result.success(
                SpeechEvalResult(
                    accuracyScore = json.optInt("accuracyScore", 80),
                    feedbackEnglish = json.optString("feedbackEnglish", "Great try!"),
                    feedbackBengali = json.optString("feedbackBengali", "চমৎকার চেষ্টা!"),
                    passed = json.optBoolean("passed", true),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Speech eval AI failed", e)
            Result.failure(e)
        }
    }

    suspend fun translateSuggestedWord(rawQuery: String): Result<Map<String, String>> {
        return try {
            val prompt = "Translate '$rawQuery' into natural survival Korean Hangul, Romanization, English, and Bengali (বাংলা)."
            val response = withTimeout(35_000L) {
                translateModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty AI response.")
            val json = JSONObject(rawJson)
            Result.success(
                mapOf(
                    "hangul" to json.optString("hangul", rawQuery),
                    "romanization" to json.optString("romanization", ""),
                    "english" to json.optString("english", rawQuery),
                    "bengali" to json.optString("bengali", rawQuery),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Translate suggestion AI failed", e)
            Result.failure(e)
        }
    }
}
