package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.blog.korn123.gugudan.data.local.HallOfFameDao
import me.blog.korn123.gugudan.data.local.HallOfFameEntryEntity

/** Room 없이 명예의 전당 순위·Top 10 유지 규칙을 검증하기 위한 메모리 구현입니다. */
class FakeHallOfFameDao : HallOfFameDao() {
    private val rows = mutableListOf<HallOfFameEntryEntity>()
    private var nextId = 1L
    private val snapshot = MutableStateFlow<List<HallOfFameEntryEntity>>(emptyList())

    override fun observeTop(
        tableScope: String,
        inputMode: String,
        limit: Int,
    ): Flow<List<HallOfFameEntryEntity>> =
        snapshot.map { entities -> entities.filter(tableScope, inputMode).take(limit) }

    override suspend fun top(
        tableScope: String,
        inputMode: String,
        limit: Int,
    ): List<HallOfFameEntryEntity> = rows.filter(tableScope, inputMode).take(limit)

    override suspend fun insert(entry: HallOfFameEntryEntity): Long {
        val id = nextId++
        rows += entry.copy(id = id)
        publish()
        return id
    }

    override suspend fun trim(
        tableScope: String,
        inputMode: String,
        limit: Int,
    ) {
        val keep = rows.filter(tableScope, inputMode).take(limit).map { it.id }.toSet()
        rows.removeAll { it.tableScope == tableScope && it.inputMode == inputMode && it.id !in keep }
        publish()
    }

    override suspend fun clear(
        tableScope: String,
        inputMode: String,
    ) {
        rows.removeAll { it.tableScope == tableScope && it.inputMode == inputMode }
        publish()
    }

    /** 저장된 모든 행(조합 구분 없이)입니다. */
    fun all(): List<HallOfFameEntryEntity> = rows.toList()

    private fun publish() {
        snapshot.value = rows.toList()
    }

    /**
     * 실제 쿼리와 같은 정렬(`score DESC, accuracy DESC, max_combo DESC, achieved_at ASC, id ASC`)로
     * 조합을 걸러 냅니다.
     */
    private fun List<HallOfFameEntryEntity>.filter(
        tableScope: String,
        inputMode: String,
    ): List<HallOfFameEntryEntity> =
        filter { it.tableScope == tableScope && it.inputMode == inputMode }
            .sortedWith(
                compareByDescending<HallOfFameEntryEntity> { it.score }
                    .thenByDescending { it.accuracy }
                    .thenByDescending { it.maxCombo }
                    .thenBy { it.achievedAt }
                    .thenBy { it.id },
            )
}
