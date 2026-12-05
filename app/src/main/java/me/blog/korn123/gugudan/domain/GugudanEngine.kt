package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.ALL_TABLE_RANGE
import me.blog.korn123.gugudan.model.MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.MAX_TABLE_ANSWER
import me.blog.korn123.gugudan.model.MultiplicationRow
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.QUIZ_QUESTION_COUNT
import kotlin.random.Random

object GugudanEngine {
    const val DEFAULT_QUIZ_COUNT = QUIZ_QUESTION_COUNT
    const val TIME_ATTACK_SECONDS = 60

    /**
     * 2~19단 학습표에 표시할 `N × 1` ~ `N × (마지막 곱하는 수)` 행을 만듭니다.
     *
     * 기본 범위(2~9단)는 ×1~×9, 확장 범위(10~19단)는 ×1~×19까지 표시합니다.
     */
    fun multiplicationRows(
        dan: Int,
        multipliers: IntRange = MULTIPLIER_RANGE,
    ): List<MultiplicationRow> {
        if (dan !in ALL_TABLE_RANGE) return emptyList()
        return multipliers.map { multiplier ->
            MultiplicationRow(dan = dan, multiplier = multiplier)
        }
    }

    fun generateQuestion(
        tables: Set<Int>,
        multipliers: IntRange = MULTIPLIER_RANGE,
        previous: Question? = null,
        random: Random = Random.Default,
    ): Question {
        val validTables = tables.filter { it in ALL_TABLE_RANGE }.ifEmpty { (2..9).toList() }
        val validMultipliers = multipliers.takeIf { !it.isEmpty() } ?: MULTIPLIER_RANGE
        var left = validTables[random.nextInt(validTables.size)]
        var right = random.nextInt(validMultipliers.first, validMultipliers.last + 1)

        if (previous != null && (validTables.size > 1 || validMultipliers.count() > 1)) {
            var attempts = 0
            while (left == previous.left && right == previous.right && attempts < 10) {
                left = validTables[random.nextInt(validTables.size)]
                right = random.nextInt(validMultipliers.first, validMultipliers.last + 1)
                attempts++
            }
        }

        val answer = left * right
        val choices =
            generateChoices(
                left = left,
                right = right,
                answer = answer,
                answerBounds = 2..maxOf(answer, validTables.max() * validMultipliers.last),
                random = random,
            )
        return Question(left = left, right = right, choices = choices)
    }

    /**
     * 정답을 포함한 서로 다른 보기 4개를 만듭니다.
     *
     * 오답 보기는 이웃한 곱(`left × (right ± 1)`, `(left ± 1) × right`)과 정답의
     * 일·십의 자리를 흔든 값(±1, ±2, ±10)에서 뽑으므로, 2~9단뿐 아니라
     * 10~19단(정답 최대 `19 × 19 = 361`)에서도 계산해 봐야 고를 수 있는 보기가 됩니다.
     * [answerBounds]는 답으로 인정하는 숫자 범위이며, 모든 보기는 이 범위 안에 있습니다.
     */
    fun generateChoices(
        left: Int,
        right: Int,
        answer: Int,
        answerBounds: IntRange = 2..MAX_TABLE_ANSWER,
        random: Random = Random.Default,
    ): List<Int> {
        val candidates = linkedSetOf<Int>()

        val plausiblePool =
            buildList {
                if (right > 1) add(left * (right - 1))
                add(left * (right + 1))
                if (left > 2) add((left - 1) * right)
                add((left + 1) * right)
                add(answer + 1)
                add(answer - 1)
                add(answer + 2)
                add(answer - 2)
                add(answer + 10)
                if (answer > 10) add(answer - 10)
            }.filter { it in answerBounds && it != answer }
                .shuffled(random)

        for (candidate in plausiblePool) {
            if (candidates.size >= 3) break
            candidates.add(candidate)
        }

        // 후보가 모자라면(범위 경계의 문제) 정답에서 가까운 값부터 채웁니다.
        var distance = 3
        while (candidates.size < 3 && distance <= answerBounds.last - answerBounds.first) {
            for (candidate in intArrayOf(answer - distance, answer + distance)) {
                if (candidates.size >= 3) break
                if (candidate in answerBounds && candidate != answer) candidates.add(candidate)
            }
            distance++
        }

        return (candidates + answer).shuffled(random)
    }

    fun calculatePoints(nextCombo: Int): Int {
        val base = 10
        val comboBonus = ((nextCombo - 1).coerceAtLeast(0).coerceAtMost(5)) * 2
        return base + comboBonus
    }
}
