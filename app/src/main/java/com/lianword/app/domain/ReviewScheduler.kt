package com.lianword.app.domain

import com.lianword.app.data.WordMasteryEntity
import kotlin.math.roundToInt

enum class SelfRating { KNOW, FUZZY, UNKNOWN }

/** Local, explainable scheduling rules. Parameters live here rather than in UI code. */
object ReviewScheduler {
    private const val DAY_MS = 86_400_000L
    const val SLOW_RESPONSE_MS = 5_000L

    fun afterSelfRating(current: WordMasteryEntity?, rating: SelfRating, now: Long): WordMasteryEntity {
        val base = current ?: WordMasteryEntity(wordId = -1)
        val scoreDelta = when (rating) {
            SelfRating.KNOW -> 8
            SelfRating.FUZZY -> 2
            SelfRating.UNKNOWN -> 0
        }
        val hours = when (rating) {
            SelfRating.KNOW -> 24
            SelfRating.FUZZY -> 12
            SelfRating.UNKNOWN -> 4
        }
        return base.copy(
            meaningScore = (base.meaningScore + scoreDelta).coerceIn(0, 100),
            lastSelfRating = rating.name,
            lastReviewedAt = now,
            nextReviewAt = now + hours * 3_600_000L,
            forgettingRisk = when (rating) {
                SelfRating.KNOW -> 45
                SelfRating.FUZZY -> 70
                SelfRating.UNKNOWN -> 90
            }
        )
    }

    fun afterAnswer(current: WordMasteryEntity?, correct: Boolean, responseMs: Long, now: Long): WordMasteryEntity {
        val base = current ?: WordMasteryEntity(wordId = -1)
        val slow = responseMs > SLOW_RESPONSE_MS
        val delta = when {
            !correct -> -20
            slow -> 4
            else -> 15
        }
        val score = (base.meaningScore + delta).coerceIn(0, 100)
        val nextCorrect = if (correct) base.streakCorrect + 1 else 0
        val nextWrong = if (correct) 0 else base.streakWrong + 1
        val intervalDays = when {
            !correct -> 0.25
            score < 30 -> 1.0
            score < 60 -> 2.0 + nextCorrect
            score < 80 -> 5.0 + nextCorrect * 2
            else -> 12.0 + nextCorrect * 4
        }
        val average = if (base.reviewCount == 0) responseMs else
            ((base.averageResponseMs * base.reviewCount + responseMs).toDouble() / (base.reviewCount + 1)).roundToInt().toLong()
        return base.copy(
            meaningScore = score,
            lastResultCorrect = correct,
            averageResponseMs = average,
            streakCorrect = nextCorrect,
            streakWrong = nextWrong,
            reviewCount = base.reviewCount + 1,
            lastReviewedAt = now,
            nextReviewAt = now + (intervalDays * DAY_MS).toLong(),
            forgettingRisk = when {
                !correct -> 95
                slow -> 58
                score >= 80 -> 18
                score >= 60 -> 35
                else -> 65
            }
        )
    }
}
