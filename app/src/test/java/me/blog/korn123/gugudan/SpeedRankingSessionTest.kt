package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.model.AnswerRecord
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.SpeedRankingEntry
import me.blog.korn123.gugudan.model.SpeedRankingSubmission
import me.blog.korn123.gugudan.model.TableScope
import me.blog.korn123.gugudan.model.startPracticeForDan
import me.blog.korn123.gugudan.model.startReviewSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** 10문제 최단시간 측정·등록 조건이 화면 상태에 올바르게 반영되는지 확인합니다. */
class SpeedRankingSessionTest {
    private val question = GugudanEngine.generateQuestion(tables = setOf(4), random = Random(11))

    private fun records(
        total: Int,
        correct: Int,
    ): List<AnswerRecord> =
        List(total) { index ->
            AnswerRecord(
                question = question,
                selectedAnswer = if (index < correct) question.answer else question.answer + 1,
            )
        }

    private fun finishedState(
        gameMode: GameMode = GameMode.STAGE_PRACTICE,
        total: Int = 10,
        correct: Int = 10,
        isReviewSession: Boolean = false,
    ) = GugudanUiState(
        screen = Screen.Result,
        gameMode = gameMode,
        totalQuestions = total,
        records = records(total = total, correct = correct),
        isReviewSession = isReviewSession,
    )

    @Test
    fun isSpeedRun_isTrueForTenQuestionModesOnly() {
        assertTrue(GugudanUiState(gameMode = GameMode.STAGE_PRACTICE).isSpeedRun)
        assertTrue(GugudanUiState(gameMode = GameMode.RANDOM_QUIZ).isSpeedRun)
        assertFalse(GugudanUiState(gameMode = GameMode.TIME_ATTACK).isSpeedRun)
        assertFalse(GugudanUiState(gameMode = GameMode.STAGE_PRACTICE, isReviewSession = true).isSpeedRun)
    }

    @Test
    fun isPerfectSpeedRun_requiresAllTenCorrect() {
        assertTrue(finishedState(correct = 10).isPerfectSpeedRun)
        assertFalse(finishedState(correct = 9).isPerfectSpeedRun)
        assertFalse(finishedState(total = 9, correct = 9).isPerfectSpeedRun)
        assertFalse(finishedState(gameMode = GameMode.TIME_ATTACK, correct = 10).isPerfectSpeedRun)
        assertFalse(finishedState(isReviewSession = true, correct = 10).isPerfectSpeedRun)
    }

    @Test
    fun canRegisterSpeedRanking_onlyOnPerfectResultBeforeSubmission() {
        assertTrue(finishedState(correct = 10).canRegisterSpeedRanking)
        assertFalse(finishedState(correct = 9).canRegisterSpeedRanking)
        assertFalse(finishedState(correct = 10).copy(screen = Screen.Play).canRegisterSpeedRanking)

        val submitted =
            finishedState(correct = 10).copy(
                speedRankingSubmission =
                    SpeedRankingSubmission(
                        entry =
                            SpeedRankingEntry(
                                nickname = "은솔",
                                elapsedMillis = 12_400L,
                                gameMode = GameMode.STAGE_PRACTICE,
                                achievedAt = 1_000L,
                                tableScope = TableScope.BASIC,
                                inputMode = InputMode.MULTIPLE_CHOICE,
                            ),
                        rank = 1,
                    ),
            )
        assertFalse(submitted.canRegisterSpeedRanking)
    }

    @Test
    fun startPracticeForDan_resetsElapsedTimeAndSubmission() {
        val state =
            finishedState(correct = 10).copy(
                elapsedMillis = 98_000L,
                speedRankingSubmission =
                    SpeedRankingSubmission(
                        entry =
                            SpeedRankingEntry(
                                nickname = "은솔",
                                elapsedMillis = 12_400L,
                                gameMode = GameMode.STAGE_PRACTICE,
                                achievedAt = 1_000L,
                                tableScope = TableScope.BASIC,
                                inputMode = InputMode.MULTIPLE_CHOICE,
                            ),
                        rank = 2,
                    ),
                isRegisteringSpeedRanking = true,
            )

        val started = state.startPracticeForDan(dan = 4, firstQuestion = question, totalQuestions = 10)

        assertEquals(Screen.Play, started.screen)
        assertEquals(0L, started.elapsedMillis)
        assertNull(started.speedRankingSubmission)
        assertFalse(started.isRegisteringSpeedRanking)
        assertTrue(started.isSpeedRun)
    }

    @Test
    fun startReviewSession_resetsElapsedTimeAndIsNotSpeedRun() {
        val state = finishedState(correct = 10).copy(elapsedMillis = 42_000L)

        val started = state.startReviewSession(listOf(question))

        assertEquals(Screen.Play, started.screen)
        assertEquals(0L, started.elapsedMillis)
        assertFalse(started.isSpeedRun)
        assertFalse(started.isPerfectSpeedRun)
    }
}
