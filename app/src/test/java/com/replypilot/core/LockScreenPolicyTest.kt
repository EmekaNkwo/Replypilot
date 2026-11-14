package com.replypilot.core

import com.replypilot.core.accessibility.LockScreenPolicy
import com.replypilot.core.accessibility.LockScreenPolicy.Action
import org.junit.Assert.assertEquals
import org.junit.Test

class LockScreenPolicyTest {
    @Test
    fun `unlocked phone sends straight away`() {
        assertEquals(Action.PROCEED, LockScreenPolicy.decide(keyguardLocked = false, deviceSecure = false))
        assertEquals(Action.PROCEED, LockScreenPolicy.decide(keyguardLocked = false, deviceSecure = true))
    }

    @Test
    fun `swipe-only lock screen is dismissed so the send can run with the screen off`() {
        assertEquals(Action.DISMISS, LockScreenPolicy.decide(keyguardLocked = true, deviceSecure = false))
    }

    @Test
    fun `PIN pattern or password lock is never bypassed and waits for the user`() {
        assertEquals(Action.WAIT_FOR_UNLOCK, LockScreenPolicy.decide(keyguardLocked = true, deviceSecure = true))
    }
}
