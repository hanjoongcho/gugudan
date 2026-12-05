package me.blog.korn123.gugudan.model

/**
 * 명예의 전당 화면 위쪽에서 전환하는 보드입니다.
 *
 * 60초 타임어택은 점수 순위, 10문제 최단시간은 소요 시간 순위이므로 같은 화면에서 탭으로 나눠 봅니다.
 */
enum class HallOfFameBoardType {
    TIME_ATTACK,
    SPEED_RANKING,
}

/**
 * 60초 타임어택 한 번의 결과를 명예의 전당에 남긴 기록입니다.
 *
 * 연습 범위([tableScope])와 답 입력 방식([inputMode]) 조합마다 별도의 Top 10을 유지하므로
 * 두 값을 함께 저장합니다. 정확도는 그 판의 `정답 수 ÷ 푼 문제 수`(%)입니다.
 */
data class HallOfFameEntry(
    val id: Long = 0L,
    val nickname: String,
    val score: Int,
    val accuracy: Int,
    val maxCombo: Int,
    val achievedAt: Long,
    val tableScope: TableScope,
    val inputMode: InputMode,
)

/** 명예의 전당에서 한 번에 보는 Top 10의 기준입니다(연습 범위 × 답 입력 방식). */
data class HallOfFameBoard(
    val tableScope: TableScope,
    val inputMode: InputMode,
)

/**
 * 명예의 전당 등록 결과입니다.
 *
 * `rank`가 null이면 Top 10에 들지 못해 목록에 남지 않았다는 뜻입니다.
 * 등록은 게임 한 판당 한 번만 할 수 있고, 화면은 이 값이 생기면 입력 폼 대신 결과를 보여 줍니다.
 */
data class HallOfFameSubmission(
    val entry: HallOfFameEntry,
    val rank: Int?,
) {
    val isTopTen: Boolean get() = rank != null
}
