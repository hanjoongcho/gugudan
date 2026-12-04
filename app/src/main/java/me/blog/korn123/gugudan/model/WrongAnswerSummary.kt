package me.blog.korn123.gugudan.model

/** 오답 노트 화면에 표시하는 문제 한 건의 요약입니다. */
data class WrongAnswerSummary(
    val left: Int,
    val right: Int,
    val wrongCount: Int,
    val reviewCorrectStreak: Int,
    val lastUserAnswer: Int?,
    val lastWrongAt: Long,
) {
    val answer: Int get() = left * right
    val expression: String get() = "$left × $right"
}
