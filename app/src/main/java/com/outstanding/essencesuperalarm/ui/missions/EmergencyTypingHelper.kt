package com.outstanding.essencesuperalarm.ui.missions

import kotlin.random.Random

object EmergencyTypingHelper {
    val EMERGENCY_PHRASES: List<String> = listOf(
        "I need to wake up now and start my day with focus.",
        "This alarm closes only after typing every character.",
        "No more excuses today, it is time to get out of bed.",
        "I am awake and closing this alarm in emergency mode.",
        "Every morning counts, stay sharp and keep moving.",
    )

    fun pickPhrase(random: Random = Random.Default): String =
        EMERGENCY_PHRASES[random.nextInt(EMERGENCY_PHRASES.size)]

    /**
     * Exact match check: case, spacing, and punctuation must match the displayed text as it is.
     */
    fun isExactMatch(target: String, input: String): Boolean = input == target

    /**
     * Number of leading characters of [input] that match [target] exactly.
     */
    fun matchedPrefixLength(target: String, input: String): Int {
        val limit = minOf(target.length, input.length)
        var i = 0
        while (i < limit && target[i] == input[i]) {
            i++
        }
        return i
    }

    /**
     * True when [input] diverges from [target] (wrong character or extra trailing characters).
     */
    fun hasMismatch(target: String, input: String): Boolean {
        if (input.length > target.length) return true
        return matchedPrefixLength(target, input) < input.length
    }
}
