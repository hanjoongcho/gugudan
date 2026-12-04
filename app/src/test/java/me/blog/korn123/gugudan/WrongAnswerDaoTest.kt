package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.local.WrongAnswerEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WrongAnswerDaoTest {
    @Test
    fun recordWrongAnswer_insertsNewActiveRow() =
        runBlocking {
            val dao = FakeWrongAnswerDao()

            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 54, now = 1_000L)

            val saved = dao.row(7, 8)
            assertEquals(1, saved?.wrongCount)
            assertEquals(0, saved?.reviewCorrectStreak)
            assertTrue(saved?.isActive == true)
            assertEquals(54, saved?.lastUserAnswer)
            assertEquals(1_000L, saved?.lastWrongAt)
            assertEquals(1_000L, saved?.updatedAt)
            assertEquals(listOf(7 to 8), dao.getActiveWrongAnswers().map { it.left to it.right })
        }

    @Test
    fun recordWrongAnswer_accumulatesCountAndReactivatesReleasedProblem() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            dao.upsert(
                WrongAnswerEntity(
                    left = 6,
                    right = 7,
                    wrongCount = 3,
                    reviewCorrectStreak = 2,
                    isActive = false,
                    lastUserAnswer = 40,
                    lastWrongAt = 500L,
                    updatedAt = 900L,
                ),
            )

            dao.recordWrongAnswer(left = 6, right = 7, userAnswer = 41, now = 2_000L)

            val saved = dao.row(6, 7)
            assertEquals(4, saved?.wrongCount)
            assertEquals("복습 연속 정답은 오답 시 초기화", 0, saved?.reviewCorrectStreak)
            assertTrue(saved?.isActive == true)
            assertEquals(41, saved?.lastUserAnswer)
            assertEquals(2_000L, saved?.lastWrongAt)
            assertEquals(2_000L, saved?.updatedAt)
            assertEquals(1, dao.observeActiveCount().first())
        }

    @Test
    fun recordReviewCorrect_releasesProblemAfterFirstCorrectAndKeepsHistory() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 54, now = 1_000L)

            dao.recordReviewCorrect(left = 7, right = 8, now = 3_000L)

            val saved = dao.row(7, 8)
            assertEquals(1, saved?.wrongCount)
            assertEquals(1, saved?.reviewCorrectStreak)
            assertFalse(saved?.isActive == true)
            assertEquals(3_000L, saved?.updatedAt)
            assertTrue(dao.getActiveWrongAnswers().isEmpty())
            assertEquals(0, dao.observeActiveCount().first())
        }

    @Test
    fun recordReviewCorrect_ignoresUnknownProblem() =
        runBlocking {
            val dao = FakeWrongAnswerDao()

            dao.recordReviewCorrect(left = 2, right = 3, now = 1_000L)

            assertNull(dao.row(2, 3))
        }

    @Test
    fun deactivate_releasesOnlySelectedProblem() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            dao.recordWrongAnswer(left = 2, right = 3, userAnswer = 5, now = 100L)
            dao.recordWrongAnswer(left = 4, right = 5, userAnswer = 19, now = 200L)

            dao.deactivate(left = 2, right = 3, now = 300L)

            assertFalse(dao.row(2, 3)?.isActive == true)
            assertTrue(dao.row(4, 5)?.isActive == true)
            assertEquals(listOf(4 to 5), dao.getActiveWrongAnswers().map { it.left to it.right })
        }

    @Test
    fun clearActive_releasesEverythingButKeepsWrongCounts() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            dao.recordWrongAnswer(left = 2, right = 3, userAnswer = 5, now = 100L)
            dao.recordWrongAnswer(left = 2, right = 3, userAnswer = 6, now = 150L)
            dao.recordWrongAnswer(left = 9, right = 9, userAnswer = 80, now = 200L)

            dao.clearActive(now = 400L)

            assertTrue(dao.getActiveWrongAnswers().isEmpty())
            assertEquals(2, dao.row(2, 3)?.wrongCount)
            assertEquals(400L, dao.row(2, 3)?.updatedAt)
            assertEquals(1, dao.row(9, 9)?.wrongCount)
        }

    @Test
    fun observeActiveWrongAnswers_ordersByWrongCountThenRecentWrong() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            dao.recordWrongAnswer(left = 3, right = 4, userAnswer = 11, now = 100L)
            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 55, now = 200L)
            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 54, now = 300L)
            dao.recordWrongAnswer(left = 2, right = 9, userAnswer = 17, now = 400L)

            val active = dao.observeActiveWrongAnswers().first()

            assertEquals(listOf(7 to 8, 2 to 9, 3 to 4), active.map { it.left to it.right })
        }
}
