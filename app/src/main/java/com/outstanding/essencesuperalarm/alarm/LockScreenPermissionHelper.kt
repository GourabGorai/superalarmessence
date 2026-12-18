package com.outstanding.essencesuperalarm.alarm

import android.app.NotificationManager
import android.content.Context
import android.os.Build

object LockScreenPermissionHelper {
    private const val PREF_NAME = "essence_permission_prefs"
    private const val KEY_LOCK_SCREEN_PROMPT_HANDLED = "lock_screen_permission_handled"

    fun canUseFullScreenIntent(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.canUseFullScreenIntent()
        } else {
            true
        }
    }

    fun shouldShowPermissionPrompt(
        systemGranted: Boolean,
        alreadyHandled: Boolean
    ): Boolean {
        return !systemGranted && !alreadyHandled
    }

    fun isPromptHandled(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_LOCK_SCREEN_PROMPT_HANDLED, false)
    }

    fun markPromptHandled(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_LOCK_SCREEN_PROMPT_HANDLED, true).apply()
    }

    fun checkAndSyncShouldPrompt(context: Context): Boolean {
        val systemGranted = canUseFullScreenIntent(context)
        if (systemGranted) {
            if (!isPromptHandled(context)) {
                markPromptHandled(context)
            }
            return false
        }
        return shouldShowPermissionPrompt(
            systemGranted = false,
            alreadyHandled = isPromptHandled(context)
        )
    }
}
