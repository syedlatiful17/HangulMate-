package com.example

import com.example.data.seed.CurriculumSeed
import com.example.domain.SrsAndDnaEngine
import com.example.domain.model.FlashcardProgressState
import com.example.domain.model.MistakeCategory
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SrsRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun srsEngineSchedulesIntervalsCorrectly() {
        val now = 1_700_000_000_000L
        val initial = FlashcardProgressState(phraseId = "greet_1")

        val good1 = SrsAndDnaEngine.computeNextSrs(initial, SrsRating.GOOD, now)
        assertEquals(1, good1.repetitions)
        assertEquals(1, good1.intervalDays)
        assertFalse(good1.mastered)

        val good2 = SrsAndDnaEngine.computeNextSrs(good1, SrsRating.GOOD, now)
        assertEquals(2, good2.repetitions)
        assertEquals(3, good2.intervalDays)

        val easyMaster = SrsAndDnaEngine.computeNextSrs(good2, SrsRating.EASY, now)
        assertTrue(easyMaster.mastered)
        assertTrue(easyMaster.intervalDays >= 6)

        val hardReset = SrsAndDnaEngine.computeNextSrs(easyMaster, SrsRating.HARD, now)
        assertEquals(0, hardReset.repetitions)
        assertEquals(1, hardReset.intervalDays)
        assertFalse(hardReset.mastered)
    }

    @Test
    fun streakCalculatesKstDailyRollover() {
        val day1Ms = 1_700_000_000_000L // 2023-11-15 in KST
        val day1Str = SrsAndDnaEngine.todayKstString(day1Ms)
        val day2Ms = day1Ms + 24L * 60L * 60L * 1000L
        val day4Ms = day1Ms + 3L * 24L * 60L * 60L * 1000L

        val (sameDayStreak, _) = SrsAndDnaEngine.calculateUpdatedStreak(4, day1Str, day1Ms)
        assertEquals(4, sameDayStreak)

        val (nextDayStreak, _) = SrsAndDnaEngine.calculateUpdatedStreak(4, day1Str, day2Ms)
        assertEquals(5, nextDayStreak)

        val (resetStreak, _) = SrsAndDnaEngine.calculateUpdatedStreak(4, day1Str, day4Ms)
        assertEquals(1, resetStreak)
    }

    @Test
    fun dnaScoreAndQuizGeneratorWork() {
        val mistakes = listOf(
            MistakeItem(
                id = "m1",
                phraseId = CurriculumSeed.phrases.first().id,
                hangul = "안녕하세요",
                english = "Hello",
                bengali = "হ্যালো",
                category = MistakeCategory.HONORIFICS,
                errorCount = 2,
                resolved = false,
            ),
        )
        val score = SrsAndDnaEngine.calculateDnaScore(mistakes)
        assertEquals(88, score)

        val quiz = SrsAndDnaEngine.generateQuizQuestions(
            phrases = CurriculumSeed.phrases,
            mistakes = mistakes,
            nativeLanguage = NativeLanguage.BN,
            questionCount = 5,
            prioritizeMistakes = true,
        )
        assertEquals(5, quiz.size)
        assertEquals(CurriculumSeed.phrases.first().id, quiz.first().phraseId)
        assertTrue(quiz.all { it.options.size == 4 && it.correctIndex in 0..3 })
    }

    @Test
    fun curriculumBankHas20WordsAnd20SentencesPerCategory() {
        val categories = listOf(
            "Greetings", "Food", "Shopping", "Transit",
            "Immigration", "Campus", "Emergency", "Numbers",
        )
        assertEquals(320, CurriculumSeed.initialPhrases.size)
        assertEquals(320, CurriculumSeed.initialPhrases.map { it.id }.toSet().size)

        categories.forEach { cat ->
            val items = CurriculumSeed.initialPhrases.filter { it.category == cat }
            assertEquals("Expected 20 words in $cat", 20, items.count { !it.isSentence })
            assertEquals("Expected 20 sentences in $cat", 20, items.count { it.isSentence })
        }

        val allHangul = CurriculumSeed.initialPhrases.map { it.hangul }.toSet()
        CurriculumSeed.missions.flatMap { it.steps }.forEach { step ->
            assertTrue(
                "Missing mission hangul: ${step.expectedHangul}",
                allHangul.contains(step.expectedHangul),
            )
        }
    }

    @Test
    fun missionsAndDailyQuizAndRolesAreConsistent() {
        assertTrue(CurriculumSeed.missions.size >= 4)
        assertEquals(CurriculumSeed.missions.size, CurriculumSeed.missions.map { it.id }.toSet().size)

        CurriculumSeed.missions.forEach { mission ->
            assertTrue("Mission ${mission.id} must have steps", mission.steps.isNotEmpty())
            mission.steps.forEach { step ->
                assertTrue(step.expectedHangul.isNotBlank())
                assertTrue(step.choices.any { it.isCorrect })
            }
        }

        val dailyQuiz = SrsAndDnaEngine.generateQuizQuestions(
            phrases = CurriculumSeed.initialPhrases,
            mistakes = emptyList(),
            nativeLanguage = NativeLanguage.EN,
            questionCount = 10,
            prioritizeMistakes = false,
        )
        assertEquals(10, dailyQuiz.size)
        assertTrue(dailyQuiz.all { it.options.size == 4 && it.correctIndex in 0..3 })

        assertEquals(
            com.example.domain.model.UserRole.ADMIN,
            com.example.domain.model.UserRole.fromCode("ADMIN"),
        )
        assertEquals(
            com.example.domain.model.UserRole.USER,
            com.example.domain.model.UserRole.fromCode("unknown"),
        )
        assertEquals(
            com.example.domain.model.AccountStatus.DEACTIVATED,
            com.example.domain.model.AccountStatus.fromCode("deactivated"),
        )
        assertEquals(
            com.example.domain.model.AccountStatus.ACTIVE,
            com.example.domain.model.AccountStatus.fromCode("unknown"),
        )
    }
}
