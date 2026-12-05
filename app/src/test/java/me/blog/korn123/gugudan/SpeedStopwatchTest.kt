package me.blog.korn123.gugudan

import me.blog.korn123.gugudan.domain.ElapsedTimeSource
import me.blog.korn123.gugudan.domain.SpeedStopwatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedStopwatchTest {
    /** 테스트에서 손으로 시간을 밀어 주는 단조 시계입니다. */
    private class FakeTimeSource(
        var now: Long = 1_000L,
    ) : ElapsedTimeSource {
        override fun elapsedMillis(): Long = now
    }

    @Test
    fun elapsed_isZeroBeforeStart() {
        val stopwatch = SpeedStopwatch(FakeTimeSource())

        assertFalse(stopwatch.isRunning)
        assertEquals(0L, stopwatch.elapsedMillis())
    }

    @Test
    fun elapsed_followsTimeSourceWhileRunning() {
        val time = FakeTimeSource(now = 5_000L)
        val stopwatch = SpeedStopwatch(time)

        stopwatch.start()
        assertTrue(stopwatch.isRunning)

        time.now = 7_400L
        assertEquals(2_400L, stopwatch.elapsedMillis())

        time.now = 9_000L
        assertEquals(4_000L, stopwatch.elapsedMillis())
    }

    @Test
    fun stop_freezesElapsedTime() {
        val time = FakeTimeSource(now = 0L)
        val stopwatch = SpeedStopwatch(time)

        stopwatch.start()
        time.now = 12_400L
        stopwatch.stop()
        time.now = 50_000L

        assertFalse(stopwatch.isRunning)
        assertEquals(12_400L, stopwatch.elapsedMillis())
    }

    @Test
    fun start_againDiscardsPreviousMeasurement() {
        val time = FakeTimeSource(now = 0L)
        val stopwatch = SpeedStopwatch(time)

        stopwatch.start()
        time.now = 9_000L
        stopwatch.stop()

        stopwatch.start()
        assertEquals(0L, stopwatch.elapsedMillis())
        time.now = 12_500L
        assertEquals(3_500L, stopwatch.elapsedMillis())
    }

    @Test
    fun stop_withoutStartOrTwiceKeepsLastValue() {
        val time = FakeTimeSource(now = 100L)
        val stopwatch = SpeedStopwatch(time)

        stopwatch.stop()
        assertEquals(0L, stopwatch.elapsedMillis())

        stopwatch.start()
        time.now = 1_100L
        stopwatch.stop()
        stopwatch.stop()
        time.now = 5_000L

        assertEquals(1_000L, stopwatch.elapsedMillis())
    }
}
