package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.TIME_ATTACK_UPCOMING_COUNT
import me.blog.korn123.gugudan.model.shiftTimeAttackQuestion
import me.blog.korn123.gugudan.model.withTimeAttackQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** 60초 타임어택 다음 문제 미리보기 큐(현재 문제 + upcoming 2개)의 생성·FIFO 이동을 확인합니다. */
class TimeAttackQueueTest {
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
    fun timeAttackStart_keepsTwoUpcomingQuestions() {
        val sequence =
            GugudanEngine.generateQuestionQueue(
                count = 1 + TIME_ATTACK_UPCOMING_COUNT,
                tables = (2..9).toSet(),
                random = Random(42),
            )

        val started =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                isReviewSession = false,
            ).withTimeAttackQueue(sequence)

        assertEquals(sequence[0], started.currentQuestion)
        assertEquals(listOf(sequence[1], sequence[2]), started.upcomingQuestions)
        assertEquals(2, started.upcomingQuestions.size)
        assertTrue(started.isTimeAttackRun)
    }

    @Test
    fun timeAttackStart_capsQueueAtTwoPreviews() {
        val sequence = (1..5).map { multiplier -> question(3, multiplier) }

        val started = GugudanUiState(gameMode = GameMode.TIME_ATTACK).withTimeAttackQueue(sequence)

        assertEquals(sequence[0], started.currentQuestion)
        assertEquals(listOf(sequence[1], sequence[2]), started.upcomingQuestions)
    }

    @Test
    fun shiftTimeAttackQuestion_movesQueueFifoAndAppendsNewQuestion() {
        val q0 = question(2, 3)
        val q1 = question(4, 5)
        val q2 = question(6, 7)
        val newQuestion = question(8, 9)
        val state =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                currentQuestion = q0,
                upcomingQuestions = listOf(q1, q2),
                feedback = null,
                keypadInput = "12",
            )

        val advanced = state.shiftTimeAttackQuestion(newQuestion)

        assertEquals(Screen.Play, advanced.screen)
        assertEquals(q1, advanced.currentQuestion)
        assertEquals(listOf(q2, newQuestion), advanced.upcomingQuestions)
        assertEquals(2, advanced.upcomingQuestions.size)
        assertEquals(1, advanced.questionIndex)
        assertNull(advanced.feedback)
        assertEquals("", advanced.keypadInput)
    }

    @Test
    fun repeatedShifts_keepFifoOrderAndQueueLength() {
        val sequence = (1..6).map { multiplier -> question(2, multiplier) }
        var state =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                currentQuestion = sequence[0],
                upcomingQuestions = listOf(sequence[1], sequence[2]),
            )

        state = state.shiftTimeAttackQuestion(sequence[3])
        state = state.shiftTimeAttackQuestion(sequence[4])
        state = state.shiftTimeAttackQuestion(sequence[5])

        assertEquals(sequence[3], state.currentQuestion)
        assertEquals(listOf(sequence[4], sequence[5]), state.upcomingQuestions)
        assertEquals(2, state.upcomingQuestions.size)
        assertEquals(3, state.questionIndex)
    }

    @Test
    fun shiftTimeAttackQuestion_withEmptyQueue_fallsBackToNewQuestion() {
        val q1 = question(2, 3)
        val q2 = question(4, 5)
        val state =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.TIME_ATTACK,
                currentQuestion = q1,
            )

        val advanced = state.shiftTimeAttackQuestion(q2)

        assertEquals(q2, advanced.currentQuestion)
        assertTrue(advanced.upcomingQuestions.isEmpty())
        assertEquals(1, advanced.questionIndex)
    }

    @Test
    fun nonTimeAttackModes_keepUpcomingQuestionsEmpty() {
        val sequence = (1..3).map { multiplier -> question(2, multiplier) }

        val practice = GugudanUiState(gameMode = GameMode.STAGE_PRACTICE).withTimeAttackQueue(sequence)
        val randomQuiz = GugudanUiState(gameMode = GameMode.RANDOM_QUIZ).withTimeAttackQueue(sequence)
        val review = GugudanUiState(gameMode = GameMode.TIME_ATTACK, isReviewSession = true).withTimeAttackQueue(sequence)

        assertTrue(practice.upcomingQuestions.isEmpty())
        assertTrue(randomQuiz.upcomingQuestions.isEmpty())
        assertTrue(review.upcomingQuestions.isEmpty())
        assertFalse(practice.isTimeAttackRun)
        assertFalse(randomQuiz.isTimeAttackRun)
        assertFalse(review.isTimeAttackRun)
    }

    @Test
    fun shiftTimeAttackQuestion_onNonTimeAttackMode_keepsUpcomingQuestionsEmpty() {
        val q1 = question(2, 3)
        val q2 = question(4, 5)
        val state =
            GugudanUiState(
                screen = Screen.Play,
                gameMode = GameMode.STAGE_PRACTICE,
                currentQuestion = q1,
                questionIndex = 0,
            )

        val advanced = state.shiftTimeAttackQuestion(q2)

        assertEquals(q2, advanced.currentQuestion)
        assertTrue(advanced.upcomingQuestions.isEmpty())
        assertEquals(1, advanced.questionIndex)
    }
}
