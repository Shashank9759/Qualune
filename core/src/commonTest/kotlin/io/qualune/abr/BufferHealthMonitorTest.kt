package io.qualune.abr

import io.qualune.abr.model.BufferState
import kotlin.test.Test
import kotlin.test.assertEquals

class BufferHealthMonitorTest {

    private val monitor = BufferHealthMonitor()

    @Test
    fun vodThresholds_classifyBufferStates() {
        assertEquals(BufferState.CRITICAL, monitor.getState(3.0))
        assertEquals(BufferState.LOW, monitor.getState(6.0))
        assertEquals(BufferState.HEALTHY, monitor.getState(12.0))
        assertEquals(BufferState.HIGH, monitor.getState(25.0))
    }

    @Test
    fun liveThresholds_useTighterBounds() {
        assertEquals(BufferState.CRITICAL, monitor.getState(1.5, isLive = true))
        assertEquals(BufferState.LOW, monitor.getState(3.0, isLive = true))
        assertEquals(BufferState.HIGH, monitor.getState(10.0, isLive = true))
    }
}
