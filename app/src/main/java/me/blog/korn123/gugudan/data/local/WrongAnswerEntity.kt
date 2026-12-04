package me.blog.korn123.gugudan.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity

/**
 * 오답 노트에 남겨 두는 문제 한 건입니다.
 *
 * 문제(`left × right`)당 한 행만 유지하도록 복합 기본키를 사용합니다.
 * `is_active`가 `true`이면 아직 복습이 필요한 문제이고, 복습에서 맞혀
 * 해제되어도 `wrong_count` 등 누적 이력은 그대로 남습니다.
 */
@Entity(
    tableName = "wrong_answers",
    primaryKeys = ["left", "right"],
)
data class WrongAnswerEntity(
    @ColumnInfo(name = "left")
    val left: Int,
    @ColumnInfo(name = "right")
    val right: Int,
    @ColumnInfo(name = "wrong_count")
    val wrongCount: Int = 0,
    @ColumnInfo(name = "review_correct_streak")
    val reviewCorrectStreak: Int = 0,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    @ColumnInfo(name = "last_user_answer")
    val lastUserAnswer: Int? = null,
    @ColumnInfo(name = "last_wrong_at")
    val lastWrongAt: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0L,
)
