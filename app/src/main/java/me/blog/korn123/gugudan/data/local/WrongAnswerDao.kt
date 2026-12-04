package me.blog.korn123.gugudan.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import me.blog.korn123.gugudan.domain.WrongAnswerRules

@Dao
abstract class WrongAnswerDao {
    /** 복습이 필요한(활성) 오답을 오답이 많은 순서로 관찰합니다. */
    @Query(
        """
        SELECT * FROM wrong_answers
        WHERE is_active = 1
        ORDER BY wrong_count DESC, last_wrong_at DESC, `left` ASC, `right` ASC
        """,
    )
    abstract fun observeActiveWrongAnswers(): Flow<List<WrongAnswerEntity>>

    /** 홈 화면 배지에 쓸 현재 복습 대상 개수입니다. */
    @Query("SELECT COUNT(*) FROM wrong_answers WHERE is_active = 1")
    abstract fun observeActiveCount(): Flow<Int>

    /** 복습 문제를 만들 때 한 번 읽어 오는 활성 오답 목록입니다. */
    @Query(
        """
        SELECT * FROM wrong_answers
        WHERE is_active = 1
        ORDER BY wrong_count DESC, last_wrong_at DESC, `left` ASC, `right` ASC
        """,
    )
    abstract suspend fun getActiveWrongAnswers(): List<WrongAnswerEntity>

    @Query("SELECT * FROM wrong_answers WHERE `left` = :left AND `right` = :right LIMIT 1")
    abstract suspend fun getByProblem(left: Int, right: Int): WrongAnswerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(wrongAnswer: WrongAnswerEntity)

    /**
     * 오답 한 건을 기록합니다. 처음 틀린 문제면 새로 만들고, 이미 있으면
     * 누적 횟수를 늘리고 복습 상태를 다시 활성화합니다.
     */
    @Transaction
    open suspend fun recordWrongAnswer(
        left: Int,
        right: Int,
        userAnswer: Int,
        now: Long,
    ) {
        val existing = getByProblem(left, right)
        val updated =
            if (existing == null) {
                WrongAnswerEntity(
                    left = left,
                    right = right,
                    wrongCount = 1,
                    reviewCorrectStreak = 0,
                    isActive = true,
                    lastUserAnswer = userAnswer,
                    lastWrongAt = now,
                    updatedAt = now,
                )
            } else {
                existing.copy(
                    wrongCount = existing.wrongCount + 1,
                    reviewCorrectStreak = 0,
                    isActive = true,
                    lastUserAnswer = userAnswer,
                    lastWrongAt = now,
                    updatedAt = now,
                )
            }
        upsert(updated)
    }

    /**
     * 복습에서 정답을 맞혔을 때 연속 정답 횟수를 올립니다. 기준 횟수에
     * 도달하면 오답 노트에서 해제하지만 누적 오답 이력은 유지합니다.
     */
    @Transaction
    open suspend fun recordReviewCorrect(
        left: Int,
        right: Int,
        now: Long,
    ) {
        val existing = getByProblem(left, right) ?: return
        val nextStreak = existing.reviewCorrectStreak + 1
        upsert(
            existing.copy(
                reviewCorrectStreak = nextStreak,
                isActive = nextStreak < WrongAnswerRules.REVIEW_CORRECT_STREAK_TO_RELEASE,
                updatedAt = now,
            ),
        )
    }

    /** 사용자가 오답 노트에서 문제 한 건을 직접 해제합니다. */
    @Query(
        """
        UPDATE wrong_answers
        SET is_active = 0, updated_at = :now
        WHERE `left` = :left AND `right` = :right
        """,
    )
    abstract suspend fun deactivate(left: Int, right: Int, now: Long)

    /** 오답 노트의 활성 문제를 모두 해제합니다. 누적 이력은 남습니다. */
    @Query("UPDATE wrong_answers SET is_active = 0, updated_at = :now WHERE is_active = 1")
    abstract suspend fun clearActive(now: Long)
}
