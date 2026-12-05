package me.blog.korn123.gugudan

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.DefaultHallOfFameRepository
import me.blog.korn123.gugudan.data.local.GugudanDatabase
import me.blog.korn123.gugudan.data.local.HallOfFameDao
import me.blog.korn123.gugudan.data.local.HallOfFameEntryEntity
import me.blog.korn123.gugudan.model.HallOfFameBoard
import me.blog.korn123.gugudan.model.HallOfFameEntry
import me.blog.korn123.gugudan.model.InputMode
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
 * 실제 Room/SQLite 위에서 명예의 전당 기록이 조합별 Top 10으로 저장·조회되는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HallOfFameRoomTest {
    private lateinit var database: GugudanDatabase
    private lateinit var dao: HallOfFameDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, GugudanDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.hallOfFameDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun entity(
        score: Int,
        nickname: String = "콩이",
        accuracy: Int = 100,
        maxCombo: Int = 10,
        achievedAt: Long = 1_000L,
        tableScope: TableScope = TableScope.BASIC,
        inputMode: InputMode = InputMode.MULTIPLE_CHOICE,
    ) = HallOfFameEntryEntity(
        nickname = nickname,
        score = score,
        accuracy = accuracy,
        maxCombo = maxCombo,
        achievedAt = achievedAt,
        tableScope = tableScope.name,
        inputMode = inputMode.name,
    )

    @Test
    fun top_ordersByScoreAccuracyComboAndAchievedAt() =
        runBlocking {
            dao.insert(entity(score = 100, accuracy = 80, maxCombo = 5, achievedAt = 3L))
            dao.insert(entity(score = 100, accuracy = 100, maxCombo = 5, achievedAt = 2L))
            dao.insert(entity(score = 100, accuracy = 100, maxCombo = 5, achievedAt = 1L))
            dao.insert(entity(score = 100, accuracy = 100, maxCombo = 9, achievedAt = 4L))

            val top = dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)

            assertEquals(listOf(9, 5, 5, 5), top.map { it.maxCombo })
            assertEquals(listOf(1L, 2L, 3L), top.takeLast(3).map { it.achievedAt })
        }

    @Test
    fun top_limitsToTenAndSeparatesBoards() =
        runBlocking {
            (1..15).forEach { index ->
                dao.insertAndTrim(entity(score = index * 10, achievedAt = index.toLong()), limit = 10)
            }
            dao.insert(entity(score = 999, tableScope = TableScope.EXTENDED, inputMode = InputMode.KEYPAD))

            val basic = dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)
            val extended = dao.top(TableScope.EXTENDED.name, InputMode.KEYPAD.name, limit = 10)
            val extendedChoice = dao.top(TableScope.EXTENDED.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)

            assertEquals(10, basic.size)
            assertEquals(150, basic.first().score)
            assertEquals(60, basic.last().score)
            assertEquals(1, extended.size)
            assertEquals(999, extended.single().score)
            assertTrue(extendedChoice.isEmpty())
        }

    @Test
    fun insertAndTrim_removesTheLowestRecordOnly() =
        runBlocking {
            (1..10).forEach { index ->
                dao.insertAndTrim(entity(nickname = "기록$index", score = index * 10, achievedAt = index.toLong()), limit = 10)
            }

            dao.insertAndTrim(entity(nickname = "은솔", score = 500), limit = 10)

            val top = dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, limit = 10)
            assertEquals(10, top.size)
            assertEquals("은솔", top.first().nickname)
            assertEquals(20, top.last().score)
            assertTrue(top.none { it.nickname == "기록1" })
        }

    @Test
    fun clear_removesOnlySelectedBoard() =
        runBlocking {
            dao.insert(entity(score = 100))
            dao.insert(entity(score = 200, inputMode = InputMode.KEYPAD))

            dao.clear(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name)

            assertTrue(dao.top(TableScope.BASIC.name, InputMode.MULTIPLE_CHOICE.name, 10).isEmpty())
            assertEquals(1, dao.top(TableScope.BASIC.name, InputMode.KEYPAD.name, 10).size)
        }

    @Test
    fun repository_submitPersistsAcrossDatabaseReopen() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val databaseName = "hall-of-fame-persistence.db"
            context.deleteDatabase(databaseName)

            val first = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            val submission =
                DefaultHallOfFameRepository(first.hallOfFameDao()).submit(
                    HallOfFameEntry(
                        nickname = "은빈",
                        score = 140,
                        accuracy = 90,
                        maxCombo = 12,
                        achievedAt = 7_000L,
                        tableScope = TableScope.EXTENDED,
                        inputMode = InputMode.KEYPAD,
                    ),
                )
            assertEquals(1, submission.rank)
            first.close()

            val reopened = Room.databaseBuilder(context, GugudanDatabase::class.java, databaseName).build()
            val saved =
                DefaultHallOfFameRepository(reopened.hallOfFameDao())
                    .observeTop(HallOfFameBoard(TableScope.EXTENDED, InputMode.KEYPAD))
                    .first()
            assertEquals(1, saved.size)
            assertEquals("은빈", saved.single().nickname)
            assertEquals(140, saved.single().score)
            assertEquals(90, saved.single().accuracy)
            assertEquals(12, saved.single().maxCombo)
            assertEquals(TableScope.EXTENDED, saved.single().tableScope)
            assertEquals(InputMode.KEYPAD, saved.single().inputMode)
            reopened.close()
            context.deleteDatabase(databaseName)
            Unit
        }
}
