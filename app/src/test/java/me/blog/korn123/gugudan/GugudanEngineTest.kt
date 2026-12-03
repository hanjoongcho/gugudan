package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GugudanEngineTest {
    @Test
    fun generateQuestion_usesSelectedTablesAndUniqueChoices() {
        val random = Random(42)
        repeat(50) {
            val question = GugudanEngine.generateQuestion(tables = setOf(3, 7), random = random)
            assertTrue(question.left == 3 || question.left == 7)
            assertTrue(question.right in 1..9)
            assertEquals(4, question.choices.size)
            assertEquals(4, question.choices.toSet().size)
            assertTrue(question.choices.contains(question.answer))
        }
    }

    @Test
    fun calculatePoints_capsComboBonusAtFive() {
        assertEquals(10, GugudanEngine.calculatePoints(1))
        assertEquals(12, GugudanEngine.calculatePoints(2))
        assertEquals(20, GugudanEngine.calculatePoints(6))
        assertEquals(20, GugudanEngine.calculatePoints(10))
    }
}
