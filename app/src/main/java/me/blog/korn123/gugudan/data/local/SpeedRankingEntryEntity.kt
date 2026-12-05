package me.blog.korn123.gugudan.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 10문제 최단시간 랭킹에 남긴 기록 한 건입니다.
 *
 * 연습 범위(`table_scope`)와 답 입력 방식(`input_mode`)마다 Top 10만 유지하므로
 * 두 열을 함께 조건으로 씁니다. 열거형(게임 모드·범위·입력 방식)은 이름 문자열로 저장해
 * 스키마가 단순하게 남습니다.
 */
@Entity(tableName = "speed_ranking_entries")
data class SpeedRankingEntryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "nickname")
    val nickname: String,
    @ColumnInfo(name = "elapsed_ms")
    val elapsedMillis: Long,
    @ColumnInfo(name = "game_mode")
    val gameMode: String,
    @ColumnInfo(name = "achieved_at")
    val achievedAt: Long,
    @ColumnInfo(name = "table_scope")
    val tableScope: String,
    @ColumnInfo(name = "input_mode")
    val inputMode: String,
)
