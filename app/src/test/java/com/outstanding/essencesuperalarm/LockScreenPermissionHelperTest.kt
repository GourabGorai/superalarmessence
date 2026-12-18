package com.outstanding.essencesuperalarm

import com.outstanding.essencesuperalarm.alarm.LockScreenPermissionHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockScreenPermissionHelperTest {

    @Test
    fun showsPromptOnlyOnceWhenNotGrantedAndNotHandled() {
        assertTrue(
            LockScreenPermissionHelper.shouldShowPermissionPrompt(
                systemGranted = false,
                alreadyHandled = false
            )
        )
    }

    @Test
    fun hidesPromptWhenPermissionIsAlreadyGranted() {
        assertFalse(
            LockScreenPermissionHelper.shouldShowPermissionPrompt(
                systemGranted = true,
                alreadyHandled = false
            )
        )
        assertFalse(
            LockScreenPermissionHelper.shouldShowPermissionPrompt(
                systemGranted = true,
                alreadyHandled = true
            )
        )
    }

    @Test
    fun hidesPromptAfterUpdatesOnceAlreadyHandled() {
        assertFalse(
            LockScreenPermissionHelper.shouldShowPermissionPrompt(
                systemGranted = false,
                alreadyHandled = true
            )
        )
    }
}
