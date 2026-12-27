package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.ALL_TABLE_RANGE
import me.blog.korn123.gugudan.model.DEFAULT_CHOICE_COUNT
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
        choiceCount: Int = DEFAULT_CHOICE_COUNT,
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
        val baseUpper = maxOf(answer, validTables.max() * validMultipliers.last)
        // 보기가 많은 그리드(3×3·4×4)는 오답을 고를 범위가 좁지 않도록 정답 위쪽에 여유를 둡니다.
        // 4지선다(기본 4개)는 기존 범위를 그대로 유지합니다.
        val answerUpper =
            if (choiceCount > DEFAULT_CHOICE_COUNT) {
                minOf(MAX_TABLE_ANSWER, maxOf(baseUpper, answer + choiceCount * 3))
            } else {
                baseUpper
            }
        val choices =
            generateChoices(
                left = left,
                right = right,
                answer = answer,
                answerBounds = 2..answerUpper,
                choiceCount = choiceCount,
                random = random,
            )
        return Question(left = left, right = right, choices = choices)
    }

    /**
     * 문제 [count]개를 이어서 만듭니다. 두 번째 문제부터는 바로 앞 문제를 [previous]로 넘겨
     * `(a, b)`가 연속으로 같은 문제가 나오지 않도록 [generateQuestion]의 기존 규칙을 그대로 지킵니다.
     * 60초 타임어택의 현재 문제 + 다음 미리보기 큐를 한 번에 만들 때 씁니다.
     */
    fun generateQuestionQueue(
        count: Int,
        tables: Set<Int>,
        multipliers: IntRange = MULTIPLIER_RANGE,
        previous: Question? = null,
        choiceCount: Int = DEFAULT_CHOICE_COUNT,
        random: Random = Random.Default,
    ): List<Question> {
        if (count <= 0) return emptyList()
        val questions = ArrayList<Question>(count)
        var lastQuestion = previous
        repeat(count) {
            val nextQuestion =
                generateQuestion(
                    tables = tables,
                    multipliers = multipliers,
                    previous = lastQuestion,
                    choiceCount = choiceCount,
                    random = random,
                )
            questions.add(nextQuestion)
            lastQuestion = nextQuestion
        }
        return questions
    }

    /**
     * 정답을 포함한 서로 다른 보기 [choiceCount]개를 만듭니다.
     *
     * 오답 보기는 이웃한 곱(`left × (right ± 1)`, `(left ± 1) × right`)과 정답의
     * 일·십의 자리를 흔든 값(±1, ±2, ±10)에서 뽑으므로, 2~9단뿐 아니라
     * 10~19단(정답 최대 `19 × 19 = 361`)에서도 계산해 봐야 고를 수 있는 보기가 됩니다.
     * [answerBounds]는 답으로 인정하는 숫자 범위이며, 보기는 가능한 한 이 범위 안에서
     * 중복 없이 채웁니다. 범위가 보기 수보다 좁은 극단적인 경우에는 범위 밖의 가까운
     * 양의 정수로 채워서 항상 [choiceCount]개가 나오게 합니다.
     */
    fun generateChoices(
        left: Int,
        right: Int,
        answer: Int,
        answerBounds: IntRange = 2..MAX_TABLE_ANSWER,
        choiceCount: Int = DEFAULT_CHOICE_COUNT,
        random: Random = Random.Default,
    ): List<Int> {
        val neededWrong = (choiceCount - 1).coerceAtLeast(1)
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
            if (candidates.size >= neededWrong) break
            candidates.add(candidate)
        }

        // 후보가 모자라면(범위 경계의 문제) 정답에서 가까운 값부터 채웁니다.
        var distance = 1
        while (candidates.size < neededWrong && distance <= answerBounds.last - answerBounds.first) {
            for (candidate in intArrayOf(answer - distance, answer + distance)) {
                if (candidates.size >= neededWrong) break
                if (candidate in answerBounds && candidate != answer) candidates.add(candidate)
            }
            distance++
        }

        // 보기 범위가 보기 수보다 좁은 극단적인 경우에는 가까운 양의 정수로 채웁니다.
        var fallbackDistance = 1
        while (candidates.size < neededWrong) {
            for (candidate in intArrayOf(answer - fallbackDistance, answer + fallbackDistance)) {
                if (candidates.size >= neededWrong) break
                if (candidate >= 1 && candidate != answer) candidates.add(candidate)
            }
            fallbackDistance++
        }

        return (candidates + answer).shuffled(random)
    }

    fun calculatePoints(nextCombo: Int): Int {
        val base = 10
        val comboBonus = ((nextCombo - 1).coerceAtLeast(0).coerceAtMost(5)) * 2
        return base + comboBonus
    }
}
