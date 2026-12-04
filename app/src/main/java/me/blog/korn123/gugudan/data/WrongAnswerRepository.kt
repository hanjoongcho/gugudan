package me.blog.korn123.gugudan.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.blog.korn123.gugudan.data.local.WrongAnswerDao
import me.blog.korn123.gugudan.data.local.WrongAnswerEntity
import me.blog.korn123.gugudan.model.WrongAnswerSummary

interface WrongAnswerRepository {
    fun observeActiveWrongAnswers(): Flow<List<WrongAnswerSummary>>

    fun observeActiveCount(): Flow<Int>

    suspend fun getActiveWrongAnswers(): List<WrongAnswerSummary>

    suspend fun recordWrongAnswer(
        left: Int,
        right: Int,
        userAnswer: Int,
        now: Long = System.currentTimeMillis(),
    )

    suspend fun recordReviewCorrect(
        left: Int,
        right: Int,
        now: Long = System.currentTimeMillis(),
    )

    suspend fun deactivate(
        left: Int,
        right: Int,
        now: Long = System.currentTimeMillis(),
    )

    suspend fun clearActive(now: Long = System.currentTimeMillis())
}

class DefaultWrongAnswerRepository(
    private val dao: WrongAnswerDao,
) : WrongAnswerRepository {
    override fun observeActiveWrongAnswers(): Flow<List<WrongAnswerSummary>> =
        dao.observeActiveWrongAnswers().map { entities -> entities.map { it.toSummary() } }

    override fun observeActiveCount(): Flow<Int> = dao.observeActiveCount()

    override suspend fun getActiveWrongAnswers(): List<WrongAnswerSummary> =
        dao.getActiveWrongAnswers().map { it.toSummary() }

    override suspend fun recordWrongAnswer(
        left: Int,
        right: Int,
        userAnswer: Int,
        now: Long,
    ) {
        dao.recordWrongAnswer(left = left, right = right, userAnswer = userAnswer, now = now)
    }

    override suspend fun recordReviewCorrect(
        left: Int,
        right: Int,
        now: Long,
    ) {
        dao.recordReviewCorrect(left = left, right = right, now = now)
    }

    override suspend fun deactivate(
        left: Int,
        right: Int,
        now: Long,
    ) {
        dao.deactivate(left = left, right = right, now = now)
    }

    override suspend fun clearActive(now: Long) {
        dao.clearActive(now = now)
    }
}

fun WrongAnswerEntity.toSummary(): WrongAnswerSummary =
    WrongAnswerSummary(
        left = left,
        right = right,
        wrongCount = wrongCount,
        reviewCorrectStreak = reviewCorrectStreak,
        lastUserAnswer = lastUserAnswer,
        lastWrongAt = lastWrongAt,
    )
