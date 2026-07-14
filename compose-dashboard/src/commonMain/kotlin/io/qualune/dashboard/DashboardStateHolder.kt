package io.qualune.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.qualune.abr.model.AbrTelemetryEvent
import io.qualune.dashboard.model.DashboardState

class DashboardStateHolder {
    var state by mutableStateOf(DashboardState())
        private set

    private var sessionStartMs: Long = 0L

    fun onTelemetryEvent(event: AbrTelemetryEvent) {
        if (sessionStartMs == 0L) {
            sessionStartMs = event.timestampMs
        }
        state = DashboardStateReducer.reduce(state, event, sessionStartMs)
    }

    fun reset() {
        state = DashboardState()
        sessionStartMs = 0L
    }
}
