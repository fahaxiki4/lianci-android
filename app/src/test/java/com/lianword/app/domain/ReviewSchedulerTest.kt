package com.lianword.app.domain

import com.lianword.app.data.WordMasteryEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewSchedulerTest {
    private val now = 1_700_000_000_000L

    @Test
    fun `fast correct answer raises score and expands interval`() {
        val current = WordMasteryEntity(wordId = 1, meaningScore = 50, streakCorrect = 1)

        val updated = ReviewScheduler.afterAnswer(current, correct = true, responseMs = 1_500, now = now)

        assertEquals(65, updated.meaningScore)
        assertEquals(2, updated.streakCorrect)
        assertEquals(0, updated.streakWrong)
        assertTrue(updated.nextReviewAt > now + 5 * 86_400_000L)
    }

    @Test
    fun `wrong answer lowers score and schedules short review`() {
        val current = WordMasteryEntity(wordId = 1, meaningScore = 60, streakCorrect = 3)

        val updated = ReviewScheduler.afterAnswer(current, correct = false, responseMs = 2_000, now = now)

        assertEquals(40, updated.meaningScore)
        assertEquals(0, updated.streakCorrect)
        assertEquals(1, updated.streakWrong)
        assertEquals(now + 6 * 3_600_000L, updated.nextReviewAt)
        assertEquals(95, updated.forgettingRisk)
    }

    @Test
    fun `unknown self rating schedules earliest confirmation`() {
        val updated = ReviewScheduler.afterSelfRating(null, SelfRating.UNKNOWN, now)

        assertEquals("UNKNOWN", updated.lastSelfRating)
        assertEquals(now + 4 * 3_600_000L, updated.nextReviewAt)
        assertEquals(90, updated.forgettingRisk)
    }

    @Test
    fun `slow correct answer earns only small score increase`() {
        val current = WordMasteryEntity(wordId = 1, meaningScore = 30)

        val updated = ReviewScheduler.afterAnswer(current, correct = true, responseMs = 7_000, now = now)

        assertEquals(34, updated.meaningScore)
        assertEquals(58, updated.forgettingRisk)
    }
}
