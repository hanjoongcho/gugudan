package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.MultiplicationRow
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.TABLE_RANGE
import kotlin.random.Random

object GugudanEngine {
    const val DEFAULT_QUIZ_COUNT = 10
    const val TIME_ATTACK_SECONDS = 60

    /** 2~9단 학습표에 표시할 `N × 1` ~ `N × 9` 행을 만듭니다. */
    fun multiplicationRows(dan: Int): List<MultiplicationRow> {
        if (dan !in TABLE_RANGE) return emptyList()
        return MULTIPLIER_RANGE.map { multiplier ->
            MultiplicationRow(dan = dan, multiplier = multiplier)
        }
    }

    fun generateQuestion(
        tables: Set<Int>,
        previous: Question? = null,
        random: Random = Random.Default,
    ): Question {
        val validTables = tables.filter { it in 2..9 }.ifEmpty { (2..9).toList() }
        var left = validTables[random.nextInt(validTables.size)]
        var right = random.nextInt(1, 10)

        if (previous != null && (validTables.size > 1 || 9 > 1)) {
            var attempts = 0
            while (left == previous.left && right == previous.right && attempts < 10) {
                left = validTables[random.nextInt(validTables.size)]
                right = random.nextInt(1, 10)
                attempts++
            }
        }

        val answer = left * right
        val choices = generateChoices(left = left, right = right, answer = answer, random = random)
        return Question(left = left, right = right, choices = choices)
    }

    fun generateChoices(
        left: Int,
        right: Int,
        answer: Int,
        random: Random = Random.Default,
    ): List<Int> {
        val candidates = linkedSetOf<Int>()

        val plausiblePool =
            buildList {
                if (right > 1) add(left * (right - 1))
                if (right < 9) add(left * (right + 1))
                if (left > 2) add((left - 1) * right)
                if (left < 9) add((left + 1) * right)
                add(answer + 1)
                add(answer - 1)
                add(answer + 2)
                add(answer - 2)
                add(answer + 10)
                if (answer > 10) add(answer - 10)
            }.filter { it in 2..81 && it != answer }
                .shuffled(random)

        for (candidate in plausiblePool) {
            if (candidates.size >= 3) break
            candidates.add(candidate)
        }

        while (candidates.size < 3) {
            val fallback = random.nextInt(2, 82)
            if (fallback != answer) {
                candidates.add(fallback)
            }
        }

        return (candidates + answer).shuffled(random)
    }

    fun calculatePoints(nextCombo: Int): Int {
        val base = 10
        val comboBonus = ((nextCombo - 1).coerceAtLeast(0).coerceAtMost(5)) * 2
        return base + comboBonus
    }
}
