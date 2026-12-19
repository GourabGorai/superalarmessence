package com.outstanding.essencesuperalarm

import com.outstanding.essencesuperalarm.alarm.MissionTimeoutHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionTimeoutHelperTest {

    @Test
    fun timeoutConstantIsTwoMinutes() {
        assertEquals(120, MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS)
        assertEquals(120_000L, MissionTimeoutHelper.MISSION_TIMEOUT_MS)
    }

    @Test
    fun calculateRemainingSecondsRoundsUpPartialSeconds() {
        assertEquals(120, MissionTimeoutHelper.calculateRemainingSeconds(120_000L, 0L))
        assertEquals(120, MissionTimeoutHelper.calculateRemainingSeconds(120_000L, 1L))
        assertEquals(2, MissionTimeoutHelper.calculateRemainingSeconds(120_000L, 118_500L))
        assertEquals(1, MissionTimeoutHelper.calculateRemainingSeconds(120_000L, 119_001L))
    }

    @Test
    fun calculateRemainingSecondsClampsExpiredAndUnsetDeadlinesToZero() {
        assertEquals(0, MissionTimeoutHelper.calculateRemainingSeconds(120_000L, 120_000L))
        assertEquals(0, MissionTimeoutHelper.calculateRemainingSeconds(120_000L, 150_000L))
        assertEquals(0, MissionTimeoutHelper.calculateRemainingSeconds(0L, 10_000L))
    }

    @Test
    fun formatRemainingTimeFormatsMmSsAndClampsNegatives() {
        assertEquals("02:00", MissionTimeoutHelper.formatRemainingTime(120))
        assertEquals("01:59", MissionTimeoutHelper.formatRemainingTime(119))
        assertEquals("00:30", MissionTimeoutHelper.formatRemainingTime(30))
        assertEquals("00:05", MissionTimeoutHelper.formatRemainingTime(5))
        assertEquals("00:00", MissionTimeoutHelper.formatRemainingTime(0))
        assertEquals("00:00", MissionTimeoutHelper.formatRemainingTime(-10))
    }

    @Test
    fun calculateProgressFractionClampsBetweenZeroAndOne() {
        assertEquals(1.0f, MissionTimeoutHelper.calculateProgressFraction(120, 120), 0.0001f)
        assertEquals(0.5f, MissionTimeoutHelper.calculateProgressFraction(60, 120), 0.0001f)
        assertEquals(0.0f, MissionTimeoutHelper.calculateProgressFraction(0, 120), 0.0001f)
        assertEquals(1.0f, MissionTimeoutHelper.calculateProgressFraction(200, 120), 0.0001f)
        assertEquals(0.0f, MissionTimeoutHelper.calculateProgressFraction(-5, 120), 0.0001f)
        assertEquals(0.0f, MissionTimeoutHelper.calculateProgressFraction(30, 0), 0.0001f)
    }

    @Test
    fun isUrgentTriggersAtThirtySecondsOrLessWhenPositive() {
        assertFalse(MissionTimeoutHelper.isUrgent(31))
        assertTrue(MissionTimeoutHelper.isUrgent(30))
        assertTrue(MissionTimeoutHelper.isUrgent(1))
        assertFalse(MissionTimeoutHelper.isUrgent(0))
    }
}
