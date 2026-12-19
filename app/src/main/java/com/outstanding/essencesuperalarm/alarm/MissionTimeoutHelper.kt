package com.outstanding.essencesuperalarm.alarm

import kotlin.math.ceil

object MissionTimeoutHelper {
    const val MISSION_TIMEOUT_SECONDS = 120
    const val MISSION_TIMEOUT_MS = MISSION_TIMEOUT_SECONDS * 1000L
    const val URGENT_THRESHOLD_SECONDS = 30

    /**
     * Computes whole seconds remaining until [deadlineElapsedMs] using monotonic elapsed time.
     * Rounds up partial seconds so 1..999ms left displays as 1 second and 0 or past returns 0.
     */
    fun calculateRemainingSeconds(deadlineElapsedMs: Long, nowElapsedMs: Long): Int {
        if (deadlineElapsedMs <= 0L) return 0
        val remainingMs = deadlineElapsedMs - nowElapsedMs
        if (remainingMs <= 0L) return 0
        return ceil(remainingMs / 1000.0).toInt().coerceAtLeast(0)
    }

    /**
     * Formats seconds as MM:SS (e.g., 120 -> "02:00", 59 -> "00:59").
     */
    fun formatRemainingTime(remainingSeconds: Int): String {
        val clamped = remainingSeconds.coerceAtLeast(0)
        val minutes = clamped / 60
        val seconds = clamped % 60
        return "%02d:%02d".format(minutes, seconds)
    }

    /**
     * Progress fraction from 1f (full time left) down to 0f (expired).
     */
    fun calculateProgressFraction(
        remainingSeconds: Int,
        totalSeconds: Int = MISSION_TIMEOUT_SECONDS
    ): Float {
        if (totalSeconds <= 0) return 0f
        return (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    }

    fun isUrgent(remainingSeconds: Int): Boolean = remainingSeconds in 1..URGENT_THRESHOLD_SECONDS
}
