package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.TABLE_RANGE
import me.blog.korn123.gugudan.model.TableMastery
import me.blog.korn123.gugudan.model.TableMasteryUpdate

/**
 * 단별 정복 별점 규칙입니다.
 *
 * 단별 연습 10문제를 끝까지 풀면 정확도에 따라 그 단의 별을 받습니다.
 * 100% `★★★`, 80% 이상 `★★☆`, 완료 `★☆☆`이며, 이미 받은 별보다 낮아지지 않습니다.
 */
object TableMasteryRules {
    /** 단마다 받을 수 있는 최고 별 수. */
    const val MAX_STARS_PER_TABLE = 3

    /** 별 두 개를 받는 최소 정확도(%). */
    const val TWO_STAR_ACCURACY = 80

    /** 별 세 개를 받는 최소 정확도(%). */
    const val THREE_STAR_ACCURACY = 100

    /** 2~9단 전체에서 모을 수 있는 최고 별 수(24개)입니다. */
    val MAX_TOTAL_STARS: Int = MAX_STARS_PER_TABLE * TABLE_RANGE.count()

    /** 정확도(%)에 해당하는 별 수. 연습을 마쳤다면 최소 한 개입니다. */
    fun starsFor(accuracy: Int): Int =
        when {
            accuracy >= THREE_STAR_ACCURACY -> 3
            accuracy >= TWO_STAR_ACCURACY -> 2
            else -> 1
        }

    /** 푼 문제 수 대비 정확도를 백분율 정수로 계산합니다. */
    fun accuracy(
        correctCount: Int,
        totalCount: Int,
    ): Int {
        if (totalCount <= 0) return 0
        return (correctCount.toLong() * 100 / totalCount).toInt().coerceIn(0, 100)
    }

    /**
     * 이번 연습 결과를 기존 최고 기록에 반영합니다.
     * 최고 정확도와 별 수는 내려가지 않고, 연습 횟수만 늘어납니다.
     */
    fun evaluate(
        dan: Int,
        accuracy: Int,
        previous: TableMastery?,
        now: Long,
    ): TableMasteryUpdate {
        val currentAccuracy = accuracy.coerceIn(0, 100)
        val previousAccuracy = previous?.bestAccuracy ?: 0
        val previousStars = previous?.bestStars ?: 0

        val mastery =
            TableMastery(
                dan = dan,
                bestAccuracy = maxOf(previousAccuracy, currentAccuracy),
                bestStars = maxOf(previousStars, starsFor(currentAccuracy)),
                attemptCount = (previous?.attemptCount ?: 0) + 1,
                lastPlayedAt = now,
            )
        return TableMasteryUpdate(
            mastery = mastery,
            accuracy = currentAccuracy,
            previousAccuracy = previousAccuracy,
            previousStars = previousStars,
        )
    }

    /** 2~9단에서 지금까지 모은 별의 합계입니다. */
    fun totalStars(masteries: Collection<TableMastery>): Int =
        masteries.filter { it.dan in TABLE_RANGE }.sumOf { it.bestStars }
}
