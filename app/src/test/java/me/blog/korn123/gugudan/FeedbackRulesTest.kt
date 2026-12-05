package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.FeedbackRules
import me.blog.korn123.gugudan.model.FeedbackCue
import me.blog.korn123.gugudan.model.FeedbackPlan
import me.blog.korn123.gugudan.model.FeedbackSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackRulesTest {
    @Test
    fun answerCue_correctAndWrongUseTheirOwnCue() {
        assertEquals(FeedbackCue.CORRECT, FeedbackRules.answerCue(isCorrect = true, combo = 1))
        assertEquals(FeedbackCue.CORRECT, FeedbackRules.answerCue(isCorrect = true, combo = 4))
        assertEquals(FeedbackCue.WRONG, FeedbackRules.answerCue(isCorrect = false, combo = 0))
        assertEquals(FeedbackCue.WRONG, FeedbackRules.answerCue(isCorrect = false, combo = 7))
    }

    @Test
    fun answerCue_correctAnswerAtComboMilestoneUsesComboCue() {
        assertEquals(FeedbackCue.COMBO, FeedbackRules.answerCue(isCorrect = true, combo = 5))
        assertEquals(FeedbackCue.COMBO, FeedbackRules.answerCue(isCorrect = true, combo = 10))
        assertEquals(FeedbackCue.COMBO, FeedbackRules.answerCue(isCorrect = true, combo = 15))
    }

    @Test
    fun comboMilestoneReached_onlyAtMultiplesOfStep() {
        assertFalse(FeedbackRules.comboMilestoneReached(0))
        assertFalse(FeedbackRules.comboMilestoneReached(1))
        assertFalse(FeedbackRules.comboMilestoneReached(4))
        assertTrue(FeedbackRules.comboMilestoneReached(5))
        assertFalse(FeedbackRules.comboMilestoneReached(6))
        assertTrue(FeedbackRules.comboMilestoneReached(FeedbackRules.COMBO_MILESTONE_STEP * 2))
    }

    @Test
    fun resultCue_newBestScoreOrMasteryBeatsGameOver() {
        assertEquals(FeedbackCue.NEW_RECORD, FeedbackRules.resultCue(isNewBestScore = true, isNewBestMastery = false))
        assertEquals(FeedbackCue.NEW_RECORD, FeedbackRules.resultCue(isNewBestScore = false, isNewBestMastery = true))
        assertEquals(FeedbackCue.NEW_RECORD, FeedbackRules.resultCue(isNewBestScore = true, isNewBestMastery = true))
        assertEquals(FeedbackCue.GAME_OVER, FeedbackRules.resultCue(isNewBestScore = false, isNewBestMastery = false))
    }

    @Test
    fun plan_respectsBothToggles() {
        assertEquals(
            FeedbackPlan(cue = FeedbackCue.CORRECT, playSound = true, vibrate = true),
            FeedbackRules.plan(
                cue = FeedbackCue.CORRECT,
                settings = FeedbackSettings(soundEnabled = true, vibrationEnabled = true),
            ),
        )
        assertEquals(
            FeedbackPlan(cue = FeedbackCue.WRONG, playSound = false, vibrate = true),
            FeedbackRules.plan(
                cue = FeedbackCue.WRONG,
                settings = FeedbackSettings(soundEnabled = false, vibrationEnabled = true),
            ),
        )
        assertEquals(
            FeedbackPlan(cue = FeedbackCue.COMBO, playSound = true, vibrate = false),
            FeedbackRules.plan(
                cue = FeedbackCue.COMBO,
                settings = FeedbackSettings(soundEnabled = true, vibrationEnabled = false),
            ),
        )
    }

    @Test
    fun plan_returnsNullWhenSilentOrWithoutCue() {
        assertNull(
            FeedbackRules.plan(
                cue = FeedbackCue.NEW_RECORD,
                settings = FeedbackSettings(soundEnabled = false, vibrationEnabled = false),
            ),
        )
        assertNull(
            FeedbackRules.plan(
                cue = null,
                settings = FeedbackSettings(soundEnabled = true, vibrationEnabled = true),
            ),
        )
    }
}
