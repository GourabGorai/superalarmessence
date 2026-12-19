package com.outstanding.essencesuperalarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.outstanding.essencesuperalarm.data.repository.AlarmRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val repository = AlarmRepository.getInstance(context)
            repository.clearExpiredSkipOnce()
            val scheduler = AlarmScheduler(context)

            val activeAlarms = repository.alarms.value.filter { it.isEnabled }
            for (alarm in activeAlarms) {
                scheduler.schedule(alarm)
            }
        }
    }
}
