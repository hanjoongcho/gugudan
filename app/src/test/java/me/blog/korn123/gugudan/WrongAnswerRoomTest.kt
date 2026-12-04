package me.blog.korn123.gugudan

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.local.GugudanDatabase
import me.blog.korn123.gugudan.data.local.WrongAnswerDao
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 실제 Room/SQLite 위에서 DAO 쿼리가 동작하는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WrongAnswerRoomTest {
    private lateinit var database: GugudanDatabase
    private lateinit var dao: WrongAnswerDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, GugudanDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.wrongAnswerDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun recordWrongAnswer_storesRowAndActiveCount() =
        runBlocking {
            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 54, now = 1_000L)
            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 55, now = 2_000L)

            val saved = dao.getByProblem(7, 8)
            assertEquals(2, saved?.wrongCount)
            assertEquals(55, saved?.lastUserAnswer)
            assertEquals(2_000L, saved?.lastWrongAt)
            assertTrue(saved?.isActive == true)

            assertEquals(1, dao.observeActiveCount().first())
            assertEquals(listOf(7 to 8), dao.observeActiveWrongAnswers().first().map { it.left to it.right })
        }

    @Test
    fun recordReviewCorrect_releasesProblemButKeepsWrongCount() =
        runBlocking {
            dao.recordWrongAnswer(left = 6, right = 7, userAnswer = 40, now = 1_000L)

            dao.recordReviewCorrect(left = 6, right = 7, now = 3_000L)

            val saved = dao.getByProblem(6, 7)
            assertEquals(1, saved?.wrongCount)
            assertEquals(1, saved?.reviewCorrectStreak)
            assertFalse(saved?.isActive == true)
            assertEquals(3_000L, saved?.updatedAt)
            assertTrue(dao.getActiveWrongAnswers().isEmpty())
            assertEquals(0, dao.observeActiveCount().first())
        }

    @Test
    fun recordWrongAnswer_reactivatesReleasedProblem() =
        runBlocking {
            dao.recordWrongAnswer(left = 9, right = 9, userAnswer = 80, now = 1_000L)
            dao.recordReviewCorrect(left = 9, right = 9, now = 2_000L)

            dao.recordWrongAnswer(left = 9, right = 9, userAnswer = 79, now = 3_000L)

            val saved = dao.getByProblem(9, 9)
            assertEquals(2, saved?.wrongCount)
            assertEquals(0, saved?.reviewCorrectStreak)
            assertTrue(saved?.isActive == true)
            assertEquals(listOf(9 to 9), dao.getActiveWrongAnswers().map { it.left to it.right })
        }

    @Test
    fun clearActive_releasesAllActiveRows() =
        runBlocking {
            dao.recordWrongAnswer(left = 2, right = 3, userAnswer = 5, now = 100L)
            dao.recordWrongAnswer(left = 4, right = 5, userAnswer = 19, now = 200L)

            dao.clearActive(now = 500L)

            assertTrue(dao.getActiveWrongAnswers().isEmpty())
            assertEquals(1, dao.getByProblem(2, 3)?.wrongCount)
            assertEquals(1, dao.getByProblem(4, 5)?.wrongCount)
            assertEquals(500L, dao.getByProblem(2, 3)?.updatedAt)
        }

    @Test
    fun activeList_ordersByWrongCountAndLastWrongAt() =
        runBlocking {
            dao.recordWrongAnswer(left = 3, right = 4, userAnswer = 11, now = 100L)
            dao.recordWrongAnswer(left = 2, right = 9, userAnswer = 17, now = 400L)
            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 55, now = 200L)
            dao.recordWrongAnswer(left = 7, right = 8, userAnswer = 56, now = 300L)

            val active = dao.getActiveWrongAnswers()

            assertEquals(listOf(7 to 8, 2 to 9, 3 to 4), active.map { it.left to it.right })
        }

    @Test
    fun wrongAnswer_persistsAcrossDatabaseReopen() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val databaseName = "wrong-answer-persistence.db"
            context.deleteDatabase(databaseName)

            val first = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            first.wrongAnswerDao().recordWrongAnswer(left = 5, right = 8, userAnswer = 39, now = 9_000L)
            first.close()

            val reopened = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            val saved = reopened.wrongAnswerDao().getByProblem(5, 8)
            assertEquals(1, saved?.wrongCount)
            assertEquals(39, saved?.lastUserAnswer)
            assertEquals(9_000L, saved?.lastWrongAt)
            reopened.close()
            context.deleteDatabase(databaseName)
            Unit
        }
}
