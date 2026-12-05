package me.blog.korn123.gugudan.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.blog.korn123.gugudan.data.local.SpeedRankingDao
import me.blog.korn123.gugudan.data.local.SpeedRankingEntryEntity
import me.blog.korn123.gugudan.domain.SpeedRankingRules
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.SpeedRankingBoard
import me.blog.korn123.gugudan.model.SpeedRankingEntry
import me.blog.korn123.gugudan.model.SpeedRankingSubmission
import me.blog.korn123.gugudan.model.TableScope

interface SpeedRankingRepository {
    /** 한 조합(연습 범위 × 답 입력 방식)의 최단시간 Top 10을 관찰합니다. */
    fun observeTop(board: SpeedRankingBoard): Flow<List<SpeedRankingEntry>>

    /** 한 조합의 최단시간 Top 10을 한 번 읽어 옵니다. */
    suspend fun top(board: SpeedRankingBoard): List<SpeedRankingEntry>

    /**
     * 10문제 기록 한 건을 등록하고 그 순위를 돌려줍니다.
     * Top 10 밖이면 저장하지 않고 순위가 null인 결과를 돌려줍니다.
     */
    suspend fun submit(entry: SpeedRankingEntry): SpeedRankingSubmission

    /** 한 조합의 최단시간 기록을 모두 지웁니다. */
    suspend fun clear(board: SpeedRankingBoard)
}

class DefaultSpeedRankingRepository(
    private val dao: SpeedRankingDao,
) : SpeedRankingRepository {
    override fun observeTop(board: SpeedRankingBoard): Flow<List<SpeedRankingEntry>> =
        dao
            .observeTop(
                tableScope = board.tableScope.name,
                inputMode = board.inputMode.name,
                limit = SpeedRankingRules.TOP_SIZE,
            ).map { entities -> entities.map { it.toEntry() } }

    override suspend fun top(board: SpeedRankingBoard): List<SpeedRankingEntry> =
        dao
            .top(
                tableScope = board.tableScope.name,
                inputMode = board.inputMode.name,
                limit = SpeedRankingRules.TOP_SIZE,
            ).map { it.toEntry() }

    override suspend fun submit(entry: SpeedRankingEntry): SpeedRankingSubmission {
        val rank =
            SpeedRankingRules.rankPosition(
                existing = top(SpeedRankingBoard(entry.tableScope, entry.inputMode)),
                candidate = entry,
            )
        if (rank > SpeedRankingRules.TOP_SIZE) {
            return SpeedRankingSubmission(entry = entry, rank = null)
        }
        val id =
            dao.insertAndTrim(
                entry = entry.copy(id = 0L).toEntity(),
                limit = SpeedRankingRules.TOP_SIZE,
            )
        return SpeedRankingSubmission(entry = entry.copy(id = id), rank = rank)
    }

    override suspend fun clear(board: SpeedRankingBoard) {
        dao.clear(tableScope = board.tableScope.name, inputMode = board.inputMode.name)
    }
}

fun SpeedRankingEntryEntity.toEntry(): SpeedRankingEntry =
    SpeedRankingEntry(
        id = id,
        nickname = nickname,
        elapsedMillis = elapsedMillis,
        gameMode = GameMode.valueOf(gameMode),
        achievedAt = achievedAt,
        tableScope = TableScope.valueOf(tableScope),
        inputMode = InputMode.valueOf(inputMode),
    )

fun SpeedRankingEntry.toEntity(): SpeedRankingEntryEntity =
    SpeedRankingEntryEntity(
        id = id,
        nickname = nickname,
        elapsedMillis = elapsedMillis,
        gameMode = gameMode.name,
        achievedAt = achievedAt,
        tableScope = tableScope.name,
        inputMode = inputMode.name,
    )
