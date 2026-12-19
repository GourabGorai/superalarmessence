package com.outstanding.essencesuperalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.outstanding.essencesuperalarm.AlarmRingingActivity
import com.outstanding.essencesuperalarm.data.repository.AlarmRepository
import kotlin.math.abs

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_ID) ?: return
        val alarmLabel = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Alarm"
        val isReAlarm = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_RE_ALARM, false)
        val isMissionTimeout = intent.getBooleanExtra(AlarmScheduler.EXTRA_MISSION_TIMEOUT, false)
        val snoozeCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)

        // Keep CPU awake briefly while handing off to foreground AlarmService
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "EssenceSuperAlarm:AlarmReceiverWakeLock"
        )
        wakeLock?.acquire(10_000L)

        try {
            // Handle Skip Once: clear expired skip flag before ringing, or suppress if this exact skipped occurrence fired
            if (!isReAlarm) {
                val repository = AlarmRepository.getInstance(context)
                val alarm = repository.getAlarmById(alarmId)
                if (alarm != null && alarm.skipOnce) {
                    val now = System.currentTimeMillis()
                    val isSkippedOccurrence = alarm.skippedTriggerTimeMs > 0L &&
                        abs(now - alarm.skippedTriggerTimeMs) <= 5 * 60_000L
                    repository.clearSkipOnce(alarmId)
                    if (isSkippedOccurrence) {
                        val updated = repository.getAlarmById(alarmId)
                        if (updated != null && updated.isEnabled) {
                            AlarmScheduler(context).schedule(updated)
                        }
                        return
                    }
                }
            }

            // 1. Start foreground AlarmService to play ringtone, vibrate, and fire full-screen alarm intent
            val serviceIntent = Intent(context, AlarmService::class.java).apply {
                action = AlarmService.ACTION_START_ALARM
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, alarmLabel)
                putExtra(AlarmScheduler.EXTRA_IS_RE_ALARM, isReAlarm)
                putExtra(AlarmScheduler.EXTRA_MISSION_TIMEOUT, isMissionTimeout)
                putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeCount)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, serviceIntent)
            } else {
                context.startService(serviceIntent)
            }

            // 2. Also attempt direct launch for unlocked/exempt states (safe fallback alongside fullScreenIntent)
            val activityIntent = Intent(context, AlarmRingingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, alarmLabel)
                putExtra(AlarmScheduler.EXTRA_MISSION_TIMEOUT, isMissionTimeout)
                putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeCount)
            }
            try {
                context.startActivity(activityIntent)
            } catch (_: Exception) {
                // Background activity launch may be restricted on Android 10+; AlarmService fullScreenIntent handles lock screen
            }
        } finally {
            if (wakeLock?.isHeld == true) {
                wakeLock.release()
            }
        }
    }
}
