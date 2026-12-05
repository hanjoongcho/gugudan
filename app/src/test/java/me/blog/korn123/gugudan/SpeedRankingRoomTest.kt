package me.blog.korn123.gugudan

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.DefaultSpeedRankingRepository
import me.blog.korn123.gugudan.data.local.GugudanDatabase
import me.blog.korn123.gugudan.data.local.SpeedRankingDao
import me.blog.korn123.gugudan.data.local.SpeedRankingEntryEntity
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.SpeedRankingBoard
import me.blog.korn123.gugudan.model.SpeedRankingEntry
import me.blog.korn123.gugudan.model.TableScope
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 실제 Room/SQLite 위에서 10문제 최단시간 기록이 조합별 Top 10으로 저장·조회되는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpeedRankingRoomTest {
    private lateinit var database: GugudanDatabase
    private lateinit var dao: SpeedRankingDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, GugudanDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.speedRankingDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun entity(
        elapsedMillis: Long,
        nickname: String = "콩이",
        gameMode: GameMode = GameMode.STAGE_PRACTICE,
        achievedAt: Long = 1_000L,
        tableScope: TableScope = TableScope.BASIC,
        inputMode: InputMode = InputMode.MULTIPLE_CHOICE,
    ) = SpeedRankingEntryEntity(
        nickname = nickname,
        elapsedMillis = elapsedMillis,
        gameMode = gameMode.name,
        achievedAt = achievedAt,
        tableScope = tableScope.name,
        inputMode = inputMode.name,
    )

    @Test
    fun top_ordersByElapsedTimeThenAchievedAt() =
        runBlocking {
            dao.insert(entity(elapsedMillis = 12_000L, achievedAt = 5L))
            dao.insert(entity(elapsedMillis = 9_000L, achievedAt = 8L))
            dao.insert(entity(elapsedMillis = 9_000L, achievedAt = 3L))
            dao.insert(entity(elapsedMillis = 15_000L, achievedAt = 1L))

            val top = dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)

            assertEquals(listOf(9_000L, 9_000L, 12_000L, 15_000L), top.map { it.elapsedMillis })
            assertEquals(listOf(3L, 8L), top.take(2).map { it.achievedAt })
        }

    @Test
    fun top_limitsToTenAndSeparatesBoards() =
        runBlocking {
            (1..15).forEach { index ->
                dao.insertAndTrim(entity(elapsedMillis = 30_000L - index * 1_000L, achievedAt = index.toLong()), limit = 10)
            }
            dao.insert(entity(elapsedMillis = 5_000L, tableScope = TableScope.EXTENDED, inputMode = InputMode.KEYPAD))

            val basic = dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)
            val extended = dao.top(TableScope.EXTENDED.name, InputMode.KEYPAD.name, limit = 10)
            val extendedChoice = dao.top(TableScope.EXTENDED.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)

            assertEquals(10, basic.size)
            assertEquals(15_000L, basic.first().elapsedMillis)
            assertEquals(24_000L, basic.last().elapsedMillis)
            assertEquals(1, extended.size)
            assertEquals(5_000L, extended.single().elapsedMillis)
            assertTrue(extendedChoice.isEmpty())
        }

    @Test
    fun insertAndTrim_removesTheSlowestRecordOnly() =
        runBlocking {
            (1..10).forEach { index ->
                dao.insertAndTrim(entity(nickname = "기록$index", elapsedMillis = index * 1_000L, achievedAt = index.toLong()), limit = 10)
            }

            dao.insertAndTrim(entity(nickname = "은솔", elapsedMillis = 4_500L), limit = 10)

            val top = dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)
            assertEquals(10, top.size)
            assertEquals("은솔", top[4].nickname)
            assertEquals(9_000L, top.last().elapsedMillis)
            assertTrue(top.none { it.nickname == "기록10" })
        }

    @Test
    fun clear_removesOnlySelectedBoard() =
        runBlocking {
            dao.insert(entity(elapsedMillis = 12_000L))
            dao.insert(entity(elapsedMillis = 15_000L, inputMode = InputMode.KEYPAD))

            dao.clear(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name)

            assertTrue(dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, 10).isEmpty())
            assertEquals(1, dao.top(TableScope.BASIC.name, InputMode.KEYPAD.name, 10).size)
        }

    @Test
    fun repository_submitPersistsAcrossDatabaseReopen() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val databaseName = "speed-ranking-persistence.db"
            context.deleteDatabase(databaseName)

            val first = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            val submission =
                DefaultSpeedRankingRepository(first.speedRankingDao()).submit(
                    SpeedRankingEntry(
                        nickname = "은빈",
                        elapsedMillis = 11_200L,
                        gameMode = GameMode.RANDOM_QUIZ,
                        achievedAt = 7_000L,
                        tableScope = TableScope.EXTENDED,
                        inputMode = InputMode.KEYPAD,
                    ),
                )
            assertEquals(1, submission.rank)
            first.close()

            val reopened = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            val saved =
                DefaultSpeedRankingRepository(reopened.speedRankingDao())
                    .observeTop(SpeedRankingBoard(TableScope.EXTENDED, InputMode.KEYPAD))
                    .first()
            assertEquals(1, saved.size)
            assertEquals("은빈", saved.single().nickname)
            assertEquals(11_200L, saved.single().elapsedMillis)
            assertEquals(GameMode.RANDOM_QUIZ, saved.single().gameMode)
            assertEquals(TableScope.EXTENDED, saved.single().tableScope)
            assertEquals(InputMode.KEYPAD, saved.single().inputMode)
            reopened.close()
            context.deleteDatabase(databaseName)
            Unit
        }
}
