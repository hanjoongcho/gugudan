package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.DefaultWrongAnswerRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WrongAnswerRepositoryTest {
    @Test
    fun observeActiveWrongAnswers_mapsEntitiesToSummaries() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            val repository = DefaultWrongAnswerRepository(dao)
            repository.recordWrongAnswer(left = 7, right = 8, userAnswer = 54, now = 1_000L)

            val summaries = repository.observeActiveWrongAnswers().first()

            assertEquals(1, summaries.size)
            val summary = summaries.first()
            assertEquals(7, summary.left)
            assertEquals(8, summary.right)
            assertEquals("7 × 8", summary.expression)
            assertEquals(56, summary.answer)
            assertEquals(1, summary.wrongCount)
            assertEquals(54, summary.lastUserAnswer)
            assertEquals(1_000L, summary.lastWrongAt)
        }

    @Test
    fun recordReviewCorrect_removesProblemFromActiveListAndCount() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            val repository = DefaultWrongAnswerRepository(dao)
            repository.recordWrongAnswer(left = 6, right = 7, userAnswer = 40, now = 100L)
            repository.recordWrongAnswer(left = 8, right = 9, userAnswer = 71, now = 200L)

            repository.recordReviewCorrect(left = 6, right = 7, now = 300L)

            assertEquals(listOf(8 to 9), repository.getActiveWrongAnswers().map { it.left to it.right })
            assertEquals(1, repository.observeActiveCount().first())
            assertEquals(1, dao.row(6, 7)?.wrongCount)
        }

    @Test
    fun clearActive_keepsRowsForHistory() =
        runBlocking {
            val dao = FakeWrongAnswerDao()
            val repository = DefaultWrongAnswerRepository(dao)
            repository.recordWrongAnswer(left = 9, right = 9, userAnswer = 80, now = 100L)

            repository.clearActive(now = 500L)

            assertTrue(repository.getActiveWrongAnswers().isEmpty())
            assertEquals(1, dao.row(9, 9)?.wrongCount)
            assertEquals(500L, dao.row(9, 9)?.updatedAt)
        }
}
