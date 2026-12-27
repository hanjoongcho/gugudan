package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.ALL_TABLE_RANGE
import me.blog.korn123.gugudan.model.MULTIPLIER_RANGE
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.TIME_ATTACK_UPCOMING_COUNT
import me.blog.korn123.gugudan.model.TimeAttackBoard
import kotlin.random.Random

/**
 * 60초 타임어택 보기 그리드 모드(2×2·3×3·4×4) 전용 '열린 보드 유지 · 1칸 교체 + 보드 기반 출제' 규칙입니다.
 *
 * - 시작할 때 `tables × multipliers` 범위의 서로 다른 곱 [choiceCount]개로 보드를 한 번 채우고,
 *   현재 문제 + 미리보기 2문제(총 3문제)의 정답이 모두 보드 안의 **서로 다른 값**이 되게 뽑습니다.
 * - 한 턴 진행할 때(정답·오답 모두) 현재 문제의 정답 카드가 있던 **1칸만** 보드에 없는 새 곱으로 바꾸고
 *   (나머지 칸은 값·위치 그대로), 큐를 FIFO로 당긴 뒤 새 문제를 보충합니다.
 * - 미리보기 2문제의 정답은 3문제가 서로 다른 값이므로 방금 바꾼 1칸과 겹치지 않아 보드에서 사라지지 않습니다.
 * - 보드 크기 [choiceCount]보다 고유 곱이 많지 않거나([choiceCount] + 1개 미만) 바꿀 새 곱이 없으면
 *   `null`을 돌려주고, 호출부는 기존 전체 셔플 방식으로 안전 폴백합니다.
 */
object TimeAttackBoardEngine {
    /** 보드가 유지되려면 보드 [choiceCount]칸 + 교체용 새 곱 1개 이상이 필요합니다. */
    private fun canMaintainBoard(
        choiceCount: Int,
        productCount: Int,
    ): Boolean = choiceCount >= 2 && productCount >= choiceCount + 1

    /**
     * 60초 타임어택 보기 그리드 판을 시작합니다.
     *
     * 보드 [choiceCount]칸(서로 다른 곱)과 문제 3개(현재 + 미리보기 2개, 정답은 모두 보드 안의 서로 다른 값)를
     * 돌려줍니다. 보드를 유지할 수 없는 좁은 범위면 `null`을 돌려줍니다.
     */
    fun start(
        choiceCount: Int,
        tables: Set<Int>,
        multipliers: IntRange = MULTIPLIER_RANGE,
        random: Random = Random.Default,
    ): TimeAttackBoard? {
        val productTable = buildProductTable(tables, multipliers)
        if (!canMaintainBoard(choiceCount, productTable.size)) return null

        val board = productTable.keys.shuffled(random).take(choiceCount)
        val queueSize = 1 + TIME_ATTACK_UPCOMING_COUNT
        val answers = board.shuffled(random).take(queueSize)
        if (answers.size < queueSize) return null

        val questions = ArrayList<Question>(queueSize)
        var previous: Question? = null
        for (answer in answers) {
            val question =
                questionForAnswer(
                    answer = answer,
                    pairs = productTable.getValue(answer),
                    board = board,
                    previous = previous,
                    random = random,
                )
            questions.add(question)
            previous = question
        }
        return TimeAttackBoard(choices = board, questions = questions)
    }

    /**
     * 현재 문제([current])와 미리보기 큐([upcoming])를 기준으로 다음 한 턴을 만듭니다.
     *
     * 정답을 맞혔든 틀렸든 보드에서 바뀌는 칸은 **현재 문제의 정답 카드가 있던 1칸**입니다.
     * 그 칸을 보드에 없는 새 곱으로 바꾼 새 보드와, 큐 뒤에 보충할 새 문제 1개를 돌려줍니다.
     * 새 문제의 정답은 교체 후 보드 값 중 남아 있는 현재·미리보기 정답과 겹치지 않는 값에서 고릅니다.
     * 보드가 깨졌거나 바꿀 새 곱이 없으면 `null`을 돌려줍니다.
     */
    fun advance(
        board: List<Int>,
        current: Question,
        upcoming: List<Question>,
        tables: Set<Int>,
        multipliers: IntRange = MULTIPLIER_RANGE,
        random: Random = Random.Default,
    ): TimeAttackBoard? {
        if (board.isEmpty() || board.toSet().size != board.size) return null
        val replacedIndex = board.indexOf(current.answer)
        if (replacedIndex < 0) return null

        val productTable = buildProductTable(tables, multipliers)
        val boardSet = board.toSet()
        val replacementCandidates = productTable.keys.filterNot { it in boardSet }
        if (replacementCandidates.isEmpty()) return null

        val newProduct = replacementCandidates[random.nextInt(replacementCandidates.size)]
        val newBoard = board.toMutableList().also { it[replacedIndex] = newProduct }

        // 미리보기 큐의 문제들은 다음 턴에도 보드에 남아 있어야 합니다.
        val retainedAnswers = upcoming.take(TIME_ATTACK_UPCOMING_COUNT).map { it.answer }.toSet()
        val eligibleAnswers = newBoard.filterNot { it in retainedAnswers }
        if (eligibleAnswers.isEmpty()) return null

        val newAnswer = eligibleAnswers[random.nextInt(eligibleAnswers.size)]
        val previousForNew = upcoming.lastOrNull() ?: current
        val newQuestion =
            questionForAnswer(
                answer = newAnswer,
                pairs = productTable.getValue(newAnswer),
                board = newBoard,
                previous = previousForNew,
                random = random,
            )
        return TimeAttackBoard(choices = newBoard, questions = listOf(newQuestion))
    }

    /** [tables] × [multipliers] 범위에서 나오는 고유 곱마다 그 곱을 만드는 `(left, right)` 쌍 목록입니다. */
    private fun buildProductTable(
        tables: Set<Int>,
        multipliers: IntRange,
    ): Map<Int, List<Pair<Int, Int>>> {
        val validTables = tables.filter { it in ALL_TABLE_RANGE }.ifEmpty { (2..9).toList() }
        val validMultipliers = multipliers.takeIf { !it.isEmpty() } ?: MULTIPLIER_RANGE
        val productTable = LinkedHashMap<Int, MutableList<Pair<Int, Int>>>()
        for (left in validTables) {
            for (right in validMultipliers) {
                productTable.getOrPut(left * right) { mutableListOf() }.add(left to right)
            }
        }
        return productTable
    }

    /**
     * 정답이 [answer]인 문제를 [pairs] 중 하나로 만듭니다. 직전 문제 [previous]와 같은 `(a, b)`는 피하고,
     * 문제의 [Question.choices]에는 그 문제가 나오는 시점의 보드([board])를 그대로 담습니다.
     */
    private fun questionForAnswer(
        answer: Int,
        pairs: List<Pair<Int, Int>>,
        board: List<Int>,
        previous: Question?,
        random: Random,
    ): Question {
        val candidates =
            pairs
                .filterNot { previous != null && it.first == previous.left && it.second == previous.right }
                .ifEmpty { pairs }
        val (left, right) = candidates[random.nextInt(candidates.size)]
        return Question(left = left, right = right, choices = board)
    }
}
