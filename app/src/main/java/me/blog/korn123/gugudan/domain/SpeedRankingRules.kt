package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.SpeedRankingEntry

/**
 * 10문제 최단시간 랭킹 규칙입니다.
 *
 * 단별 연습·랜덤 퀴즈(10문제)를 **10문제 모두 맞히고** 끝낸 판만 기록으로 인정합니다.
 * 오답을 섞어 빠르게 넘기는 꼼수를 막기 위해서입니다. 한 조합(연습 범위 × 답 입력 방식)
 * 안에서는 소요 시간이 짧은 순서로 정렬하고, 시간이 같으면 먼저 달성한 기록을 위로 둡니다.
 * 조합마다 Top 10만 남기므로 11위부터는 저장하지 않습니다.
 */
object SpeedRankingRules {
    /** 조합마다 유지하는 최대 기록 수입니다. */
    const val TOP_SIZE = 10

    /** 소요 시간을 표시할 때 쓰는 소수 자릿수입니다(예: `12.4초`). */
    const val DECIMAL_DIGITS = 1

    /**
     * 최단시간 기록으로 인정할 수 있는 판인지 여부입니다.
     * 10문제 모드 10문제를 모두 맞혔을 때만 true입니다.
     */
    fun isEligible(
        correctCount: Int,
        totalCount: Int,
    ): Boolean = totalCount == GugudanEngine.DEFAULT_QUIZ_COUNT && correctCount == totalCount

    /**
     * 경과 시간(밀리초)을 소수 첫째 자리까지 반올림한 문자열로 바꿉니다.
     * 숫자만 돌려주고 단위(`초`/`s`)는 화면 리소스가 붙입니다.
     */
    fun formatSeconds(elapsedMillis: Long): String {
        val tenths = (elapsedMillis.coerceAtLeast(0L) + 50L) / 100L
        return "${tenths / 10}.${tenths % 10}"
    }

    /** 소요 시간 → 먼저 달성한 시각 순으로 앞선 기록이 작은 값을 갖습니다. */
    private val betterFirst: Comparator<SpeedRankingEntry> =
        compareBy<SpeedRankingEntry> { it.elapsedMillis }
            .thenBy { it.achievedAt }

    /** 순위 정렬 기준입니다. DB 쿼리의 `ORDER BY`와 같은 순서를 유지합니다. */
    fun rankingOrder(): Comparator<SpeedRankingEntry> = betterFirst

    /** 저장된 기록을 순위 순으로 정렬해 Top 10만 돌려줍니다. */
    fun ranked(entries: List<SpeedRankingEntry>): List<SpeedRankingEntry> = entries.sortedWith(betterFirst).take(TOP_SIZE)

    /** 아직 저장하지 않은 후보 기록이 기존 기록 사이에서 몇 위가 될지 계산합니다(Top 10 밖도 11위 이상으로 셉니다). */
    fun rankPosition(
        existing: List<SpeedRankingEntry>,
        candidate: SpeedRankingEntry,
    ): Int = existing.count { betterFirst.compare(it, candidate) < 0 } + 1

    /** 저장된 기록 목록에서 그 id의 순위(1부터)를 찾습니다. Top 10 밖이거나 없으면 null입니다. */
    fun rankOf(
        entries: List<SpeedRankingEntry>,
        id: Long,
    ): Int? = ranked(entries).indexOfFirst { it.id == id }.takeIf { it >= 0 }?.plus(1)
}
