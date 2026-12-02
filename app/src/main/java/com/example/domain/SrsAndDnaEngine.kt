package com.example.domain

import com.example.domain.model.FlashcardProgressState
import com.example.domain.model.MistakeCategory
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.QuizQuestion
import com.example.domain.model.SrsRating
import com.example.domain.model.SurvivalPhrase
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.roundToInt

object SrsAndDnaEngine {

    private val kstZone: ZoneId = ZoneId.of("Asia/Seoul")

    fun todayKstString(nowMs: Long = System.currentTimeMillis()): String {
        return Instant.ofEpochMilli(nowMs).atZone(kstZone).toLocalDate().toString()
    }

    /**
     * Business Rule (SRS Sec 5.5): Daily streak resets if no lesson activity is logged within
     * a 24-hour window (midnight KST time zone).
     */
    fun calculateUpdatedStreak(
        currentStreak: Int,
        lastStudyDayKst: String,
        nowMs: Long = System.currentTimeMillis(),
    ): Pair<Int, String> {
        val today = Instant.ofEpochMilli(nowMs).atZone(kstZone).toLocalDate()
        if (lastStudyDayKst.isBlank()) {
            return max(1, currentStreak) to today.toString()
        }
        val lastDate = runCatching { LocalDate.parse(lastStudyDayKst) }.getOrNull()
            ?: return max(1, currentStreak) to today.toString()

        val daysBetween = ChronoUnit.DAYS.between(lastDate, today)
        return when {
            daysBetween <= 0L -> max(1, currentStreak) to today.toString()
            daysBetween == 1L -> (currentStreak + 1) to today.toString()
            else -> 1 to today.toString()
        }
    }

    /**
     * Spaced Repetition System (SRS) interval scheduling (REQ-5.3).
     */
    fun computeNextSrs(
        current: FlashcardProgressState,
        rating: SrsRating,
        nowMs: Long = System.currentTimeMillis(),
    ): FlashcardProgressState {
        val quality = when (rating) {
            SrsRating.HARD -> 2
            SrsRating.GOOD -> 4
            SrsRating.EASY -> 5
            SrsRating.NEW -> 3
        }
        var ease = current.easeFactor + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))
        ease = ease.coerceIn(1.3, 3.0)

        val (nextReps, nextIntervalDays) = when (rating) {
            SrsRating.HARD -> 0 to 1
            SrsRating.GOOD -> {
                val reps = current.repetitions + 1
                val interval = when (reps) {
                    1 -> 1
                    2 -> 3
                    else -> (current.intervalDays * ease).roundToInt().coerceAtLeast(3)
                }
                reps to interval
            }
            SrsRating.EASY -> {
                val reps = current.repetitions + 1
                val interval = when (reps) {
                    1 -> 4
                    2 -> 7
                    else -> (current.intervalDays * ease * 1.3).roundToInt().coerceAtLeast(6)
                }
                reps to interval
            }
            SrsRating.NEW -> 0 to 0
        }

        val nextReviewEpochMs = nowMs + nextIntervalDays * 24L * 60L * 60L * 1000L
        return current.copy(
            repetitions = nextReps,
            intervalDays = nextIntervalDays,
            easeFactor = ease,
            lastRating = rating,
            nextReviewEpochMs = nextReviewEpochMs,
            mastered = rating == SrsRating.EASY && nextReps >= 2,
        )
    }

    /**
     * Calculates DNA Health / Mastery Score (0..100).
     * Active unresolved mistakes penalize the DNA score proportionally.
     */
    fun calculateDnaScore(mistakes: List<MistakeItem>): Int {
        val active = mistakes.filter { !it.resolved }
        if (active.isEmpty()) return 100
        val penalty = active.sumOf { (it.errorCount * 6).coerceAtMost(18) }
        return (100 - penalty).coerceIn(15, 98)
    }

    fun categoryBreakdown(mistakes: List<MistakeItem>): Map<MistakeCategory, Int> {
        val active = mistakes.filter { !it.resolved }
        return MistakeCategory.entries.associateWith { category ->
            val catCount = active.filter { it.category == category }.sumOf { it.errorCount }
            (100 - catCount * 12).coerceIn(20, 100)
        }
    }

    /**
     * Generates a 10-question Gamified Quiz Arena deck (REQ-8.1) or 5-question Mistake DNA drill (REQ-3.3).
     */
    fun generateQuizQuestions(
        phrases: List<SurvivalPhrase>,
        mistakes: List<MistakeItem>,
        nativeLanguage: NativeLanguage,
        questionCount: Int,
        prioritizeMistakes: Boolean,
    ): List<QuizQuestion> {
        if (phrases.size < 4) return emptyList()
        val activeMistakeIds = mistakes.filter { !it.resolved }.map { it.phraseId }.toSet()

        val selectedPhrases = if (prioritizeMistakes) {
            val mistakePhrases = phrases.filter { it.id in activeMistakeIds }
            val fallback = phrases.filter { it.id !in activeMistakeIds }.shuffled()
            (mistakePhrases.shuffled() + fallback).take(questionCount)
        } else {
            phrases.shuffled().take(questionCount)
        }

        return selectedPhrases.mapIndexed { index, target ->
            val distractors = phrases
                .filter { it.id != target.id }
                .shuffled()
                .take(3)

            val allChoices = (listOf(target) + distractors).shuffled()
            val correctIndex = allChoices.indexOfFirst { it.id == target.id }.coerceAtLeast(0)
            val optionStrings = allChoices.map { choice ->
                when (nativeLanguage) {
                    NativeLanguage.BN -> "${choice.bengali} (${choice.english})"
                    NativeLanguage.EN -> choice.english
                }
            }

            QuizQuestion(
                id = "q_${index}_${target.id}",
                promptHangul = target.hangul,
                promptSubtext = "${target.romanization} • ${target.category}",
                options = optionStrings,
                correctIndex = correctIndex,
                explanation = "${target.hangul} (${target.romanization}) = ${target.english} / ${target.bengali}. ${target.etiquetteNote}",
                phraseId = target.id,
                category = target.mistakeCategory,
                englishMeaning = target.english,
                bengaliMeaning = target.bengali,
            )
        }
    }
}
