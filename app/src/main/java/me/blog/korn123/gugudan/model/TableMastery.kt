package me.blog.korn123.gugudan.model

/**
 * 단별 연습(10문제)을 마친 뒤 그 단에 남는 최고 기록입니다.
 *
 * `bestAccuracy`·`bestStars`는 지금까지의 최고값이라 새 기록이 더 낮아도 내려가지 않습니다.
 * `attemptCount`는 그 단의 연습을 끝까지 마친 횟수입니다.
 */
data class TableMastery(
    val dan: Int,
    val bestAccuracy: Int = 0,
    val bestStars: Int = 0,
    val attemptCount: Int = 0,
    val lastPlayedAt: Long = 0L,
) {
    val isCleared: Boolean get() = bestStars > 0
}

/**
 * 단별 연습 한 번을 최고 기록에 반영한 결과입니다.
 * 결과 화면에 이번 정확도와 최고 기록 갱신 여부를 보여 줄 때 씁니다.
 */
data class TableMasteryUpdate(
    val mastery: TableMastery,
    val accuracy: Int,
    val previousAccuracy: Int = 0,
    val previousStars: Int = 0,
) {
    val isNewBest: Boolean get() = mastery.bestAccuracy > previousAccuracy || mastery.bestStars > previousStars
}
