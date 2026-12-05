package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.model.EXTENDED_MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.GugudanUiState
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.Screen
import me.blog.korn123.gugudan.model.startPracticeForDan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MultiplicationTableTest {
    @Test
    fun multiplicationRows_returnsNineRowsForEveryDan() {
        for (dan in 2..9) {
            val rows = GugudanEngine.multiplicationRows(dan)
            assertEquals("${dan}단 행 수", 9, rows.size)
            assertEquals((1..9).toList(), rows.map { it.multiplier })
            assertTrue(rows.all { it.dan == dan })
            assertTrue(rows.all { it.answer == dan * it.multiplier })
        }

        val twoDan = GugudanEngine.multiplicationRows(2)
        assertEquals("2 × 1", twoDan.first().expression)
        assertEquals(2, twoDan.first().answer)
        assertEquals("2 × 9", twoDan.last().expression)
        assertEquals(18, twoDan.last().answer)

        val nineDan = GugudanEngine.multiplicationRows(9)
        assertEquals("9 × 9", nineDan.last().expression)
        assertEquals(81, nineDan.last().answer)
    }

    @Test
    fun multiplicationRows_supportsExtendedTables() {
        val tenDan = GugudanEngine.multiplicationRows(10)
        assertEquals("10단 기본 행 수", 9, tenDan.size)
        assertEquals("10 × 9", tenDan.last().expression)
        assertEquals(90, tenDan.last().answer)

        val nineteenDan = GugudanEngine.multiplicationRows(19, EXTENDED_MULTIPLIER_RANGE)
        assertEquals("19단 확장 행 수", 19, nineteenDan.size)
        assertEquals((1..19).toList(), nineteenDan.map { it.multiplier })
        assertEquals("19 × 19", nineteenDan.last().expression)
        assertEquals(361, nineteenDan.last().answer)
    }

    @Test
    fun multiplicationRows_returnsEmptyOutsideTwoToNineteen() {
        assertTrue(GugudanEngine.multiplicationRows(1).isEmpty())
        assertTrue(GugudanEngine.multiplicationRows(20).isEmpty())
    }

    @Test
    fun startPracticeForDan_usesOnlyThatDanAndKeepsInputMode() {
        val question =
            GugudanEngine.generateQuestion(
                tables = setOf(4),
                random = Random(7),
            )
        val state =
            GugudanUiState(
                screen = Screen.Table,
                gameMode = GameMode.RANDOM_QUIZ,
                inputMode = InputMode.KEYPAD,
                selectedTables = (2..9).toSet(),
                tableDan = 7,
                highlightedMultiplier = 5,
                score = 90,
                combo = 4,
                maxCombo = 4,
            )

        val next = state.startPracticeForDan(dan = 4, firstQuestion = question, totalQuestions = 10)

        assertEquals(Screen.Play, next.screen)
        assertEquals(GameMode.STAGE_PRACTICE, next.gameMode)
        assertEquals(InputMode.KEYPAD, next.inputMode)
        assertEquals(setOf(4), next.selectedTables)
        assertEquals(4, next.tableDan)
        assertNull(next.highlightedMultiplier)
        assertEquals(question, next.currentQuestion)
        assertEquals(0, next.questionIndex)
        assertEquals(10, next.totalQuestions)
        assertEquals(0, next.score)
        assertEquals(0, next.combo)
        assertTrue(next.records.isEmpty())
        assertEquals("", next.keypadInput)
        assertNull(next.feedback)
    }
}
