package me.blog.korn123.gugudan

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.DefaultTableMasteryRepository
import me.blog.korn123.gugudan.data.local.GugudanDatabase
import me.blog.korn123.gugudan.data.local.TableMasteryDao
import me.blog.korn123.gugudan.data.local.TableMasteryEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 실제 Room/SQLite 위에서 단별 정복 기록이 저장·조회되는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TableMasteryRoomTest {
    private lateinit var database: GugudanDatabase
    private lateinit var dao: TableMasteryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, GugudanDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.tableMasteryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upsert_keepsOneRowPerDan() =
        runBlocking {
            dao.upsert(TableMasteryEntity(dan = 3, bestAccuracy = 80, bestStars = 2, attemptCount = 1, lastPlayedAt = 100L))
            dao.upsert(TableMasteryEntity(dan = 3, bestAccuracy = 100, bestStars = 3, attemptCount = 2, lastPlayedAt = 200L))

            val saved = dao.getByDan(3)
            assertEquals(100, saved?.bestAccuracy)
            assertEquals(3, saved?.bestStars)
            assertEquals(2, saved?.attemptCount)
            assertEquals(200L, saved?.lastPlayedAt)
            assertEquals(1, dao.getAll().size)
        }

    @Test
    fun observeAll_ordersByDan() =
        runBlocking {
            dao.upsert(TableMasteryEntity(dan = 9, bestStars = 1, bestAccuracy = 40))
            dao.upsert(TableMasteryEntity(dan = 2, bestStars = 2, bestAccuracy = 80))
            dao.upsert(TableMasteryEntity(dan = 5, bestStars = 3, bestAccuracy = 100))

            val observed = dao.observeAll().first()

            assertEquals(listOf(2, 5, 9), observed.map { it.dan })
        }

    @Test
    fun repository_recordPractice_updatesBestRecordWithoutRegression() =
        runBlocking {
            val repository = DefaultTableMasteryRepository(dao)

            repository.recordPractice(dan = 6, accuracy = 80, now = 1_000L)
            val second = repository.recordPractice(dan = 6, accuracy = 40, now = 2_000L)
            val third = repository.recordPractice(dan = 6, accuracy = 100, now = 3_000L)

            assertEquals(80, second.mastery.bestAccuracy)
            assertEquals(2, second.mastery.bestStars)
            assertEquals(100, third.mastery.bestAccuracy)
            assertEquals(3, third.mastery.bestStars)
            assertEquals(3, third.mastery.attemptCount)

            val saved = dao.getByDan(6)
            assertEquals(100, saved?.bestAccuracy)
            assertEquals(3, saved?.bestStars)
            assertEquals(3, saved?.attemptCount)
            assertEquals(3_000L, saved?.lastPlayedAt)
        }

    @Test
    fun getByDan_returnsNullBeforePractice() =
        runBlocking {
            assertNull(dao.getByDan(8))
        }

    @Test
    fun tableMastery_persistsAcrossDatabaseReopen() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val databaseName = "table-mastery-persistence.db"
            context.deleteDatabase(databaseName)

            val first = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            DefaultTableMasteryRepository(first.tableMasteryDao())
                .recordPractice(dan = 7, accuracy = 90, now = 9_000L)
            first.close()

            val reopened = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            val saved = reopened.tableMasteryDao().getByDan(7)
            assertEquals(90, saved?.bestAccuracy)
            assertEquals(2, saved?.bestStars)
            assertEquals(1, saved?.attemptCount)
            assertEquals(9_000L, saved?.lastPlayedAt)
            reopened.close()
            context.deleteDatabase(databaseName)
            Unit
        }
}
