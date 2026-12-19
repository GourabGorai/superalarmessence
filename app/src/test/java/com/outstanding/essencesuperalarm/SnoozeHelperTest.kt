package com.outstanding.essencesuperalarm

import com.outstanding.essencesuperalarm.alarm.SnoozeHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnoozeHelperTest {

    @Test
    fun constantsMatchRequirements() {
        assertEquals(1, SnoozeHelper.MIN_SNOOZE_MINUTES)
        assertEquals(30, SnoozeHelper.MAX_SNOOZE_MINUTES)
        assertEquals(2, SnoozeHelper.MAX_SNOOZE_COUNT)
        assertEquals(listOf(5, 10, 15, 20, 25, 30), SnoozeHelper.PRESET_MINUTES)
    }

    @Test
    fun clampSnoozeMinutesEnforcesOneToThirtyRange() {
        assertEquals(1, SnoozeHelper.clampSnoozeMinutes(0))
        assertEquals(1, SnoozeHelper.clampSnoozeMinutes(-5))
        assertEquals(1, SnoozeHelper.clampSnoozeMinutes(1))
        assertEquals(15, SnoozeHelper.clampSnoozeMinutes(15))
        assertEquals(30, SnoozeHelper.clampSnoozeMinutes(30))
        assertEquals(30, SnoozeHelper.clampSnoozeMinutes(45))
    }

    @Test
    fun snoozeLimitAllowsExactlyTwoSnoozes() {
        assertTrue(SnoozeHelper.canSnooze(0))
        assertEquals(2, SnoozeHelper.remainingSnoozes(0))
        assertEquals(1, SnoozeHelper.nextSnoozeCount(0))

        assertTrue(SnoozeHelper.canSnooze(1))
        assertEquals(1, SnoozeHelper.remainingSnoozes(1))
        assertEquals(2, SnoozeHelper.nextSnoozeCount(1))

        assertFalse(SnoozeHelper.canSnooze(2))
        assertEquals(0, SnoozeHelper.remainingSnoozes(2))
        assertEquals(2, SnoozeHelper.nextSnoozeCount(2))

        assertFalse(SnoozeHelper.canSnooze(5))
        assertEquals(0, SnoozeHelper.remainingSnoozes(5))
        assertEquals(2, SnoozeHelper.nextSnoozeCount(5))
    }

    @Test
    fun formatRemainingLabelMatchesUsedCount() {
        assertEquals("2/2 left", SnoozeHelper.formatRemainingLabel(0))
        assertEquals("1/2 left", SnoozeHelper.formatRemainingLabel(1))
        assertEquals("Limit reached (2/2)", SnoozeHelper.formatRemainingLabel(2))
    }
}
