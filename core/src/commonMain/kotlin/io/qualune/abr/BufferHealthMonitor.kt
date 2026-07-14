package io.qualune.abr

import io.qualune.abr.model.BufferState

class BufferHealthMonitor(
    private val constants: AbrConstants = AbrConstants(),
) {

    fun getState(bufferLevelSec: Double, isLive: Boolean = false): BufferState {
        val critical = if (isLive) constants.liveCriticalThresholdSec else constants.criticalThresholdSec
        val low = if (isLive) constants.liveLowThresholdSec else constants.lowThresholdSec
        val high = if (isLive) constants.liveHighThresholdSec else constants.highThresholdSec

        return when {
            bufferLevelSec < critical -> BufferState.CRITICAL
            bufferLevelSec < low -> BufferState.LOW
            bufferLevelSec > high -> BufferState.HIGH
            else -> BufferState.HEALTHY
        }
    }
}
