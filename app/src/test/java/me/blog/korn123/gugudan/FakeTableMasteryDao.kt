package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import me.blog.korn123.gugudan.data.local.TableMasteryDao
import me.blog.korn123.gugudan.data.local.TableMasteryEntity

/** Room 없이 단별 정복 기록 저장 규칙을 검증하기 위한 메모리 구현입니다. */
class FakeTableMasteryDao : TableMasteryDao() {
    private val rows = linkedMapOf<Int, TableMasteryEntity>()
    private val allRows = MutableStateFlow<List<TableMasteryEntity>>(emptyList())

    override fun observeAll(): Flow<List<TableMasteryEntity>> = allRows

    override suspend fun getAll(): List<TableMasteryEntity> = rows.values.sortedBy { it.dan }

    override suspend fun getByDan(dan: Int): TableMasteryEntity? = rows[dan]

    override suspend fun upsert(mastery: TableMasteryEntity) {
        rows[mastery.dan] = mastery
        allRows.value = rows.values.sortedBy { it.dan }
    }

    fun row(dan: Int): TableMasteryEntity? = rows[dan]
}
