package me.blog.korn123.gugudan

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.gugudan.data.DefaultSpeedRankingRepository
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.SpeedRankingBoard
import me.blog.korn123.gugudan.model.SpeedRankingEntry
import me.blog.korn123.gugudan.model.TableScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedRankingRepositoryTest {
    private val dao = FakeSpeedRankingDao()
    private val repository = DefaultSpeedRankingRepository(dao)
    private val basicBoard = SpeedRankingBoard(TableScope.BASIC, InputMode.MULTIPLE_CHOICE)

    private fun entry(
        nickname: String = "은솔",
        elapsedMillis: Long,
        achievedAt: Long = 1_000L,
        gameMode: GameMode = GameMode.STAGE_PRACTICE,
        tableScope: TableScope = TableScope.BASIC,
        inputMode: InputMode = InputMode.MULTIPLE_CHOICE,
    ) = SpeedRankingEntry(
        nickname = nickname,
        elapsedMillis = elapsedMillis,
        gameMode = gameMode,
        achievedAt = achievedAt,
        tableScope = tableScope,
        inputMode = inputMode,
    )

    @Test
    fun submit_onEmptyBoardStoresEntryAtFirstPlace() =
        runBlocking {
            val submission = repository.submit(entry(elapsedMillis = 12_400L))

            assertEquals(1, submission.rank)
            assertTrue(submission.isTopTen)
            assertTrue(submission.isNewRecord)
            assertEquals("은솔", submission.entry.nickname)
            assertEquals(12_400L, submission.entry.elapsedMillis)
            assertEquals(1, dao.all().size)
            assertEquals(12_400L, repository.top(basicBoard).single().elapsedMillis)
        }

    @Test
    fun submit_keepsFastestTenPerBoard() =
        runBlocking {
            (1..12).forEach { index ->
                repository.submit(entry(elapsedMillis = 20_000L - index * 1_000L, achievedAt = index.toLong()))
            }

            val top = repository.top(basicBoard)

            assertEquals(10, top.size)
            assertEquals(8_000L, top.first().elapsedMillis)
            assertEquals(17_000L, top.last().elapsedMillis)
            assertEquals(10, dao.all().size)
        }

    @Test
    fun submit_outsideTopTenIsNotStored() =
        runBlocking {
            (1..10).forEach { index ->
                repository.submit(entry(elapsedMillis = index * 1_000L, achievedAt = index.toLong()))
            }

            val submission = repository.submit(entry(elapsedMillis = 30_000L))

            assertNull(submission.rank)
            assertFalse(submission.isTopTen)
            assertEquals(10, dao.all().size)
            assertEquals(10, repository.top(basicBoard).size)
        }

    @Test
    fun submit_fasterRecordPushesOutTheSlowest() =
        runBlocking {
            (1..10).forEach { index ->
                repository.submit(entry(nickname = "기록$index", elapsedMillis = index * 1_000L, achievedAt = index.toLong()))
            }

            val submission = repository.submit(entry(nickname = "은빈", elapsedMillis = 5_500L))

            assertEquals(6, submission.rank)
            val top = repository.top(basicBoard)
            assertEquals(10, top.size)
            assertEquals(1_000L, top.first().elapsedMillis)
            assertEquals(9_000L, top.last().elapsedMillis)
            assertTrue(dao.all().none { it.nickname == "기록10" })
        }

    @Test
    fun submit_keepsFourBoardsSeparate() =
        runBlocking {
            repository.submit(entry(elapsedMillis = 12_000L, tableScope = TableScope.BASIC, inputMode = InputMode.MULTIPLE_CHOICE))
            repository.submit(entry(elapsedMillis = 11_000L, tableScope = TableScope.BASIC, inputMode = InputMode.KEYPAD))
            repository.submit(entry(elapsedMillis = 25_000L, tableScope = TableScope.EXTENDED, inputMode = InputMode.MULTIPLE_CHOICE))
            repository.submit(entry(elapsedMillis = 24_000L, tableScope = TableScope.EXTENDED, inputMode = InputMode.KEYPAD))

            assertEquals(12_000L, repository.top(SpeedRankingBoard(TableScope.BASIC, InputMode.MULTIPLE_CHOICE)).single().elapsedMillis)
            assertEquals(11_000L, repository.top(SpeedRankingBoard(TableScope.BASIC, InputMode.KEYPAD)).single().elapsedMillis)
            assertEquals(25_000L, repository.top(SpeedRankingBoard(TableScope.EXTENDED, InputMode.MULTIPLE_CHOICE)).single().elapsedMillis)
            assertEquals(24_000L, repository.top(SpeedRankingBoard(TableScope.EXTENDED, InputMode.KEYPAD)).single().elapsedMillis)
            assertEquals(4, dao.all().size)
        }

    @Test
    fun observeTop_emitsRankedBoardWithGameMode() =
        runBlocking {
            repository.submit(entry(elapsedMillis = 14_000L, achievedAt = 1L, gameMode = GameMode.RANDOM_QUIZ))
            repository.submit(entry(elapsedMillis = 11_000L, achievedAt = 2L, gameMode = GameMode.STAGE_PRACTICE))
            repository.submit(entry(elapsedMillis = 13_000L, achievedAt = 3L, gameMode = GameMode.RANDOM_QUIZ))

            val observed = repository.observeTop(basicBoard).first()

            assertEquals(listOf(11_000L, 13_000L, 14_000L), observed.map { it.elapsedMillis })
            assertEquals(listOf(GameMode.STAGE_PRACTICE, GameMode.RANDOM_QUIZ, GameMode.RANDOM_QUIZ), observed.map { it.gameMode })
            assertEquals(TableScope.BASIC, observed.first().tableScope)
            assertEquals(InputMode.MULTIPLE_CHOICE, observed.first().inputMode)
        }

    @Test
    fun clear_removesOnlySelectedBoard() =
        runBlocking {
            repository.submit(entry(elapsedMillis = 12_000L))
            repository.submit(entry(elapsedMillis = 15_000L, inputMode = InputMode.KEYPAD))

            repository.clear(basicBoard)

            assertTrue(repository.top(basicBoard).isEmpty())
            assertEquals(15_000L, repository.top(SpeedRankingBoard(TableScope.BASIC, InputMode.KEYPAD)).single().elapsedMillis)
        }
}
