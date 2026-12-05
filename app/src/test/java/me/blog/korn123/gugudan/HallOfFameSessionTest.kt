package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.model.AnswerRecord
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.HallOfFameEntry
import me.blog.korn123.gugudan.model.HallOfFameSubmission
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.TableScope
import me.blog.korn123.gugudan.model.startPracticeForDan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 결과 화면의 명예의 전당 등록 가능 조건과 정확도 계산을 확인합니다. */
class HallOfFameSessionTest {
    private val question = Question(left = 7, right = 8, choices = listOf(54, 55, 56, 57))

    private fun resultState(
        score: Int = 120,
        correct: Int = 3,
        total: Int = 4,
        isReviewSession: Boolean = false,
        submission: HallOfFameSubmission? = null,
    ) = GugudanUiState(
        screen = Screen.Result,
        gameMode = GameMode.TIME_ATTACK,
        isReviewSession = isReviewSession,
        score = score,
        records =
            (1..total).map { index ->
                AnswerRecord(
                    question = question,
                    selectedAnswer = if (index <= correct) question.answer else question.answer + 10,
                )
            },
        hallOfFameSubmission = submission,
    )

    @Test
    fun accuracyPercent_roundsDownCorrectOverAnswered() {
        assertEquals(75, resultState(correct = 3, total = 4).accuracyPercent)
        assertEquals(100, resultState(correct = 5, total = 5).accuracyPercent)
        assertEquals(0, resultState(correct = 0, total = 3).accuracyPercent)
        assertEquals(0, GugudanUiState().accuracyPercent)
    }

    @Test
    fun canRegister_isTrueOnlyForScoredTimeAttackResult() {
        assertTrue(resultState().canRegisterHallOfFame)
        assertFalse(resultState(score = 0).canRegisterHallOfFame)
        assertFalse(resultState(isReviewSession = true).canRegisterHallOfFame)
        assertFalse(resultState().copy(screen = Screen.Play).canRegisterHallOfFame)
        assertFalse(resultState().copy(gameMode = GameMode.RANDOM_QUIZ).canRegisterHallOfFame)
    }

    @Test
    fun canRegister_isFalseAfterSubmission() {
        val submission =
            HallOfFameSubmission(
                entry =
                    HallOfFameEntry(
                        nickname = "은솔",
                        score = 120,
                        accuracy = 75,
                        maxCombo = 6,
                        achievedAt = 1_000L,
                        tableScope = TableScope.BASIC,
                        inputMode = InputMode.MULTIPLE_CHOICE,
                    ),
                rank = 3,
            )

        assertFalse(resultState(submission = submission).canRegisterHallOfFame)
        assertEquals(3, submission.rank)
    }

    @Test
    fun startPracticeForDan_clearsPreviousSubmission() {
        val submitted = resultState(submission = HallOfFameSubmission(entry = entry(), rank = 1))

        val next = submitted.startPracticeForDan(dan = 3, firstQuestion = question, totalQuestions = 10)

        assertNull(next.hallOfFameSubmission)
        assertFalse(next.isRegisteringHallOfFame)
    }

    private fun entry() =
        HallOfFameEntry(
            nickname = "은빈",
            score = 90,
            accuracy = 80,
            maxCombo = 4,
            achievedAt = 2_000L,
            tableScope = TableScope.EXTENDED,
            inputMode = InputMode.KEYPAD,
        )
}
