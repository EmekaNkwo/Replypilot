package com.replypilot.core.accessibility

import android.app.Activity
import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager

/**
 * Invisible screen that turns the display on and dismisses a swipe-only lock screen so a scheduled auto-send can run.
 * It never shows UI and finishes as soon as the lock screen is gone (or Android declines). Android only dismisses an
 * insecure lock screen this way; a PIN, pattern or password would still ask the user.
 */
class DismissLockActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        val keyguard = getSystemService(KeyguardManager::class.java)
        if (keyguard == null || !keyguard.isKeyguardLocked) {
            finish()
            return
        }
        keyguard.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
            override fun onDismissSucceeded() = finish()
            override fun onDismissCancelled() = done("cancelled")
            override fun onDismissError() = done("error")
        })
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            // Android 8.0 only has the older window flags.
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
    }

    private fun done(outcome: String) {
        Log.i(TAG, "Lock screen dismiss $outcome")
        finish()
    }

    private companion object {
        const val TAG = "ReplyPilotAutoSend"
    }
}
