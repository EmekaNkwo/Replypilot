package com.replypilot.features

import com.replypilot.domain.model.ScheduleState
import com.replypilot.features.scheduler.scheduleStateLabel
import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduleStateLabelTest {
    @Test
    fun `completed schedule with queued sends says the last send is queued`() {
        assertEquals("Last send queued", scheduleStateLabel(ScheduleState.COMPLETED, pending = 2))
    }

    @Test
    fun `completed schedule with nothing left to send says completed`() {
        assertEquals("Completed", scheduleStateLabel(ScheduleState.COMPLETED, pending = 0))
    }

    @Test
    fun `other states keep their own label`() {
        assertEquals("Paused", scheduleStateLabel(ScheduleState.PAUSED, pending = 3))
        assertEquals(ScheduleState.ACTIVE.label, scheduleStateLabel(ScheduleState.ACTIVE, pending = 3))
    }
}
