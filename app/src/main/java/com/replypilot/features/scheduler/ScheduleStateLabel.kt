package com.replypilot.features.scheduler

import com.replypilot.domain.model.ScheduleState

/**
 * A schedule is COMPLETED once its last occurrence is queued, which can be days before that send goes out.
 * While queued sends remain, say so instead of "Completed".
 */
fun scheduleStateLabel(state: ScheduleState, pending: Int): String =
    if (state == ScheduleState.COMPLETED && pending > 0) "Last send queued" else state.label
