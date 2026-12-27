package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.model.DEFAULT_CHOICE_COUNT
import me.blog.korn123.gugudan.model.InputMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputModeTest {
    @Test
    fun gridModes_describeChoiceCountAndGridShape() {
        assertEquals(4, InputMode.MULTIPLE_CHOICE.choiceCount)
        assertEquals(2, InputMode.MULTIPLE_CHOICE.columns)
        assertEquals(2, InputMode.MULTIPLE_CHOICE.rows)

        assertEquals(9, InputMode.GRID_3X3.choiceCount)
        assertEquals(3, InputMode.GRID_3X3.columns)
        assertEquals(3, InputMode.GRID_3X3.rows)

        assertEquals(16, InputMode.GRID_4X4.choiceCount)
        assertEquals(4, InputMode.GRID_4X4.columns)
        assertEquals(4, InputMode.GRID_4X4.rows)

        assertTrue(InputMode.MULTIPLE_CHOICE.isChoiceGrid)
        assertTrue(InputMode.GRID_3X3.isChoiceGrid)
        assertTrue(InputMode.GRID_4X4.isChoiceGrid)
    }

    @Test
    fun keypad_hasNoGridAndKeepsDefaultChoiceCountForQuestions() {
        assertEquals(0, InputMode.KEYPAD.choiceCount)
        assertEquals(0, InputMode.KEYPAD.columns)
        assertEquals(0, InputMode.KEYPAD.rows)
        assertFalse(InputMode.KEYPAD.isChoiceGrid)
        assertEquals(DEFAULT_CHOICE_COUNT, InputMode.KEYPAD.questionChoiceCount)
    }

    @Test
    fun storedNames_keepExistingMultipleChoiceAndKeypadValues() {
        // 기존 Room row(hall_of_fame_entries·speed_ranking_entries)의 input_mode 문자열과 호환됩니다.
        assertEquals("MULTIPLE_CHOICE", InputMode.MULTIPLE_CHOICE.name)
        assertEquals("KEYPAD", InputMode.KEYPAD.name)
        assertEquals(InputMode.MULTIPLE_CHOICE, InputMode.valueOf("MULTIPLE_CHOICE"))
        assertEquals(InputMode.KEYPAD, InputMode.valueOf("KEYPAD"))
        assertEquals(InputMode.GRID_3X3, InputMode.valueOf("GRID_3X3"))
        assertEquals(InputMode.GRID_4X4, InputMode.valueOf("GRID_4X4"))
        assertEquals(InputMode.GRID_3X3, InputMode.entries[1])
    }

    @Test
    fun selectorShowsFourModesInGridOrderThenKeypad() {
        assertEquals(
            listOf(
                InputMode.MULTIPLE_CHOICE,
                InputMode.GRID_3X3,
                InputMode.GRID_4X4,
                InputMode.KEYPAD,
            ),
            InputMode.entries,
        )
    }
}
