package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.model.AnswerRecord
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.KEYPAD_MAX_DIGITS
import me.blog.korn123.gugudan.model.TableScope
import me.blog.korn123.gugudan.model.appendKeypadDigit
import me.blog.korn123.gugudan.model.completedPracticeDan
import me.blog.korn123.gugudan.model.keypadAnswerValue
import me.blog.korn123.gugudan.model.removeKeypadDigit
import me.blog.korn123.gugudan.model.startPracticeForDan
import me.blog.korn123.gugudan.model.withTableScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TableScopeTest {
    @Test
    fun defaultStateStartsOnBasicRange() {
        val state = GugudanUiState()

        assertEquals(TableScope.BASIC, state.tableScope)
        assertEquals((2..9).toSet(), state.selectedTables)
        assertEquals(2, state.tableDan)
        assertTrue(state.tracksTableMastery)
    }

    @Test
    fun withTableScope_extendedSelectsTenToNineteenAndMovesTableDan() {
        val state = GugudanUiState(tableDan = 4, highlightedMultiplier = 3)

        val next = state.withTableScope(TableScope.EXTENDED)

        assertEquals(TableScope.EXTENDED, next.tableScope)
        assertEquals((10..19).toSet(), next.selectedTables)
        assertEquals(10, next.tableDan)
        assertNull(next.highlightedMultiplier)
        assertTrue(!next.tracksTableMastery)
    }

    @Test
    fun withTableScope_backToBasicRestoresTwoToNine() {
        val extended = GugudanUiState().withTableScope(TableScope.EXTENDED)

        val next = extended.withTableScope(TableScope.BASIC)

        assertEquals(TableScope.BASIC, next.tableScope)
        assertEquals((2..9).toSet(), next.selectedTables)
        assertEquals(2, next.tableDan)
        assertTrue(next.tracksTableMastery)
    }

    @Test
    fun withTableScope_keepsTableDanThatBelongsToTheNewRange() {
        val state = GugudanUiState(tableDan = 10)

        val next = state.withTableScope(TableScope.EXTENDED)

        assertEquals(10, next.tableDan)
    }

    @Test
    fun startPracticeForDan_keepsExtendedDanInsideExtendedRange() {
        val question = GugudanEngine.generateQuestion(tables = setOf(15), random = Random(3))
        val state = GugudanUiState().withTableScope(TableScope.EXTENDED)

        val next = state.startPracticeForDan(dan = 15, firstQuestion = question, totalQuestions = 10)

        assertEquals(setOf(15), next.selectedTables)
        assertEquals(15, next.tableDan)
        assertEquals(TableScope.EXTENDED, next.tableScope)
    }

    @Test
    fun completedPracticeDan_isNullForExtendedRangePractice() {
        val question = GugudanEngine.generateQuestion(tables = setOf(15), random = Random(4))
        val state =
            GugudanUiState()
                .withTableScope(TableScope.EXTENDED)
                .copy(
                    gameMode = GameMode.STAGE_PRACTICE,
                    selectedTables = setOf(15),
                    totalQuestions = 10,
                    records = List(10) { AnswerRecord(question = question, selectedAnswer = question.answer) },
                )

        assertNull("10~19단 연습은 2~9단 별점에 반영하지 않습니다", state.completedPracticeDan())
    }
}

class KeypadInputTest {
    @Test
    fun appendKeypadDigit_acceptsThreeDigitsUpTo361() {
        val state =
            GugudanUiState()
                .appendKeypadDigit(3)
                .appendKeypadDigit(6)
                .appendKeypadDigit(1)

        assertEquals("361", state.keypadInput)
        assertEquals(361, state.keypadAnswerValue())
        assertEquals(3, KEYPAD_MAX_DIGITS)
    }

    @Test
    fun appendKeypadDigit_ignoresDigitsBeyondTheLimit() {
        val state =
            GugudanUiState()
                .appendKeypadDigit(1)
                .appendKeypadDigit(2)
                .appendKeypadDigit(3)
                .appendKeypadDigit(4)

        assertEquals("123", state.keypadInput)
    }

    @Test
    fun appendKeypadDigit_ignoresLeadingZero() {
        val state = GugudanUiState().appendKeypadDigit(0)

        assertEquals("", state.keypadInput)

        val afterValue = state.appendKeypadDigit(1).appendKeypadDigit(0)

        assertEquals("10", afterValue.keypadInput)
    }

    @Test
    fun appendKeypadDigit_ignoresNonDigitValues() {
        val state = GugudanUiState().appendKeypadDigit(12)

        assertEquals("", state.keypadInput)
    }

    @Test
    fun removeKeypadDigit_dropsTheLastDigit() {
        val state =
            GugudanUiState()
                .appendKeypadDigit(1)
                .appendKeypadDigit(7)
                .appendKeypadDigit(1)

        assertEquals("17", state.removeKeypadDigit().keypadInput)
        assertEquals("", GugudanUiState().removeKeypadDigit().keypadInput)
    }

    @Test
    fun keypadAnswerValue_isNullWhenNothingIsTyped() {
        assertNull(GugudanUiState().keypadAnswerValue())
    }
}
