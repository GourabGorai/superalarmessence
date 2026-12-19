package com.outstanding.essencesuperalarm

import com.outstanding.essencesuperalarm.ui.missions.EmergencyTypingHelper
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencyTypingHelperTest {

    @Test
    fun pickPhraseAlwaysReturnsNonBlankEntryFromPool() {
        val random = Random(123)
        repeat(20) {
            val picked = EmergencyTypingHelper.pickPhrase(random)
            assertTrue(picked.isNotBlank())
            assertTrue(EmergencyTypingHelper.EMERGENCY_PHRASES.contains(picked))
        }
    }

    @Test
    fun isExactMatchRequiresExactCaseSpacingAndPunctuation() {
        val target = "I need to wake up now."
        assertTrue(EmergencyTypingHelper.isExactMatch(target, "I need to wake up now."))
        assertFalse(EmergencyTypingHelper.isExactMatch(target, "i need to wake up now."))
        assertFalse(EmergencyTypingHelper.isExactMatch(target, "I need to wake up now"))
        assertFalse(EmergencyTypingHelper.isExactMatch(target, " I need to wake up now."))
        assertFalse(EmergencyTypingHelper.isExactMatch(target, "I need to wake up now. "))
        assertFalse(EmergencyTypingHelper.isExactMatch(target, "I  need to wake up now."))
    }

    @Test
    fun matchedPrefixLengthTracksExactLeadingCharacters() {
        val target = "Wake up!"
        assertEquals(0, EmergencyTypingHelper.matchedPrefixLength(target, ""))
        assertEquals(4, EmergencyTypingHelper.matchedPrefixLength(target, "Wake"))
        assertEquals(4, EmergencyTypingHelper.matchedPrefixLength(target, "WakeXup!"))
        assertEquals(target.length, EmergencyTypingHelper.matchedPrefixLength(target, "Wake up!"))
        assertEquals(target.length, EmergencyTypingHelper.matchedPrefixLength(target, "Wake up! extra"))
    }

    @Test
    fun hasMismatchDetectsDivergenceAndExtraTrailingCharacters() {
        val target = "Wake up!"
        assertFalse(EmergencyTypingHelper.hasMismatch(target, ""))
        assertFalse(EmergencyTypingHelper.hasMismatch(target, "Wake"))
        assertFalse(EmergencyTypingHelper.hasMismatch(target, "Wake up!"))
        assertTrue(EmergencyTypingHelper.hasMismatch(target, "wake"))
        assertTrue(EmergencyTypingHelper.hasMismatch(target, "Wake!"))
        assertTrue(EmergencyTypingHelper.hasMismatch(target, "Wake up! "))
    }
}
