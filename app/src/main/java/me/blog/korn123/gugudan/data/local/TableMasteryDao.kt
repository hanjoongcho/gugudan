package me.blog.korn123.gugudan.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TableMasteryDao {
    /** 저장된 단별 기록을 2단부터 차례로 관찰합니다. */
    @Query("SELECT * FROM table_mastery ORDER BY dan ASC")
    abstract fun observeAll(): Flow<List<TableMasteryEntity>>

    /** 저장된 단별 기록을 한 번 읽어 옵니다. */
    @Query("SELECT * FROM table_mastery ORDER BY dan ASC")
    abstract suspend fun getAll(): List<TableMasteryEntity>

    /** 한 단의 최고 기록입니다. 아직 연습을 마친 적이 없으면 null입니다. */
    @Query("SELECT * FROM table_mastery WHERE dan = :dan LIMIT 1")
    abstract suspend fun getByDan(dan: Int): TableMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(mastery: TableMasteryEntity)
}
