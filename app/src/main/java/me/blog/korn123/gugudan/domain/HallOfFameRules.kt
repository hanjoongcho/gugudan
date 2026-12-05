package me.blog.korn123.gugudan.domain

import me.blog.korn123.gugudan.model.HallOfFameEntry

/**
 * 로컬 명예의 전당 순위 규칙입니다.
 *
 * 한 조합(연습 범위 × 답 입력 방식) 안에서 점수가 높은 순서로 정렬하고, 점수가 같으면
 * 정확도 → 최대 콤보 → 먼저 달성한 시각 순으로 앞선 기록을 위로 둡니다. 조합마다 Top 10만
 * 남기므로 11위부터는 저장하지 않습니다.
 */
object HallOfFameRules {
    /** 조합마다 유지하는 최대 기록 수입니다. */
    const val TOP_SIZE = 10

    /** 닉네임 입력의 최대 길이(공백 포함)입니다. */
    const val NICKNAME_MAX_LENGTH = 12

    /**
     * 기록의 앞뒤 공백과 연속 공백을 정리하고 최대 길이로 자릅니다.
     * 비어 있으면 null이라 등록할 수 없습니다.
     */
    fun normalizeNickname(raw: String): String? {
        val trimmed = raw.trim().replace(Regex("\\s+"), " ")
        val limited = trimmed.take(NICKNAME_MAX_LENGTH).trim()
        return limited.ifEmpty { null }
    }

    /** 점수 → 정확도 → 최대 콤보 → 먼저 달성한 기록 순으로 앞선 기록이 작은 값을 갖습니다. */
    private val betterFirst: Comparator<HallOfFameEntry> =
        compareByDescending<HallOfFameEntry> { it.score }
            .thenByDescending { it.accuracy }
            .thenByDescending { it.maxCombo }
            .thenBy { it.achievedAt }

    /** 순위 정렬 기준입니다. DB 쿼리의 `ORDER BY`와 같은 순서를 유지합니다. */
    fun rankingOrder(): Comparator<HallOfFameEntry> = betterFirst

    /** 저장된 기록을 순위 순으로 정렬해 Top 10만 돌려줍니다. */
    fun ranked(entries: List<HallOfFameEntry>): List<HallOfFameEntry> = entries.sortedWith(betterFirst).take(TOP_SIZE)

    /** 아직 저장하지 않은 후보 기록이 기존 기록 사이에서 몇 위가 될지 계산합니다(Top 10 밖도 11위 이상으로 셉니다). */
    fun rankPosition(
        existing: List<HallOfFameEntry>,
        candidate: HallOfFameEntry,
    ): Int = existing.count { betterFirst.compare(it, candidate) < 0 } + 1

    /** 저장된 기록 목록에서 그 id의 순위(1부터)를 찾습니다. Top 10 밖이거나 없으면 null입니다. */
    fun rankOf(
        entries: List<HallOfFameEntry>,
        id: Long,
    ): Int? = ranked(entries).indexOfFirst { it.id == id }.takeIf { it >= 0 }?.plus(1)
}
