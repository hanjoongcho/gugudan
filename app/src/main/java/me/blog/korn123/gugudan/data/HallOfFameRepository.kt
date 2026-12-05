package me.blog.korn123.gugudan.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.blog.korn123.gugudan.data.local.HallOfFameDao
import me.blog.korn123.gugudan.data.local.HallOfFameEntryEntity
import me.blog.korn123.gugudan.domain.HallOfFameRules
import me.blog.korn123.gugudan.model.HallOfFameBoard
import me.blog.korn123.gugudan.model.HallOfFameEntry
import me.blog.korn123.gugudan.model.HallOfFameSubmission
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.TableScope

interface HallOfFameRepository {
    /** 한 조합(연습 범위 × 답 입력 방식)의 Top 10을 관찰합니다. */
    fun observeTop(board: HallOfFameBoard): Flow<List<HallOfFameEntry>>

    /** 한 조합의 Top 10을 한 번 읽어 옵니다. */
    suspend fun top(board: HallOfFameBoard): List<HallOfFameEntry>

    /**
     * 타임어택 결과 한 건을 등록하고 그 순위를 돌려줍니다.
     * Top 10 밖이면 저장하지 않고 순위가 null인 결과를 돌려줍니다.
     */
    suspend fun submit(entry: HallOfFameEntry): HallOfFameSubmission

    /** 한 조합의 기록을 모두 지웁니다. */
    suspend fun clear(board: HallOfFameBoard)
}

class DefaultHallOfFameRepository(
    private val dao: HallOfFameDao,
) : HallOfFameRepository {
    override fun observeTop(board: HallOfFameBoard): Flow<List<HallOfFameEntry>> =
        dao
            .observeTop(
                tableScope = board.tableScope.name,
                inputMode = board.inputMode.name,
                limit = HallOfFameRules.TOP_SIZE,
            ).map { entities -> entities.map { it.toEntry() } }

    override suspend fun top(board: HallOfFameBoard): List<HallOfFameEntry> =
        dao
            .top(
                tableScope = board.tableScope.name,
                inputMode = board.inputMode.name,
                limit = HallOfFameRules.TOP_SIZE,
            ).map { it.toEntry() }

    override suspend fun submit(entry: HallOfFameEntry): HallOfFameSubmission {
        val rank =
            HallOfFameRules.rankPosition(
                existing = top(HallOfFameBoard(entry.tableScope, entry.inputMode)),
                candidate = entry,
            )
        if (rank > HallOfFameRules.TOP_SIZE) {
            return HallOfFameSubmission(entry = entry, rank = null)
        }
        val id =
            dao.insertAndTrim(
                entry = entry.copy(id = 0L).toEntity(),
                limit = HallOfFameRules.TOP_SIZE,
            )
        return HallOfFameSubmission(entry = entry.copy(id = id), rank = rank)
    }

    override suspend fun clear(board: HallOfFameBoard) {
        dao.clear(tableScope = board.tableScope.name, inputMode = board.inputMode.name)
    }
}

fun HallOfFameEntryEntity.toEntry(): HallOfFameEntry =
    HallOfFameEntry(
        id = id,
        nickname = nickname,
        score = score,
        accuracy = accuracy,
        maxCombo = maxCombo,
        achievedAt = achievedAt,
        tableScope = TableScope.valueOf(tableScope),
        inputMode = InputMode.valueOf(inputMode),
    )

fun HallOfFameEntry.toEntity(): HallOfFameEntryEntity =
    HallOfFameEntryEntity(
        id = id,
        nickname = nickname,
        score = score,
        accuracy = accuracy,
        maxCombo = maxCombo,
        achievedAt = achievedAt,
        tableScope = tableScope.name,
        inputMode = inputMode.name,
    )
