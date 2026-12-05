package me.blog.korn123.gugudan.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 명예의 전당에 남긴 60초 타임어택 기록 한 건입니다.
 *
 * 연습 범위(`table_scope`)와 답 입력 방식(`input_mode`)마다 Top 10만 유지하므로
 * 두 열을 함께 조건으로 씁니다. 열거형은 이름 문자열로 저장해 스키마가 단순하게 남습니다.
 */
@Entity(tableName = "hall_of_fame_entries")
data class HallOfFameEntryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "nickname")
    val nickname: String,
    @ColumnInfo(name = "score")
    val score: Int,
    @ColumnInfo(name = "accuracy")
    val accuracy: Int,
    @ColumnInfo(name = "max_combo")
    val maxCombo: Int,
    @ColumnInfo(name = "achieved_at")
    val achievedAt: Long,
    @ColumnInfo(name = "table_scope")
    val tableScope: String,
    @ColumnInfo(name = "input_mode")
    val inputMode: String,
)
