package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.HallOfFameRules
import me.blog.korn123.gugudan.model.HallOfFameEntry
import me.blog.korn123.gugudan.model.InputMode
import me.blog.korn123.gugudan.model.TableScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HallOfFameRulesTest {
    private fun entry(
        score: Int,
        accuracy: Int = 100,
        maxCombo: Int = 10,
        achievedAt: Long = 1_000L,
        id: Long = 0L,
        nickname: String = "콩이",
        inputMode: InputMode = InputMode.MULTIPLE_CHOICE,
    ) = HallOfFameEntry(
        id = id,
        nickname = nickname,
        score = score,
        accuracy = accuracy,
        maxCombo = maxCombo,
        achievedAt = achievedAt,
        tableScope = TableScope.BASIC,
        inputMode = inputMode,
    )

    @Test
    fun ranked_ordersByScoreDescending() {
        val ranked = HallOfFameRules.ranked(listOf(entry(score = 120), entry(score = 300), entry(score = 40)))

        assertEquals(listOf(300, 120, 40), ranked.map { it.score })
    }

    @Test
    fun ranked_breaksScoreTiesByAccuracyThenComboThenEarlyAchievement() {
        val entries =
            listOf(
                entry(score = 200, accuracy = 90, maxCombo = 12, achievedAt = 500L),
                entry(score = 200, accuracy = 95, maxCombo = 8, achievedAt = 900L),
                entry(score = 200, accuracy = 95, maxCombo = 15, achievedAt = 1_500L),
                entry(score = 200, accuracy = 95, maxCombo = 15, achievedAt = 1_200L),
            )

        val ranked = HallOfFameRules.ranked(entries)

        assertEquals(listOf(1_200L, 1_500L, 900L, 500L), ranked.map { it.achievedAt })
    }

    @Test
    fun ranked_keepsOnlyTopTen() {
        val entries = (1..15).map { index -> entry(score = index * 10, achievedAt = index.toLong()) }

        val ranked = HallOfFameRules.ranked(entries)

        assertEquals(HallOfFameRules.TOP_SIZE, ranked.size)
        assertEquals(150, ranked.first().score)
        assertEquals(60, ranked.last().score)
    }

    @Test
    fun rankPosition_countsBetterRecordsAndRejectsBeyondTopTen() {
        val existing = (1..10).map { index -> entry(score = index * 10, achievedAt = index.toLong()) }

        assertEquals(1, HallOfFameRules.rankPosition(existing, entry(score = 500)))
        assertEquals(6, HallOfFameRules.rankPosition(existing, entry(score = 55)))
        assertEquals(11, HallOfFameRules.rankPosition(existing, entry(score = 5)))
    }

    @Test
    fun rankPosition_onEmptyBoardIsFirst() {
        assertEquals(1, HallOfFameRules.rankPosition(emptyList(), entry(score = 10)))
    }

    @Test
    fun rankOf_findsStoredRankByIdAndIgnoresOutside() {
        val entries =
            listOf(
                entry(id = 1L, score = 100, achievedAt = 1L),
                entry(id = 2L, score = 300, achievedAt = 2L),
                entry(id = 3L, score = 50, achievedAt = 3L),
            )

        assertEquals(1, HallOfFameRules.rankOf(entries, id = 2L))
        assertEquals(3, HallOfFameRules.rankOf(entries, id = 3L))
        assertNull(HallOfFameRules.rankOf(entries, id = 99L))
    }

    @Test
    fun normalizeNickname_trimsCollapsesSpacesAndLimitsLength() {
        assertEquals("은솔", HallOfFameRules.normalizeNickname("  은솔  "))
        assertEquals("은솔 콩이", HallOfFameRules.normalizeNickname("은솔   콩이"))
        assertEquals(
            HallOfFameRules.NICKNAME_MAX_LENGTH,
            HallOfFameRules.normalizeNickname("가".repeat(30))?.length,
        )
        assertNull(HallOfFameRules.normalizeNickname("   "))
    }
}
