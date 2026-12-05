package me.blog.korn123.gugudan.model

/**
 * 10문제 모드(단별 연습·랜덤 퀴즈)를 10문제 모두 맞히고 끝냈을 때 남기는 최단시간 기록입니다.
 *
 * 연습 범위([tableScope])와 답 입력 방식([inputMode]) 조합마다 별도의 Top 10을 유지하므로
 * 두 값을 함께 저장합니다. [elapsedMillis]는 첫 문제가 나온 순간부터 마지막 문제의 답을
 * 제출한 순간까지의 경과 시간(밀리초)입니다.
 */
data class SpeedRankingEntry(
    val id: Long = 0L,
    val nickname: String,
    val elapsedMillis: Long,
    val gameMode: GameMode,
    val achievedAt: Long,
    val tableScope: TableScope,
    val inputMode: InputMode,
)

/** 최단시간 랭킹에서 한 번에 보는 Top 10의 기준입니다(연습 범위 × 답 입력 방식). */
data class SpeedRankingBoard(
    val tableScope: TableScope,
    val inputMode: InputMode,
)

/**
 * 최단시간 랭킹 등록 결과입니다.
 *
 * `rank`가 null이면 Top 10에 들지 못해 목록에 남지 않았다는 뜻입니다.
 * 등록은 게임 한 판당 한 번만 할 수 있고, 화면은 이 값이 생기면 입력 폼 대신 결과를 보여 줍니다.
 */
data class SpeedRankingSubmission(
    val entry: SpeedRankingEntry,
    val rank: Int?,
) {
    val isTopTen: Boolean get() = rank != null

    /** 이번 기록이 1위로 등록되어 최단시간 신기록이 되었는지 여부입니다. */
    val isNewRecord: Boolean get() = rank == 1
}
