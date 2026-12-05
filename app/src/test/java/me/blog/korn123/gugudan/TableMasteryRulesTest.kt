package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.TableMasteryRules
import me.blog.korn123.gugudan.model.TableMastery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TableMasteryRulesTest {
    @Test
    fun starsFor_usesAccuracyThresholds() {
        assertEquals(3, TableMasteryRules.starsFor(100))
        assertEquals(2, TableMasteryRules.starsFor(80))
        assertEquals(2, TableMasteryRules.starsFor(90))
        assertEquals(1, TableMasteryRules.starsFor(79))
        assertEquals(1, TableMasteryRules.starsFor(0))
    }

    @Test
    fun accuracy_roundsDownToWholePercent() {
        assertEquals(100, TableMasteryRules.accuracy(correctCount = 10, totalCount = 10))
        assertEquals(80, TableMasteryRules.accuracy(correctCount = 8, totalCount = 10))
        assertEquals(0, TableMasteryRules.accuracy(correctCount = 0, totalCount = 10))
        assertEquals(0, TableMasteryRules.accuracy(correctCount = 0, totalCount = 0))
    }

    @Test
    fun evaluate_firstCompletionStoresStarsAndAccuracy() {
        val update =
            TableMasteryRules.evaluate(
                dan = 3,
                accuracy = 80,
                previous = null,
                now = 1_000L,
            )

        assertEquals(3, update.mastery.dan)
        assertEquals(80, update.mastery.bestAccuracy)
        assertEquals(2, update.mastery.bestStars)
        assertEquals(1, update.mastery.attemptCount)
        assertEquals(1_000L, update.mastery.lastPlayedAt)
        assertEquals(80, update.accuracy)
        assertTrue(update.isNewBest)
        assertTrue(update.mastery.isCleared)
    }

    @Test
    fun evaluate_higherAccuracyRaisesStars() {
        val previous = TableMastery(dan = 7, bestAccuracy = 80, bestStars = 2, attemptCount = 1)

        val update = TableMasteryRules.evaluate(dan = 7, accuracy = 100, previous = previous, now = 2_000L)

        assertEquals(100, update.mastery.bestAccuracy)
        assertEquals(3, update.mastery.bestStars)
        assertEquals(2, update.mastery.attemptCount)
        assertTrue(update.isNewBest)
    }

    @Test
    fun evaluate_lowerAccuracyNeverLowersBestRecord() {
        val previous = TableMastery(dan = 7, bestAccuracy = 100, bestStars = 3, attemptCount = 2)

        val update = TableMasteryRules.evaluate(dan = 7, accuracy = 40, previous = previous, now = 3_000L)

        assertEquals(100, update.mastery.bestAccuracy)
        assertEquals(3, update.mastery.bestStars)
        assertEquals(3, update.mastery.attemptCount)
        assertEquals(40, update.accuracy)
        assertEquals(100, update.previousAccuracy)
        assertFalse(update.isNewBest)
    }

    @Test
    fun evaluate_sameAccuracyKeepsRecordAndIsNotNewBest() {
        val previous = TableMastery(dan = 5, bestAccuracy = 80, bestStars = 2, attemptCount = 1)

        val update = TableMasteryRules.evaluate(dan = 5, accuracy = 80, previous = previous, now = 4_000L)

        assertEquals(80, update.mastery.bestAccuracy)
        assertEquals(2, update.mastery.bestStars)
        assertEquals(2, update.mastery.attemptCount)
        assertFalse(update.isNewBest)
    }

    @Test
    fun totalStars_sumsOnlyTwoToNineDan() {
        val masteries =
            listOf(
                TableMastery(dan = 2, bestStars = 3),
                TableMastery(dan = 3, bestStars = 1),
                TableMastery(dan = 9, bestStars = 2),
                TableMastery(dan = 10, bestStars = 3),
            )

        assertEquals(6, TableMasteryRules.totalStars(masteries))
        assertEquals(24, TableMasteryRules.MAX_TOTAL_STARS)
    }
}
