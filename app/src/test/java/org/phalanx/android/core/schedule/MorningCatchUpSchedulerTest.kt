package org.phalanx.android.core.schedule

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class MorningCatchUpSchedulerTest {
    private val paris = ZoneId.of("Europe/Paris")

    private fun at(hour: Int, minute: Int) = ZonedDateTime.of(2026, 11, 30, hour, minute, 0, 0, paris)

    @Test
    fun `a time still ahead today comes today`() = assertEquals(HOUR, delayUntil(8 * 60, at(7, 0)))

    @Test
    fun `a time already past comes tomorrow`() = assertEquals(23 * HOUR, delayUntil(8 * 60, at(9, 0)))

    @Test
    fun `the exact minute waits a whole day, so a run never books itself again`() =
        assertEquals(24 * HOUR, delayUntil(8 * 60, at(8, 0)))

    @Test
    fun `the night the clocks go back still lands at the chosen time`() {
        // 25 October 2026: Paris goes from 03:00 summer time back to 02:00.
        val evening = ZonedDateTime.of(2026, 10, 24, 20, 0, 0, 0, paris)
        assertEquals(13 * HOUR, delayUntil(8 * 60, evening))
    }

    private companion object {
        const val HOUR = 3_600_000L
    }
}
