package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.WrongAnswerRules
import me.blog.korn123.gugudan.domain.buildReviewQuestions
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.WrongAnswerSummary
import me.blog.korn123.gugudan.model.startReviewSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WrongAnswerReviewTest {
    private fun summary(
        left: Int,
        right: Int,
        wrongCount: Int = 1,
        lastWrongAt: Long = 1_000L,
    ) = WrongAnswerSummary(
        left = left,
        right = right,
        wrongCount = wrongCount,
        reviewCorrectStreak = 0,
        lastUserAnswer = left * right - 1,
        lastWrongAt = lastWrongAt,
    )

    @Test
    fun buildReviewQuestions_limitsAndDeduplicatesProblems() {
        val wrongAnswers =
            listOf(
                summary(7, 8, wrongCount = 4),
                summary(6, 7, wrongCount = 3),
                summary(7, 8, wrongCount = 2),
                summary(9, 9),
            )

        val questions = buildReviewQuestions(wrongAnswers, limit = 10, random = Random(11))

        assertEquals("중복 제거 후 문제 수", 3, questions.size)
        assertEquals(3, questions.map { it.left to it.right }.toSet().size)
        assertTrue(questions.all { it.answer == it.left * it.right })
    }

    @Test
    fun buildReviewQuestions_capsAtLimit() {
        val wrongAnswers =
            (2..9).flatMap { left ->
                (1..9).map { right -> summary(left, right) }
            }

        val questions = buildReviewQuestions(wrongAnswers, limit = 10, random = Random(3))

        assertEquals(WrongAnswerRules.REVIEW_QUESTION_LIMIT, questions.size)
        assertEquals(10, questions.map { it.left to it.right }.toSet().size)
    }

    @Test
    fun buildReviewQuestions_generatesFourUniqueChoicesIncludingAnswer() {
        val questions =
            buildReviewQuestions(
                wrongAnswers = listOf(summary(7, 8), summary(5, 6)),
                random = Random(21),
            )

        assertEquals(2, questions.size)
        questions.forEach { question ->
            assertEquals(4, question.choices.size)
            assertEquals(4, question.choices.toSet().size)
            assertTrue(question.choices.contains(question.answer))
            assertTrue(question.left in 2..9)
            assertTrue(question.right in 1..9)
        }
    }

    @Test
    fun buildReviewQuestions_generatesRequestedChoiceCountForGridModes() {
        val questions =
            buildReviewQuestions(
                wrongAnswers = listOf(summary(7, 8), summary(5, 6)),
                choiceCount = InputMode.GRID_4X4.questionChoiceCount,
                random = Random(21),
            )

        assertEquals(2, questions.size)
        questions.forEach { question ->
            assertEquals(16, question.choices.size)
            assertEquals(16, question.choices.toSet().size)
            assertEquals(1, question.choices.count { it == question.answer })
        }
    }

    @Test
    fun buildReviewQuestions_returnsEmptyWhenNothingToReview() {
        assertTrue(buildReviewQuestions(emptyList()).isEmpty())
        assertTrue(buildReviewQuestions(listOf(summary(3, 3)), limit = 0).isEmpty())
    }

    @Test
    fun startReviewSession_usesReviewQuestionsAndKeepsInputMode() {
        val questions =
            buildReviewQuestions(
                wrongAnswers = listOf(summary(7, 8), summary(6, 7), summary(9, 4)),
                random = Random(5),
            )
        val state =
            GugudanUiState(
                screen = Screen.WrongAnswers,
                gameMode = GameMode.RANDOM_QUIZ,
                inputMode = InputMode.KEYPAD,
                score = 120,
                combo = 3,
                maxCombo = 5,
                records = emptyList(),
            )

        val review = state.startReviewSession(questions)

        assertEquals(Screen.Play, review.screen)
        assertTrue(review.isReviewSession)
        assertEquals("복습 중에도 사용자가 고른 게임 모드 설정은 유지", GameMode.RANDOM_QUIZ, review.gameMode)
        assertEquals(questions, review.reviewQuestions)
        assertEquals(questions.first(), review.currentQuestion)
        assertEquals(0, review.questionIndex)
        assertEquals(questions.size, review.totalQuestions)
        assertEquals(InputMode.KEYPAD, review.inputMode)
        assertEquals(0, review.score)
        assertEquals(0, review.combo)
        assertNull(review.feedback)
        assertFalse(review.isNewBestScore)
    }

    @Test
    fun startReviewSession_keepsStateWhenThereAreNoQuestions() {
        val state = GugudanUiState(screen = Screen.WrongAnswers)

        val review = state.startReviewSession(emptyList())

        assertEquals(state, review)
    }
}
