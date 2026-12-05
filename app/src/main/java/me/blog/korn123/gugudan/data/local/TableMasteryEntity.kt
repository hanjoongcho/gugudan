package me.blog.korn123.gugudan.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 단(2~9단)마다 남는 최고 기록입니다. 단 하나당 한 행만 유지합니다.
 * `best_accuracy`·`best_stars`는 최고값이라 새 기록이 더 낮아도 줄어들지 않습니다.
 */
@Entity(tableName = "table_mastery")
data class TableMasteryEntity(
    @PrimaryKey
    @ColumnInfo(name = "dan")
    val dan: Int,
    @ColumnInfo(name = "best_accuracy")
    val bestAccuracy: Int = 0,
    @ColumnInfo(name = "best_stars")
    val bestStars: Int = 0,
    @ColumnInfo(name = "attempt_count")
    val attemptCount: Int = 0,
    @ColumnInfo(name = "last_played_at")
    val lastPlayedAt: Long = 0L,
)
