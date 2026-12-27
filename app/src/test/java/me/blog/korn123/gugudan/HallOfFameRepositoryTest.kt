package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.DefaultHallOfFameRepository
import me.blog.korn123.gugudan.model.HallOfFameBoard
import me.blog.korn123.gugudan.model.HallOfFameEntry
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.TableScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HallOfFameRepositoryTest {
    private val dao = FakeHallOfFameDao()
    private val repository = DefaultHallOfFameRepository(dao)
    private val basicBoard = HallOfFameBoard(TableScope.BASIC, InputMode.MULTIPLE_CHOICE)

    private fun entry(
        nickname: String = "은솔",
        score: Int,
        accuracy: Int = 100,
        maxCombo: Int = 10,
        achievedAt: Long = 1_000L,
        tableScope: TableScope = TableScope.BASIC,
        inputMode: InputMode = InputMode.MULTIPLE_CHOICE,
    ) = HallOfFameEntry(
        nickname = nickname,
        score = score,
        accuracy = accuracy,
        maxCombo = maxCombo,
        achievedAt = achievedAt,
        tableScope = tableScope,
        inputMode = inputMode,
    )

    @Test
    fun submit_onEmptyBoardStoresEntryAtFirstPlace() =
        runBlocking {
            val submission = repository.submit(entry(score = 120))

            assertEquals(1, submission.rank)
            assertTrue(submission.isTopTen)
            assertEquals("은솔", submission.entry.nickname)
            assertEquals(120, submission.entry.score)
            assertEquals(1, dao.all().size)
            assertEquals(120, repository.top(basicBoard).single().score)
        }

    @Test
    fun submit_keepsOnlyTopTenPerBoard() =
        runBlocking {
            (1..12).forEach { index ->
                repository.submit(entry(score = index * 10, achievedAt = index.toLong()))
            }

            val top = repository.top(basicBoard)

            assertEquals(10, top.size)
            assertEquals(120, top.first().score)
            assertEquals(30, top.last().score)
            assertEquals(10, dao.all().size)
        }

    @Test
    fun submit_outsideTopTenIsNotStored() =
        runBlocking {
            (1..10).forEach { index ->
                repository.submit(entry(score = index * 10, achievedAt = index.toLong()))
            }

            val submission = repository.submit(entry(score = 5))

            assertNull(submission.rank)
            assertFalse(submission.isTopTen)
            assertEquals(10, dao.all().size)
            assertEquals(10, repository.top(basicBoard).size)
        }

    @Test
    fun submit_betterRecordPushesOutTheLowest() =
        runBlocking {
            (1..10).forEach { index ->
                repository.submit(entry(nickname = "기록$index", score = index * 10, achievedAt = index.toLong()))
            }

            val submission = repository.submit(entry(nickname = "은빈", score = 500))

            assertEquals(1, submission.rank)
            val top = repository.top(basicBoard)
            assertEquals(10, top.size)
            assertEquals("은빈", top.first().nickname)
            assertEquals(20, top.last().score)
            assertTrue(dao.all().none { it.nickname == "기록1" })
        }

    @Test
    fun submit_keepsFourBoardsSeparate() =
        runBlocking {
            repository.submit(entry(score = 100, tableScope = TableScope.BASIC, inputMode = InputMode.MULTIPLE_CHOICE))
            repository.submit(entry(score = 200, tableScope = TableScope.BASIC, inputMode = InputMode.KEYPAD))
            repository.submit(entry(score = 300, tableScope = TableScope.EXTENDED, inputMode = InputMode.MULTIPLE_CHOICE))
            repository.submit(entry(score = 400, tableScope = TableScope.EXTENDED, inputMode = InputMode.KEYPAD))

            assertEquals(100, repository.top(HallOfFameBoard(TableScope.BASIC, InputMode.MULTIPLE_CHOICE)).single().score)
            assertEquals(200, repository.top(HallOfFameBoard(TableScope.BASIC, InputMode.KEYPAD)).single().score)
            assertEquals(300, repository.top(HallOfFameBoard(TableScope.EXTENDED, InputMode.MULTIPLE_CHOICE)).single().score)
            assertEquals(400, repository.top(HallOfFameBoard(TableScope.EXTENDED, InputMode.KEYPAD)).single().score)
            assertEquals(4, dao.all().size)
        }

    @Test
    fun submit_keepsGridModesSeparateFromExistingMultipleChoiceBoard() =
        runBlocking {
            repository.submit(entry(score = 100, inputMode = InputMode.MULTIPLE_CHOICE))
            repository.submit(entry(score = 200, inputMode = InputMode.GRID_3X3))
            repository.submit(entry(score = 300, inputMode = InputMode.GRID_4X4))

            assertEquals(100, repository.top(HallOfFameBoard(TableScope.BASIC, InputMode.MULTIPLE_CHOICE)).single().score)
            assertEquals(200, repository.top(HallOfFameBoard(TableScope.BASIC, InputMode.GRID_3X3)).single().score)
            assertEquals(300, repository.top(HallOfFameBoard(TableScope.BASIC, InputMode.GRID_4X4)).single().score)
            assertEquals(3, dao.all().size)
        }

    @Test
    fun observeTop_emitsRankedBoard() =
        runBlocking {
            repository.submit(entry(score = 40, achievedAt = 1L))
            repository.submit(entry(score = 90, achievedAt = 2L))
            repository.submit(entry(score = 60, achievedAt = 3L))

            val observed = repository.observeTop(basicBoard).first()

            assertEquals(listOf(90, 60, 40), observed.map { it.score })
            assertEquals(TableScope.BASIC, observed.first().tableScope)
            assertEquals(InputMode.MULTIPLE_CHOICE, observed.first().inputMode)
        }

    @Test
    fun clear_removesOnlySelectedBoard() =
        runBlocking {
            repository.submit(entry(score = 100))
            repository.submit(entry(score = 200, inputMode = InputMode.KEYPAD))

            repository.clear(basicBoard)

            assertTrue(repository.top(basicBoard).isEmpty())
            assertEquals(200, repository.top(HallOfFameBoard(TableScope.BASIC, InputMode.KEYPAD)).single().score)
        }
}
