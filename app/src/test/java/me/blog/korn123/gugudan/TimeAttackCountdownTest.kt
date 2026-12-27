package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.TIME_ATTACK_COUNTDOWN_START
import me.blog.korn123.gugudan.model.TimeAttackBoard
import me.blog.korn123.gugudan.model.appendKeypadDigit
import me.blog.korn123.gugudan.model.clearTimeAttackCountdown
import me.blog.korn123.gugudan.model.nextTimeAttackCountdown
import me.blog.korn123.gugudan.model.startPracticeForDan
import me.blog.korn123.gugudan.model.startReviewSession
import me.blog.korn123.gugudan.model.withTimeAttackBoard
import me.blog.korn123.gugudan.model.withTimeAttackCountdownStart
import me.blog.korn123.gugudan.model.withTimeAttackQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 60초 타임어택 시작 전 3 → 2 → 1 카운트다운 상태 전이와 카운트다운 중 입력 차단을 확인합니다. */
class TimeAttackCountdownTest {
    private fun question(
        left: Int,
        right: Int,
    ): Question {
        val answer = left * right
        return Question(
            left = left,
            right = right,
            choices = listOf(answer, answer + 1, answer - 1, answer + 2),
        )
    }

    @Test
    fun timeAttackStart_beginsCountdownAtThreeAndKeepsPrebuiltCardsReady() {
        val q0 = question(2, 3)
        val q1 = question(4, 5)
        val q2 = question(6, 7)
        val board = TimeAttackBoard(choices = listOf(6, 20, 42, 30), questions = listOf(q0, q1, q2))
        val prepared =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                isReviewSession = false,
                remainingSeconds = 60,
            ).withTimeAttackBoard(board)

        val started = prepared.withTimeAttackCountdownStart()

        assertEquals(TIME_ATTACK_COUNTDOWN_START, started.countdownValue)
        assertEquals(3, started.countdownValue)
        assertTrue(started.isCountingDown)
        // 카운트다운 중에도 문제 카드·미리보기·열린 보드가 그대로 준비되어 있어야 합니다.
        assertEquals(q0, started.currentQuestion)
        assertEquals(listOf(q1, q2), started.upcomingQuestions)
        assertEquals(listOf(6, 20, 42, 30), started.boardChoices)
        assertEquals(0, started.questionIndex)
        assertTrue(started.records.isEmpty())
    }

    @Test
    fun timeAttackStart_withQueue_beginsCountdownAndKeepsUpcomingReady() {
        val q0 = question(3, 4)
        val q1 = question(3, 5)
        val q2 = question(3, 6)
        val prepared =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                inputMode = InputMode.KEYPAD,
            ).withTimeAttackQueue(listOf(q0, q1, q2))

        val started = prepared.withTimeAttackCountdownStart()

        assertEquals(3, started.countdownValue)
        assertTrue(started.isCountingDown)
        assertEquals(q0, started.currentQuestion)
        assertEquals(listOf(q1, q2), started.upcomingQuestions)
        assertTrue(started.boardChoices.isEmpty())
    }

    @Test
    fun nonTimeAttackModes_startWithoutCountdown() {
        val practice = GugudanUiState(screen = Screen.Play, gameMode = GameMode.STAGE_PRACTICE).withTimeAttackCountdownStart()
        val randomQuiz = GugudanUiState(screen = Screen.Play, gameMode = GameMode.RANDOM_QUIZ).withTimeAttackCountdownStart()
        val review =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                isReviewSession = true,
            ).withTimeAttackCountdownStart()

        assertNull(practice.countdownValue)
        assertNull(randomQuiz.countdownValue)
        assertNull(review.countdownValue)
        assertFalse(practice.isCountingDown)
        assertFalse(randomQuiz.isCountingDown)
        assertFalse(review.isCountingDown)
    }

    @Test
    fun nextTimeAttackCountdown_stepsThreeTwoOneThenClearsWithoutTouchingTimer() {
        var state =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                remainingSeconds = 60,
            ).withTimeAttackCountdownStart()

        assertEquals(3, state.countdownValue)
        assertTrue(state.isCountingDown)

        state = state.nextTimeAttackCountdown()
        assertEquals(2, state.countdownValue)
        assertTrue(state.isCountingDown)
        assertEquals(60, state.remainingSeconds)

        state = state.nextTimeAttackCountdown()
        assertEquals(1, state.countdownValue)
        assertTrue(state.isCountingDown)
        assertEquals(60, state.remainingSeconds)

        state = state.nextTimeAttackCountdown()
        assertNull(state.countdownValue)
        assertFalse(state.isCountingDown)
        assertEquals(60, state.remainingSeconds)
    }

    @Test
    fun nextTimeAttackCountdown_withoutCountdown_keepsState() {
        val state = GugudanUiState(screen = Screen.Play, gameMode = GameMode.TIME_ATTACK)

        val advanced = state.nextTimeAttackCountdown()

        assertNull(advanced.countdownValue)
        assertFalse(advanced.isCountingDown)
        assertEquals(state, advanced)
    }

    @Test
    fun clearTimeAttackCountdown_clearsValueAndIsIdempotent() {
        val counting = GugudanUiState(screen = Screen.Play, gameMode = GameMode.TIME_ATTACK, countdownValue = 3)

        val cleared = counting.clearTimeAttackCountdown()

        assertNull(cleared.countdownValue)
        assertFalse(cleared.isCountingDown)
        assertEquals(cleared, cleared.clearTimeAttackCountdown())
    }

    @Test
    fun keypadDigits_ignoredWhileCountingDown() {
        val counting =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                inputMode = InputMode.KEYPAD,
                countdownValue = 3,
                keypadInput = "",
            )

        val ignored = counting.appendKeypadDigit(5)
        assertEquals("", ignored.keypadInput)

        val afterCountdown = counting.clearTimeAttackCountdown().appendKeypadDigit(5)
        assertEquals("5", afterCountdown.keypadInput)
    }

    @Test
    fun startPracticeForDan_clearsCountdownAndTimeAttackState() {
        val q = question(2, 3)
        val counting =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                countdownValue = 3,
                currentQuestion = q,
                upcomingQuestions = listOf(question(2, 4)),
                boardChoices = listOf(6, 8, 10, 12),
            )

        val started = counting.startPracticeForDan(dan = 2, firstQuestion = q, totalQuestions = 10)

        assertNull(started.countdownValue)
        assertFalse(started.isCountingDown)
        assertEquals(GameMode.STAGE_PRACTICE, started.gameMode)
        assertEquals(Screen.Play, started.screen)
        assertTrue(started.upcomingQuestions.isEmpty())
        assertTrue(started.boardChoices.isEmpty())
    }

    @Test
    fun startReviewSession_clearsCountdown() {
        val q = question(4, 6)
        val counting =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                countdownValue = 2,
                currentQuestion = q,
            )

        val started = counting.startReviewSession(listOf(q, question(5, 5)))

        assertNull(started.countdownValue)
        assertFalse(started.isCountingDown)
        assertTrue(started.isReviewSession)
        assertEquals(Screen.Play, started.screen)
    }
}
