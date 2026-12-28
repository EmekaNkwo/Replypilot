package com.replypilot.core

import android.view.WindowManager
import com.replypilot.core.accessibility.DismissLockActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class DismissLockActivityTest {
    @Test
    @Config(sdk = [26])
    fun `on Android 8_0 it wakes the screen with window flags and closes when nothing is locked`() {
        val activity = Robolectric.buildActivity(DismissLockActivity::class.java).create().get()
        @Suppress("DEPRECATION")
        val expected = WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        assertEquals(expected, activity.window.attributes.flags and expected)
        assertTrue(activity.isFinishing)
    }

    @Test
    @Config(sdk = [34])
    fun `on newer Android it opens and closes when nothing is locked`() {
        assertTrue(Robolectric.buildActivity(DismissLockActivity::class.java).create().get().isFinishing)
    }
}
