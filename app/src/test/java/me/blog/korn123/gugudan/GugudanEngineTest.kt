package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.GugudanEngine
import me.blog.korn123.gugudan.model.EXTENDED_MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.EXTENDED_TABLE_RANGE
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.MAX_TABLE_ANSWER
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
    fun generateQuestion_extendedTablesUseTenToNineteenAndThreeDigitAnswers() {
        val random = Random(2024)
        repeat(200) {
            val question =
                GugudanEngine.generateQuestion(
                    tables = EXTENDED_TABLE_RANGE.toSet(),
                    multipliers = EXTENDED_MULTIPLIER_RANGE,
                    random = random,
                )
            assertTrue("확장 범위의 단: ${question.left}", question.left in 10..19)
            assertTrue("확장 범위의 곱하는 수: ${question.right}", question.right in 1..19)
            assertTrue("확장 범위의 정답: ${question.answer}", question.answer in 10..361)
            assertEquals(4, question.choices.size)
            assertEquals(4, question.choices.toSet().size)
            assertTrue(question.choices.contains(question.answer))
            assertTrue(
                "보기는 모두 2~361 범위: ${question.choices}",
                question.choices.all { it in 2..MAX_TABLE_ANSWER },
            )
        }
    }

    @Test
    fun generateChoices_supportsThreeDigitAnswersUpTo361() {
        val random = Random(5)
        val cases =
            listOf(
                19 to 19,
                19 to 1,
                10 to 1,
                13 to 7,
                11 to 17,
            )
        cases.forEach { (left, right) ->
            val answer = left * right
            repeat(20) {
                val choices =
                    GugudanEngine.generateChoices(
                        left = left,
                        right = right,
                        answer = answer,
                        answerBounds = 2..MAX_TABLE_ANSWER,
                        random = random,
                    )
                assertEquals("$left × $right", 4, choices.size)
                assertEquals("$left × $right 보기 중복", 4, choices.toSet().size)
                assertTrue("$left × $right 정답 포함: $choices", choices.contains(answer))
                assertTrue("$left × $right 범위: $choices", choices.all { it in 2..MAX_TABLE_ANSWER })
            }
        }
        assertEquals(361, MAX_TABLE_ANSWER)
    }

    @Test
    fun generateChoices_keepsChoiceCountNearAnswerBounds() {
        val random = Random(9)
        val choices =
            GugudanEngine.generateChoices(
                left = 2,
                right = 1,
                answer = 2,
                answerBounds = 2..81,
                random = random,
            )
        assertEquals(4, choices.size)
        assertEquals(4, choices.toSet().size)
        assertTrue(choices.contains(2))
        assertTrue(choices.all { it in 2..81 })
    }

    @Test
    fun calculatePoints_capsComboBonusAtFive() {
        assertEquals(10, GugudanEngine.calculatePoints(1))
        assertEquals(12, GugudanEngine.calculatePoints(2))
        assertEquals(20, GugudanEngine.calculatePoints(6))
        assertEquals(20, GugudanEngine.calculatePoints(10))
    }

    @Test
    fun generateQuestion_gridModesProduceExactChoiceCountWithOneAnswerAndNoDuplicates() {
        val random = Random(77)
        val cases =
            listOf(
                InputMode.MULTIPLE_CHOICE to 4,
                InputMode.GRID_3X3 to 9,
                InputMode.GRID_4X4 to 16,
            )
        cases.forEach { (mode, expectedCount) ->
            repeat(50) {
                val question =
                    GugudanEngine.generateQuestion(
                        tables = setOf(3, 7),
                        choiceCount = mode.questionChoiceCount,
                        random = random,
                    )
                assertEquals("$mode 보기 수", expectedCount, question.choices.size)
                assertEquals("$mode 보기 중복: ${question.choices}", expectedCount, question.choices.toSet().size)
                assertEquals("$mode 정답은 보기에 1개: ${question.choices}", 1, question.choices.count { it == question.answer })
                assertTrue("$mode 보기는 양의 정수: ${question.choices}", question.choices.all { it >= 1 })
            }
        }
    }

    @Test
    fun generateQuestion_extendedTablesFillSixteenUniqueChoicesUpTo361() {
        val random = Random(2025)
        repeat(200) {
            val question =
                GugudanEngine.generateQuestion(
                    tables = EXTENDED_TABLE_RANGE.toSet(),
                    multipliers = EXTENDED_MULTIPLIER_RANGE,
                    choiceCount = InputMode.GRID_4X4.questionChoiceCount,
                    random = random,
                )
            assertEquals(16, question.choices.size)
            assertEquals("보기 중복: ${question.choices}", 16, question.choices.toSet().size)
            assertEquals(1, question.choices.count { it == question.answer })
            assertTrue(question.choices.all { it in 2..MAX_TABLE_ANSWER })
        }
    }

    @Test
    fun generateQuestion_singleTableFourByFourStillProducesSixteenUniqueChoices() {
        val random = Random(99)
        repeat(50) {
            val question =
                GugudanEngine.generateQuestion(
                    tables = setOf(2),
                    choiceCount = InputMode.GRID_4X4.questionChoiceCount,
                    random = random,
                )
            assertEquals(16, question.choices.size)
            assertEquals("보기 중복: ${question.choices}", 16, question.choices.toSet().size)
            assertEquals(1, question.choices.count { it == question.answer })
            assertTrue(question.choices.all { it >= 1 })
        }
    }

    @Test
    fun generateChoices_fallsBackToNearbyPositiveIntegersWhenBoundsAreNarrow() {
        val choices =
            GugudanEngine.generateChoices(
                left = 2,
                right = 1,
                answer = 2,
                answerBounds = 2..4,
                choiceCount = 9,
                random = Random(6),
            )

        assertEquals(9, choices.size)
        assertEquals(9, choices.toSet().size)
        assertEquals(1, choices.count { it == 2 })
        assertTrue(choices.all { it >= 1 })
    }

    @Test
    fun generateQuestionQueue_returnsRequestedCountWithoutConsecutiveDuplicates() {
        val random = Random(2026)
        repeat(30) {
            val queue =
                GugudanEngine.generateQuestionQueue(
                    count = 3,
                    tables = (2..9).toSet(),
                    choiceCount = InputMode.GRID_4X4.questionChoiceCount,
                    random = random,
                )
            assertEquals(3, queue.size)
            queue.forEach { question ->
                assertEquals(16, question.choices.size)
                assertTrue(question.choices.contains(question.answer))
            }
            queue.zipWithNext().forEach { (previous, next) ->
                assertTrue(
                    "연속 중복 문제: ${previous.left}×${previous.right}",
                    previous.left != next.left || previous.right != next.right,
                )
            }
        }
    }

    @Test
    fun generateQuestionQueue_startsWithPreviousQuestionGuard() {
        val random = Random(7)
        val previous = GugudanEngine.generateQuestion(tables = setOf(3), multipliers = 1..9, random = random)
        val next =
            GugudanEngine.generateQuestionQueue(
                count = 1,
                tables = setOf(3),
                multipliers = 1..9,
                previous = previous,
                random = random,
            ).single()

        assertTrue(previous.left != next.left || previous.right != next.right)
        assertEquals(0, GugudanEngine.generateQuestionQueue(count = 0, tables = setOf(3)).size)
    }
}
