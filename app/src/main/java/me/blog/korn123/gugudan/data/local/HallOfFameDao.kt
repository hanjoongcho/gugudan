package me.blog.korn123.gugudan.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class HallOfFameDao {
    /**
     * 한 조합(연습 범위 × 답 입력 방식)의 기록을 순위 순으로 관찰합니다.
     * 정렬은 `domain/HallOfFameRules`의 순위 기준과 같고, 같은 기록이면 먼저 저장된 id가 앞섭니다.
     */
    @Query(
        """
        SELECT * FROM hall_of_fame_entries
        WHERE table_scope = :tableScope AND input_mode = :inputMode
        ORDER BY score DESC, accuracy DESC, max_combo DESC, achieved_at ASC, id ASC
        LIMIT :limit
        """,
    )
    abstract fun observeTop(
        tableScope: String,
        inputMode: String,
        limit: Int,
    ): Flow<List<HallOfFameEntryEntity>>

    /** 한 조합의 기록을 순위 순으로 한 번 읽어 옵니다. */
    @Query(
        """
        SELECT * FROM hall_of_fame_entries
        WHERE table_scope = :tableScope AND input_mode = :inputMode
        ORDER BY score DESC, accuracy DESC, max_combo DESC, achieved_at ASC, id ASC
        LIMIT :limit
        """,
    )
    abstract suspend fun top(
        tableScope: String,
        inputMode: String,
        limit: Int,
    ): List<HallOfFameEntryEntity>

    @Insert
    abstract suspend fun insert(entry: HallOfFameEntryEntity): Long

    /** 한 조합에서 Top N 밖으로 밀려난 기록을 지워 목록을 N건으로 유지합니다. */
    @Query(
        """
        DELETE FROM hall_of_fame_entries
        WHERE table_scope = :tableScope AND input_mode = :inputMode
          AND id NOT IN (
            SELECT id FROM hall_of_fame_entries
            WHERE table_scope = :tableScope AND input_mode = :inputMode
            ORDER BY score DESC, accuracy DESC, max_combo DESC, achieved_at ASC, id ASC
            LIMIT :limit
          )
        """,
    )
    abstract suspend fun trim(
        tableScope: String,
        inputMode: String,
        limit: Int,
    )

    /** 한 조합의 기록을 모두 지웁니다. */
    @Query("DELETE FROM hall_of_fame_entries WHERE table_scope = :tableScope AND input_mode = :inputMode")
    abstract suspend fun clear(
        tableScope: String,
        inputMode: String,
    )

    /** 기록을 넣고 같은 조합을 Top N건으로 정리합니다. */
    @Transaction
    open suspend fun insertAndTrim(
        entry: HallOfFameEntryEntity,
        limit: Int,
    ): Long {
        val id = insert(entry)
        trim(tableScope = entry.tableScope, inputMode = entry.inputMode, limit = limit)
        return id
    }
}
