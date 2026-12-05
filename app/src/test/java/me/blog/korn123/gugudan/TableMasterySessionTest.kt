package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.model.AnswerRecord
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.completedPracticeDan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class TableMasterySessionTest {
    private fun questions(count: Int): List<AnswerRecord> {
        val question = GugudanEngine.generateQuestion(tables = setOf(4), random = Random(11))
        return List(count) { AnswerRecord(question = question, selectedAnswer = question.answer) }
    }

    @Test
    fun completedPracticeDan_returnsDanWhenSingleTablePracticeFinished() {
        val state =
            GugudanUiState(
                gameMode = GameMode.STAGE_PRACTICE,
                selectedTables = setOf(4),
                totalQuestions = 10,
                records = questions(10),
            )

        assertEquals(4, state.completedPracticeDan())
    }

    @Test
    fun completedPracticeDan_isNullBeforeAllQuestionsAreAnswered() {
        val state =
            GugudanUiState(
                gameMode = GameMode.STAGE_PRACTICE,
                selectedTables = setOf(4),
                totalQuestions = 10,
                records = questions(9),
            )

        assertNull(state.completedPracticeDan())
    }

    @Test
    fun completedPracticeDan_isNullWhenSeveralTablesAreSelected() {
        val state =
            GugudanUiState(
                gameMode = GameMode.STAGE_PRACTICE,
                selectedTables = setOf(4, 5),
                totalQuestions = 10,
                records = questions(10),
            )

        assertNull(state.completedPracticeDan())
    }

    @Test
    fun completedPracticeDan_isNullForRandomQuizAndTimeAttack() {
        val randomQuiz =
            GugudanUiState(
                gameMode = GameMode.RANDOM_QUIZ,
                selectedTables = setOf(4),
                totalQuestions = 10,
                records = questions(10),
            )
        val timeAttack =
            GugudanUiState(
                gameMode = GameMode.TIME_ATTACK,
                selectedTables = setOf(4),
                totalQuestions = 10,
                records = questions(10),
            )

        assertNull(randomQuiz.completedPracticeDan())
        assertNull(timeAttack.completedPracticeDan())
    }

    @Test
    fun completedPracticeDan_isNullForReviewSession() {
        val state =
            GugudanUiState(
                gameMode = GameMode.STAGE_PRACTICE,
                selectedTables = setOf(4),
                totalQuestions = 10,
                records = questions(10),
                isReviewSession = true,
            )

        assertNull(state.completedPracticeDan())
    }
}
