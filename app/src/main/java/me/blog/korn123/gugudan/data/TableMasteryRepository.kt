package me.blog.korn123.gugudan.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.blog.korn123.gugudan.data.local.TableMasteryDao
import me.blog.korn123.gugudan.data.local.TableMasteryEntity
import me.blog.korn123.gugudan.domain.TableMasteryRules
import me.blog.korn123.gugudan.model.TableMastery
import me.blog.korn123.gugudan.model.TableMasteryUpdate

interface TableMasteryRepository {
    fun observeAll(): Flow<List<TableMastery>>

    suspend fun getAll(): List<TableMastery>

    /**
     * 단별 연습 한 번의 정확도를 그 단의 최고 기록에 반영합니다.
     * 이미 더 높은 정확도·별이 있으면 그대로 두고 연습 횟수만 늘립니다.
     */
    suspend fun recordPractice(
        dan: Int,
        accuracy: Int,
        now: Long = System.currentTimeMillis(),
    ): TableMasteryUpdate
}

class DefaultTableMasteryRepository(
    private val dao: TableMasteryDao,
) : TableMasteryRepository {
    override fun observeAll(): Flow<List<TableMastery>> =
        dao.observeAll().map { entities -> entities.map { it.toMastery() } }

    override suspend fun getAll(): List<TableMastery> = dao.getAll().map { it.toMastery() }

    override suspend fun recordPractice(
        dan: Int,
        accuracy: Int,
        now: Long,
    ): TableMasteryUpdate {
        val previous = dao.getByDan(dan)?.toMastery()
        val update = TableMasteryRules.evaluate(dan = dan, accuracy = accuracy, previous = previous, now = now)
        dao.upsert(update.mastery.toEntity())
        return update
    }
}

fun TableMasteryEntity.toMastery(): TableMastery =
    TableMastery(
        dan = dan,
        bestAccuracy = bestAccuracy,
        bestStars = bestStars,
        attemptCount = attemptCount,
        lastPlayedAt = lastPlayedAt,
    )

fun TableMastery.toEntity(): TableMasteryEntity =
    TableMasteryEntity(
        dan = dan,
        bestAccuracy = bestAccuracy,
        bestStars = bestStars,
        attemptCount = attemptCount,
        lastPlayedAt = lastPlayedAt,
    )
