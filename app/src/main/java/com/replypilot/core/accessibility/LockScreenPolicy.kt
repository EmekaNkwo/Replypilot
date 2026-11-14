package com.replypilot.core.accessibility

/**
 * What an unattended send does about the lock screen. A swipe-only lock screen can be dismissed by the app, so a
 * scheduled send can run while the screen is off. A PIN, pattern or password is never bypassed: the send waits for
 * the user to unlock.
 */
object LockScreenPolicy {
    enum class Action { PROCEED, DISMISS, WAIT_FOR_UNLOCK }

    fun decide(keyguardLocked: Boolean, deviceSecure: Boolean): Action = when {
        !keyguardLocked -> Action.PROCEED
        deviceSecure -> Action.WAIT_FOR_UNLOCK
        else -> Action.DISMISS
    }
}
