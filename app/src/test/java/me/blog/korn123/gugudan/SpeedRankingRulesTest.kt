package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.SpeedRankingRules
import me.blog.korn123.gugudan.model.GameMode
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.SpeedRankingEntry
import me.blog.korn123.gugudan.model.TableScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedRankingRulesTest {
    private fun entry(
        id: Long = 0L,
        elapsedMillis: Long,
        achievedAt: Long = 1_000L,
        nickname: String = "은솔",
    ) = SpeedRankingEntry(
        id = id,
        nickname = nickname,
        elapsedMillis = elapsedMillis,
        gameMode = GameMode.STAGE_PRACTICE,
        achievedAt = achievedAt,
        tableScope = TableScope.BASIC,
        inputMode = InputMode.MULTIPLE_CHOICE,
    )

    @Test
    fun formatSeconds_showsOneDecimalPlace() {
        assertEquals("0.0", SpeedRankingRules.formatSeconds(0L))
        assertEquals("12.4", SpeedRankingRules.formatSeconds(12_400L))
        assertEquals("1.2", SpeedRankingRules.formatSeconds(1_234L))
        assertEquals("10.0", SpeedRankingRules.formatSeconds(9_999L))
        assertEquals("0.1", SpeedRankingRules.formatSeconds(60L))
    }

    @Test
    fun formatSeconds_neverShowsNegativeTime() {
        assertEquals("0.0", SpeedRankingRules.formatSeconds(-5_000L))
    }

    @Test
    fun eligible_onlyWhenAllTenQuestionsAreCorrect() {
        assertTrue(SpeedRankingRules.isEligible(correctCount = 10, totalCount = 10))
        assertFalse(SpeedRankingRules.isEligible(correctCount = 9, totalCount = 10))
        assertFalse(SpeedRankingRules.isEligible(correctCount = 10, totalCount = 9))
        assertFalse(SpeedRankingRules.isEligible(correctCount = 0, totalCount = 0))
        assertFalse(SpeedRankingRules.isEligible(correctCount = 11, totalCount = 11))
    }

    @Test
    fun ranked_sortsByShortestTimeThenEarliestAchievement() {
        val entries =
            listOf(
                entry(id = 1L, elapsedMillis = 12_000L, achievedAt = 5L),
                entry(id = 2L, elapsedMillis = 9_000L, achievedAt = 8L),
                entry(id = 3L, elapsedMillis = 9_000L, achievedAt = 3L),
                entry(id = 4L, elapsedMillis = 15_000L, achievedAt = 1L),
            )

        val ranked = SpeedRankingRules.ranked(entries)

        assertEquals(listOf(3L, 2L, 1L, 4L), ranked.map { it.id })
    }

    @Test
    fun ranked_keepsOnlyTopTen() {
        val entries = (1..12).map { index -> entry(id = index.toLong(), elapsedMillis = index * 1_000L) }

        val ranked = SpeedRankingRules.ranked(entries)

        assertEquals(SpeedRankingRules.TOP_SIZE, ranked.size)
        assertEquals(1_000L, ranked.first().elapsedMillis)
        assertEquals(10_000L, ranked.last().elapsedMillis)
    }

    @Test
    fun rankPosition_countsFasterRecordsAhead() {
        val existing =
            listOf(
                entry(id = 1L, elapsedMillis = 8_000L, achievedAt = 1L),
                entry(id = 2L, elapsedMillis = 10_000L, achievedAt = 1L),
            )

        assertEquals(1, SpeedRankingRules.rankPosition(existing, entry(elapsedMillis = 7_500L)))
        assertEquals(2, SpeedRankingRules.rankPosition(existing, entry(elapsedMillis = 9_000L)))
        assertEquals(3, SpeedRankingRules.rankPosition(existing, entry(elapsedMillis = 11_000L)))
    }

    @Test
    fun rankPosition_tieGoesBehindEarlierRecord() {
        val existing = listOf(entry(id = 1L, elapsedMillis = 10_000L, achievedAt = 1L))

        assertEquals(2, SpeedRankingRules.rankPosition(existing, entry(elapsedMillis = 10_000L, achievedAt = 2L)))
        assertEquals(1, SpeedRankingRules.rankPosition(existing, entry(elapsedMillis = 10_000L, achievedAt = 0L)))
    }

    @Test
    fun rankOf_findsStoredRecordOrNullOutsideTopTen() {
        val entries =
            (1..11).map { index ->
                entry(id = index.toLong(), elapsedMillis = index * 1_000L)
            }

        assertEquals(1, SpeedRankingRules.rankOf(entries, 1L))
        assertEquals(10, SpeedRankingRules.rankOf(entries, 10L))
        assertNull(SpeedRankingRules.rankOf(entries, 11L))
        assertNull(SpeedRankingRules.rankOf(entries, 99L))
    }
}
