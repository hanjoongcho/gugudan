package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.blog.korn123.gugudan.data.local.SpeedRankingDao
import me.blog.korn123.gugudan.data.local.SpeedRankingEntryEntity

/** Room 없이 최단시간 순위·Top 10 유지 규칙을 검증하기 위한 메모리 구현입니다. */
class FakeSpeedRankingDao : SpeedRankingDao() {
    private val rows = mutableListOf<SpeedRankingEntryEntity>()
    private var nextId = 1L
    private val snapshot = MutableStateFlow<List<SpeedRankingEntryEntity>>(emptyList())

    override fun observeTop(
        tableScope: String,
        inputMode: String,
        limit: Int,
    ): Flow<List<SpeedRankingEntryEntity>> =
        snapshot.map { entities -> entities.filter(tableScope, inputMode).take(limit) }

    override suspend fun top(
        tableScope: String,
        inputMode: String,
        limit: Int,
    ): List<SpeedRankingEntryEntity> = rows.filter(tableScope, inputMode).take(limit)

    override suspend fun insert(entry: SpeedRankingEntryEntity): Long {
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
    fun all(): List<SpeedRankingEntryEntity> = rows.toList()

    private fun publish() {
        snapshot.value = rows.toList()
    }

    /**
     * 실제 쿼리와 같은 정렬(`elapsed_ms ASC, achieved_at ASC, id ASC`)로
     * 조합을 걸러 냅니다.
     */
    private fun List<SpeedRankingEntryEntity>.filter(
        tableScope: String,
        inputMode: String,
    ): List<SpeedRankingEntryEntity> =
        filter { it.tableScope == tableScope && it.inputMode == inputMode }
            .sortedWith(
                compareBy<SpeedRankingEntryEntity> { it.elapsedMillis }
                    .thenBy { it.achievedAt }
                    .thenBy { it.id },
            )
}
