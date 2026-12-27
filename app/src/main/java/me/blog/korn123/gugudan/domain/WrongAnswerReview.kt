package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.DEFAULT_CHOICE_COUNT
import me.blog.korn123.gugudan.model.Question
import me.blog.korn123.gugudan.model.TableScope
import me.blog.korn123.gugudan.model.WrongAnswerSummary
import kotlin.random.Random

/** 오답 노트·복습 규칙에 쓰는 공통 상수입니다. */
object WrongAnswerRules {
    /** 한 번의 오답 집중 연습에서 낼 수 있는 최대 문제 수. */
    const val REVIEW_QUESTION_LIMIT = 10

    /** 복습에서 연속으로 이만큼 맞히면 오답 노트에서 해제합니다. */
    const val REVIEW_CORRECT_STREAK_TO_RELEASE = 1
}

/**
 * 활성 오답 목록에서 복습 문제를 만듭니다.
 *
 * 같은 문제가 중복 출제되지 않도록 하고, 매번 순서를 섞어
 * 지난 연습과 다른 흐름으로 풀 수 있게 합니다.
 */
fun buildReviewQuestions(
    wrongAnswers: List<WrongAnswerSummary>,
    limit: Int = WrongAnswerRules.REVIEW_QUESTION_LIMIT,
    choiceCount: Int = DEFAULT_CHOICE_COUNT,
    random: Random = Random.Default,
): List<Question> {
    if (limit <= 0) return emptyList()
    return wrongAnswers
        .distinctBy { it.left to it.right }
        .shuffled(random)
        .take(limit)
        .map { wrongAnswer ->
            val answer = wrongAnswer.left * wrongAnswer.right
            val scopeMax = TableScope.ofTable(wrongAnswer.left).maxAnswer
            val baseUpper = maxOf(answer, scopeMax)
            val upper =
                if (choiceCount > DEFAULT_CHOICE_COUNT) {
                    minOf(scopeMax, maxOf(baseUpper, answer + choiceCount * 3))
                } else {
                    baseUpper
                }
            Question(
                left = wrongAnswer.left,
                right = wrongAnswer.right,
                choices = GugudanEngine.generateChoices(
                    left = wrongAnswer.left,
                    right = wrongAnswer.right,
                    answer = answer,
                    answerBounds = 2..upper,
                    choiceCount = choiceCount,
                    random = random,
                ),
            )
        }
}
