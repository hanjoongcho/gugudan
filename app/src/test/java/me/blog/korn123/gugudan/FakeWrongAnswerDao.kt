package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.blog.korn123.gugudan.data.local.WrongAnswerDao
import me.blog.korn123.gugudan.data.local.WrongAnswerEntity

/**
 * Room 없이 DAO의 트랜잭션 로직(누적 횟수, 복습 해제 규칙)을 검증하기 위한
 * 메모리 구현입니다. 실제 SQL은 계측 테스트에서 확인합니다.
 */
class FakeWrongAnswerDao : WrongAnswerDao() {
    private val rows = linkedMapOf<Pair<Int, Int>, WrongAnswerEntity>()
    private val activeRows = MutableStateFlow<List<WrongAnswerEntity>>(emptyList())

    override fun observeActiveWrongAnswers(): Flow<List<WrongAnswerEntity>> = activeRows

    override fun observeActiveCount(): Flow<Int> = activeRows.map { it.size }

    override suspend fun getActiveWrongAnswers(): List<WrongAnswerEntity> = activeRows.value

    override suspend fun getByProblem(left: Int, right: Int): WrongAnswerEntity? = rows[left to right]

    override suspend fun upsert(wrongAnswer: WrongAnswerEntity) {
        rows[wrongAnswer.left to wrongAnswer.right] = wrongAnswer
        publishActiveRows()
    }

    override suspend fun deactivate(left: Int, right: Int, now: Long) {
        val key = left to right
        val existing = rows[key] ?: return
        rows[key] = existing.copy(isActive = false, updatedAt = now)
        publishActiveRows()
    }

    override suspend fun clearActive(now: Long) {
        rows.replaceAll { _, wrongAnswer ->
            if (wrongAnswer.isActive) wrongAnswer.copy(isActive = false, updatedAt = now) else wrongAnswer
        }
        publishActiveRows()
    }

    fun row(left: Int, right: Int): WrongAnswerEntity? = rows[left to right]

    private fun publishActiveRows() {
        activeRows.value =
            rows.values
                .filter { it.isActive }
                .sortedWith(
                    compareByDescending<WrongAnswerEntity> { it.wrongCount }
                        .thenByDescending { it.lastWrongAt }
                        .thenBy { it.left }
                        .thenBy { it.right },
                )
    }
}
