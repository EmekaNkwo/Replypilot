package com.replypilot.core

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.replypilot.core.handoff.EmailIntents
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EmailIntentsTest {
    @Test
    fun `compose opens Gmail with recipient, subject and body filled in`() {
        val intent = EmailIntents.compose("ada@example.com", "Fasting Day", "Hello Ada,\nSee you Sunday.", EmailIntents.GMAIL)
        assertEquals(Intent.ACTION_SENDTO, intent.action)
        assertEquals("mailto:ada@example.com?subject=Fasting%20Day&body=Hello%20Ada%2C%0ASee%20you%20Sunday.", intent.dataString)
        assertEquals("com.google.android.gm", intent.`package`)
        assertArrayEquals(arrayOf("ada@example.com"), intent.getStringArrayExtra(Intent.EXTRA_EMAIL))
        assertEquals("Fasting Day", intent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals("Hello Ada,\nSee you Sunday.", intent.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun `compose without a package lets any email app handle it`() {
        val intent = EmailIntents.compose("ada@example.com", null, "Hi", packageName = null)
        assertNull(intent.`package`)
        assertNull(intent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals("Hi", intent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("mailto:ada@example.com?body=Hi", intent.dataString)
    }
}
